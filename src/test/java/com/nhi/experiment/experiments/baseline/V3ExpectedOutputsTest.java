package com.nhi.experiment.experiments.baseline;

import com.nhi.experiment.data.V3Arm;
import com.nhi.experiment.data.V3DatasetLoader;
import com.nhi.experiment.data.V3Scenario;
import com.nhi.experiment.models.v3.V3Assessment;
import com.nhi.experiment.models.v3.V3RiskModel;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.*;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Asserts the Java v3 model reproduces docs/nhi-v3-reference/data/expected_outputs.json for all
 * 30 scenarios in both arms (likelihood, inherent impact, risk range, decision, evidence gap,
 * damage floor and driver).
 */
class V3ExpectedOutputsTest {

    private static final V3RiskModel MODEL = new V3RiskModel();
    private static final Map<String, V3Scenario> SCENARIOS = new LinkedHashMap<>();
    static {
        for (V3Scenario s : new V3DatasetLoader().loadDefault()) SCENARIOS.put(s.scenarioId(), s);
    }

    static Stream<Arguments> cases() {
        Map<?, ?> expected = (Map<?, ?>) ((Map<?, ?>) V3DatasetLoader.readJson(
                V3DatasetLoader.REFERENCE_DATA_DIR.resolve("expected_outputs.json"))).get("scenarios");
        assertEquals(30, expected.size(), "expected_outputs.json scenario count");
        List<Arguments> cases = new ArrayList<>();
        for (Map.Entry<?, ?> e : expected.entrySet()) {
            for (V3Arm arm : V3Arm.values()) {
                cases.add(Arguments.of(e.getKey(), arm, ((Map<?, ?>) e.getValue()).get(arm.key())));
            }
        }
        assertEquals(60, cases.size());
        return cases.stream();
    }

    @ParameterizedTest(name = "{0} {1}")
    @MethodSource("cases")
    void matchesReference(String scenarioId, V3Arm arm, Map<?, ?> expected) {
        V3Scenario scenario = SCENARIOS.get(scenarioId);
        assertNotNull(scenario, scenarioId);
        V3Assessment a = MODEL.assess(scenario.vector(arm));
        assertAll(
                () -> assertEquals(expected.get("likelihood"), List.of(a.likelihoodLow().label(), a.likelihoodHigh().label()), "likelihood"),
                () -> assertEquals(expected.get("inherent_impact"), List.of(a.impactLow().label(), a.impactHigh().label()), "inherent_impact"),
                () -> assertEquals(expected.get("risk"), List.of(a.riskLow().label(), a.riskHigh().label()), "risk"),
                () -> assertEquals(expected.get("decision"), a.decision().name(), "decision"),
                () -> assertEquals(expected.get("evidence_gap"), a.evidenceGap(), "evidence_gap"),
                () -> assertEquals(expected.get("damage_floor_applied"), a.damageFloorApplied(), "damage_floor_applied"),
                () -> assertEquals(expected.get("driver"), a.driver(), "driver"));
    }
}
