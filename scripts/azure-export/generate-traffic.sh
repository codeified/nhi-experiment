#!/usr/bin/env bash
# NHI lab GENERATED-TRAFFIC script (researcher go-ahead 2026-11-19; evidence class "generated traffic", register 0).
#
# Who runs it: the researcher only. No agent runs this script and no agent connects to Azure.
#
# What it does: for each allow-listed lab identity (NHI01-NHI10) in a local plan file, get a token AS THAT
# IDENTITY and make a few harmless READ calls of the kind the identity normally makes, on its own targets in the
# lab resource group. This leaves sign-in and resource-log entries (dormancy, location, volume) for the export.
# Each call is written to a ledger (UTC time, research ID, operation, HTTP status) so the analysis can mark the
# activity as researcher-generated. Response bodies are discarded; tokens and secrets are never printed or stored.
#
# What it never does: write, change or delete anything (only HTTP GET on resources; the only POST is the token
# request itself); use NHI08's delete rights or NHI09's admin rights; read secret VALUES (Key Vault calls list
# metadata only); call any endpoint outside the lab resource group's resources, Graph read paths or the token
# services; plant conditions (anomalies, leaks, human use): those need their own go-ahead (Q83).
#
# Modes:
#   laptop: service principals with a secret (sp-secret) or certificate (sp-cert). Run on your own machine.
#   host:   managed identities (mi). Copy this script and your plan to the identity's host (App Service console,
#           Function console or VM shell) and run it there; it gets tokens from the host's managed-identity endpoint.
#   NHI03 (federated, Azure DevOps) has no mode here: run its pipeline by hand and note the times.
#
# Usage:
#   generate-traffic.sh --mode laptop|host --config <lab.env> --plan <traffic-plan.txt> --ledger <file> [--dry-run]
#   --dry-run checks the plan and prints what would be called; it gets no token and makes no call.
#
# Plan file (git-ignored, e.g. scripts/azure-export/local/traffic-plan.txt), one call per line:
#   <research ID> <auth> <client ID> <operation> <target>
#   auth: sp-secret | sp-cert | mi
#   client ID: the app (client) ID for sp-*; the UMI client ID for a user-assigned mi; "system" for a system mi
#   operations and targets:
#     token     <resource URI>                         e.g. https://database.windows.net/ (sign-in only)
#     kv-list   https://<vault>.vault.azure.net        secret NAMES and dates only (no values)
#     blob-list https://<account>.blob.core.windows.net/<container>
#     arm-list  /subscriptions/<sub>/resourceGroups/<lab RG>   resources visible to the identity
#     graph-get /v1.0/<read path>                      e.g. /v1.0/servicePrincipals?$top=1&$select=id
# Secrets (sp-secret): from the macOS Keychain item "nhi-lab-<research ID>" (security add-generic-password
#   -s nhi-lab-NHI01 -a nhi-lab -w), else asked for with a hidden prompt. Certificates (sp-cert): a PEM path outside
#   the repository, in the Keychain item "nhi-lab-<research ID>-pem-path", else asked for.
#
# Bash 3.2 compatible (macOS default shell).

set -euo pipefail
set -f   # no filename expansion: plan targets contain ? and $
umask 077

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd -P)"
REPO_ROOT="$(git -C "$SCRIPT_DIR" rev-parse --show-toplevel 2>/dev/null || true)"
MODE="" ; CONFIG="" ; PLAN="" ; LEDGER="" ; DRY=0
die() { printf 'STOP: %s\n' "$*" >&2; exit 2; }

while [ $# -gt 0 ]; do
  case "$1" in
    --mode) MODE="${2:-}"; shift 2 ;;
    --config) CONFIG="${2:-}"; shift 2 ;;
    --plan) PLAN="${2:-}"; shift 2 ;;
    --ledger) LEDGER="${2:-}"; shift 2 ;;
    --dry-run) DRY=1; shift ;;
    -h|--help) sed -n '2,38p' "$0"; exit 0 ;;
    *) die "unknown argument: $1" ;;
  esac
done
case "$MODE" in laptop|host) ;; *) die "--mode must be laptop or host" ;; esac
[ -f "$CONFIG" ] || die "config file not found: $CONFIG"
[ -f "$PLAN" ] || die "plan file not found: $PLAN"
[ -n "$LEDGER" ] || die "--ledger is required"

abs_path() { if [ -d "$1" ]; then (cd "$1" && pwd -P); else printf '%s/%s\n' "$(cd "$(dirname "$1")" && pwd -P)" "$(basename "$1")"; fi; }
inside_repo() { [ -n "$REPO_ROOT" ] && case "$1/" in "$REPO_ROOT"/*) return 0 ;; *) return 1 ;; esac; }
lc() { printf '%s' "$1" | tr 'A-Z' 'a-z'; }

for f in "$CONFIG" "$PLAN"; do
  p="$(abs_path "$f")"
  if inside_repo "$p"; then git -C "$REPO_ROOT" check-ignore -q "$p" || die "$f is inside the repository and NOT git-ignored"; fi
done
[ -d "$(dirname "$LEDGER")" ] || die "ledger folder does not exist: $(dirname "$LEDGER")"
inside_repo "$(abs_path "$(dirname "$LEDGER")")" && die "ledger must be outside the repository: $LEDGER"

# ---- config: only the keys this script needs (parsed, never sourced) ----
TENANT_ID="" ; SUBSCRIPTION_ID="" ; RESOURCE_GROUP=""
while IFS= read -r line || [ -n "$line" ]; do
  case "$line" in ''|'#'*) continue ;; esac
  key="${line%%=*}" ; val="${line#*=}"
  case "$key" in TENANT_ID) TENANT_ID="$val" ;; SUBSCRIPTION_ID) SUBSCRIPTION_ID="$val" ;; RESOURCE_GROUP) RESOURCE_GROUP="$val" ;; esac
done < "$CONFIG"
GUID_RE='^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$'
[[ "$TENANT_ID" =~ $GUID_RE ]] || die "TENANT_ID must be a GUID (fill it in your local config)"
[[ "$SUBSCRIPTION_ID" =~ $GUID_RE ]] || die "SUBSCRIPTION_ID must be a GUID"
[[ "$RESOURCE_GROUP" =~ ^[A-Za-z0-9._()-]{1,90}$ ]] || die "RESOURCE_GROUP is not a valid name"
RG_SCOPE="/subscriptions/$SUBSCRIPTION_ID/resourceGroups/$RESOURCE_GROUP"

# ---- plan: validate every line before anything runs ----
LINES=()
n=0
while IFS= read -r line || [ -n "$line" ]; do
  n=$((n+1)); line="${line%%#*}"
  set -- $line
  [ $# -eq 0 ] && continue
  [ $# -eq 5 ] || die "plan line $n: expected 5 fields: <research ID> <auth> <client ID> <operation> <target>"
  rid="$1" auth="$2" cid="$3" op="$4" tgt="$5"
  [[ "$rid" =~ ^NHI(0[1-9]|10)$ ]] || die "plan line $n: research ID must be NHI01-NHI10 (scope ruling)"
  [ "$rid" != "NHI03" ] || die "plan line $n: NHI03 is federated; run its pipeline by hand instead"
  case "$auth" in sp-secret|sp-cert|mi) ;; *) die "plan line $n: auth must be sp-secret, sp-cert or mi" ;; esac
  if [ "$cid" != "system" ]; then [[ "$cid" =~ $GUID_RE ]] || die "plan line $n: client ID must be a GUID or 'system'"; fi
  [ "$cid" != "system" ] || [ "$auth" = "mi" ] || die "plan line $n: 'system' is only for a system-assigned managed identity"
  case "$op" in
    token) [[ "$tgt" =~ ^https://(database\.windows\.net|vault\.azure\.net|storage\.azure\.com|management\.azure\.com|graph\.microsoft\.com)/?$ ]] \
             || die "plan line $n: token resource not allowed: $tgt" ;;
    kv-list) [[ "$tgt" =~ ^https://[a-z0-9-]{3,24}\.vault\.azure\.net/?$ ]] || die "plan line $n: kv-list target must be a vault URL" ;;
    blob-list) [[ "$tgt" =~ ^https://[a-z0-9]{3,24}\.blob\.core\.windows\.net/[a-z0-9-]{3,63}$ ]] || die "plan line $n: blob-list target must be <account URL>/<container>" ;;
    arm-list) [ "$(lc "$tgt")" = "$(lc "$RG_SCOPE")" ] || die "plan line $n: arm-list target must be the lab resource group scope" ;;
    graph-get) [[ "$tgt" =~ ^/v1\.0/[A-Za-z0-9/._?\&=\$,\'-]+$ ]] || die "plan line $n: graph-get target must be a /v1.0/ read path" ;;
    *) die "plan line $n: operation must be token, kv-list, blob-list, arm-list or graph-get" ;;
  esac
  LINES[${#LINES[@]}]="$rid $auth $cid $op $tgt"
done < "$PLAN"
set --
[ "${#LINES[@]}" -gt 0 ] || die "plan has no calls"

resource_of() { # token audience for an operation
  case "$1" in
    token) printf '%s' "${2%/}/" ;;
    kv-list) printf 'https://vault.azure.net/' ;;
    blob-list) printf 'https://storage.azure.com/' ;;
    arm-list) printf 'https://management.azure.com/' ;;
    graph-get) printf 'https://graph.microsoft.com/' ;;
  esac
}
url_of() {
  case "$1" in
    kv-list) printf '%s/secrets?api-version=7.4&maxresults=5' "${2%/}" ;;
    blob-list) printf '%s?restype=container&comp=list&maxresults=5' "$2" ;;
    arm-list) printf 'https://management.azure.com%s/resources?api-version=2021-04-01&$top=5' "$2" ;;
    graph-get) printf 'https://graph.microsoft.com%s' "$2" ;;
    token) printf '' ;;
  esac
}

echo "NHI lab generated traffic. Mode: $MODE. Calls in plan: ${#LINES[@]}. Ledger: $LEDGER"
[ -f "$LEDGER" ] || echo "utc,research_id,mode,auth,operation,http_status" > "$LEDGER"

TMP="$(mktemp -d)"
cleanup() { rm -rf "$TMP"; }
trap cleanup EXIT INT TERM

get_secret() { # <rid> -> secret on stdout (never echoed to the terminal)
  local s=""
  s="$(security find-generic-password -s "nhi-lab-$1" -w 2>/dev/null || true)"
  if [ -z "$s" ]; then printf 'Secret for %s (hidden): ' "$1" >&2; read -rs s; printf '\n' >&2; fi
  printf '%s' "$s"
}
get_pem_path() {
  local p=""
  p="$(security find-generic-password -s "nhi-lab-$1-pem-path" -w 2>/dev/null || true)"
  [ -n "$p" ] || { printf 'PEM path for %s: ' "$1" >&2; read -r p; }
  [ -f "$p" ] || die "PEM file not found for $1"
  inside_repo "$(abs_path "$p")" && die "PEM file for $1 is inside the repository; keep it outside"
  printf '%s' "$p"
}

token_for() { # <rid> <auth> <client id> <resource> -> access token on stdout
  local rid="$1" auth="$2" cid="$3" res="$4" body
  case "$auth" in
    sp-secret)
      local sec; sec="$(get_secret "$rid")"; [ -n "$sec" ] || die "no secret for $rid"
      # Form body passed on stdin, so the secret never appears in the process list.
      body="$(printf 'grant_type=client_credentials&client_id=%s&scope=%s.default&client_secret=%s' "$cid" "$res" \
        "$(printf '%s' "$sec" | python3 -c 'import sys,urllib.parse;print(urllib.parse.quote(sys.stdin.read(),safe=""),end="")')" \
        | curl -sS --max-time 30 -X POST --data @- "https://login.microsoftonline.com/$TENANT_ID/oauth2/v2.0/token")" || return 1
      ;;
    sp-cert)
      local pem cfg="$TMP/az-$rid"; pem="$(get_pem_path "$rid")"
      # Isolated az profile: your own az sign-in is untouched; the profile is deleted on exit.
      if [ ! -d "$cfg" ]; then
        AZURE_CONFIG_DIR="$cfg" az login --service-principal -u "$cid" --certificate "$pem" --tenant "$TENANT_ID" \
          --allow-no-subscriptions -o none >/dev/null 2>&1 || return 1
      fi
      AZURE_CONFIG_DIR="$cfg" az account get-access-token --resource "$res" --query accessToken -o tsv 2>/dev/null; return $?
      ;;
    mi)
      local q="resource=$res"; [ "$cid" = "system" ] || q="$q&client_id=$cid"
      if [ -n "${IDENTITY_ENDPOINT:-}" ] && [ -n "${IDENTITY_HEADER:-}" ]; then   # App Service / Functions
        body="$(curl -sS --max-time 30 -H @<(printf 'X-IDENTITY-HEADER: %s' "$IDENTITY_HEADER") \
          "$IDENTITY_ENDPOINT?api-version=2019-08-01&$q")" || return 1
      else                                                                          # VM (IMDS)
        body="$(curl -sS --max-time 30 -H 'Metadata: true' \
          "http://169.254.169.254/metadata/identity/oauth2/token?api-version=2018-02-01&$q")" || return 1
      fi
      ;;
  esac
  # On failure, keep only Entra's error code (e.g. AADSTS7000215) for the ledger; never the response itself.
  printf '%s' "$body" | tr -d '\n' | grep -o 'AADSTS[0-9]*' | head -n 1 > "$TMP/err-$rid" || true
  printf '%s' "$body" | tr -d '\n' | sed -n 's/.*"access_token" *: *"\([^"]*\)".*/\1/p'
}

for entry in "${LINES[@]}"; do
  set -- $entry; rid="$1" auth="$2" cid="$3" op="$4" tgt="$5"
  if [ "$MODE" = laptop ] && [ "$auth" = mi ]; then echo "SKIP $rid $op (managed identity: run --mode host on its host)"; continue; fi
  if [ "$MODE" = host ] && [ "$auth" != mi ]; then echo "SKIP $rid $op (service principal: run --mode laptop)"; continue; fi
  res="$(resource_of "$op" "$tgt")" ; url="$(url_of "$op" "$tgt")"
  if [ "$DRY" = 1 ]; then printf 'WOULD %s %s: token for %s%s\n' "$rid" "$op" "$res" "${url:+, then GET $url}"; continue; fi
  status="token-failed"
  rm -f "$TMP/err-$rid"
  tok="$(token_for "$rid" "$auth" "$cid" "$res" || true)"
  [ -n "$tok" ] || { [ -s "$TMP/err-$rid" ] && status="token-failed:$(cat "$TMP/err-$rid")"; }
  if [ -n "$tok" ]; then
    if [ "$op" = token ]; then status="token-ok"
    else
      # GET only; the body is discarded; the token goes in a header read from a file descriptor, not the process list.
      status="$(curl -sS --max-time 30 -o /dev/null -w '%{http_code}' -X GET \
        -H @<(printf 'Authorization: Bearer %s\nx-ms-version: 2021-08-06' "$tok") "$url" || echo "call-failed")"
    fi
  fi
  tok=""
  now="$(date -u +%Y-%m-%dT%H:%M:%SZ)"
  printf '%s,%s,%s,%s,%s,%s\n' "$now" "$rid" "$MODE" "$auth" "$op" "$status" >> "$LEDGER"
  printf '%s %s %s %s\n' "$now" "$rid" "$op" "$status"
done
set --
[ "$DRY" = 1 ] && echo "Dry run: no token requested, no call made." || echo "Done. Ledger: $LEDGER (keep it outside the repository)."
