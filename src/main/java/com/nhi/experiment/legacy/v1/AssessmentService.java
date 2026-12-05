package com.nhi.experiment.legacy.v1;

import com.nhi.experiment.models.v2.engine.Evidence;
import com.nhi.experiment.models.v2.engine.EvidenceCompletenessEngine;

public class AssessmentService {

    private final RiskEngine riskEngine;
    private final EvidenceCompletenessEngine evidenceCompletenessEngine;
    private final DecisionEngine decisionEngine;

    public AssessmentService() {
        this.riskEngine = new RiskEngine();
        this.evidenceCompletenessEngine = new EvidenceCompletenessEngine();
        this.decisionEngine = new DecisionEngine();
    }

    public RiskAssessment assess(
            NhiIdentity nhi,
            Evidence evidence) {

        RiskAssessment assessment =
                riskEngine.calculate(
                        nhi.getNhiId(),
                        evidence
                );

        double confidence =
                evidenceCompletenessEngine.calculate(evidence);

        DecisionEngine.DecisionResult decision =
                decisionEngine.determineDecision(
                        assessment.getRiskScore(),
                        confidence
                );

        assessment.setConfidence(confidence);
        assessment.setDecision(decision.decision());
        assessment.setDecisionCategory(decision.category());

        return assessment;
    }
}