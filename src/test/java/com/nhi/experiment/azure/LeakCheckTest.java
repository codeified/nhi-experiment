package com.nhi.experiment.azure;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Leak check patterns (register section 3.3). */
class LeakCheckTest {

    final LeakCheck leak = new LeakCheck(List.of("fixture-tenant.example"), List.of("^[0-9a-f]{64}$"));

    @Test void flagsEachPattern() {
        assertFalse(leak.scan("f", "id 11111111-1111-4111-8111-000000000001").isEmpty(), "GUID");
        assertFalse(leak.scan("f", "from 203.0.113.10 ok").isEmpty(), "IPv4");
        assertFalse(leak.scan("f", "from 2001:db8::1 ok").isEmpty(), "IPv6 compressed");
        assertFalse(leak.scan("f", "from 2001:0db8:0000:0000:0000:0000:0000:0001").isEmpty(), "IPv6 full");
        assertFalse(leak.scan("f", "owner admin@x").isEmpty(), "@");
        assertFalse(leak.scan("f", "kv-app05.vault.azure.net").isEmpty(), "vault DNS");
        assertFalse(leak.scan("f", "st.blob.core.windows.net").isEmpty(), "blob DNS");
        assertFalse(leak.scan("f", "x.onmicrosoft.com").isEmpty(), "tenant DNS");
        assertFalse(leak.scan("f", "-----BEGIN CERTIFICATE-----").isEmpty(), "PEM");
        assertFalse(leak.scan("f", "QUJDREVGR0hJSktMTU5PUFFSU1RVVldYWVo0NTY3ODkw").isEmpty(), "base64 run");
        assertFalse(leak.scan("f", "Contoso at FIXTURE-TENANT.EXAMPLE").isEmpty(), "custom domain, any case");
    }

    @Test void cleanOutputPasses() {
        String clean = "{\"cutoff_utc\": \"2026-12-01T00:00:00Z\", \"label\": \"PRN-f905bd74d4aa\", \"role\": \"Storage Blob Data Contributor\","
                + " \"sha\": \"" + "ab".repeat(32) + "\", \"path\": \"retention:AADServicePrincipalSignInLogs.json\", \"t\": \"12:00:00\"}";
        assertEquals(List.of(), leak.scan("f", clean));
    }

    @Test void findingsNeverRepeatTheMatchedText() {
        String found = String.join(" ", leak.scan("f", "203.0.113.10 11111111-1111-4111-8111-000000000001"));
        assertFalse(found.contains("203.0.113.10"));
        assertFalse(found.contains("11111111"));
    }
}
