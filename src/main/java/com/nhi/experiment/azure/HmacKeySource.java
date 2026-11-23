package com.nhi.experiment.azure;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Reads the pseudonymisation key K at run time, never from the repository (register section 3.2). Sources, first
 * match wins:
 * <ol>
 *   <li>{@code NHI_LAB_HMAC_KEY}: the key itself, 64 hex characters or base64 of at least 32 bytes;</li>
 *   <li>{@code NHI_LAB_HMAC_KEY_FILE}: a path to a file holding the key; refused if inside the repository;</li>
 *   <li>{@code NHI_LAB_HMAC_KEYCHAIN_SERVICE}: a macOS keychain generic-password service name, read with
 *       {@code security find-generic-password -s <service> -w}.</li>
 * </ol>
 */
public final class HmacKeySource {

    public static final String ENV_KEY = "NHI_LAB_HMAC_KEY";
    public static final String ENV_KEY_FILE = "NHI_LAB_HMAC_KEY_FILE";
    public static final String ENV_KEYCHAIN = "NHI_LAB_HMAC_KEYCHAIN_SERVICE";

    private HmacKeySource() { }

    public static byte[] load(Map<String, String> env, Path repoRoot) {
        String direct = env.get(ENV_KEY);
        if (direct != null && !direct.isBlank()) return decode(direct.trim());
        String file = env.get(ENV_KEY_FILE);
        if (file != null && !file.isBlank()) {
            Path p = Path.of(file).toAbsolutePath().normalize();
            if (LabPaths.isInside(p, repoRoot))
                throw new IllegalStateException("The HMAC key file is inside the repository; keep it outside (register 3.2)");
            try {
                return decode(Files.readString(p, StandardCharsets.UTF_8).trim());
            } catch (IOException e) {
                throw new IllegalStateException("Cannot read the HMAC key file named by " + ENV_KEY_FILE, e);
            }
        }
        String service = env.get(ENV_KEYCHAIN);
        if (service != null && !service.isBlank()) return decode(readKeychain(service.trim()));
        throw new IllegalStateException("No HMAC key: set " + ENV_KEY + ", " + ENV_KEY_FILE + " or " + ENV_KEYCHAIN);
    }

    static byte[] decode(String text) {
        byte[] key;
        if (text.matches("[0-9a-fA-F]{64,}")) key = HexFormat.of().parseHex(text);
        else {
            try { key = Base64.getDecoder().decode(text); }
            catch (IllegalArgumentException e) { throw new IllegalStateException("HMAC key is neither hex nor base64"); }
        }
        if (key.length < 32) throw new IllegalStateException("HMAC key must be at least 32 bytes");
        return key;
    }

    private static String readKeychain(String service) {
        if (!service.matches("[A-Za-z0-9._-]{1,64}")) throw new IllegalStateException("Invalid keychain service name");
        try {
            Process p = new ProcessBuilder("security", "find-generic-password", "-s", service, "-w")
                    .redirectError(ProcessBuilder.Redirect.DISCARD).start();
            String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
            if (!p.waitFor(30, TimeUnit.SECONDS) || p.exitValue() != 0 || out.isEmpty())
                throw new IllegalStateException("Keychain item not found for the service named by " + ENV_KEYCHAIN);
            return out;
        } catch (IOException e) {
            throw new IllegalStateException("Cannot run the macOS security tool", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while reading the keychain", e);
        }
    }
}
