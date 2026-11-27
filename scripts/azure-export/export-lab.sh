#!/usr/bin/env bash
# NHI lab READ-ONLY export (Azure lab protocol, proposal P-063; NOT FROZEN).
#
# Who runs it: the researcher only, after their own interactive `az login`. No agent runs this script and no
# agent connects to Azure. The script holds no credentials and never logs in by itself.
#
# What it does: read-only calls only, filtered to the allow-listed identities (NHI01-NHI10 object IDs) and the
# listed target resources. Resource-group-only rule (researcher, 2026-11-19): every ARM read, target, workspace and
# resource-log row must sit inside the one lab resource group of the one lab subscription named in the config.
# Entra objects (the ten identities themselves) have no resource group; they are read by allow-listed ID only.
# Tenant-wide reads (Entra diagnostic settings, risk detections), subscription-level reads and Azure DevOps are off. It writes raw JSON to an export folder OUTSIDE the repository. The Java parser
# (com.nhi.experiment.azure.LabExtractionRunner) reads that folder and writes pseudonymised lab cards.
#
# What it never does: read secret values, app-setting values, connection strings, keys, tokens or storage data;
# create, change or delete anything. Every az call goes through ro_az(), which refuses any command that is not on
# the read-only allow-list below or that matches the deny-list.
#
# Usage:
#   export-lab.sh --config <lab.env> --allow-list <allow-list.txt> --targets <targets.txt> --out <dir> [--yes]
#   export-lab.sh ... --plan-only     (print the exact command list and stop; makes no az call)
#   export-lab.sh ... --debug         (troubleshooting: timings per call, az --verbose output kept in debug/*.log)
#   NHI_AZ_TIMEOUT=<seconds>          (stop any single az call after this long; default 900; it is then recorded
#                                      as FAILED, so that source is coded missing)
#
# Bash 3.2 compatible (macOS default shell).

set -euo pipefail
umask 077

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd -P)"
REPO_ROOT="$(git -C "$SCRIPT_DIR" rev-parse --show-toplevel 2>/dev/null || true)"

CONFIG="" ; ALLOW_LIST="" ; TARGETS="" ; OUT="" ; ASSUME_YES=0 ; PLAN_ONLY=0 ; DEBUG=0
AZ_TIMEOUT="${NHI_AZ_TIMEOUT:-900}"
[[ "$AZ_TIMEOUT" =~ ^[0-9]+$ ]] && [ "$AZ_TIMEOUT" -ge 30 ] || { printf 'STOP: NHI_AZ_TIMEOUT must be a number of seconds, 30 or more\n' >&2; exit 2; }

die() { printf 'STOP: %s\n' "$*" >&2; exit 2; }

while [ $# -gt 0 ]; do
  case "$1" in
    --config) CONFIG="${2:-}"; shift 2 ;;
    --allow-list) ALLOW_LIST="${2:-}"; shift 2 ;;
    --targets) TARGETS="${2:-}"; shift 2 ;;
    --out) OUT="${2:-}"; shift 2 ;;
    --yes) ASSUME_YES=1; shift ;;
    --plan-only) PLAN_ONLY=1; shift ;;
    --debug) DEBUG=1; shift ;;
    -h|--help) sed -n '2,25p' "$0"; exit 0 ;;
    *) die "unknown argument: $1" ;;
  esac
done

[ -n "$CONFIG" ] && [ -n "$ALLOW_LIST" ] && [ -n "$TARGETS" ] && [ -n "$OUT" ] \
  || die "all of --config, --allow-list, --targets and --out are required (see --help)"
[ -f "$CONFIG" ] || die "config file not found: $CONFIG"
[ -f "$ALLOW_LIST" ] || die "allow-list file not found: $ALLOW_LIST"
[ -f "$TARGETS" ] || die "targets file not found: $TARGETS"

abs_path() { # absolute physical path of an existing file or directory
  if [ -d "$1" ]; then (cd "$1" && pwd -P); else printf '%s/%s\n' "$(cd "$(dirname "$1")" && pwd -P)" "$(basename "$1")"; fi
}
inside_repo() { [ -n "$REPO_ROOT" ] && case "$1/" in "$REPO_ROOT"/*) return 0 ;; *) return 1 ;; esac }

# Local input files must be outside the repository, or inside it only if git ignores them.
for f in "$CONFIG" "$ALLOW_LIST" "$TARGETS"; do
  p="$(abs_path "$f")"
  if inside_repo "$p"; then
    git -C "$REPO_ROOT" check-ignore -q "$p" || die "$f is inside the repository and NOT git-ignored; move it out or ignore it"
  fi
done

# ---- configuration: KEY=VALUE lines, parsed (never sourced, so nothing in it can run) ----
TENANT_ID="" ; SUBSCRIPTION_ID="" ; RESOURCE_GROUP="" ; WORKSPACE_RESOURCE_GROUP="" ; WORKSPACE_NAME=""
WORKSPACE_ID="" ; SUBSCRIPTION_NAME="" ; CUTOFF_UTC="" ; WINDOW_DAYS="" ; DEVOPS_ORG="" ; DEVOPS_PROJECT="" ; ENABLE_IDP="0"
KV_TABLE="AzureDiagnostics" ; SQL_TABLE="AzureDiagnostics"
while IFS= read -r line || [ -n "$line" ]; do
  case "$line" in ''|'#'*) continue ;; esac
  key="${line%%=*}" ; val="${line#*=}"
  case "$key" in
    TENANT_ID|SUBSCRIPTION_ID|SUBSCRIPTION_NAME|RESOURCE_GROUP|WORKSPACE_RESOURCE_GROUP|WORKSPACE_NAME|WORKSPACE_ID|CUTOFF_UTC|WINDOW_DAYS|DEVOPS_ORG|DEVOPS_PROJECT|ENABLE_IDP|KV_TABLE|SQL_TABLE)
      eval "$key=\$val" ;;   # assigns the literal text; val is not evaluated
    *) die "unknown key in config: $key" ;;
  esac
done < "$CONFIG"

GUID_RE='^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$'
NAME_RE='^[A-Za-z0-9._()-]{1,90}$'
[[ "$TENANT_ID" =~ $GUID_RE ]] || die "TENANT_ID must be a GUID"
[[ "$SUBSCRIPTION_ID" =~ $GUID_RE ]] || die "SUBSCRIPTION_ID must be a GUID"
[[ "$WORKSPACE_ID" =~ $GUID_RE ]] || die "WORKSPACE_ID (Log Analytics workspace customer ID) must be a GUID"
[[ "$RESOURCE_GROUP" =~ $NAME_RE ]] || die "RESOURCE_GROUP is not a valid name"
[[ "$WORKSPACE_RESOURCE_GROUP" =~ $NAME_RE ]] || die "WORKSPACE_RESOURCE_GROUP is not a valid name"
[[ "$WORKSPACE_NAME" =~ $NAME_RE ]] || die "WORKSPACE_NAME is not a valid name"
[[ "$CUTOFF_UTC" =~ ^[0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:[0-9]{2}Z$ ]] || die "CUTOFF_UTC must look like 2026-12-01T00:00:00Z"
[[ "$WINDOW_DAYS" =~ ^[0-9]{1,2}$ ]] && [ "$WINDOW_DAYS" -ge 1 ] && [ "$WINDOW_DAYS" -le 90 ] || die "WINDOW_DAYS must be 1-90"
[[ "$KV_TABLE" =~ ^[A-Za-z]+$ ]] || die "KV_TABLE must be a table name"
[[ "$SQL_TABLE" =~ ^[A-Za-z]+$ ]] || die "SQL_TABLE must be a table name"
[ -z "$SUBSCRIPTION_NAME" ] || [[ "$SUBSCRIPTION_NAME" =~ $NAME_RE ]] || die "SUBSCRIPTION_NAME is not a valid name"
# Resource-group-only rule: the workspace must be in the lab resource group; nothing outside it is read.
lc() { printf '%s' "$1" | tr 'A-Z' 'a-z'; }
[ "$(lc "$WORKSPACE_RESOURCE_GROUP")" = "$(lc "$RESOURCE_GROUP")" ] \
  || die "WORKSPACE_RESOURCE_GROUP differs from RESOURCE_GROUP; the resource-group-only rule allows only the lab resource group"
[ -z "$DEVOPS_ORG$DEVOPS_PROJECT" ] || die "DEVOPS_ORG/DEVOPS_PROJECT set: Azure DevOps is outside the lab resource group and is not read under the resource-group-only rule"
[ "$ENABLE_IDP" = "0" ] || die "ENABLE_IDP=1: tenant-wide risk detections are outside the lab resource group and are not read under the resource-group-only rule"
RG_SCOPE="/subscriptions/$SUBSCRIPTION_ID/resourceGroups/$RESOURCE_GROUP"
in_rg() { case "$(lc "$1")" in "$(lc "$RG_SCOPE")"|"$(lc "$RG_SCOPE")"/*) return 0 ;; *) return 1 ;; esac; }

# ---- allow-list: object IDs of NHI01-NHI10 only ----
OIDS=()
while IFS= read -r line || [ -n "$line" ]; do
  line="${line%%#*}" ; line="$(printf '%s' "$line" | tr -d '[:space:]')"
  [ -z "$line" ] && continue
  [[ "$line" =~ $GUID_RE ]] || die "allow-list line is not an object ID (GUID): $line"
  OIDS[${#OIDS[@]}]="$(printf '%s' "$line" | tr 'A-F' 'a-f')"
done < "$ALLOW_LIST"
[ "${#OIDS[@]}" -gt 0 ] || die "allow-list is empty: fill in the object IDs of NHI01-NHI10 locally first"
[ "${#OIDS[@]}" -le 10 ] || die "allow-list has ${#OIDS[@]} IDs; the scope ruling allows only NHI01-NHI10"
DUPS="$(printf '%s\n' "${OIDS[@]}" | sort | uniq -d)"
[ -z "$DUPS" ] || die "allow-list has duplicate IDs"

# ---- targets: ARM resource IDs of the listed targets (and hosts) ----
TARGET_IDS=()
while IFS= read -r line || [ -n "$line" ]; do
  line="${line%%#*}" ; line="$(printf '%s' "$line" | tr -d '[:space:]')"
  [ -z "$line" ] && continue
  case "$line" in
    /subscriptions/*)
      in_rg "$line" || die "target is outside the lab resource group (resource-group-only rule): $line"
      TARGET_IDS[${#TARGET_IDS[@]}]="$line" ;;
    *) die "target is not an ARM resource ID; non-ARM targets (DevOps, Entra test surface) need no entry: $line" ;;
  esac
  [[ "$line" =~ ^/subscriptions/[0-9a-fA-F-]+/resourceGroups/[A-Za-z0-9._()-]+/providers/[A-Za-z0-9./_-]+$ ]] \
    || die "target resource ID has unexpected characters: $line"
done < "$TARGETS"

# ---- output folder: must be outside the repository and new or empty ----
mkdir -p "$OUT"
OUT="$(abs_path "$OUT")"
inside_repo "$OUT" && { rmdir "$OUT" 2>/dev/null || true; die "export folder is inside the repository: $OUT"; }
[ -z "$(ls -A "$OUT")" ] || die "export folder is not empty: $OUT"

GRAPH="https://graph.microsoft.com/v1.0"
GRAPH_APP_ID="00000003-0000-0000-c000-000000000000"
DEVOPS_URL="https://dev.azure.com/$DEVOPS_ORG"
T="$CUTOFF_UTC" ; W="$WINDOW_DAYS"
WIN="where TimeGenerated > datetime($T) - ${W}d and TimeGenerated <= datetime($T)"
# Server-side time range for every Log Analytics query (limits the scan to the window; the WIN filter stays as well).
T_START="$(date -u -j -v-"${W}"d -f '%Y-%m-%dT%H:%M:%SZ' "$T" '+%Y-%m-%dT%H:%M:%SZ' 2>/dev/null || date -u -d "$T - $W days" '+%Y-%m-%dT%H:%M:%SZ')"
[[ "$T_START" =~ ^[0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:[0-9]{2}Z$ ]] || die "could not compute the window start from CUTOFF_UTC"

# BEGIN-DENYLIST (the guard test strips this block before scanning the script for forbidden commands)
DENY_PATTERNS=(
  "appsettings"
  "connection-string"
  "show-connection-string"
  "keyvault secret"
  "keyvault key"
  "keyvault certificate"
  "storage blob"
  "storage file"
  "storage queue"
  "storage table"
  "storage account keys"
  "get-shared-keys"
  "list-publishing-profiles"
  "publishing-credentials"
  "get-access-token"
  "credential reset"
  "--show-secrets"
  "sql db query"
  "functionapp"
  "login"
)
# END-DENYLIST

# Read-only command words allowed (the words before the first option).
ALLOWED_COMMANDS=(
  "account show"
  "version"
  "ad sp show"
  "ad sp owner list"
  "ad app show"
  "ad app credential list"
  "ad app federated-credential list"
  "role assignment list"
  "identity list"
  "identity show"
  "identity federated-credential list"
  "resource list"
  "resource show"
  "webapp config access-restriction show"
  "monitor diagnostic-settings list"
  "monitor log-analytics query"
  "monitor log-analytics workspace table show"
  "extension show"
  "rest"
  "devops service-endpoint list"
  "devops invoke"
)
ALLOWED_REST_URLS=(
  "$GRAPH/servicePrincipals/"
  "$GRAPH/roleManagement/directory/roleAssignments?"
  "$GRAPH/identityProtection/servicePrincipalRiskDetections?"
)

guard() {
  local words="" a joined=" $* " p ok=0 url="" method="" httpm="" prev=""
  for a in "$@"; do case "$a" in -*) break ;; *) words="${words:+$words }$a" ;; esac; done
  for p in "${DENY_PATTERNS[@]}"; do
    case "$joined" in *" $p "*|*" $p"*) die "refused (deny-list '$p'): az $*" ;; esac
  done
  for p in "${ALLOWED_COMMANDS[@]}"; do [ "$words" = "$p" ] && ok=1; done
  [ "$ok" = 1 ] || die "refused (not a read-only command on the allow-list): az $words"
  for a in "$@"; do
    case "$prev" in --method) method="$a" ;; --url) url="$a" ;; --http-method) httpm="$a" ;; esac
    prev="$a"
  done
  if [ "$words" = "rest" ]; then
    [ "$method" = "get" ] || [ "$method" = "GET" ] || die "refused: az rest without --method get"
    ok=0; for p in "${ALLOWED_REST_URLS[@]}"; do case "$url" in "$p"*) ok=1 ;; esac; done
    [ "$ok" = 1 ] || die "refused: az rest URL not on the allow-list: $url"
  fi
  if [ "$words" = "devops invoke" ]; then [ "$httpm" = "GET" ] || die "refused: az devops invoke without --http-method GET"; fi
  # Resource-group-only rule: every ARM scope argument must point inside the lab resource group.
  prev=""
  for a in "$@"; do
    case "$prev" in
      --resource-group) [ "$(lc "$a")" = "$(lc "$RESOURCE_GROUP")" ] || die "refused: resource group outside the lab: az $words" ;;
      --scope|--ids|--resource)
        case "$a" in '{'*) [ "$MODE" = plan ] || die "refused: unresolved placeholder: az $words" ;;
          *) in_rg "$a" || die "refused: scope outside the lab resource group: az $words $a" ;; esac ;;
      --subscription) die "refused: subscription-level read (resource-group-only rule): az $words" ;;
    esac
    prev="$a"
  done
}

MODE="plan"
show_cmd() { local a s=""; for a in "$@"; do s="$s $(printf '%q' "$a")"; done; printf 'az%s' "$s"; }

# ro_az <relative output file> <az args...>: write one JSON result into the export folder.
ro_az() {
  local rel="$1"; shift
  guard "$@"
  if [ "$MODE" = plan ]; then printf '  %s  > %s\n' "$(show_cmd "$@")" "$rel"; return 0; fi
  mkdir -p "$OUT/$(dirname "$rel")"
  printf '%s  > %s\n' "$(show_cmd "$@")" "$rel" >> "$OUT/commands.txt"
  printf 'RUN %s   [%s]\n' "$rel" "$(date -u '+%H:%M:%SZ')"
  local extra="" t0 el rc=0 timed_out=0 last_note=0 errline
  if [ "$DEBUG" = 1 ]; then extra="--verbose"; fi
  t0="$(date +%s)"
  # stdin is closed: az can otherwise wait silently on a prompt (for example "install the log-analytics extension?").
  # A refused, failed or timed-out read leaves no file: the parser then codes that source as missing (M), never normal.
  az "$@" ${extra:+"$extra"} -o json < /dev/null > "$OUT/$rel.part" 2> "$OUT/$rel.err" &
  AZ_PID=$!
  while kill -0 "$AZ_PID" 2>/dev/null; do
    sleep 1
    el=$(( $(date +%s) - t0 ))
    if [ "$el" -ge "$AZ_TIMEOUT" ]; then
      kill "$AZ_PID" 2>/dev/null || true; timed_out=1; break
    fi
    if [ $(( el - last_note )) -ge 30 ]; then
      last_note=$el
      printf '  ... still running %s: %ss so far (timeout %ss); output so far %s bytes\n' "$rel" "$el" "$AZ_TIMEOUT" \
        "$(wc -c < "$OUT/$rel.part" | tr -d ' ')"
      if [ "$DEBUG" = 1 ]; then printf '      last az log line: %s\n' "$(tail -n 1 "$OUT/$rel.err" | cut -c1-160)"; fi
    fi
  done
  wait "$AZ_PID" 2>/dev/null || rc=$?
  AZ_PID=""
  el=$(( $(date +%s) - t0 ))
  if [ "$timed_out" = 1 ]; then rc=124; fi
  if [ "$DEBUG" = 1 ]; then
    mkdir -p "$OUT/debug"
    printf '%s\trc=%s\tseconds=%s\tbytes=%s\t%s\n' "$(date -u '+%Y-%m-%dT%H:%M:%SZ')" "$rc" "$el" \
      "$(wc -c < "$OUT/$rel.part" | tr -d ' ')" "$rel" >> "$OUT/debug/timings.tsv"
    cp "$OUT/$rel.err" "$OUT/debug/$(printf '%s' "$rel" | tr '/' '_').log" 2>/dev/null || true
  fi
  if [ "$rc" = 0 ]; then
    mv "$OUT/$rel.part" "$OUT/$rel"; rm -f "$OUT/$rel.err"
    if [ "$DEBUG" = 1 ]; then printf '  ok %s in %ss\n' "$rel" "$el"; fi
  else
    rm -f "$OUT/$rel.part"
    if [ "$timed_out" = 1 ]; then errline="timed out after ${AZ_TIMEOUT}s"
    else errline="$(grep -m 1 '^ERROR' "$OUT/$rel.err" || head -n 1 "$OUT/$rel.err" || true)"; fi
    printf 'FAILED %s: %s\n' "$rel" "$errline" >> "$OUT/errors.txt"
    rm -f "$OUT/$rel.err"
    printf 'FAILED %s after %ss (recorded in errors.txt; continuing)\n' "$rel" "$el"
  fi
}
AZ_PID=""
trap '[ -n "$AZ_PID" ] && kill "$AZ_PID" 2>/dev/null; printf "\nSTOP: interrupted\n" >&2; exit 130' INT TERM
# ro_value <placeholder> <az args...>: a derived value used by later commands (printed as a placeholder in the plan).
ro_value() {
  local ph="$1"; shift
  guard "$@"
  if [ "$MODE" = plan ]; then printf '  %s  -> %s\n' "$(show_cmd "$@")" "$ph" >&2; printf '%s' "$ph"; return 0; fi
  printf '%s  -> %s\n' "$(show_cmd "$@")" "$ph" >> "$OUT/commands.txt"
  az "$@" -o tsv < /dev/null 2>/dev/null | tr -d '\r' || true
}

json_list() { local first=1 x; printf '['; for x in "$@"; do [ $first = 1 ] || printf ','; printf '"%s"' "$x"; first=0; done; printf ']'; }

la_query() { # <relative file> <KQL>
  ro_az "$1" monitor log-analytics query --workspace "$WORKSPACE_ID" --timespan "$T_START/$T" --analytics-query "$2"
}

do_export() {
  local oid i k appid apptype umi umiName tid ep
  local OID_LIST ; OID_LIST="$(json_list "${OIDS[@]}")"

  echo "== 0. Signed-in account (must match the config; the script does not log in) =="
  ro_az "account.json" account show --query "{tenantId:tenantId, subscriptionId:id}"
  ro_az "az-version.json" version

  echo "== 1. Directory configuration per allow-listed identity (metadata only; no secret values) =="
  APP_IDS=() ; APP_OBJ_IDS=()
  ro_az "directory/graph-approles.json" ad sp show --id "$GRAPH_APP_ID" --query "{id:id, appRoles:appRoles[].{id:id, value:value}}"
  for oid in "${OIDS[@]}"; do
    ro_az "directory/sp-$oid.json" ad sp show --id "$oid" --query "{id:id, appId:appId, servicePrincipalType:servicePrincipalType, accountEnabled:accountEnabled, alternativeNames:alternativeNames, signInAudience:signInAudience, passwordCredentials:passwordCredentials[].{keyId:keyId, startDateTime:startDateTime, endDateTime:endDateTime}, keyCredentials:keyCredentials[].{keyId:keyId, startDateTime:startDateTime, endDateTime:endDateTime, type:type, usage:usage}}"
    appid="$(ro_value "{appId of $oid}" ad sp show --id "$oid" --query appId)"
    apptype="$(ro_value "{servicePrincipalType of $oid}" ad sp show --id "$oid" --query servicePrincipalType)"
    APP_IDS[${#APP_IDS[@]}]="$appid"
    ro_az "directory/approles-$oid.json" rest --method get --url "$GRAPH/servicePrincipals/$oid/appRoleAssignments" --query "value[].{appRoleId:appRoleId, resourceId:resourceId, resourceDisplayName:resourceDisplayName}"
    ro_az "directory/dirroles-$oid.json" rest --method get --url "$GRAPH/roleManagement/directory/roleAssignments?\$filter=principalId eq '$oid'&\$expand=roleDefinition" --query "value[].{roleName:roleDefinition.displayName, directoryScopeId:directoryScopeId}"
    if [ "$MODE" = plan ] || [ "$apptype" = "Application" ]; then
      [ "$MODE" = plan ] && echo "  (the next five commands run only if servicePrincipalType is Application)"
      ro_az "directory/app-$oid.json" ad app show --id "$appid" --query "{id:id, appId:appId, signInAudience:signInAudience}"
      APP_OBJ_IDS[${#APP_OBJ_IDS[@]}]="$(ro_value "{application object id of $oid}" ad app show --id "$appid" --query id)"
      ro_az "directory/secrets-$oid.json" ad app credential list --id "$appid" --query "[].{keyId:keyId, startDateTime:startDateTime, endDateTime:endDateTime}"
      ro_az "directory/certs-$oid.json" ad app credential list --id "$appid" --cert --query "[].{keyId:keyId, startDateTime:startDateTime, endDateTime:endDateTime, type:type, usage:usage}"
      ro_az "directory/fic-$oid.json" ad app federated-credential list --id "$appid" --query "[].{id:id, issuer:issuer, subject:subject, audiences:audiences}"
      ro_az "directory/owners-$oid.json" ad sp owner list --id "$oid" --query "[].{id:id, odataType:\"@odata.type\", accountEnabled:accountEnabled}"
    fi
    if [ "$ENABLE_IDP" = "1" ]; then
      ro_az "idp/sp-risk-$oid.json" rest --method get --url "$GRAPH/identityProtection/servicePrincipalRiskDetections?\$filter=servicePrincipalId eq '$oid'" --query "value[].{riskEventType:riskEventType, detectedDateTime:detectedDateTime, riskState:riskState}"
    fi
  done
  local ALL_IDS ; ALL_IDS="$(json_list "${OIDS[@]}" "${APP_IDS[@]}" ${APP_OBJ_IDS[@]+"${APP_OBJ_IDS[@]}"})"
  local APPID_LIST ; APPID_LIST="$(json_list "${APP_IDS[@]}")"

  echo "== 2. ARM configuration: role assignments at the resource group and listed targets; identities; network =="
  for oid in "${OIDS[@]}"; do
    ro_az "arm/roles-$oid-rg.json" role assignment list --assignee "$oid" --scope "$RG_SCOPE" --include-inherited --query "[].{id:id, principalId:principalId, roleDefinitionName:roleDefinitionName, scope:scope, condition:condition}"
    k=0
    for tid in ${TARGET_IDS[@]+"${TARGET_IDS[@]}"}; do
      k=$((k+1))
      ro_az "arm/roles-$oid-t$k.json" role assignment list --assignee "$oid" --scope "$tid" --include-inherited --query "[].{id:id, principalId:principalId, roleDefinitionName:roleDefinitionName, scope:scope, condition:condition}"
    done
  done
  ro_az "arm/identities.json" identity list --resource-group "$RESOURCE_GROUP" --query "[?contains(\`$OID_LIST\`, principalId)].{id:id, principalId:principalId, tags:keys(tags || \`{}\`)}"
  for oid in "${OIDS[@]}"; do
    umi="$(ro_value "{user-assigned identity resource id with principalId $oid, or empty}" identity list --resource-group "$RESOURCE_GROUP" --query "[?principalId=='$oid'].id | [0]")"
    umiName="$(ro_value "{its name}" identity list --resource-group "$RESOURCE_GROUP" --query "[?principalId=='$oid'].name | [0]")"
    if [ "$MODE" = plan ] || [ -n "$umi" ]; then
      [ "$MODE" = plan ] && echo "  (the next two commands run only for user-assigned managed identities)"
      ro_az "arm/umi-$oid.json" identity show --ids "$umi" --query "{id:id, principalId:principalId, tags:keys(tags || \`{}\`)}"
      ro_az "arm/umi-fic-$oid.json" identity federated-credential list --identity-name "$umiName" --resource-group "$RESOURCE_GROUP" --query "[].{id:id, issuer:issuer, subject:subject, audiences:audiences}"
    fi
  done
  ro_az "arm/resources-rg.json" resource list --resource-group "$RESOURCE_GROUP" --query "[?identity && (contains(\`$OID_LIST\`, identity.principalId) || length(values(identity.userAssignedIdentities || \`{}\`)[?contains(\`$OID_LIST\`, principalId)]) > \`0\`)].{id:id, type:type, identityType:identity.type, systemPrincipalId:identity.principalId, userAssigned:values(identity.userAssignedIdentities || \`{}\`)[].principalId, tags:keys(tags || \`{}\`)}"
  k=0
  for tid in ${TARGET_IDS[@]+"${TARGET_IDS[@]}"}; do
    k=$((k+1))
    ro_az "arm/resource-t$k.json" resource show --ids "$tid" --query "{id:id, type:type, publicNetworkAccess:properties.publicNetworkAccess, defaultAction:properties.networkAcls.defaultAction, allowBlobPublicAccess:properties.allowBlobPublicAccess, privateEndpoints:length(properties.privateEndpointConnections || \`[]\`)}"
    ro_az "arm/diag-t$k.json" monitor diagnostic-settings list --resource "$tid" --query "[].{name:name, workspaceId:workspaceId, logs:logs[].{category:category, categoryGroup:categoryGroup, enabled:enabled}}"
    case "$tid" in
      */providers/Microsoft.Web/sites/*)
        ro_az "arm/access-t$k.json" webapp config access-restriction show --ids "$tid" --query "{restrictions:length(ipSecurityRestrictions || \`[]\`), defaultAction:ipSecurityRestrictionsDefaultAction}" ;;
      */providers/Microsoft.Storage/storageAccounts/*)
        ro_az "arm/diag-t$k-blob.json" monitor diagnostic-settings list --resource "$tid/blobServices/default" --query "[].{name:name, workspaceId:workspaceId, logs:logs[].{category:category, categoryGroup:categoryGroup, enabled:enabled}}" ;;
    esac
  done
  # Subscription diagnostic settings and Entra diagnostic settings are not read (outside the lab resource group).

  echo "== 3. Log Analytics: retention, coverage (aggregate, allow-listed identities only) and allow-listed rows in the window =="
  local TABLES="AADServicePrincipalSignInLogs AADManagedIdentitySignInLogs AuditLogs AzureActivity StorageBlobLogs $KV_TABLE"
  [ "$SQL_TABLE" = "$KV_TABLE" ] || TABLES="$TABLES $SQL_TABLE"
  for tbl in $TABLES; do
    ro_az "retention/$tbl.json" monitor log-analytics workspace table show --resource-group "$WORKSPACE_RESOURCE_GROUP" --workspace-name "$WORKSPACE_NAME" --name "$tbl" --query "{table:name, retentionInDays:retentionInDays, totalRetentionInDays:totalRetentionInDays}"
  done
  local INRG="where _ResourceId startswith '$(lc "$RG_SCOPE")/'"
  local SUMMARY="| summarize Earliest=min(TimeGenerated), Latest=max(TimeGenerated), Rows=count()"
  la_query "coverage/sp_signin.json" "AADServicePrincipalSignInLogs | $WIN | where ServicePrincipalId in (dynamic($OID_LIST)) $SUMMARY"
  la_query "coverage/mi_signin.json" "AADManagedIdentitySignInLogs | $WIN | where ServicePrincipalId in (dynamic($OID_LIST)) $SUMMARY"
  la_query "coverage/audit.json" "AuditLogs | $WIN | where tostring(TargetResources) has_any (dynamic($ALL_IDS)) $SUMMARY"
  la_query "coverage/activity.json" "AzureActivity | $WIN | $INRG $SUMMARY"
  la_query "coverage/keyvault.json" "$KV_TABLE | $WIN | where ResourceProvider == 'MICROSOFT.KEYVAULT' and Category == 'AuditEvent' | $INRG $SUMMARY"
  la_query "coverage/storage.json" "StorageBlobLogs | $WIN | $INRG $SUMMARY"
  la_query "coverage/sql.json" "$SQL_TABLE | $WIN | where Category == 'SQLSecurityAuditEvents' | $INRG $SUMMARY"

  local MATCH="mv-apply _id = dynamic($ALL_IDS) to typeof(string) on (where _r has _id | take 1)"
  la_query "logs/sp_signin.json" "AADServicePrincipalSignInLogs | $WIN | where ServicePrincipalId in (dynamic($OID_LIST)) | extend Country = tostring(parse_json(tostring(LocationDetails)).countryOrRegion) | project TimeGenerated, ServicePrincipalId, ResultType, ClientCredentialType, ServicePrincipalCredentialKeyId, FederatedCredentialId, IPAddress, AutonomousSystemNumber, Country, ResourceIdentity, UserAgent"
  la_query "logs/mi_signin.json" "AADManagedIdentitySignInLogs | $WIN | where ServicePrincipalId in (dynamic($OID_LIST)) | extend Country = tostring(parse_json(tostring(column_ifexists('LocationDetails', ''))).countryOrRegion) | project TimeGenerated, ServicePrincipalId, ResultType, IPAddress = column_ifexists('IPAddress', ''), AutonomousSystemNumber = column_ifexists('AutonomousSystemNumber', ''), Country, ResourceIdentity"
  la_query "logs/audit.json" "AuditLogs | $WIN | extend _r = tostring(TargetResources) | $MATCH | project TimeGenerated, ActivityDisplayName, Result, MatchedId = _id, InitiatedByKind = iff(isnotempty(tostring(InitiatedBy.user)), 'user', 'app')"
  la_query "logs/activity.json" "AzureActivity | $WIN | $INRG | where Caller in (dynamic($ALL_IDS)) | project TimeGenerated, OperationNameValue, ActivityStatusValue, MatchedId = Caller, ResourceId = _ResourceId"
  la_query "logs/keyvault.json" "$KV_TABLE | $WIN | where ResourceProvider == 'MICROSOFT.KEYVAULT' and Category == 'AuditEvent' | $INRG | extend _r = tostring(pack_all()) | $MATCH | project TimeGenerated, OperationName, ResultSignature, CallerIp = column_ifexists('CallerIPAddress', ''), MatchedId = _id, ResourceId = _ResourceId"
  la_query "logs/storage.json" "StorageBlobLogs | $WIN | $INRG | where RequesterObjectId in (dynamic($OID_LIST)) or RequesterAppId in (dynamic($APPID_LIST)) | project TimeGenerated, OperationName, Category, AuthenticationType, CallerIp = CallerIpAddress, MatchedId = iff(isnotempty(RequesterObjectId), RequesterObjectId, RequesterAppId), ResourceId = _ResourceId"
  la_query "logs/sql.json" "$SQL_TABLE | $WIN | where Category == 'SQLSecurityAuditEvents' | $INRG | extend _r = tostring(pack_all()) | $MATCH | project TimeGenerated, OperationName = column_ifexists('action_name_s', ''), Succeeded = column_ifexists('succeeded_s', ''), CallerIp = column_ifexists('client_ip_s', ''), MatchedId = _id, ResourceId = _ResourceId"

  if [ -n "$DEVOPS_ORG" ]; then
    echo "== 4. Azure DevOps: service connections that use an allow-listed identity (projected fields only) =="
    ro_az "devops/endpoints.json" devops service-endpoint list --org "$DEVOPS_URL" --project "$DEVOPS_PROJECT" --query "[?contains(\`$APPID_LIST\`, authorization.parameters.serviceprincipalid)].{id:id, type:type, scheme:authorization.scheme, issuer:authorization.parameters.workloadIdentityFederationIssuer, subject:authorization.parameters.workloadIdentityFederationSubject, spAppId:authorization.parameters.serviceprincipalid, isShared:isShared, isReady:isReady}"
    local EPS ; EPS="$(ro_value "{each-service-connection-id}" devops service-endpoint list --org "$DEVOPS_URL" --project "$DEVOPS_PROJECT" --query "[?contains(\`$APPID_LIST\`, authorization.parameters.serviceprincipalid)].id")"
    for ep in $EPS; do
      ro_az "devops/perm-$ep.json" devops invoke --org "$DEVOPS_URL" --area pipelinePermissions --resource pipelinePermissions --route-parameters "project=$DEVOPS_PROJECT" "resourceType=endpoint" "resourceId=$ep" --http-method GET --api-version 7.1-preview --query "{allPipelines:allPipelines.authorized, pipelines:length(pipelines || \`[]\`)}"
    done
  fi
}

echo "NHI lab read-only export. Identities: ${#OIDS[@]}. Targets: ${#TARGET_IDS[@]}. Cut-off: $T. Window: $W days."
echo "Export folder (outside the repository): $OUT"
echo
echo "PLAN: the exact commands, in order. Values in {braces} come from earlier read-only calls in this plan."
MODE="plan" ; do_export
echo
if [ "$PLAN_ONLY" = 1 ]; then rmdir "$OUT" 2>/dev/null || true; echo "Plan only: no az call was made."; exit 0; fi
if [ "$ASSUME_YES" != 1 ]; then
  printf 'Run these read-only commands now? Type YES to continue: '
  read -r answer
  [ "$answer" = "YES" ] || { rmdir "$OUT" 2>/dev/null || true; die "not confirmed; nothing was run"; }
fi

MODE="run"
ACC_TENANT="$(ro_value "{signed-in tenant}" account show --query tenantId)"
ACC_SUB="$(ro_value "{active subscription}" account show --query id)"
[ "$ACC_TENANT" = "$TENANT_ID" ] || die "signed-in tenant does not match TENANT_ID; run your own 'az login' to the lab tenant first"
[ "$ACC_SUB" = "$SUBSCRIPTION_ID" ] || die "active subscription does not match SUBSCRIPTION_ID; select it with your own az account command first"
if [ -n "$SUBSCRIPTION_NAME" ]; then
  ACC_SUBNAME="$(ro_value "{active subscription name}" account show --query name)"
  [ "$ACC_SUBNAME" = "$SUBSCRIPTION_NAME" ] || die "active subscription name does not match SUBSCRIPTION_NAME"
fi
# Preflight: "monitor log-analytics query" needs the log-analytics az extension. Without it az would prompt to install it.
LA_EXT="$(ro_value "{log-analytics extension version}" extension show --name log-analytics --query version)"
[ -n "$LA_EXT" ] || die "the az extension 'log-analytics' is not installed; install it yourself with: az extension add --name log-analytics   then rerun into a new empty folder"
echo "Preflight: az log-analytics extension $LA_EXT. Per-call timeout ${AZ_TIMEOUT}s. Debug: $( [ "$DEBUG" = 1 ] && echo on || echo off )."
do_export

SCRIPT_SHA="$(shasum -a 256 "$0" | cut -d' ' -f1)"
cat > "$OUT/manifest.json" <<EOF
{
  "schema": "nhi-lab-export-v1",
  "cutoff_utc": "$T",
  "window_days": $W,
  "identities": ${#OIDS[@]},
  "targets": ${#TARGET_IDS[@]},
  "devops": $( [ -n "$DEVOPS_ORG" ] && echo true || echo false ),
  "idp": $( [ "$ENABLE_IDP" = 1 ] && echo true || echo false ),
  "kv_table": "$KV_TABLE",
  "sql_table": "$SQL_TABLE",
  "scope_rule": "resource-group-only",
  "export_script_sha256": "$SCRIPT_SHA"
}
EOF
echo
echo "Done. Raw export written to $OUT (keep it outside the repository; never commit it)."
echo "Next: run the Java parser on this folder (see scripts/azure-export/README.md)."
