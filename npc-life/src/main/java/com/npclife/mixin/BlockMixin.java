package com.npclife.mixin;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Блокирует взаимодействие с верстаком (minecraft:crafting_table),
 * чтобы игрок не мог открыть классическое окно крафта.
 */
@Mixin(Block.class)
public abstract class BlockMixin {
    @Inject(method = "onUse", at = @At("HEAD"), cancellable = true)
    private void npclife$noCraftingTableUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit, CallbackInfoReturnable<ActionResult> ci) {
        if (state.isOf(Blocks.CRAFTING_TABLE)) {
            ci.setReturnValue(ActionResult.FAIL);
            ci.cancel();
        }
    }
}
