package com.nhi.experiment.data;

import com.nhi.experiment.models.guidebased.NhimgCodes.*;

import java.nio.file.Path;
import java.util.*;

/**
 * Loads the NHIMG card codes (JSON transcription of nhimg-card-scores.md section 3). The default file
 * holds the research-modeler's FIRST-PASS AI codes, which await the researcher's re-coding (Q21, R-3).
 */
public final class NhimgCardLoader {

    public static final Path DEFAULT_PATH = Path.of("src", "main", "resources", "threemodel", "nhimg_card_codes_first_pass.json");

    public record Dataset(String version, String status, Map<String, Card> cards) { }

    public Dataset loadDefault() { return load(DEFAULT_PATH); }

    public Dataset load(Path path) {
        Map<?, ?> root = (Map<?, ?>) V3DatasetLoader.readJson(path);
        Map<?, ?> cards = (Map<?, ?>) root.get("cards");
        Map<String, Card> result = new TreeMap<>();
        for (Map.Entry<?, ?> e : cards.entrySet()) {
            String id = String.valueOf(e.getKey());
            result.put(id, card(id, (Map<?, ?>) e.getValue()));
        }
        return new Dataset(String.valueOf(root.get("version")), String.valueOf(root.get("status")),
                Collections.unmodifiableMap(result));
    }

    private static Card card(String id, Map<?, ?> raw) {
        Map<?, ?> imp = (Map<?, ?>) raw.get("impact");
        ImpactParts impact = ImpactParts.of(ctrl(text(imp.get("ctrl"))), part(text(imp.get("W"))), part(text(imp.get("R"))),
                part(text(imp.get("C"))), part(text(imp.get("S"))));
        EnumMap<Factor, FactorCode> factors = new EnumMap<>(Factor.class);
        for (Factor f : Factor.values()) {
            Map<?, ?> fc = (Map<?, ?>) raw.get(f.key());
            if (fc == null) throw new IllegalStateException(id + ": missing factor " + f.key());
            List<String> parts = new ArrayList<>();
            for (Object p : (List<?>) fc.get("parts")) parts.add(String.valueOf(p));
            factors.put(f, factor(id, f, text(fc.get("code")), parts));
        }
        Map<?, ?> flags = (Map<?, ?>) raw.get("flags");
        Leak leak = Leak.valueOf(text(flags.get("LEAK")).toUpperCase(Locale.ROOT));
        return new Card(id, impact, factors, leak, yesNo(text(flags.get("COMP"))), yesNo(text(flags.get("DORM_ADM"))),
                switch (text(flags.get("HUMAN"))) {
                    case "yes" -> true;
                    case "ns" -> false;
                    default -> throw new IllegalStateException(id + ": HUMAN must be yes or ns");
                });
    }

    static FactorCode factor(String id, Factor f, String code, List<String> parts) {
        if (code.equals("U")) {
            if (!parts.isEmpty()) throw new IllegalStateException(id + " " + f.key() + ": U has no deciding part");
            return FactorCode.unknown();
        }
        if (parts.isEmpty()) throw new IllegalStateException(id + " " + f.key() + ": coded factor needs a deciding part");
        String[] p = parts.toArray(String[]::new);
        if (code.endsWith("p")) return FactorCode.partial(Integer.parseInt(code.substring(0, code.length() - 1)), p);
        return FactorCode.known(Integer.parseInt(code), p);
    }

    public static PartCode part(String code) {
        return switch (code) {
            case "U" -> PartCode.unknown();
            case "NC" -> PartCode.notCoded();
            default -> PartCode.known(Integer.parseInt(code));
        };
    }

    /** Public entry to the existing code readers, for the lab runner (no change to behaviour). */
    public static Ctrl ctrlOf(String code) { return ctrl(code); }

    public static FactorCode factorOf(String id, Factor f, String code, List<String> parts) { return factor(id, f, code, parts); }

    static Ctrl ctrl(String code) {
        return switch (code) {
            case "yes" -> Ctrl.YES;
            case "no" -> Ctrl.NO;
            case "U" -> Ctrl.U;
            default -> throw new IllegalStateException("ctrl must be yes, no or U; got " + code);
        };
    }

    private static boolean yesNo(String v) {
        return switch (v) {
            case "yes" -> true;
            case "no" -> false;
            default -> throw new IllegalStateException("expected yes or no; got " + v);
        };
    }

    private static String text(Object o) { return o == null ? "" : String.valueOf(o); }
}
