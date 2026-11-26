package com.nhi.experiment.azure;

import com.nhi.experiment.data.V3Arm;
import com.nhi.experiment.data.V3Scenario;
import com.nhi.experiment.experiments.runners.ThreeModelRunner;
import com.nhi.experiment.models.common.Level;
import com.nhi.experiment.models.common.ModelOutcome;
import com.nhi.experiment.models.common.Provenance;
import com.nhi.experiment.models.common.SignalCell;
import com.nhi.experiment.models.common.V3Signal;
import com.nhi.experiment.models.privilegeonly.PrivilegeOnlyBaseline;
import com.nhi.experiment.models.v2.V2CrosswalkModel;
import com.nhi.experiment.models.v3.V3Assessment;
import com.nhi.experiment.models.v3.V3RiskModel;
import com.nhi.experiment.models.weightedaverage.WeightedAverageModel;
import com.nhi.experiment.models.worstcase.WorstCaseBaseline;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.function.Function;

/**
 * Runs the signal models on lab cards (protocol P-063, minimal version: v3, v2 crosswalk X1 with the shared policy, the
 * weighted-average model B2, privilege-only B1 and worst-case B3; the guide-based model needs card codes and joins in the
 * extended version). The cards file has the scenario shape written by {@link LabExtractionRunner} and by the hand-built
 * intent cards: {@code scenarios -> L01 -> arm1/arm2 -> signal -> {prov, value}}. Any other field of a cell is carried to the
 * output listing and not read by the models. No model, rule or parameter is changed: the same classes and defaults as the
 * S01-S30 runs. A cell with {@code prov = "OPEN"} (a field the rulings do not settle) stops the run.
 */
public final class LabModelRunner {

    public static final List<String> MODELS = List.of("v3", "v2", "weighted-average", "privilege-only", "worst-case");

    public record Prediction(String card, String arm, String model, String configuration, ModelOutcome outcome, String detail) { }

    public record Result(List<Prediction> predictions, SortedMap<String, String> files, boolean armsIdentical) { }

    private LabModelRunner() { }

    public static Map<String, Function<Map<V3Signal, SignalCell>, ModelOutcome>> models(Map<String, String> configs) {
        V3RiskModel v3 = new V3RiskModel();
        V2CrosswalkModel v2 = new V2CrosswalkModel(V2CrosswalkModel.Crosswalk.X1, V2CrosswalkModel.Policy.SHARED);
        WeightedAverageModel b2 = new WeightedAverageModel();
        PrivilegeOnlyBaseline b1 = new PrivilegeOnlyBaseline();
        WorstCaseBaseline b3 = new WorstCaseBaseline(v3);
        Map<String, Function<Map<V3Signal, SignalCell>, ModelOutcome>> m = new LinkedHashMap<>();
        m.put("v3", v -> ThreeModelRunner.v3Outcome(v3.assess(v)));
        m.put("v2", v -> v2.assess(v).outcome());
        m.put("weighted-average", v -> b2.assess(v).outcome());
        m.put("privilege-only", v -> b1.assess(v).outcome());
        m.put("worst-case", v -> b3.assess(v, WorstCaseBaseline.Variant.B3).outcome());
        configs.put("v3", v3.config().describe());
        configs.put("v2", v2.describe());
        configs.put("weighted-average", "B2 equal-dimension weights");
        configs.put("privilege-only", "B1 MAX(D4.1,D4.2,D4.3)/25");
        configs.put("worst-case", "B3 (v3 high vector)");
        return m;
    }

    /** One card as read from the file: scenario vectors plus the per-cell listing fields. */
    record Loaded(List<V3Scenario> scenarios, List<String[]> listing) { }

    static Loaded load(Path cards) {
        Map<?, ?> root = Json.obj(Json.read(cards), "cards");
        Map<?, ?> sc = Json.obj(root.get("scenarios"), "scenarios");
        List<V3Scenario> out = new ArrayList<>();
        List<String[]> listing = new ArrayList<>();
        List<String> open = new ArrayList<>();
        for (Map.Entry<?, ?> e : sc.entrySet()) {
            String id = String.valueOf(e.getKey());
            Map<?, ?> card = Json.obj(e.getValue(), id);
            EnumMap<V3Arm, Map<V3Signal, SignalCell>> arms = new EnumMap<>(V3Arm.class);
            for (V3Arm arm : V3Arm.values()) {
                Map<?, ?> vec = Json.obj(card.get(arm.key()), id + "." + arm.key());
                EnumMap<V3Signal, SignalCell> v = new EnumMap<>(V3Signal.class);
                for (Map.Entry<?, ?> c : vec.entrySet()) {
                    V3Signal s = V3Signal.fromId(String.valueOf(c.getKey()));
                    Map<?, ?> cell = Json.obj(c.getValue(), id + "." + s.id());
                    String prov = String.valueOf(cell.get("prov"));
                    if (prov.equals("OPEN")) { open.add(id + " " + arm.key() + " " + s.id()); continue; }
                    v.put(s, toCell(id, s, Provenance.valueOf(prov), cell.get("value")));
                    if (arm == V3Arm.ARM1)
                        listing.add(new String[]{id, s.id(), prov, String.valueOf(Json.compact(cell.get("value"))), str(cell.get("basis")),
                                str(cell.get("source")), str(cell.get("note"))});
                }
                if (open.isEmpty() && v.size() != V3Signal.values().length) throw new IllegalStateException(id + " " + arm.key() + " needs all 17 signals");
                arms.put(arm, v);
            }
            out.add(new V3Scenario(id, str(card.get("title")), "", arms));
        }
        if (!open.isEmpty()) throw new IllegalStateException("Fields the rulings do not settle (prov OPEN); no model was run: " + open);
        out.sort(Comparator.comparing(V3Scenario::scenarioId));
        return new Loaded(out, listing);
    }

    private static String str(Object o) { return o == null ? "" : String.valueOf(o); }

    private static SignalCell toCell(String id, V3Signal s, Provenance p, Object value) {
        return switch (p) {
            case S -> SignalCell.supported(((Number) value).intValue());
            case S0 -> SignalCell.supportedZero();
            case A -> SignalCell.assumed();
            case M -> SignalCell.missing();
            case NA -> SignalCell.notApplicable();
            case R -> {
                List<?> l = (List<?>) value;
                yield SignalCell.range(((Number) l.get(0)).intValue(), ((Number) l.get(1)).intValue());
            }
        };
    }

    public static Result run(Path cards) {
        Loaded loaded = load(cards);
        Map<String, String> configs = new LinkedHashMap<>();
        Map<String, Function<Map<V3Signal, SignalCell>, ModelOutcome>> models = models(configs);
        V3RiskModel v3 = new V3RiskModel();
        List<Prediction> preds = new ArrayList<>();
        boolean identical = true;
        for (V3Scenario s : loaded.scenarios()) {
            if (!s.vector(V3Arm.ARM1).equals(s.vector(V3Arm.ARM2))) identical = false;
            for (V3Arm arm : V3Arm.values())
                for (Map.Entry<String, Function<Map<V3Signal, SignalCell>, ModelOutcome>> m : models.entrySet()) {
                    Map<V3Signal, SignalCell> vec = s.vector(arm);
                    String detail = "";
                    if (m.getKey().equals("v3")) {
                        V3Assessment a = v3.assess(vec);
                        detail = "likelihood " + a.likelihoodLow().label() + "-" + a.likelihoodHigh().label() + "; impact "
                                + a.impactLow().label() + "-" + a.impactHigh().label() + "; driver: " + a.driver();
                    }
                    preds.add(new Prediction(s.scenarioId(), arm.key(), m.getKey(), configs.get(m.getKey()), m.getValue().apply(vec), detail));
                }
        }
        SortedMap<String, String> files = new TreeMap<>();
        StringBuilder csv = new StringBuilder("card,arm,model,risk_low,risk_high,decision,evidence_gap,detail\n");
        for (Prediction p : preds)
            csv.append(String.join(",", p.card(), p.arm(), p.model(), Level.of(p.outcome().low()).label(), Level.of(p.outcome().high()).label(),
                    p.outcome().decision().name(), String.valueOf(p.outcome().evidenceGap()), quote(p.detail()))).append('\n');
        files.put("lab_predictions.csv", csv.toString());
        StringBuilder cells = new StringBuilder("card,signal,prov,value,basis,source,note\n");
        for (String[] r : loaded.listing()) cells.append(String.join(",", Arrays.stream(r).map(LabModelRunner::quote).toList())).append('\n');
        files.put("card_cells.csv", cells.toString());
        StringBuilder nd = new StringBuilder("card,signal,value\n");
        for (String[] r : loaded.listing()) if (r[4].equals("not designed")) nd.append(String.join(",", r[0], r[1], r[3])).append('\n');
        files.put("not_designed_cells.csv", nd.toString());
        StringBuilder cfg = new StringBuilder();
        configs.forEach((k, v) -> cfg.append(k).append(": ").append(v).append('\n'));
        files.put("model_configurations.txt", cfg.toString());
        return new Result(preds, files, identical);
    }

    private static String quote(String s) {
        return s.contains(",") || s.contains("\"") || s.contains("\n") ? "\"" + s.replace("\"", "\"\"") + "\"" : s;
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 2) throw new IllegalArgumentException("usage: LabModelRunner <cards.json> <outputDir>");
        Result r = run(Path.of(args[0]));
        Path out = Path.of(args[1]);
        Files.createDirectories(out);
        for (Map.Entry<String, String> f : r.files().entrySet()) Files.writeString(out.resolve(f.getKey()), f.getValue(), StandardCharsets.UTF_8);
        System.out.println("Arms identical: " + r.armsIdentical());
        System.out.print(r.files().get("lab_predictions.csv"));
    }
}
