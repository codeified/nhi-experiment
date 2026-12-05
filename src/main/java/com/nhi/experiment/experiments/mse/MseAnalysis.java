package com.nhi.experiment.experiments.mse;

import com.nhi.experiment.experiments.perturbation.PerturbationProtocol;
import com.nhi.experiment.models.common.ModelOutcome;
import com.nhi.experiment.models.common.Provenance;
import com.nhi.experiment.models.common.SignalCell;
import com.nhi.experiment.models.common.V3Signal;
import com.nhi.experiment.models.guidebased.NhimgCodes.*;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Generalised minimum sufficient evidence (coverage-completion-proposal.md section 6; researcher responses to P-054 and
 * P-055 recorded 2026-11-13 late). Model-agnostic: a model function, a unit list with a "drop" operation, two targets
 * and two evidence rules.
 * <ul>
 *   <li>Eligible cards: the model's own baseline has low = high (no gap). The baseline is the model's own output on the
 *       original input, never a label or an expert rating.</li>
 *   <li>A kept set K: every selectable unit outside K becomes unknown (signals: M; NHIMG factors and impact parts: U).
 *       Evidence only: A cells become M and are not selectable; assumption inclusive: A cells are selectable.</li>
 *   <li>Targets: priority floor (low &gt;= baseline level); exact category (low = high = baseline level).</li>
 *   <li>Search exhaustive by size from 0; ALL sufficient sets of the minimum size are kept (no tie-break); supersets are
 *       not assumed sufficient (R11 and the NHIMG unknown low point are non-monotone).</li>
 *   <li>Essential unit: in every minimum set; appearing: in at least one. Group (dimension) essential: every minimum set
 *       contains at least one of its units; appears: at least one minimum set does.</li>
 *   <li>Rates: N_u = eligible, achievable, non-trivial (size &gt;= 1) cards on which u (or a unit of the group) is
 *       selectable; essential rate and appearance rate over N_u. Trivial (size 0) and not-achievable cards are listed,
 *       never in N_u; eligible non-trivial achievable cards where u is not selectable ("zero-evidence") are listed
 *       separately. A percentile bootstrap interval over cards (B = 10,000) is given only when N_u &gt;= 8.</li>
 * </ul>
 */
public final class MseAnalysis {

    public enum Target { PRIORITY_FLOOR("priority-floor"), EXACT_CATEGORY("exact-category");
        private final String key; Target(String k) { key = k; } public String key() { return key; } }

    public enum Rule { EVIDENCE_ONLY("evidence-only"), ASSUMPTION_INCLUSIVE("assumption-inclusive");
        private final String key; Rule(String k) { key = k; } public String key() { return key; } }

    /** Selectable units of one input type. */
    public interface Units<I> {
        List<String> units();
        String group(String unit);
        boolean selectable(I input, String unit, Rule rule);
        /** Keep {@code kept}; every other selectable unit becomes unknown (and, evidence only, A becomes M). */
        I keep(I input, Collection<String> kept, Rule rule);
    }

    public enum CardStatus { INELIGIBLE_GAP, TRIVIAL, NOT_ACHIEVABLE, SOLVED }

    public record CardResult(String id, Target target, Rule rule, ModelOutcome baseline, List<String> selectable,
                             int minimumSize, List<List<String>> sets) {
        public boolean eligible() { return baseline.low() == baseline.high(); }
        public int baselineLevel() { return baseline.low(); }
        public CardStatus status() {
            if (!eligible()) return CardStatus.INELIGIBLE_GAP;
            if (sets.isEmpty()) return CardStatus.NOT_ACHIEVABLE;
            return minimumSize == 0 ? CardStatus.TRIVIAL : CardStatus.SOLVED;
        }
        public Set<String> essential() {
            if (sets.isEmpty()) return Set.of();
            Set<String> common = new LinkedHashSet<>(sets.getFirst());
            for (List<String> s : sets) common.retainAll(s);
            return common;
        }
        public Set<String> appearing() {
            Set<String> all = new LinkedHashSet<>();
            for (List<String> s : sets) all.addAll(s);
            return all;
        }
        public Set<String> essentialGroups(Function<String, String> group) {
            Set<String> out = new TreeSet<>();
            if (sets.isEmpty()) return out;
            Set<String> candidates = new TreeSet<>();
            for (List<String> s : sets) for (String u : s) candidates.add(group.apply(u));
            for (String g : candidates) {
                boolean inAll = true;
                for (List<String> s : sets) if (s.stream().noneMatch(u -> group.apply(u).equals(g))) { inAll = false; break; }
                if (inAll) out.add(g);
            }
            return out;
        }
        public Set<String> appearingGroups(Function<String, String> group) {
            Set<String> out = new TreeSet<>();
            for (List<String> s : sets) for (String u : s) out.add(group.apply(u));
            return out;
        }
    }

    public record Rate(String unit, int n, int essential, int appearing, List<String> zeroEvidenceIds,
                       double[] essentialCi, double[] appearingCi) {
        public double essentialRate() { return n == 0 ? Double.NaN : (double) essential / n; }
        public double appearingRate() { return n == 0 ? Double.NaN : (double) appearing / n; }
    }

    public static final int BOOTSTRAP_B = 10_000;
    public static final int BOOTSTRAP_MIN_N = 8;
    /** Fixed seed for the bootstrap (implementation choice, stated in the run record). */
    public static final long BOOTSTRAP_SEED = 20261113L;

    private MseAnalysis() { }

    /** Runs one model on every card for one target and rule. Cards in id order. */
    public static <I> List<CardResult> run(SortedMap<String, I> inputs, Function<I, ModelOutcome> f, Units<I> u,
                                           Target target, Rule rule) {
        List<CardResult> out = new ArrayList<>();
        for (Map.Entry<String, I> e : inputs.entrySet()) out.add(search(e.getKey(), e.getValue(), f, u, target, rule));
        return out;
    }

    public static <I> CardResult search(String id, I input, Function<I, ModelOutcome> f, Units<I> u, Target target, Rule rule) {
        ModelOutcome base = f.apply(input);
        List<String> selectable = new ArrayList<>();
        for (String unit : u.units()) if (u.selectable(input, unit, rule)) selectable.add(unit);
        if (base.low() != base.high()) return new CardResult(id, target, rule, base, selectable, -1, List.of());
        int level = base.low();
        for (int size = 0; size <= selectable.size(); size++) {
            List<List<String>> sets = new ArrayList<>();
            combinations(selectable, size, 0, new ArrayList<>(), chosen -> {
                ModelOutcome o = f.apply(u.keep(input, chosen, rule));
                boolean ok = target == Target.EXACT_CATEGORY ? o.low() == level && o.high() == level : o.low() >= level;
                if (ok) sets.add(List.copyOf(chosen));
            });
            if (!sets.isEmpty()) return new CardResult(id, target, rule, base, selectable, size, List.copyOf(sets));
        }
        return new CardResult(id, target, rule, base, selectable, -1, List.of());
    }

    private static void combinations(List<String> items, int remaining, int start, List<String> chosen, Consumer<List<String>> c) {
        if (remaining == 0) { c.accept(chosen); return; }
        for (int i = start; i <= items.size() - remaining; i++) {
            chosen.add(items.get(i));
            combinations(items, remaining - 1, i + 1, chosen, c);
            chosen.removeLast();
        }
    }

    /**
     * Rate table at unit level ({@code group == null}) or group level. {@code groups} lists the units or groups to
     * report, in order. Only SOLVED cards (eligible, achievable, size &gt;= 1) enter N.
     */
    public static List<Rate> rates(List<CardResult> results, List<String> keys, Function<String, String> group) {
        List<Rate> out = new ArrayList<>();
        for (String key : keys) {
            int n = 0, ess = 0, app = 0;
            List<Boolean> essFlags = new ArrayList<>(), appFlags = new ArrayList<>();
            List<String> zero = new ArrayList<>();
            for (CardResult r : results) {
                if (r.status() != CardStatus.SOLVED) continue;
                boolean selectable = group == null ? r.selectable().contains(key)
                        : r.selectable().stream().anyMatch(x -> group.apply(x).equals(key));
                if (!selectable) { zero.add(r.id()); continue; }
                n++;
                boolean e = group == null ? r.essential().contains(key) : r.essentialGroups(group).contains(key);
                boolean a = group == null ? r.appearing().contains(key) : r.appearingGroups(group).contains(key);
                if (e) ess++;
                if (a) app++;
                essFlags.add(e);
                appFlags.add(a);
            }
            out.add(new Rate(key, n, ess, app, List.copyOf(zero),
                    n >= BOOTSTRAP_MIN_N ? bootstrap(essFlags) : null, n >= BOOTSTRAP_MIN_N ? bootstrap(appFlags) : null));
        }
        return out;
    }

    /**
     * Percentile bootstrap (cards resampled with replacement, B = 10,000, java.util.Random seeded with
     * {@link #BOOTSTRAP_SEED} for every table row), 95% interval by linear interpolation between order statistics
     * (position p x (B - 1), the numpy default used by the expert-agreement analysis).
     */
    static double[] bootstrap(List<Boolean> flags) {
        int n = flags.size();
        Random rnd = new Random(BOOTSTRAP_SEED);
        double[] stats = new double[BOOTSTRAP_B];
        for (int b = 0; b < BOOTSTRAP_B; b++) {
            int k = 0;
            for (int i = 0; i < n; i++) if (flags.get(rnd.nextInt(n))) k++;
            stats[b] = (double) k / n;
        }
        Arrays.sort(stats);
        return new double[]{percentile(stats, 0.025), percentile(stats, 0.975)};
    }

    static double percentile(double[] sorted, double p) {
        double pos = p * (sorted.length - 1);
        int lo = (int) Math.floor(pos);
        int hi = Math.min(sorted.length - 1, lo + 1);
        return sorted[lo] + (pos - lo) * (sorted[hi] - sorted[lo]);
    }

    // ------------------------------------------------------------------ adapters

    /** The 17 v3 signals (v3, weighted-average, v2, B1, B3). Group = v3 dimension. */
    public static final Units<Map<V3Signal, SignalCell>> SIGNALS = new Units<>() {
        private final List<String> ids = Arrays.stream(V3Signal.values()).map(V3Signal::id).toList();
        @Override public List<String> units() { return ids; }
        @Override public String group(String unit) { return unit.substring(0, 2); }
        @Override public boolean selectable(Map<V3Signal, SignalCell> v, String unit, Rule rule) {
            return selectableProvenance(v.get(V3Signal.fromId(unit)).provenance(), rule);
        }
        @Override public Map<V3Signal, SignalCell> keep(Map<V3Signal, SignalCell> v, Collection<String> kept, Rule rule) {
            EnumMap<V3Signal, SignalCell> out = new EnumMap<>(V3Signal.class);
            for (V3Signal s : V3Signal.values()) {
                SignalCell cell = v.get(s);
                Provenance p = cell.provenance();
                boolean dropped = (selectableProvenance(p, rule) && !kept.contains(s.id()))
                        || (p == Provenance.A && rule == Rule.EVIDENCE_ONLY);
                out.put(s, dropped ? SignalCell.missing() : cell);
            }
            return out;
        }
    };

    static boolean selectableProvenance(Provenance p, Rule rule) {
        return switch (p) {
            case S, S0, R -> true;
            case A -> rule == Rule.ASSUMPTION_INCLUSIVE;
            case M, NA -> false;
        };
    }

    /** NHIMG units: the four likelihood factors and the impact parts privilege block (Ctrl, W, R together), C, S. */
    public static final List<String> NHIMG_UNITS = List.of("exposure", "age", "ownership", "usage", "privilege", "C", "S");

    /**
     * NHIMG-based adapter. Group = the factor itself for likelihood factors, "impact" for the three impact parts. The two
     * evidence rules coincide (no assumed-normal code exists).
     */
    public static final Units<Card> NHIMG = new Units<>() {
        @Override public List<String> units() { return NHIMG_UNITS; }
        @Override public String group(String unit) { return switch (unit) { case "privilege", "C", "S" -> "impact"; default -> unit; }; }
        @Override public boolean selectable(Card c, String unit, Rule rule) {
            return switch (unit) {
                case "privilege" -> PerturbationProtocol.privilegeCoded(c.impact());
                case "C" -> !c.impact().part(Part.C).isUnknown();
                case "S" -> !c.impact().part(Part.S).isUnknown();
                default -> !c.factor(factor(unit)).isUnknown();
            };
        }
        @Override public Card keep(Card c, Collection<String> kept, Rule rule) {
            Card out = c;
            for (String unit : NHIMG_UNITS) {
                if (kept.contains(unit) || !selectable(c, unit, rule)) continue;
                out = switch (unit) {
                    case "privilege" -> out.withImpact(PerturbationProtocol.privilegeUnknown(out.impact()));
                    case "C" -> out.withImpact(out.impact().with(Part.C, PartCode.unknown()));
                    case "S" -> out.withImpact(out.impact().with(Part.S, PartCode.unknown()));
                    default -> out.withFactor(factor(unit), FactorCode.unknown());
                };
            }
            return out;
        }
    };

    public static Factor factor(String key) {
        for (Factor f : Factor.values()) if (f.key().equals(key)) return f;
        throw new IllegalArgumentException("not a factor: " + key);
    }
}
