package com.nhi.experiment.azure;

import com.nhi.experiment.models.report5.pipeline.Nhi5DatasetLoader;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/** Small JSON helpers: the project's dependency-free parser for reading, a deterministic writer for output. */
final class Json {
    private Json() { }

    static Object read(Path path) {
        try { return Nhi5DatasetLoader.parseJson(Files.readString(path, StandardCharsets.UTF_8)); }
        catch (IOException e) { throw new IllegalStateException("Cannot read " + path.getFileName(), e); }
        catch (IllegalStateException e) { throw new IllegalStateException("Invalid JSON in " + path.getFileName() + ": " + e.getMessage(), e); }
    }

    static Object readResource(String resource) {
        try (InputStream in = Json.class.getResourceAsStream(resource)) {
            if (in == null) throw new IllegalStateException("Resource not found: " + resource);
            return Nhi5DatasetLoader.parseJson(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) { throw new IllegalStateException("Cannot read " + resource, e); }
    }

    static Map<?, ?> obj(Object v, String label) {
        if (v instanceof Map<?, ?> m) return m;
        throw new IllegalStateException("Expected a JSON object for " + label);
    }

    static List<?> list(Object v, String label) {
        if (v == null) return List.of();
        if (v instanceof List<?> l) return l;
        throw new IllegalStateException("Expected a JSON array for " + label);
    }

    /** A Log Analytics or az result that is either an array of rows or a single object. */
    static List<Map<?, ?>> rows(Object v, String label) {
        List<Map<?, ?>> out = new ArrayList<>();
        if (v instanceof Map<?, ?> m) { out.add(m); return out; }
        for (Object o : list(v, label)) out.add(obj(o, label));
        return out;
    }

    static String str(Map<?, ?> m, String key) {
        Object v = m.get(key);
        if (v == null) return null;
        String s = v instanceof Double d && d == Math.rint(d) ? String.valueOf(d.longValue()) : String.valueOf(v);
        return s.isBlank() ? null : s;
    }

    static Integer integer(Map<?, ?> m, String key) {
        Object v = m.get(key);
        if (v == null) return null;
        if (v instanceof Number n) return n.intValue();
        String s = String.valueOf(v).trim();
        if (s.isEmpty()) return null;
        try { return (int) Double.parseDouble(s); } catch (NumberFormatException e) { return null; }
    }

    static Boolean bool(Map<?, ?> m, String key) {
        Object v = m.get(key);
        if (v instanceof Boolean b) return b;
        if (v == null) return null;
        String s = String.valueOf(v).trim();
        if (s.equalsIgnoreCase("true")) return true;
        if (s.equalsIgnoreCase("false")) return false;
        return null;
    }

    // ---- writer ----

    static String write(Object value) {
        StringBuilder sb = new StringBuilder();
        write(sb, value, 0, true);
        sb.append('\n');
        return sb.toString();
    }

    static String compact(Object value) {
        StringBuilder sb = new StringBuilder();
        write(sb, value, 0, false);
        return sb.toString();
    }

    private static void write(StringBuilder sb, Object v, int indent, boolean pretty) {
        if (v == null) sb.append("null");
        else if (v instanceof String s) quote(sb, s);
        else if (v instanceof Boolean || v instanceof Integer || v instanceof Long) sb.append(v);
        else if (v instanceof Number n) {
            double d = n.doubleValue();
            sb.append(d == Math.rint(d) ? String.valueOf((long) d) : String.valueOf(d));
        } else if (v instanceof Map<?, ?> m) {
            if (m.isEmpty()) { sb.append("{}"); return; }
            sb.append('{');
            boolean first = true;
            for (Map.Entry<?, ?> e : m.entrySet()) {
                if (!first) sb.append(',');
                first = false;
                if (pretty) newline(sb, indent + 1);
                quote(sb, String.valueOf(e.getKey()));
                sb.append(pretty ? ": " : ":");
                write(sb, e.getValue(), indent + 1, pretty);
            }
            if (pretty) newline(sb, indent);
            sb.append('}');
        } else if (v instanceof Collection<?> c) {
            if (c.isEmpty()) { sb.append("[]"); return; }
            boolean scalars = c.stream().noneMatch(x -> x instanceof Map || x instanceof Collection);
            sb.append('[');
            boolean first = true;
            for (Object x : c) {
                if (!first) sb.append(pretty && scalars ? ", " : ",");
                first = false;
                if (pretty && !scalars) newline(sb, indent + 1);
                write(sb, x, indent + 1, pretty);
            }
            if (pretty && !scalars) newline(sb, indent);
            sb.append(']');
        } else quote(sb, String.valueOf(v));
    }

    private static void newline(StringBuilder sb, int indent) { sb.append('\n').append("  ".repeat(indent)); }

    private static void quote(StringBuilder sb, String s) {
        sb.append('"');
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> { if (c < 0x20) sb.append(String.format("\\u%04x", (int) c)); else sb.append(c); }
            }
        }
        sb.append('"');
    }
}
