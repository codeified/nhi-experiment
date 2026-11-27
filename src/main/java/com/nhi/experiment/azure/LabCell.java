package com.nhi.experiment.azure;

import com.nhi.experiment.models.common.Provenance;
import com.nhi.experiment.models.common.V3Signal;

import java.util.*;

/**
 * One extracted lab-card cell: provenance under P-064, the score where a rule scores it, and the raw quantity.
 * {@code scored = false} means "raw quantity, not scored": the anchor or its operational form is not ruled yet
 * (register section 2.1, Q78). Provenance A (assumed normal) is impossible by construction.
 */
public record LabCell(V3Signal signal, Provenance provenance, Integer low, Integer high, boolean scored,
                      Map<String, Object> raw, List<String> sources, String evidenceClass, boolean declared, String reason) {

    public LabCell {
        Objects.requireNonNull(signal);
        Objects.requireNonNull(provenance);
        if (provenance == Provenance.A)
            throw new IllegalArgumentException("Telemetry-derived cells are never assumed normal (P-064): " + signal.id());
        raw = Collections.unmodifiableMap(new LinkedHashMap<>(raw));
        sources = List.copyOf(sources);
        if (scored) {
            switch (provenance) {
                case S -> require(low != null && low.equals(high) && anchor(low), signal, "S needs one anchor value");
                case S0, NA -> require(low != null && low == 0 && high == 0, signal, provenance + " needs value 0");
                case M -> require(low != null && low == 0 && high == 100, signal, "M spans 0..100");
                case R -> require(low != null && high != null && anchor(low) && high == 100 && low <= high, signal, "R needs [anchor, 100]");
                default -> { }
            }
        } else if (provenance == Provenance.M || provenance == Provenance.NA || provenance == Provenance.S0) {
            throw new IllegalArgumentException(signal.id() + ": " + provenance + " cells are always model-ready");
        }
    }

    private static boolean anchor(int v) { return v == 0 || v == 25 || v == 50 || v == 75 || v == 100; }
    private static void require(boolean ok, V3Signal s, String msg) { if (!ok) throw new IllegalArgumentException(s.id() + ": " + msg); }

    /** The value as stored in the scenario-file shape: integer, [low, high], 0 for M/S0/NA, or null if not scored. */
    public Object fileValue() {
        if (!scored) return null;
        return switch (provenance) {
            case S -> low;
            case R -> List.of(low, high);
            default -> 0;
        };
    }

    /** The same cell with extra raw entries (for example the short-window flag). */
    public LabCell withRaw(Map<String, Object> extra) {
        Map<String, Object> m = new LinkedHashMap<>(raw);
        m.putAll(extra);
        return new LabCell(signal, provenance, low, high, scored, m, sources, evidenceClass, declared, reason);
    }

    // ---- builder ----
    public static Builder of(V3Signal signal) { return new Builder(signal); }

    public static final class Builder {
        private final V3Signal signal;
        private final Map<String, Object> raw = new LinkedHashMap<>();
        private final List<String> sources = new ArrayList<>();
        private String evidenceClass = "configured";
        private boolean declared;
        private String suffix;

        private Builder(V3Signal signal) { this.signal = signal; }

        public Builder raw(String k, Object v) { if (v != null) raw.put(k, v); return this; }
        public Builder source(LabSource s) { if (!sources.contains(s.key())) sources.add(s.key()); return this; }
        public Builder evidence(String c) { evidenceClass = c; return this; }
        public Builder declared() { declared = true; return this; }
        /** Text appended to the reason of the finished cell. */
        public Builder reasonSuffix(String t) { suffix = t; return this; }
        private String r(String reason) { return suffix == null ? reason : reason + "; " + suffix; }

        public LabCell supported(int v, String reason) {
            Provenance p = v == 0 ? Provenance.S0 : Provenance.S;
            return new LabCell(signal, p, v, v, true, raw, sources, evidenceClass, declared, r(reason));
        }
        public LabCell supportedZero(String reason) { return new LabCell(signal, Provenance.S0, 0, 0, true, raw, sources, evidenceClass, declared, r(reason)); }
        public LabCell missing(String reason) { return new LabCell(signal, Provenance.M, 0, 100, true, raw, sources, evidenceClass, declared, r(reason)); }
        public LabCell range(int floor, String reason) {
            if (floor == 100) return new LabCell(signal, Provenance.S, 100, 100, true, raw, sources, evidenceClass, declared, r(reason));
            return new LabCell(signal, Provenance.R, floor, 100, true, raw, sources, evidenceClass, declared, r(reason));
        }
        /** Supported by the source, but no ruled anchor turns the raw quantity into a score. */
        public LabCell rawSupported(String reason) { return new LabCell(signal, Provenance.S, null, null, false, raw, sources, evidenceClass, declared, r(reason)); }
        /** Telemetry sets only a floor, and the floor itself is not scored. */
        public LabCell rawRange(String reason) { return new LabCell(signal, Provenance.R, null, null, false, raw, sources, evidenceClass, declared, r(reason)); }
    }
}
