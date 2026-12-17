package com.npclife.social.interaction;

import com.npclife.entity.NpcEntity;
import com.npclife.social.RelationshipEntry;
import com.npclife.social.RelationshipState;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/**
 * Реакция на удар: когда игрок или NPC получает урон от другого участника (игрок/NPC),
 * жертва выбирает: 1. Обидеться (+1 к шкале враждебности) или 2. Дать сдачи (ответный удар).
 * Игрок выбирает в окне; NPC выбирает серверная заглушка {@link SocialDecision}.
 */
public final class HitReactionService {
    static final int PROMPT_TIMEOUT_TICKS = 200; // 10 секунд
    static final double RETALIATE_REACH = 6.0D;

    private record Pending(UUID id, UUID attacker, int expireTick) {
    }

    private static final Map<UUID, Pending> PENDING_BY_VICTIM = new HashMap<>();
    private static final Random RANDOM = new Random();
    /** Защита от рекурсии: ответный удар не должен сам порождать новое меню реакции. */
    private static boolean retaliating;

    private HitReactionService() {
    }

    /** Подписывается на Fabric AFTER_DAMAGE (вызывается из SocialNetworking). */
    public static void onAfterDamage(LivingEntity victim, DamageSource source, float baseDamage,
                                     float damageTaken, boolean blocked) {
        if (retaliating || blocked || damageTaken <= 0.0F || victim.getWorld().isClient) {
            return;
        }
        Entity attackerEntity = source.getAttacker();
        if (!(attackerEntity instanceof LivingEntity attacker) || attacker == victim || !isParticipant(attacker)) {
            return;
        }
        if (victim instanceof ServerPlayerEntity player) {
            promptPlayer(player, attacker);
        } else if (victim instanceof NpcEntity npc) {
            reactForNpc(npc, attacker);
        }
    }

    private static boolean isParticipant(Entity e) {
        return e instanceof ServerPlayerEntity || e instanceof NpcEntity;
    }

    // ---------------------------------------------------------------- игрок-жертва

    private static void promptPlayer(ServerPlayerEntity victim, LivingEntity attacker) {
        int now = victim.server.getTicks();
        Pending existing = PENDING_BY_VICTIM.get(victim.getUuid());
        if (existing != null && now < existing.expireTick) {
            return; // окно уже открыто — не спамим при серии ударов
        }
        UUID id = UUID.randomUUID();
        PENDING_BY_VICTIM.put(victim.getUuid(), new Pending(id, attacker.getUuid(), now + PROMPT_TIMEOUT_TICKS));
        ServerPlayNetworking.send(victim, new HitReactionPromptPayload(id, nameOf(attacker)));
    }

    public static void handleChoice(ServerPlayerEntity victim, HitReactionChoicePayload payload) {
        Pending pending = PENDING_BY_VICTIM.get(victim.getUuid());
        if (pending == null || !pending.id.equals(payload.reactionId())) {
            return; // нет такого окна (или устарело)
        }
        PENDING_BY_VICTIM.remove(victim.getUuid());
        if (victim.server.getTicks() > pending.expireTick) {
            return;
        }
        Entity attacker = victim.getServerWorld().getEntity(pending.attacker);
        if (!(attacker instanceof LivingEntity livingAttacker) || !attacker.isAlive()) {
            victim.sendMessage(Text.literal("Обидчик уже недоступен."), true);
            return;
        }
        if (payload.retaliate()) {
            retaliate(victim, livingAttacker);
            victim.sendMessage(Text.literal("Вы дали сдачи: " + nameOf(livingAttacker)), true);
        } else {
            sulk(victim, livingAttacker);
        }
    }

    // ---------------------------------------------------------------- NPC-жертва

    private static void reactForNpc(NpcEntity npc, LivingEntity attacker) {
        if (!(npc.getWorld() instanceof ServerWorld world)) {
            return;
        }
        RelationshipState rel = RelationshipState.get(world);
        String npcId = npc.getCharacterId().name();
        String attackerId = RelationshipState.actorIdOf(attacker);
        boolean enemy = attackerId != null && rel.isEnemyBetween(npcId, attackerId);
        boolean friend = attackerId != null && rel.getOrCreate(npcId, attackerId).isFriend();
        boolean close = attackerId != null && rel.isCloseBetween(npcId, attackerId);

        boolean retaliate = SocialDecision.npcShouldRetaliate(enemy, friend, close, RANDOM);
        npc.getMemoryLog().recordHitReaction(nameOf(attacker), retaliate, world.getTime());
        if (retaliate) {
            retaliate(npc, attacker);
        } else {
            sulk(npc, attacker);
        }
    }

    // ---------------------------------------------------------------- сами реакции

    /** 1. Обидеться: +1 к шкале враждебности жертвы по отношению к обидчику (до 20/20). */
    static void sulk(LivingEntity victim, LivingEntity attacker) {
        if (!(victim.getWorld() instanceof ServerWorld world)) {
            return;
        }
        String victimId = RelationshipState.actorIdOf(victim);
        String attackerId = RelationshipState.actorIdOf(attacker);
        RelationshipState.get(world).recordHit(world.getServer(), victimId, attackerId);

        if (victim instanceof ServerPlayerEntity player) {
            RelationshipEntry entry = victimId != null && attackerId != null && !victimId.equals(attackerId)
                    ? RelationshipState.get(world).getOrCreate(victimId, attackerId) : null;
            String suffix = entry != null ? " (враждебность " + entry.getEnemyScore() + "/20)" : "";
            player.sendMessage(Text.literal("Вы обиделись на " + nameOf(attacker) + suffix), true);
        }
    }

    /** 2. Дать сдачи: замах жертвы + ответный урон обидчику. */
    static void retaliate(LivingEntity victim, LivingEntity attacker) {
        victim.swingHand(Hand.MAIN_HAND, false);
        if (!attacker.isAlive() || victim.squaredDistanceTo(attacker) > RETALIATE_REACH * RETALIATE_REACH) {
            return; // замах был, но обидчик вне досягаемости
        }
        float damage = (float) victim.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE);
        DamageSource source = victim instanceof PlayerEntity player
                ? victim.getDamageSources().playerAttack(player)
                : victim.getDamageSources().mobAttack(victim);
        retaliating = true;
        try {
            attacker.damage(source, Math.max(1.0F, damage));
        } finally {
            retaliating = false;
        }
    }

    public static void onDisconnect(ServerPlayerEntity player) {
        PENDING_BY_VICTIM.remove(player.getUuid());
    }

    public static void tick(MinecraftServer server) {
        if (PENDING_BY_VICTIM.isEmpty() || server.getTicks() % 20 != 0) {
            return;
        }
        int now = server.getTicks();
        PENDING_BY_VICTIM.values().removeIf(p -> now >= p.expireTick);
    }

    private static String nameOf(Entity entity) {
        return entity.getName().getString();
    }
}
