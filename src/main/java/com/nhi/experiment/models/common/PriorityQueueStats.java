package com.nhi.experiment.models.common;

import java.util.*;

/**
 * Priority queue helpers (analysis plan 11.3): positions under the model's rank key with the scenario
 * id ascending as the final tie-break, top-k membership, and Kendall tau-b between two queues.
 * Tau-b is computed on the rank keys only (the id tie-break is excluded), so tied keys stay tied
 * (baselines.md "Ties are kept as ties for rank-correlation statistics").
 */
public final class PriorityQueueStats {

    public static final int TOP_K = 10;

    private PriorityQueueStats() { }

    /** 1-based positions; ahead = higher key, then lower id. */
    public static Map<String, Integer> positions(Map<String, ModelOutcome> outcomes) {
        List<String> ids = new ArrayList<>(outcomes.keySet());
        ids.sort((a, b) -> {
            int c = outcomes.get(b).compareKey(outcomes.get(a));
            return c != 0 ? c : a.compareTo(b);
        });
        Map<String, Integer> pos = new HashMap<>();
        for (int i = 0; i < ids.size(); i++) pos.put(ids.get(i), i + 1);
        return pos;
    }

    public static Set<String> top(Map<String, Integer> positions, int k) {
        Set<String> top = new TreeSet<>();
        positions.forEach((id, p) -> { if (p <= k) top.add(id); });
        return top;
    }

    /** Kendall tau-b over the common ids; NaN when either queue is fully tied. */
    public static double tauB(Map<String, ModelOutcome> a, Map<String, ModelOutcome> b) {
        List<String> ids = new ArrayList<>(a.keySet());
        ids.retainAll(b.keySet());
        Collections.sort(ids);
        long concordant = 0, discordant = 0, tiedA = 0, tiedB = 0, pairs = 0;
        for (int i = 0; i < ids.size(); i++) {
            for (int j = i + 1; j < ids.size(); j++) {
                int sa = Integer.signum(a.get(ids.get(i)).compareKey(a.get(ids.get(j))));
                int sb = Integer.signum(b.get(ids.get(i)).compareKey(b.get(ids.get(j))));
                pairs++;
                if (sa == 0) tiedA++;
                if (sb == 0) tiedB++;
                if (sa != 0 && sb != 0) {
                    if (sa == sb) concordant++; else discordant++;
                }
            }
        }
        double denom = Math.sqrt((double) (pairs - tiedA) * (pairs - tiedB));
        return denom == 0 ? Double.NaN : (concordant - discordant) / denom;
    }
}
