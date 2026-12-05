package com.nhi.experiment.data;

import com.nhi.experiment.models.common.Provenance;
import com.nhi.experiment.models.common.SignalCell;
import com.nhi.experiment.models.common.V3Signal;
import com.nhi.experiment.models.report5.pipeline.Nhi5DatasetLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * Loads {@code docs/nhi-v3-reference/data/scenarios_v3_signals.json}. The file is read in place
 * (not copied to resources) so the Java run and the Python reference always use the same data.
 */
public final class V3DatasetLoader {

    public static final Path REFERENCE_DATA_DIR = Path.of("docs", "nhi-v3-reference", "data");
    public static final Path DEFAULT_PATH = REFERENCE_DATA_DIR.resolve("scenarios_v3_signals.json");

    public List<V3Scenario> loadDefault() { return load(DEFAULT_PATH); }

    public List<V3Scenario> load(Path path) {
        Map<?, ?> root = object(readJson(path), "root");
        Map<?, ?> scenarios = object(root.get("scenarios"), "scenarios");
        List<V3Scenario> result = new ArrayList<>();
        for (Map.Entry<?, ?> e : scenarios.entrySet()) {
            String id = String.valueOf(e.getKey());
            Map<?, ?> sc = object(e.getValue(), id);
            EnumMap<V3Arm, Map<V3Signal, SignalCell>> arms = new EnumMap<>(V3Arm.class);
            for (V3Arm arm : V3Arm.values()) arms.put(arm, toVector(id, arm, object(sc.get(arm.key()), id + "." + arm.key())));
            result.add(new V3Scenario(id, text(sc.get("title")), text(sc.get("expected_action_report5")), arms));
        }
        result.sort(Comparator.comparing(V3Scenario::scenarioId));
        if (result.size() != 30) throw new IllegalStateException("v3 dataset must contain 30 scenarios; found " + result.size());
        return List.copyOf(result);
    }

    /** Read and parse any of the reference-pack JSON files. */
    public static Object readJson(Path path) {
        try {
            return Nhi5DatasetLoader.parseJson(Files.readString(path, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("Could not read " + path.toAbsolutePath()
                    + " (run from the repository root)", e);
        }
    }

    private static Map<V3Signal, SignalCell> toVector(String id, V3Arm arm, Map<?, ?> raw) {
        EnumMap<V3Signal, SignalCell> vector = new EnumMap<>(V3Signal.class);
        for (Map.Entry<?, ?> e : raw.entrySet()) {
            V3Signal signal = V3Signal.fromId(String.valueOf(e.getKey()));
            Map<?, ?> cell = object(e.getValue(), id + "." + arm.key() + "." + signal.id());
            Provenance prov = Provenance.valueOf(text(cell.get("prov")));
            Object value = cell.get("value");
            SignalCell parsed = switch (prov) {
                case S -> SignalCell.supported(integer(value));
                case S0 -> requireZero(SignalCell.supportedZero(), value);
                case A -> requireZero(SignalCell.assumed(), value);
                case M -> requireZero(SignalCell.missing(), value);
                case NA -> requireZero(SignalCell.notApplicable(), value);
                case R -> {
                    if (!(value instanceof List<?> pair) || pair.size() != 2)
                        throw new IllegalStateException(id + " " + signal.id() + ": R value must be [low, high]");
                    yield SignalCell.range(integer(pair.get(0)), integer(pair.get(1)));
                }
            };
            vector.put(signal, parsed);
        }
        if (vector.size() != V3Signal.values().length)
            throw new IllegalStateException(id + " " + arm.key() + " must contain all 17 signals; found " + vector.size());
        return vector;
    }

    private static SignalCell requireZero(SignalCell cell, Object value) {
        if (integer(value) != 0) throw new IllegalStateException(cell.provenance() + " cells are stored with value 0");
        return cell;
    }

    private static int integer(Object value) {
        if (!(value instanceof Number n) || n.doubleValue() != Math.rint(n.doubleValue()))
            throw new IllegalStateException("Expected an integer signal value; got " + value);
        return n.intValue();
    }

    private static String text(Object value) { return value == null ? "" : String.valueOf(value); }

    private static Map<?, ?> object(Object value, String label) {
        if (!(value instanceof Map<?, ?> map)) throw new IllegalStateException("Expected JSON object for " + label);
        return map;
    }
}
