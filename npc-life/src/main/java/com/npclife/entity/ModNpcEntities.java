package com.npclife.entity;

import com.npclife.NpcLifeMod;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

/**
 * Реестр сущностей NPC Life.
 * Регистрирует базовый тип NpcEntity, используемый всеми 9 персонажами.
 */
public final class ModNpcEntities {
    public static final EntityType<NpcEntity> NPC_ENTITY = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(NpcLifeMod.MOD_ID, "npc"),
            EntityType.Builder.create(NpcEntity::new, SpawnGroup.CREATURE)
                    .dimensions(0.6F, 1.8F)
                    .build("npc")
    );

    public static void registerAttributes() {
        FabricDefaultAttributeRegistry.register(NPC_ENTITY, NpcEntity.createNpcAttributes().build());
    }

    private ModNpcEntities() {
    }
}