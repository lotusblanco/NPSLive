package com.npclife.registry;

import com.npclife.NpcLifeMod;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/**
 * Регистрирует вкладку креатива "NPC Life" со всеми предметами и блоками мода.
 */
public final class NpcLifeItemGroups {
    public static final RegistryKey<ItemGroup> MAIN_GROUP_KEY = RegistryKey.of(
            RegistryKeys.ITEM_GROUP,
            Identifier.of(NpcLifeMod.MOD_ID, "main")
    );

    private NpcLifeItemGroups() {
    }

    public static void register() {
        // Гарантируем инициализацию всех статических полей блоков и предметов до заполнения вкладки
        int blockCount = NpcLifeBlocks.ALL_NEW_BLOCKS.size();
        ItemStack icon = new ItemStack(NpcLifeItems.NEW_004_HAMMER);

        Registry.register(Registries.ITEM_GROUP, MAIN_GROUP_KEY, FabricItemGroup.builder()
                .icon(() -> icon)
                .displayName(Text.literal("NPC Life"))
                .entries((displayContext, entries) -> {
                    for (Identifier id : Registries.ITEM.getIds()) {
                        if (NpcLifeMod.MOD_ID.equals(id.getNamespace())) {
                            entries.add(Registries.ITEM.get(id));
                        }
                    }
                })
                .build());

        NpcLifeMod.LOGGER.info("NPC Life item group registered (new blocks={}).", blockCount);
    }
}
