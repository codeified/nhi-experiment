package com.nhi.experiment.models.v2.engine;

public enum EvidenceQuality {

    COMPLETE(1.0),
    PARTIAL(0.5),
    MISSING(0.0);

    private final double weight;

    EvidenceQuality(double weight) {
        this.weight = weight;
    }

    public double getWeight() {
        return weight;
    }
}