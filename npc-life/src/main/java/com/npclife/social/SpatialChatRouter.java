package com.npclife.social;

import java.util.ArrayList;
import java.util.List;

/**
 * Pure distance-based chat router ensuring NPCs only hear and remember speech
 * emitted within the active channel radius (/whisper = 3 blocks, /say = 16 blocks).
 */
public final class SpatialChatRouter {
    public record ListenerPosition(String id, double x, double y, double z) {
    }

    private SpatialChatRouter() {
    }

    public static List<String> resolveReceivers(
            ChatChannel channel,
            double speakerX,
            double speakerY,
            double speakerZ,
            List<ListenerPosition> candidates
    ) {
        List<String> receivers = new ArrayList<>();
        for (ListenerPosition candidate : candidates) {
            double dx = candidate.x() - speakerX;
            double dy = candidate.y() - speakerY;
            double dz = candidate.z() - speakerZ;
            double distSq = (dx * dx) + (dy * dy) + (dz * dz);
            if (channel.canHear(distSq)) {
                receivers.add(candidate.id());
            }
        }
        return receivers;
    }
}
