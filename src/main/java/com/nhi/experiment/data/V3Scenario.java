package com.nhi.experiment.data;

import com.nhi.experiment.models.common.SignalCell;
import com.nhi.experiment.models.common.V3Signal;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/** One card-aligned scenario with its Arm 1 and Arm 2 signal vectors. */
public record V3Scenario(String scenarioId, String title, String expectedActionReport5,
                         Map<V3Arm, Map<V3Signal, SignalCell>> arms) {

    public V3Scenario {
        Objects.requireNonNull(scenarioId, "scenarioId");
        EnumMap<V3Arm, Map<V3Signal, SignalCell>> copy = new EnumMap<>(V3Arm.class);
        arms.forEach((arm, vector) -> copy.put(arm, Collections.unmodifiableMap(new EnumMap<>(vector))));
        arms = Collections.unmodifiableMap(copy);
    }

    public Map<V3Signal, SignalCell> vector(V3Arm arm) {
        Map<V3Signal, SignalCell> vector = arms.get(arm);
        if (vector == null) throw new IllegalArgumentException(scenarioId + " has no " + arm.key());
        return vector;
    }
}
