package com.nhi.experiment.models.report5.pipeline;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Loads the controlled, adjudicated 30-scenario input file from the Java classpath. */
public final class Nhi5DatasetLoader {
    public static final String DEFAULT_RESOURCE = "/nhi5/scenarios.json";

    public List<Nhi5Scenario> loadDefault() {
        try (InputStream input = Nhi5DatasetLoader.class.getResourceAsStream(DEFAULT_RESOURCE)) {
            if (input == null) throw new IllegalStateException("Dataset resource not found: " + DEFAULT_RESOURCE);
            String json = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            Object parsed = new JsonParser(json).parse();
            if (!(parsed instanceof List<?> list)) throw new IllegalStateException("NHI5 dataset root must be a JSON array");
            List<Nhi5Scenario> scenarios = list.stream().map(Nhi5DatasetLoader::toScenario).toList();
            validate(scenarios);
            return scenarios;
        } catch (IOException e) {
            throw new IllegalStateException("Could not load NHI5 scenario dataset", e);
        }
    }

    /**
     * Parse a JSON document with the same dependency-free parser used for the NHI5 dataset.
     * Objects become {@code Map<String,Object>}, arrays {@code List<Object>}, numbers {@code Double}.
     */
    public static Object parseJson(String json) {
        return new JsonParser(json).parse();
    }

    private static Nhi5Scenario toScenario(Object raw) {
        Map<?, ?> map = object(raw, "scenario");
        List<Nhi5SignalInput> signals = array(map.get("signals"), "signals").stream()
                .map(Nhi5DatasetLoader::toSignal).toList();
        return new Nhi5Scenario(
                text(map, "scenarioId"), text(map, "title"), text(map, "description"),
                text(map, "expectedAction"), text(map, "expectedActionText"),
                text(map, "groundTruthRationale"), text(map, "groundTruthEvidenceReferences"),
                text(map, "freezeStatus"), signals);
    }

    private static Nhi5SignalInput toSignal(Object raw) {
        Map<?, ?> map = object(raw, "signal");
        Object scoreValue = map.get("score");
        Double score = scoreValue == null ? null : ((Number) scoreValue).doubleValue();
        return new Nhi5SignalInput(
                text(map,"signalId"), text(map,"dimensionId"), text(map,"signalName"),
                text(map,"applicability"), score, text(map,"evidenceState"),
                text(map,"groundTruthFact"), text(map,"evidenceRequirement"),
                text(map,"provenance"), text(map,"sourceReference"), text(map,"scoringStatus"));
    }

    private static String text(Map<?, ?> map, String key) {
        Object value = map.get(key);
        return value == null ? "" : String.valueOf(value);
    }

    private static Map<?, ?> object(Object value, String label) {
        if (!(value instanceof Map<?, ?> map)) throw new IllegalStateException("Expected JSON object for " + label);
        return map;
    }

    private static List<?> array(Object value, String label) {
        if (!(value instanceof List<?> list)) throw new IllegalStateException("Expected JSON array for " + label);
        return list;
    }

    private static void validate(List<Nhi5Scenario> scenarios) {
        if (scenarios.size() != 30)
            throw new IllegalStateException("NHI5 dataset must contain exactly 30 scenarios; found " + scenarios.size());
        Set<String> scenarioIds = new HashSet<>();
        for (Nhi5Scenario scenario : scenarios) {
            if (!scenarioIds.add(scenario.scenarioId())) throw new IllegalStateException("Duplicate scenario: " + scenario.scenarioId());
            if (scenario.signals().size() != 18)
                throw new IllegalStateException(scenario.scenarioId() + " must contain 18 signals");
            long distinct = scenario.signals().stream().map(Nhi5SignalInput::signalId).distinct().count();
            if (distinct != 18)
                throw new IllegalStateException(scenario.scenarioId() + " has duplicate or missing signal IDs");
        }
    }

    /** Small strict JSON parser to keep the experiment engine dependency-light and reproducible on the JDK. */
    private static final class JsonParser {
        private final String source;
        private int index;

        private JsonParser(String source) { this.source = Objects.requireNonNull(source); }

        Object parse() {
            Object value = value();
            whitespace();
            if (index != source.length()) fail("Trailing content");
            return value;
        }

        private Object value() {
            whitespace();
            if (index >= source.length()) return fail("Unexpected end of JSON");
            return switch (source.charAt(index)) {
                case '{' -> object();
                case '[' -> array();
                case '"' -> string();
                case 't' -> literal("true", Boolean.TRUE);
                case 'f' -> literal("false", Boolean.FALSE);
                case 'n' -> literal("null", null);
                default -> number();
            };
        }

        private Map<String,Object> object() {
            expect('{');
            Map<String,Object> map = new LinkedHashMap<>();
            whitespace();
            if (take('}')) return map;
            while (true) {
                whitespace();
                if (index >= source.length() || source.charAt(index) != '"') fail("Object key must be a string");
                String key = string();
                whitespace(); expect(':');
                map.put(key, value());
                whitespace();
                if (take('}')) return map;
                expect(',');
            }
        }

        private List<Object> array() {
            expect('[');
            List<Object> values = new ArrayList<>();
            whitespace();
            if (take(']')) return values;
            while (true) {
                values.add(value());
                whitespace();
                if (take(']')) return values;
                expect(',');
            }
        }

        private String string() {
            expect('"');
            StringBuilder result = new StringBuilder();
            while (index < source.length()) {
                char c = source.charAt(index++);
                if (c == '"') return result.toString();
                if (c != '\\') { result.append(c); continue; }
                if (index >= source.length()) fail("Incomplete escape");
                char e = source.charAt(index++);
                switch (e) {
                    case '"', '\\', '/' -> result.append(e);
                    case 'b' -> result.append('\b');
                    case 'f' -> result.append('\f');
                    case 'n' -> result.append('\n');
                    case 'r' -> result.append('\r');
                    case 't' -> result.append('\t');
                    case 'u' -> {
                        if (index + 4 > source.length()) fail("Incomplete unicode escape");
                        result.append((char) Integer.parseInt(source.substring(index, index + 4), 16));
                        index += 4;
                    }
                    default -> fail("Unknown escape: " + e);
                }
            }
            return fail("Unterminated string");
        }

        private Object number() {
            int start = index;
            if (peek('-')) index++;
            while (index < source.length() && Character.isDigit(source.charAt(index))) index++;
            if (peek('.')) { index++; while (index < source.length() && Character.isDigit(source.charAt(index))) index++; }
            if (peek('e') || peek('E')) {
                index++;
                if (peek('+') || peek('-')) index++;
                while (index < source.length() && Character.isDigit(source.charAt(index))) index++;
            }
            if (start == index) return fail("Invalid JSON value at position " + index);
            String token = source.substring(start, index);
            try { return Double.valueOf(token); }
            catch (NumberFormatException e) { return fail("Invalid number: " + token); }
        }

        private Object literal(String token, Object value) {
            if (!source.startsWith(token, index)) return fail("Invalid literal at position " + index);
            index += token.length();
            return value;
        }

        private boolean peek(char c) { return index < source.length() && source.charAt(index) == c; }
        private boolean take(char c) { if (peek(c)) { index++; return true; } return false; }
        private void expect(char c) { if (!take(c)) fail("Expected '" + c + "' at position " + index); }
        private void whitespace() { while (index < source.length() && Character.isWhitespace(source.charAt(index))) index++; }
        private <T> T fail(String message) { throw new IllegalStateException(message); }
    }
}
