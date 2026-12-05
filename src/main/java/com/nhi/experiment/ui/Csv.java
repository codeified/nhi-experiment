package com.nhi.experiment.ui;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/** Minimal CSV reading (RFC 4180 quoting) and a writer that reproduces Python's csv module output (tooling only). */
final class Csv {

    private Csv() { }

    /** A parsed CSV file: header plus rows (all values as strings). */
    record Table(List<String> header, List<List<String>> rows) {
        int col(String name) {
            int i = header.indexOf(name);
            if (i < 0) throw new IllegalArgumentException("no column " + name + " in " + header);
            return i;
        }

        boolean has(String name) { return header.contains(name); }

        String get(List<String> row, String name) { return row.get(col(name)); }
    }

    static Table read(Path path) {
        try {
            return parse(Files.readString(path, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("cannot read " + path, e);
        }
    }

    static Table parse(String text) {
        List<List<String>> all = new ArrayList<>();
        List<String> row = new ArrayList<>();
        StringBuilder f = new StringBuilder();
        boolean quoted = false, any = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (quoted) {
                if (c == '"') {
                    if (i + 1 < text.length() && text.charAt(i + 1) == '"') { f.append('"'); i++; }
                    else quoted = false;
                } else f.append(c);
                continue;
            }
            switch (c) {
                case '"' -> { quoted = true; any = true; }
                case ',' -> { row.add(f.toString()); f.setLength(0); any = true; }
                case '\r' -> { }
                case '\n' -> {
                    row.add(f.toString());
                    f.setLength(0);
                    all.add(row);
                    row = new ArrayList<>();
                    any = false;
                }
                default -> { f.append(c); any = true; }
            }
        }
        if (any || f.length() > 0) { row.add(f.toString()); all.add(row); }
        if (all.isEmpty()) return new Table(List.of(), List.of());
        return new Table(List.copyOf(all.getFirst()), all.subList(1, all.size()));
    }

    // ------------------------------------------------------------------ Python csv.writer compatible output

    /** Python {@code str(round(x, 4))} for a float. */
    static String pyFloat(double x) {
        if (Double.isNaN(x) || Double.isInfinite(x)) throw new IllegalArgumentException("not finite: " + x);
        double r = new BigDecimal(x).setScale(4, RoundingMode.HALF_EVEN).doubleValue();
        if (r == 0) return (1 / r < 0) ? "-0.0" : "0.0";
        if (r == Math.rint(r) && Math.abs(r) < 1e16) return Long.toString((long) r) + ".0";
        String s = Double.toString(r);
        if (s.contains("E")) s = new BigDecimal(s).stripTrailingZeros().toPlainString(); // after round(x, 4): 0.0001 .. 0.0009
        return s;
    }

    /** One value as Python's writer would print it after the pattern-tables script's conversion. */
    static String pyValue(Object v) {
        if (v == null) return "";
        if (v instanceof Double d) return pyFloat(d);
        return String.valueOf(v);
    }

    /** QUOTE_MINIMAL with the default dialect (delimiter ',', quotechar '"', lineterminator CRLF). */
    static String pyField(String s) {
        if (s.indexOf(',') >= 0 || s.indexOf('"') >= 0 || s.indexOf('\r') >= 0 || s.indexOf('\n') >= 0)
            return "\"" + s.replace("\"", "\"\"") + "\"";
        return s;
    }

    static String pyCsv(List<String> header, List<List<Object>> rows) {
        StringBuilder sb = new StringBuilder();
        appendLine(sb, new ArrayList<>(header));
        for (List<Object> r : rows) appendLine(sb, r);
        return sb.toString();
    }

    private static void appendLine(StringBuilder sb, List<?> fields) {
        StringJoiner j = new StringJoiner(",");
        for (Object o : fields) j.add(pyField(pyValue(o)));
        sb.append(j).append("\r\n");
    }

    /** A table rendered for the browser: header plus string rows. */
    static Map<String, Object> json(String name, List<String> header, List<List<String>> rows) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("name", name);
        m.put("header", header);
        m.put("rows", rows);
        return m;
    }
}
