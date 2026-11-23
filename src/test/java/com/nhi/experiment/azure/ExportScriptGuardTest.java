package com.nhi.experiment.azure;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/**
 * "Never reads secret values" guard for scripts/azure-export/export-lab.sh. Static checks scan the script with its
 * deny-list block removed. Behavioural checks run the script only with --plan-only, which makes no az call by
 * construction (and here no az binary is needed): they test the stop conditions and the printed command list.
 */
class ExportScriptGuardTest {

    static final Path SCRIPT = Path.of("scripts/azure-export/export-lab.sh");

    /** Commands that return secret values, setting values or data, or that change anything. */
    static final List<String> FORBIDDEN = List.of("appsettings", "connection-string", "show-connection-string",
            "keyvault secret", "keyvault key", "keyvault certificate", "storage blob", "storage file", "storage queue",
            "storage table", "storage account keys", "get-shared-keys", "list-publishing-profiles", "publishing-credentials",
            "get-access-token", "credential reset", "--show-secrets", "sql db query", "functionapp");
    static final Set<String> WRITE_VERBS = Set.of("create", "update", "delete", "set", "add", "remove", "reset", "assign",
            "purge", "restore", "import", "regenerate", "start", "stop", "restart", "login", "logout", "renew", "rotate");

    static String script() throws Exception { return Files.readString(SCRIPT, StandardCharsets.UTF_8); }

    /** The script without its deny-list block and without comment lines. */
    static String body() throws Exception {
        String s = script();
        int a = s.indexOf("# BEGIN-DENYLIST"), b = s.indexOf("# END-DENYLIST");
        assertTrue(a >= 0 && b > a, "deny-list block markers present");
        s = s.substring(0, a) + s.substring(b);
        StringBuilder out = new StringBuilder();
        for (String line : s.split("\n")) if (!line.trim().startsWith("#")) out.append(line).append('\n');
        return out.toString();
    }

    @Test void containsNoForbiddenCommand() throws Exception {
        String body = body();
        for (String f : FORBIDDEN) assertFalse(body.contains(f), "forbidden command in export script: " + f);
        assertFalse(body.toLowerCase(Locale.ROOT).contains("secrettext"));
    }

    @Test void runtimeDenyListCoversEveryForbiddenCommand() throws Exception {
        String s = script();
        String block = s.substring(s.indexOf("# BEGIN-DENYLIST"), s.indexOf("# END-DENYLIST"));
        for (String f : FORBIDDEN) assertTrue(block.contains("\"" + f + "\""), "runtime deny-list lacks " + f);
    }

    @Test void azIsInvokedOnlyThroughTheGuardedWrappers() throws Exception {
        int direct = 0;
        for (String line : body().split("\n")) {
            String t = line.trim();
            if (t.matches("^(if )?az \"\\$@\".*")) direct++;
            else assertFalse(t.matches("^(.*[;&|(]\\s*)?az\\s+[a-z].*") && !t.contains("printf") && !t.contains("echo") && !t.contains("die "),
                    "direct az call outside ro_az/ro_value: " + t);
        }
        assertEquals(2, direct, "exactly two az invocations: inside ro_az and ro_value");
        assertTrue(body().contains("guard \"$@\""), "wrappers call the guard");
    }

    @Test void everyCommandUsedIsOnTheReadOnlyAllowList() throws Exception {
        String s = script();
        String allowBlock = s.substring(s.indexOf("ALLOWED_COMMANDS=("), s.indexOf(")", s.indexOf("ALLOWED_COMMANDS=(") + 20));
        Set<String> allowed = new TreeSet<>();
        Matcher m = Pattern.compile("\"([a-z -]+)\"").matcher(allowBlock);
        while (m.find()) allowed.add(m.group(1));
        for (String cmd : allowed)
            for (String w : cmd.split(" ")) assertFalse(WRITE_VERBS.contains(w), "write verb on the allow-list: " + cmd);
        Pattern call = Pattern.compile("ro_(?:az|value)\\s+\"[^\"]*\"\\s+(.+)");
        int calls = 0;
        for (String line : body().split("\n")) {
            Matcher c = call.matcher(line.trim());
            if (!c.find() || line.contains("()")) continue;
            List<String> words = new ArrayList<>();
            for (String tok : c.group(1).split("\\s+")) { if (tok.startsWith("-") || tok.startsWith("\"")) break; words.add(tok); }
            String cmd = String.join(" ", words);
            if (cmd.equals("\"$@\"")) continue;
            calls++;
            assertTrue(allowed.contains(cmd), "command not on the read-only allow-list: az " + cmd);
        }
        assertTrue(calls >= 25, "expected the full plan of read-only calls, found " + calls);
        assertTrue(body().contains("ro_az \"$1\" monitor log-analytics query"), "la_query goes through ro_az");
    }

    // ---- behaviour, plan-only (no az call) ----

    record Out(int code, String text) { }

    static final String SUB = "bbbbbbbb-0000-4000-8000-000000000002";
    static final String TARGET_IN_RG = "/subscriptions/" + SUB + "/resourceGroups/rg-fixture/providers/Microsoft.Web/sites/app-fixture\n";

    static Out planOnly(Path dir, String allowList, Path out) throws Exception {
        return planOnly(dir, allowList, out, TARGET_IN_RG, "rg-fixture", "", "0");
    }

    static Out planOnly(Path dir, String allowList, Path out, String targetLines, String workspaceRg, String devopsOrg,
                        String idp) throws Exception {
        Assumptions.assumeTrue(Files.isExecutable(Path.of("/bin/bash")), "bash not available");
        Path cfg = dir.resolve("lab.env"), allow = dir.resolve("allow.txt"), targets = dir.resolve("targets.txt");
        Files.writeString(cfg, String.join("\n", "TENANT_ID=aaaaaaaa-0000-4000-8000-000000000001",
                "SUBSCRIPTION_ID=" + SUB, "SUBSCRIPTION_NAME=sub-fixture", "RESOURCE_GROUP=rg-fixture",
                "WORKSPACE_RESOURCE_GROUP=" + workspaceRg, "WORKSPACE_NAME=law-fixture",
                "WORKSPACE_ID=eeeeeeee-0000-4000-8000-000000000003", "CUTOFF_UTC=2026-12-01T00:00:00Z", "WINDOW_DAYS=30",
                "DEVOPS_ORG=" + devopsOrg, "DEVOPS_PROJECT=" + (devopsOrg.isEmpty() ? "" : "proj-fixture"), "ENABLE_IDP=" + idp, ""));
        Files.writeString(allow, allowList);
        Files.writeString(targets, targetLines);
        Process p = new ProcessBuilder("/bin/bash", SCRIPT.toString(), "--config", cfg.toString(), "--allow-list", allow.toString(),
                "--targets", targets.toString(), "--out", out.toString(), "--plan-only")
                .redirectErrorStream(true).start();
        String text = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertTrue(p.waitFor(60, TimeUnit.SECONDS));
        return new Out(p.exitValue(), text);
    }

    @Test void stopsWhenAllowListIsEmpty(@TempDir Path dir) throws Exception {
        Out o = planOnly(dir, "# no IDs yet\n\n", dir.resolve("out"));
        assertEquals(2, o.code());
        assertTrue(o.text().contains("allow-list is empty"));
        assertFalse(o.text().contains("PLAN:"), "nothing is planned or run");
    }

    @Test void stopsWhenAllowListHasMoreThanTenIds(@TempDir Path dir) throws Exception {
        StringBuilder ids = new StringBuilder();
        for (int i = 1; i <= 11; i++) ids.append(String.format("11111111-1111-4111-8111-%012d%n", i));
        Out o = planOnly(dir, ids.toString(), dir.resolve("out"));
        assertEquals(2, o.code());
        assertTrue(o.text().contains("only NHI01-NHI10"));
    }

    @Test void stopsWhenExportFolderIsInsideTheRepository(@TempDir Path dir) throws Exception {
        Out o = planOnly(dir, "11111111-1111-4111-8111-000000000001\n", Path.of("target/azure-export-must-not-exist").toAbsolutePath());
        assertEquals(2, o.code());
        assertTrue(o.text().contains("inside the repository"));
        assertFalse(Files.exists(Path.of("target/azure-export-must-not-exist")));
    }

    @Test void printsTheExactReadOnlyCommandListBeforeRunning(@TempDir Path dir) throws Exception {
        Out o = planOnly(dir, "11111111-1111-4111-8111-000000000001\n", dir.resolve("out"));
        assertEquals(0, o.code(), o.text());
        assertTrue(o.text().contains("PLAN: the exact commands, in order."));
        assertTrue(o.text().contains("Plan only: no az call was made."));
        assertTrue(o.text().contains("az ad sp show --id 11111111-1111-4111-8111-000000000001"));
        assertTrue(o.text().contains("az monitor log-analytics query --workspace eeeeeeee-0000-4000-8000-000000000003"));
        assertFalse(Files.exists(dir.resolve("out")), "plan-only leaves no export folder");
        String plan = o.text().replace("\\ ", " ");
        for (String f : FORBIDDEN) assertFalse(plan.contains(f), "forbidden command in printed plan: " + f);
        long planned = o.text().lines().filter(l -> l.startsWith("  az ")).count();
        assertTrue(planned >= 40, "plan lists every command; found " + planned);
    }

    // ---- resource-group-only rule (researcher, 2026-11-19) ----

    static final String ONE_ID = "11111111-1111-4111-8111-000000000001\n";

    @Test void refusesATargetOutsideTheLabResourceGroup(@TempDir Path dir) throws Exception {
        Out o = planOnly(dir, ONE_ID, dir.resolve("out"),
                "/subscriptions/" + SUB + "/resourceGroups/rg-other/providers/Microsoft.Web/sites/app-x\n", "rg-fixture", "", "0");
        assertEquals(2, o.code());
        assertTrue(o.text().contains("outside the lab resource group"), o.text());
        Out o2 = planOnly(dir, ONE_ID, dir.resolve("out2"),
                "/subscriptions/cccccccc-0000-4000-8000-000000000009/resourceGroups/rg-fixture/providers/Microsoft.Web/sites/app-x\n", "rg-fixture", "", "0");
        assertEquals(2, o2.code(), "another subscription is refused too");
    }

    @Test void refusesAWorkspaceOutsideTheLabResourceGroup(@TempDir Path dir) throws Exception {
        Out o = planOnly(dir, ONE_ID, dir.resolve("out"), TARGET_IN_RG, "rg-monitoring", "", "0");
        assertEquals(2, o.code());
        assertTrue(o.text().contains("WORKSPACE_RESOURCE_GROUP differs"), o.text());
    }

    @Test void refusesDevopsAndTenantWideReads(@TempDir Path dir) throws Exception {
        assertEquals(2, planOnly(dir, ONE_ID, dir.resolve("out"), TARGET_IN_RG, "rg-fixture", "org-fixture", "0").code());
        assertEquals(2, planOnly(dir, ONE_ID, dir.resolve("out2"), TARGET_IN_RG, "rg-fixture", "", "1").code());
    }

    @Test void planReadsNothingAtSubscriptionOrTenantLevelAndFiltersLogsToTheResourceGroup(@TempDir Path dir) throws Exception {
        Out o = planOnly(dir, ONE_ID, dir.resolve("out"));
        assertEquals(0, o.code(), o.text());
        String plan = o.text().replace("\\ ", " ");
        assertFalse(plan.contains("diagnostic-settings subscription"), "no subscription-level read");
        assertFalse(plan.contains("aadiam"), "no tenant-wide Entra settings read");
        assertFalse(plan.contains("devops"), "no Azure DevOps read");
        for (String line : plan.lines().filter(l -> l.contains("AzureActivity |") || l.contains("StorageBlobLogs |")).toList())
            assertTrue(line.contains("startswith") && line.contains("rg-fixture"), "resource-log query not filtered to the lab RG: " + line);
    }
}
