package com.nhi.experiment.models.weightedaverage;

import com.nhi.experiment.models.common.ModelOutcome;
import com.nhi.experiment.models.common.RangeDecision;
import com.nhi.experiment.models.common.SignalCell;
import com.nhi.experiment.models.common.V3Decision;
import com.nhi.experiment.models.common.V3Signal;

import java.util.*;

/**
 * Weighted-average model = baseline B2 exactly as defined in baselines.md (P-015, P-019 approved
 * 2026-11-11). Inputs: the 17 v3 signals of the chosen arm.
 * <pre>
 * Dk    = arithmetic mean of the non-NA signals of dimension k (D4 = D4.1, D4.2, D4.3); all-NA dimension dropped
 * T     = arithmetic mean of the retained Dk                    (primary: equal dimension weights)
 * level = MIN(4, FLOOR(T / 25 + 0.5))                           (cut-points 12.5, 37.5, 62.5, 87.5)
 * </pre>
 * Low/high vectors per SPEC_v3 section 4 step 1; R11 not applied. Decision: shared policy with R9.
 * Secondary, descriptive weight variants: (a) likelihood group (D1, D2, D3, D5) 50% / impact group
 * (D4, D6) 50%, each group the mean of its retained dimensions; (b) 1/17 per signal (mean of the
 * non-NA signals). Arithmetic is exact (rationals), so cut-points are never misrounded.
 */
public final class WeightedAverageModel {

    public enum Weights {
        EQUAL_DIMENSION("equal-dimension"),
        LIKELIHOOD_IMPACT_50_50("variant-a-likelihood50-impact50"),
        PER_SIGNAL("variant-b-per-signal");

        private final String key;
        Weights(String key) { this.key = key; }
        public String key() { return key; }
    }

    private static final Set<String> LIKELIHOOD_GROUP = Set.of("D1", "D2", "D3", "D5");
    private static final Set<String> IMPACT_GROUP = Set.of("D4", "D6");

    /** Exact non-negative rational. */
    public record Fraction(long num, long den) implements Comparable<Fraction> {
        public Fraction {
            if (den <= 0) throw new IllegalArgumentException("den must be positive");
            long g = gcd(Math.abs(num), den);
            if (g > 1) { num /= g; den /= g; }
        }
        public static Fraction of(long n) { return new Fraction(n, 1); }
        Fraction plus(Fraction o) { return new Fraction(num * o.den + o.num * den, den * o.den); }
        Fraction dividedBy(long d) { return new Fraction(num, den * d); }
        public double doubleValue() { return (double) num / den; }
        @Override public int compareTo(Fraction o) { return Long.compare(num * o.den, o.num * den); }
        private static long gcd(long a, long b) { return b == 0 ? Math.max(a, 1) : gcd(b, a % b); }
        @Override public String toString() { return den == 1 ? Long.toString(num) : num + "/" + den; }
    }

    public record Result(Fraction totalLow, Fraction totalHigh, int lowLevel, int highLevel,
                         V3Decision decision, boolean evidenceGap) {
        /** Rank key: highLevel, lowLevel, then T (high vector), then T (low vector); all descending. */
        public ModelOutcome outcome() {
            return new ModelOutcome(lowLevel, highLevel, decision, evidenceGap,
                    new double[]{highLevel, lowLevel, totalHigh.doubleValue(), totalLow.doubleValue()});
        }
        public V3Decision worstCaseDecision() { return RangeDecision.forLevel(highLevel); }
    }

    private final Weights weights;

    public WeightedAverageModel() { this(Weights.EQUAL_DIMENSION); }

    public WeightedAverageModel(Weights weights) { this.weights = Objects.requireNonNull(weights); }

    public Weights weights() { return weights; }

    public Result assess(Map<V3Signal, SignalCell> vector) {
        EnumMap<V3Signal, Integer> lo = new EnumMap<>(V3Signal.class), hi = new EnumMap<>(V3Signal.class);
        for (V3Signal s : V3Signal.values()) {
            SignalCell cell = vector.get(s);
            if (cell == null) throw new IllegalArgumentException("missing slot " + s.id());
            if (!cell.isApplicable()) continue;
            lo.put(s, cell.low());
            hi.put(s, cell.high());
        }
        Fraction tLow = total(lo), tHigh = total(hi);
        int lowLevel = level(tLow), highLevel = level(tHigh);
        return new Result(tLow, tHigh, lowLevel, highLevel, RangeDecision.decide(lowLevel, highLevel),
                RangeDecision.gap(lowLevel, highLevel));
    }

    /** T for one fully specified vector (NA signals absent from the map). */
    public Fraction total(Map<V3Signal, Integer> values) {
        if (weights == Weights.PER_SIGNAL) {
            if (values.isEmpty()) throw new IllegalStateException("no applicable signal");
            long sum = 0;
            for (int v : values.values()) sum += v;
            return new Fraction(sum, values.size());
        }
        SortedMap<String, Fraction> dims = dimensionMeans(values);
        if (weights == Weights.EQUAL_DIMENSION) return mean(dims.values());
        List<Fraction> lik = new ArrayList<>(), imp = new ArrayList<>();
        dims.forEach((d, f) -> {
            if (LIKELIHOOD_GROUP.contains(d)) lik.add(f);
            else if (IMPACT_GROUP.contains(d)) imp.add(f);
        });
        if (lik.isEmpty() || imp.isEmpty())
            throw new IllegalStateException("variant (a) needs at least one retained dimension in each group");
        return mean(lik).plus(mean(imp)).dividedBy(2);
    }

    public static SortedMap<String, Fraction> dimensionMeans(Map<V3Signal, Integer> values) {
        SortedMap<String, long[]> acc = new TreeMap<>();
        values.forEach((s, v) -> {
            long[] a = acc.computeIfAbsent(s.dimension(), k -> new long[2]);
            a[0] += v;
            a[1]++;
        });
        SortedMap<String, Fraction> means = new TreeMap<>();
        acc.forEach((d, a) -> means.put(d, new Fraction(a[0], a[1])));
        return means;
    }

    /** level = MIN(4, FLOOR(T/25 + 0.5)) = MIN(4, FLOOR((2T + 25) / 50)), exact. */
    public static int level(Fraction t) {
        return (int) Math.min(4, Math.floorDiv(2 * t.num() + 25 * t.den(), 50 * t.den()));
    }

    private static Fraction mean(Collection<Fraction> fs) {
        if (fs.isEmpty()) throw new IllegalStateException("no retained dimension");
        Fraction sum = Fraction.of(0);
        for (Fraction f : fs) sum = sum.plus(f);
        return sum.dividedBy(fs.size());
    }
}
