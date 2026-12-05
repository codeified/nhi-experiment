#!/usr/bin/env python3
"""Generate the SYNTHETIC Azure-export fixtures (made-up IDs; not lab data; no Azure call).

Run from the repository root:  python3 -I src/test/resources/azure-fixtures/make_fixtures.py
Writes export-basic/ (six identities, one per identity type, plus one principal that is NOT on the allow-list)
and export-with-secret/ (an export that must be refused). The layout is the one written by
scripts/azure-export/export-lab.sh. IP addresses are from the documentation ranges (RFC 5737) or private ranges.
"""
import json
import os
from datetime import datetime, timedelta, timezone

HERE = os.path.dirname(os.path.abspath(__file__))
T = datetime(2026, 12, 1, tzinfo=timezone.utc)
SUB = "bbbbbbbb-0000-4000-8000-000000000002"
RG = f"/subscriptions/{SUB}/resourceGroups/rg-fixture"

def oid(n): return f"11111111-1111-4111-8111-{n:012d}"
def app(n): return f"a1111111-1111-4111-8111-{n:012d}"
def appobj(n): return f"a2222222-1111-4111-8111-{n:012d}"
def iso(d): return d.strftime("%Y-%m-%dT%H:%M:%SZ")

OUTSIDER = "99999999-9999-4999-8999-999999999999"
RES = {
    "APP01": f"{RG}/providers/Microsoft.Web/sites/app01-fixture",
    "APP02": f"{RG}/providers/Microsoft.Web/sites/app02-fixture",
    "APP03": f"{RG}/providers/Microsoft.Storage/storageAccounts/stapp03fixture",
    "APP05": f"{RG}/providers/Microsoft.KeyVault/vaults/kv-app05-fixture",
    "APP06": f"{RG}/providers/Microsoft.Sql/servers/sql-fixture/databases/db-app06",
}
EXTRA_HOST = f"{RG}/providers/Microsoft.Web/sites/extra-host-fixture"

def write(base, rel, obj):
    p = os.path.join(base, rel)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, "w", encoding="utf-8") as f:
        json.dump(obj, f, indent=1, sort_keys=False)
        f.write("\n")

def basic():
    b = os.path.join(HERE, "export-basic")
    write(b, "manifest.json", {"schema": "nhi-lab-export-v1", "cutoff_utc": iso(T), "window_days": 30,
                               "identities": 7, "targets": 5, "devops": True, "idp": False,
                               "kv_table": "AzureDiagnostics", "sql_table": "AzureDiagnostics",
                               "export_script_sha256": "0" * 64})
    write(b, "account.json", {"tenantId": "aaaaaaaa-0000-4000-8000-000000000001", "subscriptionId": SUB})
    graph_sp = "g0000000-0000-4000-8000-000000000000".replace("g", "c")
    write(b, "directory/graph-approles.json", {"id": graph_sp, "appRoles": [
        {"id": "d1d1d1d1-0000-4000-8000-000000000001", "value": "RoleManagement.ReadWrite.Directory"}]})

    def sp(n, sptype, alt=None, secrets=(), certs=()):
        write(b, f"directory/sp-{oid(n)}.json", {
            "id": oid(n), "appId": app(n), "servicePrincipalType": sptype, "accountEnabled": True,
            "alternativeNames": alt or [], "signInAudience": "AzureADMyOrg" if sptype == "Application" else None,
            "passwordCredentials": [], "keyCredentials": []})
        write(b, f"directory/approles-{oid(n)}.json", [])
        write(b, f"directory/dirroles-{oid(n)}.json", [])
        if sptype == "Application":
            write(b, f"directory/app-{oid(n)}.json", {"id": appobj(n), "appId": app(n), "signInAudience": "AzureADMyOrg"})
            write(b, f"directory/secrets-{oid(n)}.json", list(secrets))
            write(b, f"directory/certs-{oid(n)}.json", list(certs))

    # NHI01 SPS: client secret, 365-day lifetime
    sp(1, "Application", secrets=[{"keyId": "k0000001-0000-4000-8000-000000000001".replace("k", "e"),
                                   "startDateTime": "2026-01-01T00:00:00Z", "endDateTime": "2027-01-01T00:00:00Z"}])
    write(b, f"directory/fic-{oid(1)}.json", [])
    write(b, f"directory/owners-{oid(1)}.json", [{"id": "0a0a0a0a-0000-4000-8000-000000000001", "odataType": "#microsoft.graph.user", "accountEnabled": True}])
    # NHI02 SPC: certificate
    sp(2, "Application", certs=[{"keyId": "e0000002-0000-4000-8000-000000000002", "startDateTime": "2026-06-01T00:00:00Z",
                                 "endDateTime": "2027-06-01T00:00:00Z", "type": "AsymmetricX509Cert", "usage": "Verify"}])
    write(b, f"directory/fic-{oid(2)}.json", [])
    write(b, f"directory/owners-{oid(2)}.json", [])
    # NHI03 FED: federated credential only (Azure DevOps style subject)
    sp(3, "Application")
    write(b, f"directory/fic-{oid(3)}.json", [{"id": "f0000003-0000-4000-8000-000000000003",
                                              "issuer": "https://vstoken.dev.azure.com/f0000000-0000-4000-8000-0000000000ff",
                                              "subject": "sc://org-fixture/proj-fixture/conn-fixture", "audiences": ["api://AzureADTokenExchange"]}])
    write(b, f"directory/owners-{oid(3)}.json", [{"id": "0a0a0a0a-0000-4000-8000-000000000002", "odataType": "#microsoft.graph.user", "accountEnabled": False}])
    # NHI04 SMI, NHI05 UMI, NHI10 AGT (user-assigned MI used by an agent)
    sp(4, "ManagedIdentity", alt=["isExplicit=False", RES["APP01"]])
    sp(5, "ManagedIdentity", alt=["isExplicit=True", f"{RG}/providers/Microsoft.ManagedIdentity/userAssignedIdentities/umi05"])
    sp(10, "ManagedIdentity", alt=["isExplicit=True", f"{RG}/providers/Microsoft.ManagedIdentity/userAssignedIdentities/umi10"])
    # Outsider: present in the raw export, not on the allow-list (must be dropped)
    write(b, f"directory/sp-{OUTSIDER}.json", {"id": OUTSIDER, "appId": "a9999999-9999-4999-8999-999999999999",
                                               "servicePrincipalType": "Application", "alternativeNames": [],
                                               "passwordCredentials": [], "keyCredentials": []})

    def roles(n, suffix, rows):
        write(b, f"arm/roles-{oid(n)}-{suffix}.json", rows)
    def ra(n, name, scope, k):
        return {"id": f"{scope}/providers/Microsoft.Authorization/roleAssignments/r{n:02d}{k:02d}0000-0000-4000-8000-000000000000",
                "principalId": oid(n), "roleDefinitionName": name, "scope": scope, "condition": None}
    roles(1, "t5", [ra(1, "Reader", RES["APP06"], 1)])
    roles(2, "t3", [ra(2, "Storage Blob Data Contributor", RES["APP03"], 1)])
    roles(3, "rg", [ra(3, "Contributor", f"/subscriptions/{SUB}", 1)])
    roles(4, "t1", [ra(4, "Reader", RES["APP01"], 1)])
    roles(5, "t2", [ra(5, "Reader", RES["APP02"], 1)])
    roles(10, "t4", [ra(10, "Key Vault Secrets User", RES["APP05"], 1)])
    write(b, f"arm/roles-{OUTSIDER}-rg.json", [{"id": "x", "principalId": OUTSIDER, "roleDefinitionName": "Owner", "scope": RG}])
    write(b, "arm/identities.json", [
        {"id": f"{RG}/providers/Microsoft.ManagedIdentity/userAssignedIdentities/umi05", "principalId": oid(5), "tags": ["owner", "purpose"]},
        {"id": f"{RG}/providers/Microsoft.ManagedIdentity/userAssignedIdentities/umi10", "principalId": oid(10), "tags": []}])
    for n in (5, 10):
        write(b, f"arm/umi-{oid(n)}.json", {"id": f"{RG}/providers/Microsoft.ManagedIdentity/userAssignedIdentities/umi{n:02d}",
                                           "principalId": oid(n), "tags": ["owner", "purpose"] if n == 5 else []})
        write(b, f"arm/umi-fic-{oid(n)}.json", [])
    write(b, "arm/resources-rg.json", [
        {"id": RES["APP01"], "type": "Microsoft.Web/sites", "identityType": "SystemAssigned", "systemPrincipalId": oid(4), "userAssigned": [], "tags": ["env"]},
        {"id": RES["APP02"], "type": "Microsoft.Web/sites", "identityType": "UserAssigned", "systemPrincipalId": None,
         "userAssigned": [oid(5), oid(10)], "tags": []},
        {"id": EXTRA_HOST, "type": "Microsoft.Web/sites", "identityType": "UserAssigned", "systemPrincipalId": None, "userAssigned": [oid(5)], "tags": []},
        {"id": f"{RG}/providers/Microsoft.Web/sites/outsider-host", "type": "Microsoft.Web/sites", "identityType": "SystemAssigned",
         "systemPrincipalId": OUTSIDER, "userAssigned": [], "tags": []}])
    resources = [("1", "APP01", {"publicNetworkAccess": "Enabled"}, {"restrictions": 0, "defaultAction": "Allow"}),
                 ("2", "APP02", {"publicNetworkAccess": "Enabled"}, {"restrictions": 2, "defaultAction": "Deny"}),
                 ("3", "APP03", {"publicNetworkAccess": "Disabled", "defaultAction": "Deny", "allowBlobPublicAccess": False, "privateEndpoints": 1}, None),
                 ("4", "APP05", {"publicNetworkAccess": "Enabled", "defaultAction": "Allow", "privateEndpoints": 0}, None),
                 ("5", "APP06", {}, None)]
    for k, rid, props, acc in resources:
        r = {"id": RES[rid], "type": "x", "publicNetworkAccess": None, "defaultAction": None, "allowBlobPublicAccess": None, "privateEndpoints": None}
        r.update(props)
        write(b, f"arm/resource-t{k}.json", r)
        write(b, f"arm/diag-t{k}.json", [])
        if acc: write(b, f"arm/access-t{k}.json", acc)

    write(b, "retention/AADServicePrincipalSignInLogs.json", {"table": "AADServicePrincipalSignInLogs", "retentionInDays": 30})
    write(b, "retention/AADManagedIdentitySignInLogs.json", {"table": "AADManagedIdentitySignInLogs", "retentionInDays": 30})
    write(b, "retention/AuditLogs.json", {"table": "AuditLogs", "retentionInDays": 7})
    write(b, "retention/AzureActivity.json", {"table": "AzureActivity", "retentionInDays": 90})
    write(b, "retention/StorageBlobLogs.json", {"table": "StorageBlobLogs", "retentionInDays": 30})
    write(b, "retention/AzureDiagnostics.json", {"table": "AzureDiagnostics", "retentionInDays": 30})
    full = {"Earliest": iso(T - timedelta(days=29, hours=23)), "Latest": iso(T - timedelta(minutes=10)), "Rows": "500"}
    for src in ("sp_signin", "mi_signin", "activity", "keyvault", "storage"):
        write(b, f"coverage/{src}.json", [dict(full, TableName="PrimaryResult")])
    write(b, "coverage/audit.json", [{"Earliest": iso(T - timedelta(days=6, hours=20)), "Latest": iso(T - timedelta(hours=5)), "Rows": "40"}])
    write(b, "coverage/sql.json", [{"Earliest": iso(T - timedelta(days=11)), "Latest": iso(T - timedelta(hours=3)), "Rows": "60"}])

    spsi = []
    def signin(n, when, ok=True, cred="clientSecret", key=None, fed=None, ip="203.0.113.10", asn="64500", ua="python-requests/2.31"):
        spsi.append({"TimeGenerated": iso(when), "ServicePrincipalId": oid(n), "ResultType": "0" if ok else "7000215",
                     "ClientCredentialType": cred, "ServicePrincipalCredentialKeyId": key, "FederatedCredentialId": fed,
                     "IPAddress": ip, "AutonomousSystemNumber": asn, "Country": "US", "ResourceIdentity": "00000002-0000-0000-c000-000000000000",
                     "UserAgent": ua})
    for d in range(26, 1, -1):
        signin(1, T - timedelta(days=d, hours=1), key="e0000001-0000-4000-8000-000000000001")
    signin(1, T - timedelta(days=3), ok=False, key="e0000001-0000-4000-8000-000000000001")
    for d in range(5, 1, -1):
        signin(2, T - timedelta(days=d), cred="clientAssertion", key="e0000002-0000-4000-8000-000000000002", ip="198.51.100.20", asn="64501")
    for d in range(25, 0, -1):
        signin(3, T - timedelta(days=d, hours=2), cred="federatedIdentityCredential", fed="f0000003-0000-4000-8000-000000000003",
               ip="192.0.2.30", asn="8075", ua="azure-pipelines")
    signin(0, T - timedelta(days=2), key="e0000999-0000-4000-8000-000000000999")  # placeholder, replaced below
    spsi[-1]["ServicePrincipalId"] = OUTSIDER
    write(b, "logs/sp_signin.json", spsi)

    misi = []
    def mi(n, when, ip=""):
        misi.append({"TimeGenerated": iso(when), "ServicePrincipalId": oid(n), "ResultType": "0", "IPAddress": ip,
                     "AutonomousSystemNumber": "", "Country": "", "ResourceIdentity": "cfa8b339-82a2-471a-a3c9-0fc0be7a4093"})
    for d in range(28, 0, -1):
        mi(4, T - timedelta(days=d))
    for d in range(21, 2, -1):
        mi(5, T - timedelta(days=d, hours=4), ip="10.0.0.4")
    mi(5, T - timedelta(minutes=10), ip="10.0.0.4")   # inside the DG6 delay
    write(b, "logs/mi_signin.json", misi)

    write(b, "logs/audit.json", [
        {"TimeGenerated": iso(T - timedelta(days=3)), "ActivityDisplayName": "Update application – Certificates and secrets management",
         "Result": "success", "MatchedId": appobj(1), "InitiatedByKind": "user"},
        {"TimeGenerated": iso(T - timedelta(days=2)), "ActivityDisplayName": "Update service principal",
         "Result": "success", "MatchedId": OUTSIDER, "InitiatedByKind": "user"}])
    write(b, "logs/activity.json", [
        {"TimeGenerated": iso(T - timedelta(days=d)), "OperationNameValue": "MICROSOFT.RESOURCES/DEPLOYMENTS/WRITE",
         "ActivityStatusValue": "Success", "MatchedId": app(3), "ResourceId": RG} for d in range(25, 0, -3)])
    write(b, "logs/keyvault.json", [
        {"TimeGenerated": iso(T - timedelta(days=d, hours=1)), "OperationName": "SecretGet" if d % 2 else "SecretList",
         "ResultSignature": "OK", "CallerIp": "198.51.100.7", "MatchedId": oid(10), "ResourceId": RES["APP05"]} for d in range(23, 0, -1)])
    write(b, "logs/storage.json", [
        {"TimeGenerated": iso(T - timedelta(days=d)), "OperationName": "PutBlob" if d % 3 else "GetBlob", "Category": "StorageWrite",
         "AuthenticationType": "OAuth", "CallerIp": "198.51.100.20:50432", "MatchedId": oid(2), "ResourceId": RES["APP03"]} for d in range(23, 0, -1)])
    write(b, "logs/sql.json", [
        {"TimeGenerated": iso(T - timedelta(days=d)), "OperationName": "SELECT", "Succeeded": "true", "CallerIp": "203.0.113.10",
         "MatchedId": app(1), "ResourceId": RES["APP06"]} for d in range(10, 0, -1)])
    write(b, "devops/endpoints.json", [{"id": "e9e9e9e9-0000-4000-8000-000000000003", "type": "azurerm", "scheme": "WorkloadIdentityFederation",
                                        "issuer": "https://vstoken.dev.azure.com/f0000000-0000-4000-8000-0000000000ff",
                                        "subject": "sc://org-fixture/proj-fixture/conn-fixture", "spAppId": app(3), "isShared": False, "isReady": True}])
    write(b, "devops/perm-e9e9e9e9-0000-4000-8000-000000000003.json", {"allPipelines": True, "pipelines": 0})

def with_secret():
    b = os.path.join(HERE, "export-with-secret")
    write(b, "manifest.json", {"schema": "nhi-lab-export-v1", "cutoff_utc": iso(T), "window_days": 30})
    write(b, f"directory/sp-{oid(1)}.json", {"id": oid(1), "appId": app(1), "servicePrincipalType": "Application"})
    write(b, f"directory/secrets-{oid(1)}.json", [{"keyId": "e0000001-0000-4000-8000-000000000001",
                                                   "secretText": "FAKE-NOT-A-SECRET-fixture-only"}])

basic()
with_secret()
print("fixtures written")
