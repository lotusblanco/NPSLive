package com.npclife.command;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.npclife.NpcLifeMod;
import com.npclife.core.NpcCharacterId;
import com.npclife.entity.NpcEntity;
import com.npclife.world.SettlementState;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

import java.util.Locale;
import java.util.concurrent.CompletableFuture;

/**
 * Команды /npclife summon <character_id>, /npclife spawn_all и /npclife list.
 */
public final class NpcLifeSummonCommand {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            NpcLifeMod.LOGGER.info("Registering /npclife commands...");
            dispatcher.register(CommandManager.literal("npclife")
                    .then(CommandManager.literal("summon")
                            .then(CommandManager.argument("character_id", StringArgumentType.string())
                                    .suggests((context, builder) -> suggestCharacterIds(builder))
                                    .executes(NpcLifeSummonCommand::executeSummon))
                            .executes(NpcLifeSummonCommand::executeSummonDefault))
                    .then(CommandManager.literal("spawn_all")
                            .executes(NpcLifeSummonCommand::executeSpawnAll))
                    .then(CommandManager.literal("list")
                            .executes(NpcLifeSummonCommand::executeList))
                    .executes(ctx -> {
                        ctx.getSource().sendFeedback(() -> Text.literal(
                                "Использование: /npclife summon <character_id> | /npclife spawn_all | /npclife list"), false);
                        return 1;
                    }));
            NpcLifeMod.LOGGER.info("/npclife commands registered successfully.");
        });
    }

    private static CompletableFuture<Suggestions> suggestCharacterIds(SuggestionsBuilder builder) {
        for (NpcCharacterId id : NpcCharacterId.values()) {
            builder.suggest(id.name().toLowerCase(Locale.ROOT));
        }
        return builder.buildFuture();
    }

    private static int executeSummon(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        ServerCommandSource source = ctx.getSource();
        String charId = StringArgumentType.getString(ctx, "character_id");
        return summonNpc(source, charId);
    }

    private static int executeSummonDefault(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        ServerCommandSource source = ctx.getSource();
        return summonNpc(source, NpcCharacterId.KWAME.name());
    }

    private static int executeSpawnAll(CommandContext<ServerCommandSource> ctx) {
        ServerCommandSource source = ctx.getSource();
        ServerPlayerEntity player = source.getPlayer();
        if (player == null) {
            source.sendFeedback(() -> Text.literal("Команда доступна только игрокам"), false);
            return 0;
        }
        ServerWorld world = player.getServerWorld();
        BlockPos origin = player.getBlockPos();

        int spawned = SettlementState.spawnMissingResidents(world, origin);
        SettlementState state = SettlementState.get(world);
        source.sendFeedback(() -> Text.literal(
                "Доспавнено NPC: " + spawned + " (центральный чанк: "
                        + state.getCenterChunkX() + ", " + state.getCenterChunkZ() + ")"), true);
        return 1;
    }

    private static int executeList(CommandContext<ServerCommandSource> ctx) {
        ServerCommandSource source = ctx.getSource();
        StringBuilder sb = new StringBuilder("Доступные персонажи: ");
        NpcCharacterId[] ids = NpcCharacterId.values();
        for (int i = 0; i < ids.length; i++) {
            if (i > 0) sb.append(", ");
            sb.append(ids[i].name().toLowerCase(Locale.ROOT));
        }
        source.sendFeedback(() -> Text.literal(sb.toString()), false);
        return 1;
    }

    private static int summonNpc(ServerCommandSource source, String charId) {
        NpcCharacterId characterId;
        try {
            characterId = NpcCharacterId.valueOf(charId.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            source.sendFeedback(() -> Text.literal(
                    "Неизвестный персонаж: " + charId + ". Доступные: kwame, chirre, kofi, sefur, jabari, taye, adewale, abarak, elizabeth"), false);
            return 0;
        }

        ServerPlayerEntity player = source.getPlayer();
        if (player == null) {
            source.sendFeedback(() -> Text.literal("Команда доступна только игрокам"), false);
            return 0;
        }

        ServerWorld world = player.getServerWorld();
        BlockPos pos = player.getBlockPos().add(2, 0, 2);
        NpcEntity.spawn(world, characterId, pos);

        source.sendFeedback(() -> Text.literal(
                "Призван NPC: " + characterId.displayNameRu() + " (" + characterId.profession().displayNameRu() + ")"), true);
        return 1;
    }

    private NpcLifeSummonCommand() {
    }
}