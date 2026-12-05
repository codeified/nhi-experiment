package com.nhi.experiment.azure;

import com.nhi.experiment.data.V3Arm;
import com.nhi.experiment.data.V3Scenario;
import com.nhi.experiment.models.common.SignalCell;
import com.nhi.experiment.models.common.V3Signal;
import com.nhi.experiment.models.report5.SignalDefinition;
import com.nhi.experiment.models.report5.SignalObservation;
import com.nhi.experiment.models.report5.SignalStatus;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/** Verification of the post-export reverse mapping v3 to Report 5 (ruling 2026-11-27, v2 (reference) on the lab, option 2). */
class LabReport5RunnerTest {

    private static Map<V3Signal, SignalCell> vec(SignalCell def) {
        EnumMap<V3Signal, SignalCell> m = new EnumMap<>(V3Signal.class);
        for (V3Signal s : V3Signal.values()) m.put(s, def);
        return m;
    }

    private static Map<SignalDefinition, SignalObservation> by(List<SignalObservation> l) {
        EnumMap<SignalDefinition, SignalObservation> m = new EnumMap<>(SignalDefinition.class);
        l.forEach(o -> m.put(o.signal(), o));
        return m;
    }

    @Test void d12GoesToD12AndD24AndD32ToD32AndD34AndD43IsAbsent() {
        Map<V3Signal, SignalCell> v = vec(SignalCell.supportedZero());
        v.put(V3Signal.D1_2, SignalCell.supported(75));
        v.put(V3Signal.D3_2, SignalCell.missing());
        v.put(V3Signal.D4_3, SignalCell.supported(100));
        List<SignalObservation> out = LabReport5Runner.reverseMap(v);
        assertEquals(18, out.size());
        Map<SignalDefinition, SignalObservation> m = by(out);
        for (SignalDefinition d : List.of(SignalDefinition.D1_2_VALIDITY_LIFESPAN_ROTATION_GAPS, SignalDefinition.D2_4_CERTIFICATE_CRYPTOGRAPHIC_LIFECYCLE_FAILURE)) {
            assertEquals(75.0, m.get(d).score());
            assertEquals(SignalStatus.SCENARIO_SUPPORTED, m.get(d).status());
            assertEquals("S", m.get(d).provenance());
        }
        for (SignalDefinition d : List.of(SignalDefinition.D3_2_API_SEQUENCE_METHOD_DEVIATIONS, SignalDefinition.D3_4_AI_AGENT_API_EXECUTION_TOOL_AUTHORITY_DEVIATION)) {
            assertEquals(SignalStatus.MISSING, m.get(d).status());
            assertNull(m.get(d).score());
        }
        // D4.3 (100 here) reaches no Report 5 signal: every other signal is its zero or its own value
        assertTrue(out.stream().noneMatch(o -> o.score() != null && o.score() == 100.0));
        assertTrue(LabReport5Runner.mappingTable().contains("D4.3,dropped"));
    }

    @Test void otherSignalsMapOneToOneAndStatusesFollowTheDocumentedMigration() {
        Map<V3Signal, SignalCell> v = vec(SignalCell.assumed());
        v.put(V3Signal.D6_1, SignalCell.supported(50));
        v.put(V3Signal.D5_2, SignalCell.supportedZero());
        v.put(V3Signal.D2_3, SignalCell.notApplicable());
        Map<SignalDefinition, SignalObservation> m = by(LabReport5Runner.reverseMap(v));
        assertEquals(50.0, m.get(SignalDefinition.D6_1_TARGET_SYSTEM_CRITICALITY_DEPENDENCY_BREADTH).score());
        assertEquals(SignalStatus.SCENARIO_SUPPORTED, m.get(SignalDefinition.D5_2_CODE_LOGS_ASSET_DISCOVERY_LEAKS).status());
        assertEquals(0.0, m.get(SignalDefinition.D5_2_CODE_LOGS_ASSET_DISCOVERY_LEAKS).score());
        assertEquals(SignalStatus.NOT_APPLICABLE, m.get(SignalDefinition.D2_3_OPERATIONAL_INACTIVITY_DORMANCY).status());
        assertEquals(SignalStatus.ASSUMED_NORMAL, m.get(SignalDefinition.D1_1_CRYPTOGRAPHIC_MECHANISM_STRENGTH).status());
    }

    @Test void aPartialRangeBecomesDegradedWithTheLowEndAsNominalAndTheIntervalPassedOn() {
        Map<V3Signal, SignalCell> v = vec(SignalCell.assumed());
        v.put(V3Signal.D1_1, SignalCell.range(50, 100));
        v.put(V3Signal.D4_3, SignalCell.range(25, 100));
        LabReport5Runner.Mapped mp = LabReport5Runner.map(v);
        Map<SignalDefinition, SignalObservation> m = by(mp.observations());
        SignalObservation o = m.get(SignalDefinition.D1_1_CRYPTOGRAPHIC_MECHANISM_STRENGTH);
        assertEquals(SignalStatus.DEGRADED, o.status());
        assertEquals(50.0, o.score());
        assertEquals(new com.nhi.experiment.models.report5.SignalScoreRange(50, 100), mp.ranges().get(o.signal()));
        assertEquals(1, mp.ranges().size()); // D4.3 dropped, no interval
        var r = new com.nhi.experiment.models.report5.RevisedRiskCalculator().calculate(mp.observations(), mp.ranges());
        assertFalse(r.complete());
        assertEquals(50, r.dimensionMin().get(com.nhi.experiment.models.report5.ParentDimension.D1_AUTHENTICATION_CREDENTIAL));
        assertEquals(100, r.dimensionMax().get(com.nhi.experiment.models.report5.ParentDimension.D1_AUTHENTICATION_CREDENTIAL));
    }

    @Test void oneMissingCellMakesTheCardUnresolvedAndCompleteCardsGetACategory() {
        Map<V3Signal, SignalCell> v = vec(SignalCell.supportedZero());
        var calc = new com.nhi.experiment.models.report5.RevisedRiskCalculator();
        var done = calc.calculate(LabReport5Runner.reverseMap(v));
        assertTrue(done.complete());
        assertEquals("LOW", done.matrixCategory());
        v.put(V3Signal.D3_2, SignalCell.missing());
        var gap = calc.calculate(LabReport5Runner.reverseMap(v));
        assertFalse(gap.complete());
        assertEquals("UNRESOLVED", gap.matrixCategory());
        assertEquals(Set.of(SignalDefinition.D3_2_API_SEQUENCE_METHOD_DEVIATIONS, SignalDefinition.D3_4_AI_AGENT_API_EXECUTION_TOOL_AUTHORITY_DEVIATION), gap.uncertainSignals());
    }
}
