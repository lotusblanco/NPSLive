package com.npclife.client;

import com.npclife.NpcLifeMod;
import com.npclife.core.NpcCharacterId;
import com.npclife.entity.NpcEntity;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

import java.util.EnumMap;
import java.util.Map;

/**
 * Клиентский рендерер всех 9 NPC (один тип сущности {@code npclife:npc}).
 * Поддерживает скины 128x128 и анимации сидения на унитазе (TOILET) и принятия душа (SHOWER).
 */
public class NpcEntityRenderer extends BipedEntityRenderer<NpcEntity, PlayerEntityModel<NpcEntity>> {
    private static final Map<NpcCharacterId, Identifier> TEXTURES = new EnumMap<>(NpcCharacterId.class);

    static {
        for (NpcCharacterId id : NpcCharacterId.values()) {
            TEXTURES.put(id, Identifier.of(NpcLifeMod.MOD_ID, "textures/entity/npc/" + id.textureId() + ".png"));
        }
    }

    public NpcEntityRenderer(EntityRendererFactory.Context context) {
        super(context, new NpcPlayerModel(context.getPart(EntityModelLayers.PLAYER), false), 0.5F);
    }

    public static Identifier textureOf(NpcCharacterId id) {
        return TEXTURES.get(id);
    }

    @Override
    public Identifier getTexture(NpcEntity entity) {
        return textureOf(entity.getCharacterId());
    }

    @Override
    public void render(NpcEntity entity, float yaw, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vertexConsumers, int light) {
        boolean sittingOnToilet = "TOILET".equals(entity.getActionState());
        if (sittingOnToilet) {
            matrices.push();
            matrices.translate(0.0D, -0.35D, 0.0D);
            super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
            matrices.pop();
        } else {
            super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
        }
    }

    private static final class NpcPlayerModel extends PlayerEntityModel<NpcEntity> {
        NpcPlayerModel(ModelPart root, boolean thinArms) {
            super(root, thinArms);
        }

        @Override
        public void setAngles(NpcEntity entity, float limbAngle, float limbDistance,
                              float animationProgress, float headYaw, float headPitch) {
            String action = entity.getActionState();
            if ("TOILET".equals(action)) {
                this.riding = true;
            }
            super.setAngles(entity, limbAngle, limbDistance, animationProgress, headYaw, headPitch);

            if ("SHOWER".equals(action)) {
                float wave = MathHelper.sin(animationProgress * 0.45F) * 0.55F;
                this.rightArm.pitch = -1.2F + wave;
                this.leftArm.pitch = -1.2F - wave;
                this.rightArm.yaw = -0.25F;
                this.leftArm.yaw = 0.25F;
            }
        }
    }
}
