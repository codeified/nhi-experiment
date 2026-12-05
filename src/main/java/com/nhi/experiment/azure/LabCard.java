package com.nhi.experiment.azure;

import com.nhi.experiment.models.common.V3Signal;

import java.util.*;

/**
 * One lab card (L01-L10, from NHI01-NHI10). Lab cards are never mixed with S01-S30 or the gap cards (protocol
 * section 10). {@code modelReady} is true only if every cell is scored (or M/NA), i.e. the card could be read by the
 * scenario loader.
 */
public record LabCard(String cardId, String researchId, String declaredType, String telemetryKind, String typeUsed,
                      String kindSource, Map<V3Signal, LabCell> cells, List<String> findings) {

    public LabCard {
        if (!cardId.matches("L(0[1-9]|10)")) throw new IllegalArgumentException("Lab card IDs are L01-L10: " + cardId);
        EnumMap<V3Signal, LabCell> copy = new EnumMap<>(V3Signal.class);
        copy.putAll(cells);
        if (copy.size() != V3Signal.values().length) throw new IllegalArgumentException(cardId + " needs all 17 signals");
        cells = Collections.unmodifiableMap(copy);
        findings = List.copyOf(findings);
    }

    public static String cardIdOf(String researchId) { return "L" + researchId.substring(3); }

    public boolean modelReady() { return cells.values().stream().allMatch(LabCell::scored); }
}
