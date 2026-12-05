package com.nhi.experiment.data;

import com.nhi.experiment.models.common.Provenance;
import com.nhi.experiment.models.common.SignalCell;
import com.nhi.experiment.models.common.V3Signal;
import com.nhi.experiment.models.report5.SignalDefinition;
import com.nhi.experiment.models.report5.SignalObservation;
import com.nhi.experiment.models.report5.SignalStatus;

import java.util.*;

/**
 * Data migration from the Report 5 18-signal vector to v3 (SPEC_v3 section 2, "Merging"):
 * new D1.2 = higher of old D1.2 and D2.4; new D3.2 = higher of old D3.2 and D3.4.
 * If either source is Missing the merged signal is Missing; if both are N/A it is N/A.
 *
 * <p>D4.3 has no Report 5 source and must be supplied by the caller (Arm 1: A where need is
 * unstated; Arm 2: M). The shipped v3 dataset is already card-aligned and does not use this
 * class; it exists for migrating Report 5 inputs.
 */
public final class Report5SignalMerge {

    private Report5SignalMerge() { }

    public static Map<V3Signal, SignalCell> migrate(Collection<SignalObservation> report5, SignalCell d43) {
        Objects.requireNonNull(d43, "d43");
        EnumMap<SignalDefinition, SignalObservation> old = new EnumMap<>(SignalDefinition.class);
        for (SignalObservation o : report5) old.put(o.signal(), o);
        if (old.size() != SignalDefinition.values().length)
            throw new IllegalArgumentException("Report 5 vector must contain all 18 signals");

        EnumMap<V3Signal, SignalCell> v3 = new EnumMap<>(V3Signal.class);
        for (SignalDefinition def : SignalDefinition.values()) {
            switch (def) {
                case D2_4_CERTIFICATE_CRYPTOGRAPHIC_LIFECYCLE_FAILURE,
                     D3_4_AI_AGENT_API_EXECUTION_TOOL_AUTHORITY_DEVIATION -> { }
                case D1_2_VALIDITY_LIFESPAN_ROTATION_GAPS -> v3.put(V3Signal.D1_2,
                        merge(old.get(def), old.get(SignalDefinition.D2_4_CERTIFICATE_CRYPTOGRAPHIC_LIFECYCLE_FAILURE)));
                case D3_2_API_SEQUENCE_METHOD_DEVIATIONS -> v3.put(V3Signal.D3_2,
                        merge(old.get(def), old.get(SignalDefinition.D3_4_AI_AGENT_API_EXECUTION_TOOL_AUTHORITY_DEVIATION)));
                default -> v3.put(V3Signal.fromId(def.id()), toCell(old.get(def)));
            }
        }
        v3.put(V3Signal.D4_3, d43);
        return v3;
    }

    /**
     * Merge two Report 5 observations. Missing wins, then N/A only if both are N/A; otherwise the
     * higher value is taken. On equal values a supported code is kept over A (assumption: the
     * SPEC does not say which provenance a tie carries).
     */
    public static SignalCell merge(SignalObservation a, SignalObservation b) {
        SignalCell ca = toCell(a), cb = toCell(b);
        if (ca.provenance() == Provenance.M || cb.provenance() == Provenance.M) return SignalCell.missing();
        if (!ca.isApplicable()) return cb;
        if (!cb.isApplicable()) return ca;
        if (ca.value() != cb.value()) return ca.value() > cb.value() ? ca : cb;
        return ca.provenance().isEvidenced() ? ca : cb;
    }

    static SignalCell toCell(SignalObservation o) {
        SignalStatus status = o.status();
        return switch (status) {
            case SCENARIO_SUPPORTED -> o.score() == 0.0 ? SignalCell.supportedZero() : SignalCell.supported(o.score().intValue());
            case ASSUMED_NORMAL -> SignalCell.assumed();
            case MISSING -> SignalCell.missing();
            case NOT_APPLICABLE -> SignalCell.notApplicable();
            default -> throw new IllegalArgumentException("No v3 provenance mapping defined for Report 5 status " + status
                    + " (" + o.signal().id() + ")");
        };
    }
}
