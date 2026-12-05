package com.nhi.experiment.models.v3;

import com.nhi.experiment.data.Report5SignalMerge;
import com.nhi.experiment.models.common.Level;
import com.nhi.experiment.models.common.SignalCell;
import com.nhi.experiment.models.common.V3Decision;
import com.nhi.experiment.models.common.V3Signal;
import com.nhi.experiment.models.report5.SignalDefinition;
import com.nhi.experiment.models.report5.SignalObservation;
import com.nhi.experiment.models.report5.SignalStatus;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/** Rule-level tests for SPEC_v3 sections 3–5 and 9, plus the Report 5 merge. */
class V3RiskModelTest {

    private static EnumMap<V3Signal, SignalCell> allAssumed() {
        EnumMap<V3Signal, SignalCell> v = new EnumMap<>(V3Signal.class);
        for (V3Signal s : V3Signal.values()) v.put(s, SignalCell.assumed());
        return v;
    }

    private static EnumMap<V3Signal, SignalCell> vector(Object... pairs) {
        EnumMap<V3Signal, SignalCell> v = allAssumed();
        for (int i = 0; i < pairs.length; i += 2) v.put((V3Signal) pairs[i], (SignalCell) pairs[i + 1]);
        return v;
    }

    @Test void impactIsCeilingAverageBoundedByConsequence() {
        V3RiskModel model = new V3RiskModel();
        // capability 4, consequence 1: ceil(5/2) = 3, bounded to 1 (R14)
        var v = vector(V3Signal.D4_1, SignalCell.supported(100), V3Signal.D6_1, SignalCell.supported(25));
        assertEquals(Level.LOW, model.assess(v).impactLow());
        assertEquals(Level.HIGH, new V3RiskModel(V3ModelConfig.defaults().withBoundByConsequence(false)).assess(v).impactLow());
    }

    @Test void damageFloorRaisesRiskToHighWhenImpactIsHigh() {
        var v = vector(V3Signal.D4_1, SignalCell.supported(75), V3Signal.D6_1, SignalCell.supported(75));
        V3Assessment a = new V3RiskModel().assess(v);
        assertEquals(Level.VERY_LOW, a.likelihoodLow());
        assertEquals(Level.HIGH, a.impactLow());
        assertEquals(Level.HIGH, a.riskLow());
        assertTrue(a.damageFloorApplied());
        assertEquals("Impact only/damage floor", a.driver());
        assertEquals("Review now, with a named owner: confirm the access is needed, scoped and monitored", a.actionText());
        V3Assessment off = new V3RiskModel(V3ModelConfig.defaults().withDamageFloor(false)).assess(v);
        assertEquals(Level.LOW, off.riskLow());
        assertFalse(off.damageFloorApplied());
    }

    @Test void d43CapAndActivityEscalation() {
        var gap = vector(V3Signal.D4_3, SignalCell.supported(100));
        assertEquals(Level.HIGH, new V3RiskModel().assess(gap).likelihoodLow());
        assertEquals(Level.MODERATE, new V3RiskModel(V3ModelConfig.defaults().withD43Cap(50)).assess(gap).likelihoodLow());
        assertEquals(Level.VERY_HIGH, new V3RiskModel(V3ModelConfig.defaults().withD43Cap(100)).assess(gap).likelihoodLow());

        assertEquals(Level.HIGH, new V3RiskModel().assess(vector(V3Signal.D3_2, SignalCell.supported(50))).likelihoodLow());
        assertEquals(Level.LOW, new V3RiskModel().assess(vector(V3Signal.D3_2, SignalCell.supported(25))).likelihoodLow());
        assertEquals("Activity", new V3RiskModel().assess(vector(V3Signal.D3_2, SignalCell.supported(25))).driver());
    }

    @Test void nistMatrixIsSelectable() {
        // likelihood Very high, impact Very low: tailored 2 (Moderate), NIST 0 (Very low)
        var v = vector(V3Signal.D5_1, SignalCell.supported(100), V3Signal.D4_1, SignalCell.supportedZero(),
                V3Signal.D6_1, SignalCell.supportedZero());
        assertEquals(Level.MODERATE, new V3RiskModel().assess(v).riskLow());
        assertEquals(Level.VERY_LOW, new V3RiskModel(V3ModelConfig.defaults().withNistMatrix()).assess(v).riskLow());
    }

    @Test void r11RaisesHighCapabilityWhenLikelihoodIsMaterial() {
        var v = vector(V3Signal.D1_1, SignalCell.supported(50), V3Signal.D6_1, SignalCell.supported(100));
        V3Assessment a = new V3RiskModel().assess(v);
        assertTrue(a.r11Applied());
        assertEquals(Level.MODERATE, a.impactLow());    // capability assumed 0: ceil((0+4)/2) = 2
        assertEquals(Level.VERY_HIGH, a.impactHigh());  // R11: high D4.1 = 100 -> ceil((4+4)/2) = 4
        assertTrue(a.evidenceGap());
        assertFalse(new V3RiskModel().assess(vector(V3Signal.D1_1, SignalCell.supported(25),
                V3Signal.D6_1, SignalCell.supported(100))).r11Applied());
    }

    @Test void missingAndPartialRangeProduceEvidenceGapAtLeastInvestigate() {
        var v = vector(V3Signal.D5_1, SignalCell.supported(25), V3Signal.D4_1, SignalCell.supported(25),
                V3Signal.D6_1, SignalCell.supported(25), V3Signal.D4_3, SignalCell.missing());
        V3Assessment a = new V3RiskModel().assess(v);
        assertEquals(Level.LOW, a.riskLow());
        assertEquals(Level.MODERATE, a.riskHigh());
        assertTrue(a.evidenceGap());
        assertEquals(V3Decision.INVESTIGATE, a.decision());

        var r = vector(V3Signal.D6_1, SignalCell.range(25, 100), V3Signal.D4_1, SignalCell.supported(100),
                V3Signal.D5_1, SignalCell.supported(75));
        V3Assessment ra = new V3RiskModel().assess(r);
        assertEquals(Level.LOW, ra.impactLow());        // R15: stated floor sets the low value
        assertEquals(Level.VERY_HIGH, ra.impactHigh());
        assertEquals("Investigate the missing fact: what the identity can reach", ra.actionText());
    }

    @Test void notApplicableIsExcludedNotUnknown() {
        var v = vector(V3Signal.D4_3, SignalCell.notApplicable(), V3Signal.D5_1, SignalCell.supported(25),
                V3Signal.D4_1, SignalCell.supported(25), V3Signal.D6_1, SignalCell.supported(25));
        V3Assessment a = new V3RiskModel().assess(v);
        assertFalse(a.evidenceGap());
        assertEquals(V3Decision.MONITOR_REMEDIATE, a.decision());
        assertEquals("Fix in the normal backlog", a.actionText());
    }

    @Test void report5MergeTakesHigherAndPropagatesMissing() {
        List<SignalObservation> r5 = new ArrayList<>();
        for (SignalDefinition d : SignalDefinition.values()) r5.add(SignalObservation.assumedNormal(d));
        r5.replaceAll(o -> switch (o.signal()) {
            case D1_2_VALIDITY_LIFESPAN_ROTATION_GAPS -> o.withStatus(SignalStatus.SCENARIO_SUPPORTED, 25.0, "");
            case D2_4_CERTIFICATE_CRYPTOGRAPHIC_LIFECYCLE_FAILURE -> o.withStatus(SignalStatus.SCENARIO_SUPPORTED, 75.0, "");
            case D3_2_API_SEQUENCE_METHOD_DEVIATIONS -> SignalObservation.notApplicable(o.signal(), "n/a");
            case D3_4_AI_AGENT_API_EXECUTION_TOOL_AUTHORITY_DEVIATION -> SignalObservation.missing(o.signal());
            case D3_3_NETWORK_LOCATION_GEOGRAPHIC_ANOMALIES -> SignalObservation.notApplicable(o.signal(), "n/a");
            default -> o;
        });
        Map<V3Signal, SignalCell> v3 = Report5SignalMerge.migrate(r5, SignalCell.assumed());
        assertEquals(17, v3.size());
        assertEquals(SignalCell.supported(75), v3.get(V3Signal.D1_2));
        assertEquals(SignalCell.missing(), v3.get(V3Signal.D3_2));
        assertEquals(SignalCell.notApplicable(), v3.get(V3Signal.D3_3));

        SignalObservation na1 = SignalObservation.notApplicable(SignalDefinition.D3_2_API_SEQUENCE_METHOD_DEVIATIONS, "n/a");
        SignalObservation na2 = SignalObservation.notApplicable(SignalDefinition.D3_4_AI_AGENT_API_EXECUTION_TOOL_AUTHORITY_DEVIATION, "n/a");
        assertEquals(SignalCell.notApplicable(), Report5SignalMerge.merge(na1, na2));
    }
}
