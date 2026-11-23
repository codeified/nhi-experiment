package com.nhi.experiment.azure;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Keyed-hash pseudonyms (register section 3.2). Expected labels were computed independently with Python's
 * {@code hmac} module (key = bytes 0..31), not with this Java code.
 */
class PseudonymiserTest {

    static final byte[] KEY = new byte[32];
    static { for (int i = 0; i < 32; i++) KEY[i] = (byte) i; }
    static final String KEY_HEX = HexFormat.of().formatHex(KEY);

    @Test void labelsMatchIndependentPythonHmac() {
        Pseudonymiser p = new Pseudonymiser(KEY);
        assertEquals("PRN-f905bd74d4aa", p.label(Pseudonymiser.Field.PRINCIPAL, "11111111-1111-4111-8111-000000000001"));
        assertEquals("KEY-fd0a8724b886", p.label(Pseudonymiser.Field.KEY, "e0000001-0000-4000-8000-000000000001"));
        assertEquals("TEN-5596844e0f2e", p.label(Pseudonymiser.Field.TENANT, "aaaaaaaa-0000-4000-8000-000000000001"));
        assertEquals("NET-f50c10bc6ff9", p.label(Pseudonymiser.Field.NETWORK, "203.0.113.0/24"));
        assertEquals("UPN-4bc6be14b054", p.label(Pseudonymiser.Field.UPN, "admin@fixture-tenant.example"));
        assertEquals("d7b674eea344a7a8", p.fingerprint());
    }

    @Test void normalisesCaseAndWhitespace() {
        Pseudonymiser p = new Pseudonymiser(KEY);
        assertEquals(p.label(Pseudonymiser.Field.PRINCIPAL, "11111111-1111-4111-8111-000000000001"),
                p.label(Pseudonymiser.Field.PRINCIPAL, "  11111111-1111-4111-8111-000000000001 ".toUpperCase()));
    }

    @Test void fieldTypesAreSeparateDomainsWithOwnPrefixes() {
        Pseudonymiser p = new Pseudonymiser(KEY);
        String a = p.label(Pseudonymiser.Field.PRINCIPAL, "same-value");
        String b = p.label(Pseudonymiser.Field.KEY, "same-value");
        assertTrue(a.startsWith("PRN-") && b.startsWith("KEY-"));
        assertNotEquals(a.substring(4), b.substring(4));
        assertTrue(a.matches("PRN-[0-9a-f]{12}"));
        long prefixes = java.util.Arrays.stream(Pseudonymiser.Field.values()).map(Pseudonymiser.Field::prefix).distinct().count();
        assertEquals(Pseudonymiser.Field.values().length, prefixes, "every field type has its own prefix");
    }

    @Test void differentKeyGivesDifferentLabel() {
        byte[] other = KEY.clone();
        other[0] = 99;
        assertNotEquals(new Pseudonymiser(KEY).label(Pseudonymiser.Field.IP, "203.0.113.10"),
                new Pseudonymiser(other).label(Pseudonymiser.Field.IP, "203.0.113.10"));
    }

    @Test void failsOnCollision() {
        Pseudonymiser p = new Pseudonymiser(KEY);
        String label = p.label(Pseudonymiser.Field.PRINCIPAL, "first");
        Pseudonymiser q = new Pseudonymiser(KEY);
        q.reserveForTest(label, "principal:someone-else");
        assertThrows(IllegalStateException.class, () -> q.label(Pseudonymiser.Field.PRINCIPAL, "first"));
        assertEquals(label, p.label(Pseudonymiser.Field.PRINCIPAL, "first"), "same value again is not a collision");
    }

    @Test void rejectsShortKeyAndEmptyValue() {
        assertThrows(IllegalArgumentException.class, () -> new Pseudonymiser(new byte[16]));
        assertThrows(IllegalArgumentException.class, () -> new Pseudonymiser(KEY).label(Pseudonymiser.Field.UPN, "  "));
    }

    @Test void keyFromEnvironmentHexOrBase64(@TempDir Path tmp) {
        assertArrayEquals(KEY, HmacKeySource.load(Map.of(HmacKeySource.ENV_KEY, KEY_HEX), tmp));
        assertArrayEquals(KEY, HmacKeySource.load(Map.of(HmacKeySource.ENV_KEY, Base64.getEncoder().encodeToString(KEY)), tmp));
        assertThrows(IllegalStateException.class, () -> HmacKeySource.load(Map.of(HmacKeySource.ENV_KEY, "abcd"), tmp));
        assertThrows(IllegalStateException.class, () -> HmacKeySource.load(Map.of(), tmp), "no key, no run");
    }

    @Test void keyFileMustBeOutsideTheRepository(@TempDir Path tmp) throws Exception {
        Path repo = Files.createDirectories(tmp.resolve("repo"));
        Path inside = repo.resolve("key.txt"), outside = tmp.resolve("key.txt");
        Files.writeString(inside, KEY_HEX);
        Files.writeString(outside, KEY_HEX);
        assertThrows(IllegalStateException.class, () -> HmacKeySource.load(Map.of(HmacKeySource.ENV_KEY_FILE, inside.toString()), repo));
        assertArrayEquals(KEY, HmacKeySource.load(Map.of(HmacKeySource.ENV_KEY_FILE, outside.toString()), repo));
    }

    @Test void noKeyMaterialInTheRepositoryRuleSetOrFixtures() throws Exception {
        for (Path p : new Path[]{Path.of("src/main/resources/azure/lab-rules-draft.json"),
                Path.of("src/test/resources/azure-fixtures/mapping.json")})
            assertFalse(Files.readString(p).contains(KEY_HEX), p + " must not hold a key");
    }
}
