package com.nhi.experiment.ui;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Verification of the Java port of graph definitions a-e: computed from the recorded coverage-completion outputs, every
 * file equals the file written by make_pattern_tables.py in results/2026-11-14-pattern-tables-and-graphs byte for byte.
 */
class GraphDataPortTest {

    static final Path COV = Path.of("results/2026-11-13-coverage-completion/java/output");
    static final Path GRAPHS = Path.of("results/2026-11-14-pattern-tables-and-graphs/graph_data");

    @Test
    void portReproducesPatternTablesGraphDataByteForByte() throws Exception {
        assumeTrue(Files.isDirectory(COV) && Files.isDirectory(GRAPHS), "recorded result folders not present");
        List<GraphData.Graph> graphs = GraphData.compute(COV);
        assertEquals(GraphData.FILES.size(), graphs.size());
        for (GraphData.Graph g : graphs) {
            String expected = Files.readString(GRAPHS.resolve(g.file()), StandardCharsets.UTF_8);
            assertEquals(expected, g.csv(), g.file());
        }
    }

    @Test
    void pythonFloatFormatting() {
        assertEquals("0.0", Csv.pyFloat(0.0));
        assertEquals("1.0", Csv.pyFloat(1.0));
        assertEquals("0.1977", Csv.pyFloat(34.0 / 172));
        assertEquals("0.3333", Csv.pyFloat(1.0 / 3));
        assertEquals("0.25", Csv.pyFloat(0.25));
        assertEquals("4.0988", Csv.pyFloat(705.0 / 172));
        assertEquals("0.0001", Csv.pyFloat(0.0001));
        assertEquals("\"a,b\"", Csv.pyField("a,b"));
        assertEquals("\"say \"\"x\"\"\"", Csv.pyField("say \"x\""));
    }

    @Test
    void csvParserHandlesQuotesAndCrlf() {
        Csv.Table t = Csv.parse("a,b,c\r\n\"x,1\",\"he said \"\"hi\"\"\",\r\n2,,3\r\n");
        assertEquals(List.of("a", "b", "c"), t.header());
        assertEquals(List.of("x,1", "he said \"hi\"", ""), t.rows().get(0));
        assertEquals(List.of("2", "", "3"), t.rows().get(1));
    }
}
