package com.npclife.client;

import com.npclife.social.RelationshipEntry;

import java.util.HashMap;
import java.util.Map;

/**
 * Клиентский кэш отношений для экрана на клавишу P.
 */
public final class ClientRelationshipState {
    private static final Map<String, RelationshipEntry> ENTRIES = new HashMap<>();

    private ClientRelationshipState() {
    }

    public static void update(Map<String, RelationshipEntry> fresh) {
        ENTRIES.clear();
        if (fresh != null) {
            ENTRIES.putAll(fresh);
        }
    }

    public static RelationshipEntry get(String fromId, String toId) {
        return ENTRIES.getOrDefault(fromId + "->" + toId, new RelationshipEntry());
    }
}
