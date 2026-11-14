package com.nhi.experiment.models.guidebased;

import java.util.*;

/**
 * Card codes for the NHIMG-based model (nhimg-model.md revision 2 section 1; rubric in
 * nhimg-card-scores.md section 2, frozen with SHA-256 1b22fd17...bb6c).
 */
public final class NhimgCodes {

    private NhimgCodes() { }

    /** Likelihood factors with their Low point used by the reverse (F3-N) perturbation (analysis plan 11.2a). */
    public enum Factor {
        EXPOSURE("exposure", 1), AGE("age", 1), OWNERSHIP("ownership", 1), USAGE("usage", 2);

        private final String key;
        private final int lowPoint;
        Factor(String key, int lowPoint) { this.key = key; this.lowPoint = lowPoint; }
        public String key() { return key; }
        public int lowPoint() { return lowPoint; }
    }

    /** Integer impact parts with the lowest and highest value an Unknown takes (card-scores 2.1). */
    public enum Part {
        W(0, 9), R(1, 7), C(1, 9), S(1, 7);

        private final int unknownLow;
        private final int unknownHigh;
        Part(int unknownLow, int unknownHigh) { this.unknownLow = unknownLow; this.unknownHigh = unknownHigh; }
        public int unknownLow() { return unknownLow; }
        public int unknownHigh() { return unknownHigh; }
    }

    public enum Ctrl { YES, NO, U }

    public enum Leak { EXT, INT, NE, NO }

    public enum Kind {
        /** A single score. */
        KNOWN,
        /** "p": the score is a floor; high = 9 (likelihood factors only). */
        PARTIAL,
        /** U. */
        UNKNOWN,
        /** An explicit [lo, hi] range (created only by the degraded perturbation). */
        RANGE,
        /** Impact part not coded by the coder (W/R on S16-S18, S25; R on S20, S30). */
        NOT_CODED
    }

    /** Deciding parts of the likelihood factors (card-scores 2.2-2.5) and their v3-dimension linkage (2.7). */
    public static final Map<String, String> DECIDING_PART_DIMENSION = Map.ofEntries(
            Map.entry("mech", "D1"), Map.entry("share", "D1"),
            Map.entry("store", "D5"), Map.entry("reach", "D5"), Map.entry("net", "D5"), Map.entry("trust", "D5"),
            Map.entry("valid", "D1"),
            Map.entry("owner", "D2"),
            Map.entry("use", "D2"), Map.entry("unused", "D4"), Map.entry("anom", "D3"), Map.entry("human", "D1"));

    /** A likelihood factor code. {@code score} is the value (KNOWN), floor (PARTIAL) or range low (RANGE). */
    public record FactorCode(Kind kind, int score, int rangeHigh, List<String> parts) {
        public FactorCode {
            Objects.requireNonNull(kind);
            parts = List.copyOf(parts);
            if (kind == Kind.NOT_CODED) throw new IllegalArgumentException("likelihood factors cannot be NC");
            if (kind != Kind.UNKNOWN && (score < 0 || score > 9)) throw new IllegalArgumentException("score 0-9");
            if (kind == Kind.RANGE && (rangeHigh < score || rangeHigh > 9)) throw new IllegalArgumentException("bad range");
            for (String p : parts)
                if (!DECIDING_PART_DIMENSION.containsKey(p)) throw new IllegalArgumentException("unknown deciding part " + p);
        }
        public static FactorCode known(int s, String... parts) { return new FactorCode(Kind.KNOWN, s, s, List.of(parts)); }
        public static FactorCode partial(int s, String... parts) { return new FactorCode(Kind.PARTIAL, s, 9, List.of(parts)); }
        public static FactorCode unknown() { return new FactorCode(Kind.UNKNOWN, 0, 0, List.of()); }
        public static FactorCode range(int lo, int hi, List<String> parts) { return new FactorCode(Kind.RANGE, lo, hi, parts); }
        public boolean isUnknown() { return kind == Kind.UNKNOWN; }
        /** Coded integer (KNOWN or PARTIAL): what F4-N shifts. */
        public boolean isCodedInteger() { return kind == Kind.KNOWN || kind == Kind.PARTIAL; }
        public FactorCode withScore(int s) { return new FactorCode(kind, s, kind == Kind.KNOWN ? s : rangeHigh, parts); }
        /** Linked v3 dimensions of the deciding parts. */
        public Set<String> linkedDimensions() {
            Set<String> d = new TreeSet<>();
            for (String p : parts) d.add(DECIDING_PART_DIMENSION.get(p));
            return d;
        }
        public String display() {
            return switch (kind) {
                case KNOWN -> Integer.toString(score);
                case PARTIAL -> score + "p";
                case UNKNOWN -> "U";
                case RANGE -> "[" + score + "," + rangeHigh + "]";
                case NOT_CODED -> "NC";
            };
        }
    }

    /** An impact part code (W, R, C or S). */
    public record PartCode(Kind kind, int lo, int hi) {
        public PartCode {
            Objects.requireNonNull(kind);
            if (kind == Kind.PARTIAL) throw new IllegalArgumentException("impact parts have no p code");
            if ((kind == Kind.KNOWN || kind == Kind.RANGE) && (lo < 0 || hi > 9 || lo > hi))
                throw new IllegalArgumentException("part value out of range");
            if (kind == Kind.KNOWN && lo != hi) throw new IllegalArgumentException("known part needs one value");
        }
        public static PartCode known(int v) { return new PartCode(Kind.KNOWN, v, v); }
        public static PartCode unknown() { return new PartCode(Kind.UNKNOWN, 0, 0); }
        public static PartCode notCoded() { return new PartCode(Kind.NOT_CODED, 0, 0); }
        public static PartCode range(int lo, int hi) { return new PartCode(Kind.RANGE, lo, hi); }
        public boolean isUnknown() { return kind == Kind.UNKNOWN; }
        public boolean isKnown() { return kind == Kind.KNOWN; }
        public String display() {
            return switch (kind) {
                case KNOWN -> Integer.toString(lo);
                case UNKNOWN -> "U";
                case NOT_CODED -> "NC";
                case RANGE -> "[" + lo + "," + hi + "]";
                case PARTIAL -> throw new IllegalStateException();
            };
        }
    }

    /** Impact: the privilege part (Ctrl, W, R), criticality C and sensitivity S. */
    public record ImpactParts(Ctrl ctrl, EnumMap<Part, PartCode> parts) {
        public ImpactParts {
            Objects.requireNonNull(ctrl);
            EnumMap<Part, PartCode> copy = new EnumMap<>(Part.class);
            for (Part p : Part.values()) copy.put(p, Objects.requireNonNull(parts.get(p), "part " + p));
            parts = copy;
        }
        public static ImpactParts of(Ctrl ctrl, PartCode w, PartCode r, PartCode c, PartCode s) {
            EnumMap<Part, PartCode> m = new EnumMap<>(Part.class);
            m.put(Part.W, w); m.put(Part.R, r); m.put(Part.C, c); m.put(Part.S, s);
            return new ImpactParts(ctrl, m);
        }
        @Override public EnumMap<Part, PartCode> parts() { return new EnumMap<>(parts); }
        public PartCode part(Part p) { return parts.get(p); }
        public ImpactParts with(Part p, PartCode code) {
            EnumMap<Part, PartCode> m = new EnumMap<>(parts);
            m.put(p, code);
            return new ImpactParts(ctrl, m);
        }
        public ImpactParts withCtrl(Ctrl c) { return new ImpactParts(c, parts); }
        public String display() {
            return "Ctrl " + ctrl.name().toLowerCase(Locale.ROOT) + ", W " + parts.get(Part.W).display() + ", R "
                    + parts.get(Part.R).display() + ", C " + parts.get(Part.C).display() + ", S " + parts.get(Part.S).display();
        }
    }

    /** One card's full code set. */
    public record Card(String id, ImpactParts impact, EnumMap<Factor, FactorCode> factors,
                       Leak leak, boolean comp, boolean dormAdm, boolean human) {
        public Card {
            Objects.requireNonNull(id);
            Objects.requireNonNull(impact);
            Objects.requireNonNull(leak);
            EnumMap<Factor, FactorCode> copy = new EnumMap<>(Factor.class);
            for (Factor f : Factor.values()) copy.put(f, Objects.requireNonNull(factors.get(f), id + " " + f));
            factors = copy;
        }
        @Override public EnumMap<Factor, FactorCode> factors() { return new EnumMap<>(factors); }
        public FactorCode factor(Factor f) { return factors.get(f); }
        public Card withFactor(Factor f, FactorCode code) {
            EnumMap<Factor, FactorCode> m = new EnumMap<>(factors);
            m.put(f, code);
            return new Card(id, impact, m, leak, comp, dormAdm, human);
        }
        public Card withImpact(ImpactParts parts) { return new Card(id, parts, factors, leak, comp, dormAdm, human); }
    }
}
