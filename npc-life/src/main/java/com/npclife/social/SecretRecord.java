package com.npclife.social;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Eight-field secret representation (Psychology & Secrets spec §7).
 * Information never spreads globally without an explicit social transfer event.
 */
public final class SecretRecord {
    private final UUID secretId;
    private final String ownerId;
    private final String content;
    private final Set<String> knownBy = new HashSet<>();
    private final String sourceId;
    private final double confidentiality;
    private final double trustRequired;
    private final double reliability;

    public SecretRecord(
            String ownerId,
            String content,
            String sourceId,
            double confidentiality,
            double trustRequired,
            double reliability
    ) {
        this.secretId = UUID.randomUUID();
        this.ownerId = ownerId;
        this.content = content;
        this.sourceId = sourceId;
        this.confidentiality = clamp01(confidentiality);
        this.trustRequired = clamp01(trustRequired);
        this.reliability = clamp01(reliability);
        this.knownBy.add(ownerId);
    }

    public UUID secretId() {
        return secretId;
    }

    public String ownerId() {
        return ownerId;
    }

    public String content() {
        return content;
    }

    public Set<String> knownBy() {
        return Set.copyOf(knownBy);
    }

    public String sourceId() {
        return sourceId;
    }

    public double confidentiality() {
        return confidentiality;
    }

    public double trustRequired() {
        return trustRequired;
    }

    public double reliability() {
        return reliability;
    }

    public double spreadRatio(int totalResidents) {
        if (totalResidents <= 0) return 0.0;
        return Math.min(1.0, (double) knownBy.size() / totalResidents);
    }

    public void revealTo(String npcOrPlayerId) {
        knownBy.add(npcOrPlayerId);
    }

    public boolean isKnownBy(String npcOrPlayerId) {
        return knownBy.contains(npcOrPlayerId);
    }

    private static double clamp01(double value) {
        return Math.max(0.0, Math.min(1.0, value));
    }
}
