package com.nhi.experiment.threemodel;

import com.nhi.experiment.model3.V3Decision;

import java.util.Arrays;
import java.util.Objects;

/**
 * Model-neutral result for one scenario: low and high levels (0-4), decision, evidence-gap flag and
 * the rank key used for the priority queue. The rank key is compared lexicographically, every element
 * descending; the scenario id (ascending) is the final tie-break and is not part of the key.
 */
public record ModelOutcome(int low, int high, V3Decision decision, boolean evidenceGap, double[] rankKey) {

    public ModelOutcome {
        if (low < 0 || low > 4 || high < 0 || high > 4 || low > high)
            throw new IllegalArgumentException("levels must satisfy 0 <= low <= high <= 4; got " + low + ", " + high);
        Objects.requireNonNull(decision, "decision");
        rankKey = rankKey.clone();
    }

    public int width() { return high - low; }

    @Override public double[] rankKey() { return rankKey.clone(); }

    /** Compares rank keys only (no id): positive when this outcome ranks ahead (higher priority). */
    public int compareKey(ModelOutcome other) {
        for (int i = 0; i < Math.min(rankKey.length, other.rankKey.length); i++) {
            int c = Double.compare(rankKey[i], other.rankKey[i]);
            if (c != 0) return c;
        }
        return Integer.compare(rankKey.length, other.rankKey.length);
    }

    @Override public boolean equals(Object o) {
        return o instanceof ModelOutcome m && low == m.low && high == m.high && decision == m.decision
                && evidenceGap == m.evidenceGap && Arrays.equals(rankKey, m.rankKey);
    }

    @Override public int hashCode() { return Objects.hash(low, high, decision, evidenceGap, Arrays.hashCode(rankKey)); }

    @Override public String toString() {
        return "ModelOutcome[" + low + "-" + high + " " + decision + (evidenceGap ? " gap" : "") + " key=" + Arrays.toString(rankKey) + "]";
    }
}
