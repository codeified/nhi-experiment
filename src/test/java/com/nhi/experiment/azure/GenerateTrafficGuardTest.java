package com.nhi.experiment.azure;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Guard checks for scripts/azure-export/generate-traffic.sh (researcher go-ahead 2026-11-19). Static checks: no write
 * verbs; the only POST is the token request. Behavioural checks use --dry-run only, which requests no token and makes
 * no call by construction (no network or az binary is needed).
 */
class GenerateTrafficGuardTest {

    static final Path SCRIPT = Path.of("scripts/azure-export/generate-traffic.sh");
    static final String SUB = "bbbbbbbb-0000-4000-8000-000000000002";
    static final String CID = "22222222-2222-4222-8222-000000000001";

    static String code() throws Exception {
        StringBuilder out = new StringBuilder();
        for (String l : Files.readString(SCRIPT, StandardCharsets.UTF_8).split("\n"))
            if (!l.trim().startsWith("#")) out.append(l).append('\n');
        return out.toString();
    }

    @Test void makesNoWriteCalls() throws Exception {
        String c = code();
        for (String verb : new String[]{"-X PUT", "-X PATCH", "-X DELETE", "--request PUT", "--request DELETE", "az rest"})
            assertFalse(c.contains(verb), "write or generic call in generator: " + verb);
        long posts = c.lines().filter(l -> l.contains("-X POST")).count();
        assertEquals(1, posts, "exactly one POST (the token request)");
        assertTrue(c.lines().filter(l -> l.contains("-X POST")).allMatch(l -> l.contains("login.microsoftonline.com")));
        assertTrue(c.contains("-o /dev/null"), "response bodies are discarded");
        assertFalse(c.contains("/secrets/"), "never reads a secret value from Key Vault");
    }

    record Out(int code, String text) { }

    static Out dryRun(Path dir, String plan) throws Exception {
        Assumptions.assumeTrue(Files.isExecutable(Path.of("/bin/bash")), "bash not available");
        Path cfg = dir.resolve("lab.env"), pl = dir.resolve("plan.txt"), ledger = dir.resolve("ledger.csv");
        Files.writeString(cfg, "TENANT_ID=aaaaaaaa-0000-4000-8000-000000000001\nSUBSCRIPTION_ID=" + SUB + "\nRESOURCE_GROUP=rg-fixture\n");
        Files.writeString(pl, plan);
        Process p = new ProcessBuilder("/bin/bash", SCRIPT.toString(), "--mode", "laptop", "--config", cfg.toString(),
                "--plan", pl.toString(), "--ledger", ledger.toString(), "--dry-run").redirectErrorStream(true).start();
        String text = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertTrue(p.waitFor(60, TimeUnit.SECONDS));
        return new Out(p.exitValue(), text);
    }

    @Test void dryRunPrintsCallsAndMakesNone(@TempDir Path dir) throws Exception {
        Out o = dryRun(dir, "NHI01 sp-secret " + CID + " kv-list https://kv-fixture.vault.azure.net\n"
                + "NHI01 sp-secret " + CID + " token https://database.windows.net/\n"
                + "NHI09 sp-secret " + CID + " graph-get /v1.0/servicePrincipals?$top=1&$select=id\n"
                + "NHI08 sp-secret " + CID + " arm-list /subscriptions/" + SUB + "/resourceGroups/rg-fixture\n"
                + "NHI04 mi system kv-list https://kv-fixture.vault.azure.net\n");
        assertEquals(0, o.code(), o.text());
        assertTrue(o.text().contains("WOULD NHI01 kv-list"));
        assertTrue(o.text().contains("$top=1&$select=id"), "plan targets are not glob-expanded");
        assertTrue(o.text().contains("SKIP NHI04"), "managed identities are skipped in laptop mode");
        assertTrue(o.text().contains("Dry run: no token requested"));
    }

    @Test void refusesOutOfScopePlans(@TempDir Path dir) throws Exception {
        String[] bad = {
                "NHI11 sp-secret " + CID + " token https://database.windows.net/\n",                       // outside NHI01-NHI10
                "NHI03 sp-secret " + CID + " token https://database.windows.net/\n",                       // federated: by hand
                "NHI08 sp-secret " + CID + " arm-list /subscriptions/" + SUB + "/resourceGroups/rg-other\n", // other RG
                "NHI01 sp-secret " + CID + " token https://example.com/\n",                                // other audience
                "NHI01 sp-secret " + CID + " kv-get https://kv-fixture.vault.azure.net\n",                 // not an allowed op
                "NHI01 sp-secret system token https://database.windows.net/\n"                             // 'system' only for mi
        };
        for (String b : bad) {
            Out o = dryRun(dir, b);
            assertEquals(2, o.code(), "should refuse: " + b + o.text());
            assertFalse(o.text().contains("WOULD"), "nothing planned for: " + b);
        }
    }
}
