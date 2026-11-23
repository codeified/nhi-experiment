package com.nhi.experiment.azure;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * Keyed-hash pseudonyms (design-intent register section 3.2):
 * {@code label = PREFIX + "-" + hex(HMAC-SHA-256(K, field_type + ":" + normalise(value)))[0:12]},
 * where normalise = trim and lower-case. The field type separates domains, so the same GUID in two fields gets two
 * labels. Any collision within a run (two different values with one label) is an error.
 */
public final class Pseudonymiser {

    /** One prefix per field type. */
    public enum Field {
        TENANT("TEN"), SUBSCRIPTION("SUBS"), RESOURCE_GROUP("RG"), PRINCIPAL("PRN"), APP("APPID"), RESOURCE("RES"),
        KEY("KEY"), THUMBPRINT("THB"), FEDERATED_CREDENTIAL("FIC"), IP("IP"), NETWORK("NET"), UPN("UPN"), ASN("ASN"),
        SUBJECT("SUBJ"), ROLE("ROLE"), ASSIGNMENT("ASG"), ENDPOINT("EP");

        private final String prefix;
        Field(String prefix) { this.prefix = prefix; }
        public String prefix() { return prefix; }
        String domain() { return name().toLowerCase(Locale.ROOT); }
    }

    public static final int HEX_CHARS = 12;

    private final byte[] key;
    private final Map<String, String> labelToValue = new HashMap<>();

    public Pseudonymiser(byte[] key) {
        Objects.requireNonNull(key, "key");
        if (key.length < 32) throw new IllegalArgumentException("HMAC key must be at least 32 bytes");
        this.key = key.clone();
    }

    public static String normalise(String value) { return value.trim().toLowerCase(Locale.ROOT); }

    /** The keyed-hash label of a value in a field. Fails if the label was already used for a different value. */
    public synchronized String label(Field field, String value) {
        Objects.requireNonNull(value, "value");
        String norm = normalise(value);
        if (norm.isEmpty()) throw new IllegalArgumentException("Cannot pseudonymise an empty " + field);
        String label = field.prefix() + "-" + hmacHex(field.domain() + ":" + norm).substring(0, HEX_CHARS);
        String domainValue = field.domain() + ":" + norm;
        String previous = labelToValue.putIfAbsent(label, domainValue);
        if (previous != null && !previous.equals(domainValue))
            throw new IllegalStateException("Pseudonym collision on " + label + "; stop and use a new key");
        return label;
    }

    /** Key fingerprint recorded with each run (register 3.2): first 16 hex of HMAC(K, "nhi-lab-fingerprint"). */
    public String fingerprint() { return hmacHex("nhi-lab-fingerprint").substring(0, 16); }

    /** Number of distinct labels issued in this run. */
    public synchronized int issued() { return labelToValue.size(); }

    /** Test hook: registers a label as taken by another value, to exercise the collision check. */
    synchronized void reserveForTest(String label, String domainValue) { labelToValue.put(label, domainValue); }

    String hmacHex(String message) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(key, "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(message.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("HMAC-SHA-256 unavailable", e);
        }
    }
}
