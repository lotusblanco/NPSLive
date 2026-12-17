package com.npclife.social;

/**
 * Spatial communication channels with hard hearing radii (blocks).
 */
public enum ChatChannel {
    WHISPER(3.0),
    SAY(16.0);

    private final double maxRadiusBlocks;

    ChatChannel(double maxRadiusBlocks) {
        this.maxRadiusBlocks = maxRadiusBlocks;
    }

    public double maxRadiusBlocks() {
        return maxRadiusBlocks;
    }

    public boolean canHear(double distanceSquared) {
        return distanceSquared <= (maxRadiusBlocks * maxRadiusBlocks);
    }
}
