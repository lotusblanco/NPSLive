package com.npclife.registry;

import net.minecraft.block.Block;
import net.minecraft.block.AbstractBlock;

/**
 * Базовый блок мода NPC Life с настройками по умолчанию.
 */
public class ModBlock extends Block {
    public ModBlock(AbstractBlock.Settings settings) {
        super(settings);
    }
}