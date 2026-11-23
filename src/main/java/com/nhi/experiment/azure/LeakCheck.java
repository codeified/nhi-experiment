package com.nhi.experiment.azure;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Leak check run on every output before it is written (register section 3.3; fail = no output, no commit).
 * Patterns: GUID; IPv4 dotted quad; IPv6; '@'; Azure DNS suffixes; PEM header; runs of 30 or more base64
 * characters; the tenant's custom domains (from the private mapping file, never written).
 */
public final class LeakCheck {

    private static final Pattern GUID = Pattern.compile("(?i)[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}");
    private static final Pattern IPV4 = Pattern.compile("(?<![0-9.])(?:\\d{1,3}\\.){3}\\d{1,3}(?![0-9.])");
    private static final Pattern IPV6 = Pattern.compile("(?i)(?<![0-9a-z:])(?:[0-9a-f]{0,4}:){2,7}[0-9a-f]{0,4}(?![0-9a-z:])");
    private static final Pattern BASE64_RUN = Pattern.compile("[A-Za-z0-9+/]{30,}={0,2}");
    private static final String[] LITERALS = {"@", ".onmicrosoft.com", ".vault.azure.net", ".blob.core.windows.net",
            ".database.windows.net", ".azurewebsites.net", "-----BEGIN"};

    private final List<String> customDomains;
    private final List<Pattern> allowedTokens;

    public LeakCheck(List<String> customDomains, List<String> allowedTokenRegexes) {
        this.customDomains = customDomains.stream().filter(d -> d != null && !d.isBlank())
                .map(d -> d.trim().toLowerCase(Locale.ROOT)).toList();
        this.allowedTokens = allowedTokenRegexes.stream().map(Pattern::compile).toList();
    }

    /** Findings for one output text; empty means clean. Findings name the pattern, never the matched text. */
    public List<String> scan(String name, String text) {
        List<String> found = new ArrayList<>();
        if (GUID.matcher(text).find()) found.add(name + ": GUID");
        if (IPV4.matcher(text).find()) found.add(name + ": IPv4 address");
        Matcher m6 = IPV6.matcher(text);
        while (m6.find()) {
            String t = m6.group();
            if (t.contains("::") || t.chars().filter(c -> c == ':').count() >= 3) { found.add(name + ": IPv6 address"); break; }
        }
        Matcher mb = BASE64_RUN.matcher(text);
        while (mb.find()) {
            String t = mb.group();
            if (allowedTokens.stream().noneMatch(p -> p.matcher(t).matches())) { found.add(name + ": long base64-like run"); break; }
        }
        String lower = text.toLowerCase(Locale.ROOT);
        for (String lit : LITERALS) if (lower.contains(lit.toLowerCase(Locale.ROOT))) found.add(name + ": '" + lit + "'");
        for (String d : customDomains) if (lower.contains(d)) found.add(name + ": tenant custom domain");
        return found;
    }
}
