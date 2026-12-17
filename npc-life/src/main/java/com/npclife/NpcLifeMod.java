package com.npclife;

import com.npclife.command.NpcLifeSummonCommand;
import com.npclife.config.LlmConfig;
import com.npclife.config.LlmConfigLoader;
import com.npclife.economy.RecipePoolRegistry;
import com.npclife.entity.ModNpcEntities;
import com.npclife.llm.LlmGateway;
import com.npclife.needs.NeedsSyncPayload;
import com.npclife.needs.PlayerNeedsState;
import com.npclife.registry.NpcLifeItemGroups;
import com.npclife.social.RelationshipState;
import com.npclife.social.RelationshipSyncPayload;
import com.npclife.social.RelationshipToggleEnemyPayload;
import com.npclife.social.interaction.SocialNetworking;
import com.npclife.world.NpcLifeLifecycle;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;

/**
 * Main Fabric entrypoint for NPC Life (Minecraft 1.21.1, Java 21).
 */
public class NpcLifeMod implements ModInitializer {
    public static final String MOD_ID = "npclife";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static LlmConfig llmConfig;
    private static LlmGateway llmGateway;
    private static RecipePoolRegistry recipePoolRegistry;

    @Override
    public void onInitialize() {
        Path configDir = FabricLoader.getInstance().getConfigDir();
        llmConfig = LlmConfigLoader.loadOrCreate(configDir);
        llmGateway = new LlmGateway(llmConfig);
        recipePoolRegistry = RecipePoolRegistry.createDefaultCanonical();

        NpcLifeItemGroups.register();

        PayloadTypeRegistry.playS2C().register(NeedsSyncPayload.ID, NeedsSyncPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(RelationshipSyncPayload.ID, RelationshipSyncPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(RelationshipToggleEnemyPayload.ID, RelationshipToggleEnemyPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(RelationshipToggleEnemyPayload.ID, (payload, context) ->
                context.server().execute(() -> {
                    RelationshipState state = RelationshipState.get(context.server().getOverworld());
                    state.toggleEnemyByVictim(context.server(), RelationshipState.PLAYER_ACTOR_ID, payload.attackerId());
                }));

        SocialNetworking.register();

        PlayerNeedsState.registerEvents();
        RelationshipState.registerEvents();

        ModNpcEntities.registerAttributes();

        NpcLifeLifecycle.registerFabricEvents();

        NpcLifeSummonCommand.register();

        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            if (llmGateway != null) {
                llmGateway.close();
            }
        });

        LOGGER.info("NPC Life initialized (LLM enabled={}, provider={}).",
                llmConfig.isEnabled(), llmConfig.getProvider());
    }

    public static LlmConfig getLlmConfig() {
        return llmConfig;
    }

    public static LlmGateway getLlmGateway() {
        return llmGateway;
    }

    public static RecipePoolRegistry getRecipePoolRegistry() {
        return recipePoolRegistry;
    }
}
