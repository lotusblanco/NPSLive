package com.npclife.core;

/**
 * Tool quality tiers defined in Stage 4A (Э4А_5).
 */
public enum QualityTier {
    PRIMITIVE(0.65, 0.80),
    NORMAL(1.00, 1.00),
    QUALITY(1.50, 1.25);

    private final double durabilityMultiplier;
    private final double speedMultiplier;

    QualityTier(double durabilityMultiplier, double speedMultiplier) {
        this.durabilityMultiplier = durabilityMultiplier;
        this.speedMultiplier = speedMultiplier;
    }

    public int scaleDurability(int baseDurability) {
        return Math.max(1, (int) Math.round(baseDurability * durabilityMultiplier));
    }

    public double speedMultiplier() {
        return speedMultiplier;
    }
}
