package com.nhi.experiment.azure;

import com.nhi.experiment.data.V3Arm;
import com.nhi.experiment.data.V3Scenario;
import com.nhi.experiment.models.common.Level;
import com.nhi.experiment.models.common.SignalCell;
import com.nhi.experiment.models.common.V3Signal;
import com.nhi.experiment.models.report5.RevisedRiskCalculator;
import com.nhi.experiment.models.report5.RevisedRiskResult;
import com.nhi.experiment.models.report5.SignalDefinition;
import com.nhi.experiment.models.report5.SignalObservation;
import com.nhi.experiment.models.report5.SignalScoreRange;
import com.nhi.experiment.models.report5.SignalStatus;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * v2 (reference) = the Report 5 model ({@code models.report5}, 18 signals, MAX within dimension, 5x5 matrix) run on lab cards.
 * <b>Added after the export</b> (researcher ruling 2026-11-27, DECISIONS.md "v2 (reference) on the lab (option 2)"); not a pre-export
 * prediction. The cards are the same ones the other models score, read by {@link LabModelRunner#load} (so the 2026-11-27 ruling
 * "observed but unscored cells are M" applies unchanged).
 *
 * <p>Reverse mapping (v3 vector to Report 5 vector): v3 D1.2 is copied to Report 5 D1.2 and D2.4 (same value and provenance); v3 D3.2
 * to D3.2 and D3.4; v3 D4.3 is dropped; the other 15 signals map one to one by ID.
 *
 * <p>Status mapping, the inverse of {@code Report5SignalMerge.toCell} (the repository's documented Report 5 / v3 migration): S to
 * SCENARIO_SUPPORTED with the score; S0 to SCENARIO_SUPPORTED with score 0; A to ASSUMED_NORMAL (score 0); M to MISSING; NA to
 * NOT_APPLICABLE. R (known partial range) maps to DEGRADED with nominal score = the range's low end and the explicit interval [lo,hi] passed
 * to {@code calculate(observations, uncertaintyRanges)} (researcher ruling 2026-11-27); unscored R cells are already M. No model, rule or parameter is changed.
 */
public final class LabReport5Runner {

    public static final String LABEL = "v2 (reference, Report 5 model; reverse mapping added after export)";

    private LabReport5Runner() { }

    /** The source v3 signal for each Report 5 signal; empty for none (every Report 5 signal has one). */
    public static V3Signal sourceOf(SignalDefinition def) {
        return switch (def) {
            case D2_4_CERTIFICATE_CRYPTOGRAPHIC_LIFECYCLE_FAILURE -> V3Signal.D1_2;
            case D3_4_AI_AGENT_API_EXECUTION_TOOL_AUTHORITY_DEVIATION -> V3Signal.D3_2;
            default -> V3Signal.fromId(def.id());
        };
    }

    /** Observations plus the explicit intervals for DEGRADED cells (ruling 2026-11-27: R to DEGRADED, nominal = low end, interval [lo,hi]). */
    public record Mapped(List<SignalObservation> observations, Map<SignalDefinition, SignalScoreRange> ranges) { }

    public static List<SignalObservation> reverseMap(Map<V3Signal, SignalCell> v3) { return map(v3).observations(); }

    public static Mapped map(Map<V3Signal, SignalCell> v3) {
        List<SignalObservation> out = new ArrayList<>();
        EnumMap<SignalDefinition, SignalScoreRange> ranges = new EnumMap<>(SignalDefinition.class);
        for (SignalDefinition def : SignalDefinition.values()) {
            V3Signal src = sourceOf(def);
            SignalCell c = v3.get(src);
            if (c == null) throw new IllegalArgumentException("v3 vector lacks " + src.id());
            String why = "lab card " + src.id() + " (" + c.provenance() + ") copied to Report 5 " + def.id() + ", added after export";
            out.add(switch (c.provenance()) {
                case S -> new SignalObservation(def, (double) c.value(), SignalStatus.SCENARIO_SUPPORTED, why, "S");
                case S0 -> new SignalObservation(def, 0.0, SignalStatus.SCENARIO_SUPPORTED, why, "S0");
                case A -> new SignalObservation(def, 0.0, SignalStatus.ASSUMED_NORMAL, why, "A");
                case M -> new SignalObservation(def, null, SignalStatus.MISSING, why, "M");
                case NA -> new SignalObservation(def, null, SignalStatus.NOT_APPLICABLE, why, "NA");
                case R -> {
                    ranges.put(def, new SignalScoreRange(c.low(), c.high()));
                    yield new SignalObservation(def, (double) c.low(), SignalStatus.DEGRADED, why + "; partial range [" + c.low() + "," + c.high() + "], nominal = low end", "R");
                }
            });
        }
        return new Mapped(out, ranges);
    }

    public record Row(String card, String arm, RevisedRiskResult r, int missingCells) {
        public String range() { return r.possibleCategoryMin() + "-" + r.possibleCategoryMax(); }
    }

    public static List<Row> score(Path cards) {
        RevisedRiskCalculator calc = new RevisedRiskCalculator();
        List<Row> rows = new ArrayList<>();
        for (V3Scenario s : LabModelRunner.load(cards).scenarios())
            for (V3Arm arm : V3Arm.values()) {
                Mapped mp = map(s.vector(arm));
                List<SignalObservation> obs = mp.observations();
                int m = (int) obs.stream().filter(o -> o.status() == SignalStatus.MISSING).count();
                rows.add(new Row(s.scenarioId(), arm.key(), calc.calculate(obs, mp.ranges()), m));
            }
        return rows;
    }

    private static String cat(RevisedRiskResult r) { return r.complete() ? r.matrixCategory() : "UNRESOLVED"; }

    public static String csv(Path cards) {
        StringBuilder sb = new StringBuilder("card,arm,model,category,possible_category_range,final_action,likelihood_min,likelihood_max,"
                + "consequence_min,consequence_max,missing_report5_cells,uncertain_signals\n");
        for (Row w : score(cards)) {
            RevisedRiskResult r = w.r();
            String unc = r.uncertainSignals().stream().map(SignalDefinition::id).sorted().collect(Collectors.joining(" "));
            sb.append(String.join(",", w.card(), w.arm(), "v2-report5-added-after-export", cat(r), w.range(), "\"" + r.finalAction() + "\"",
                    String.valueOf(r.likelihoodMin()), String.valueOf(r.likelihoodMax()), String.valueOf(r.consequenceMin()),
                    String.valueOf(r.consequenceMax()), String.valueOf(w.missingCells()), unc)).append('\n');
        }
        return sb.toString();
    }

    /** Changes of the Arm 2 output (category, range, final action) between a base cards file and each replay file. */
    public static String replayChanges(Path base, Path replayDir) throws IOException {
        Map<String, Row> b = new HashMap<>();
        for (Row w : score(base)) if (w.arm().equals("arm2")) b.put(w.card(), w);
        StringBuilder sb = new StringBuilder("replay,card,model,base_category,base_range,base_final_action,replay_category,replay_range,replay_final_action\n");
        List<Path> files;
        try (Stream<Path> st = Files.list(replayDir)) { files = st.filter(p -> p.getFileName().toString().endsWith(".json")).sorted().toList(); }
        for (Path f : files) {
            String name = f.getFileName().toString().replace("lab_cards_", "").replace(".json", "");
            List<Row> scored;
            try { scored = score(f); }
            catch (IllegalStateException e) {
                // a replay file with a scored partial range (R): no documented Report 5 status, so this file is not run (reported, not guessed)
                sb.append(String.join(",", name, "(all)", "v2-report5-added-after-export", "NOT RUN", "", "", "", "", "\"partial range (R) in replay cards; no documented mapping; awaiting researcher\"")).append('\n');
                continue;
            }
            for (Row w : scored) {
                if (!w.arm().equals("arm2")) continue;
                Row o = b.get(w.card());
                if (o.range().equals(w.range()) && cat(o.r()).equals(cat(w.r())) && o.r().finalAction().equals(w.r().finalAction())) continue;
                sb.append(String.join(",", name, w.card(), "v2-report5-added-after-export", cat(o.r()), o.range(), "\"" + o.r().finalAction() + "\"",
                        cat(w.r()), w.range(), "\"" + w.r().finalAction() + "\"")).append('\n');
            }
        }
        return sb.toString();
    }

    /** The mapping actually applied, as text for the results folder. */
    public static String mappingTable() {
        StringBuilder sb = new StringBuilder("report5_signal,source_v3_signal,rule\n");
        for (SignalDefinition d : SignalDefinition.values()) {
            V3Signal s = sourceOf(d);
            String rule = d == SignalDefinition.D2_4_CERTIFICATE_CRYPTOGRAPHIC_LIFECYCLE_FAILURE || d == SignalDefinition.D1_2_VALIDITY_LIFESPAN_ROTATION_GAPS
                    ? "v3 D1.2 copied to Report 5 D1.2 and D2.4 (same value and provenance)"
                    : d == SignalDefinition.D3_4_AI_AGENT_API_EXECUTION_TOOL_AUTHORITY_DEVIATION || d == SignalDefinition.D3_2_API_SEQUENCE_METHOD_DEVIATIONS
                    ? "v3 D3.2 copied to Report 5 D3.2 and D3.4 (same value and provenance)" : "one to one by ID";
            sb.append(d.id()).append(',').append(s.id()).append(',').append(rule).append('\n');
        }
        sb.append("(none),D4.3,dropped (no Report 5 signal)\n");
        sb.append("\nstatus mapping (inverse of Report5SignalMerge.toCell, the repository's documented migration)\n");
        sb.append("v3_provenance,report5_status,score\n");
        sb.append("S,SCENARIO_SUPPORTED,the value\nS0,SCENARIO_SUPPORTED,0\nA,ASSUMED_NORMAL,0\nM,MISSING,null (any MISSING cell makes the card UNRESOLVED)\n");
        sb.append("NA,NOT_APPLICABLE,null\nR [lo,hi],DEGRADED,nominal score = lo; explicit interval [lo,hi] passed to RevisedRiskCalculator.calculate(observations, uncertaintyRanges) (researcher ruling 2026-11-27); card stays UNRESOLVED, possible range uses lo and hi\n");
        return sb.toString();
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 2) throw new IllegalArgumentException("usage: <cards.json> <out.csv>");
        Files.writeString(Path.of(args[1]), csv(Path.of(args[0])), StandardCharsets.UTF_8);
    }

    /** replay entry with explicit paths: <base cards> <replay dir> <out>. */
    public static final class ReplayMain {
        public static void main(String[] a) throws IOException {
            Files.writeString(Path.of(a[2]), replayChanges(Path.of(a[0]), Path.of(a[1])), StandardCharsets.UTF_8);
        }
    }

    public static final class TableMain {
        public static void main(String[] a) throws IOException { Files.writeString(Path.of(a[0]), mappingTable(), StandardCharsets.UTF_8); }
    }
}
