package com.npclife.registry;

import com.npclife.NpcLifeMod;
import net.minecraft.block.Block;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.MapColor;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

public class NpcLifeBlocks {
    private static AbstractBlock.Settings woodBlock() {
        return AbstractBlock.Settings.create().mapColor(MapColor.OAK_TAN).hardness(2.0f).resistance(3.0f).nonOpaque();
    }
    private static AbstractBlock.Settings stoneBlock() {
        return AbstractBlock.Settings.create().mapColor(MapColor.STONE_GRAY).hardness(3.5f).resistance(6.0f).nonOpaque();
    }
    private static AbstractBlock.Settings facingWoodBlock() {
        return AbstractBlock.Settings.create().mapColor(MapColor.OAK_TAN).hardness(2.0f).resistance(3.0f).nonOpaque();
    }
    public static final Block NEW_045_SPINNING_WHEEL = registerBlock("new_045_spinning_wheel",
        new FacingBlock(facingWoodBlock(), 1.0/16.0, 0.0, 4.0/16.0, 14.2/16.0, 15.4/16.0, 11.0/16.0));
    public static final Block NEW_046_SEWING_TABLE = registerBlock("new_046_sewing_table",
        new FacingBlock(facingWoodBlock(), 0.5/16.0, 0.0, 0.5/16.0, 15.5/16.0, 16.0/16.0, 15.5/16.0));
    public static final Block NEW_047_POTTERY_WHEEL = registerBlock("new_047_pottery_wheel",
        new FacingBlock(facingWoodBlock(), 1.5/16.0, 0.0, 1.5/16.0, 14.5/16.0, 15.8/16.0, 14.5/16.0));
    public static final Block NEW_048_SOAP_VAT = registerBlock("new_048_soap_vat",
        new FacingBlock(facingWoodBlock(), 1.0/16.0, 0.0, 1.0/16.0, 15.0/16.0, 13.3/16.0, 15.0/16.0));
    public static final Block LOG_001_SETTLEMENT_BOARD = registerBlock("log_001_settlement_board",
        new FacingBlock(woodBlock(), 0.5/16.0, 0.0, 5.5/16.0, 15.5/16.0, 16.0/16.0, 10.0/16.0));
    public static final Block DOM_001_DINING_TABLE = registerBlock("dom_001_dining_table", new Block(woodBlock()));
    public static final Block DOM_002_KITCHEN_TABLE = registerBlock("dom_002_kitchen_table",
        new FacingBlock(facingWoodBlock(), 0.5/16.0, 0.0, 0.5/16.0, 15.5/16.0, 13.4/16.0, 15.5/16.0));
    public static final Block DOM_003_BENCH_STOOL = registerBlock("dom_003_bench_stool",
        new FacingBlock(facingWoodBlock(), 0.0, 0.0, 0.0, 1.0, 1.0, 1.0));
    public static final Block DOM_004_ARMCHAIR = registerBlock("dom_004_armchair", new FacingBlock(facingWoodBlock(), 0.0, 0.0, 0.0, 1.0, 1.0, 1.0));
    public static final Block DOM_005_NIGHTSTAND = registerBlock("dom_005_nightstand", new FacingBlock(facingWoodBlock(), 0.0, 0.0, 0.0, 1.0, 1.0, 1.0));
    public static final Block DOM_006_WOVEN_RUG = registerBlock("dom_006_woven_rug", new Block(woodBlock()));
    public static final Block DOM_007_WALL_SHELF = registerBlock("dom_007_wall_shelf",
        new FacingBlock(facingWoodBlock(), 0.0, 0.0, 0.0, 1.0, 1.0, 1.0));
    public static final Block DOM_008_HOME_HEARTH = registerBlock("dom_008_home_hearth",
        new FacingBlock(facingWoodBlock(), 0.0, 0.0, 0.0, 1.0, 1.0, 1.0));
    public static final Block DOM_009_WATER_BARREL = registerBlock("dom_009_water_barrel", new FacingBlock(facingWoodBlock(), 0.0, 0.0, 0.0, 1.0, 1.0, 1.0));
    public static final Block DOM_011_WASHBASIN = registerBlock("dom_011_washbasin",
        new FacingBlock(facingWoodBlock(), 0.0, 0.0, 0.0, 1.0, 1.0, 1.0));
    public static final Block DOM_014_RIVER_WATER_DOCK = registerBlock("dom_014_river_water_dock",
        new FacingBlock(facingWoodBlock(), 0.5/16.0, 0.0, 1.0/16.0, 15.5/16.0, 13.0/16.0, 15.7/16.0));
    public static final Block DOM_015_LAUNDRY_BASKET = registerBlock("dom_015_laundry_basket", new Block(woodBlock()));
    public static final Block DOM_016_WASH_TUB = registerBlock("dom_016_wash_tub",
        new FacingBlock(facingWoodBlock(), 1.0/16.0, 0.0, 2.0/16.0, 15.0/16.0, 14.0/16.0, 14.0/16.0));
    public static final Block DOM_017_DRYING_RACK = registerBlock("dom_017_drying_rack",
        new FacingBlock(facingWoodBlock(), 2.0/16.0, 0.0, 2.5/16.0, 14.0/16.0, 14.8/16.0, 13.5/16.0));
    public static final Block DOM_018_CLOTHESLINE = registerBlock("dom_018_clothesline",
        new FacingBlock(facingWoodBlock(), 0.5/16.0, 0.0, 7.2/16.0, 15.5/16.0, 15.5/16.0, 8.8/16.0));
    public static final Block DOM_020_IRONING_BOARD = registerBlock("dom_020_ironing_board",
        new FacingBlock(facingWoodBlock(), 1.0/16.0, 0.0, 4.5/16.0, 15.0/16.0, 14.5/16.0, 11.5/16.0));
    public static final Block DOM_025_TRASH_BIN = registerBlock("dom_025_trash_bin", new Block(woodBlock()));
    public static final Block DOM_026_OUTDOOR_WASTE_CONTAINER = registerBlock("dom_026_outdoor_waste_container",
        new FacingBlock(facingWoodBlock(), 1.0/16.0, 0.0, 1.0/16.0, 15.0/16.0, 14.5/16.0, 15.0/16.0));
    public static final Block DOM_031_BREADBOX = registerBlock("dom_031_breadbox", new FacingBlock(facingWoodBlock(), 0.0, 0.0, 0.0, 1.0, 1.0, 1.0));
    public static final Block DOM_032_BEVERAGE_KEG = registerBlock("dom_032_beverage_keg", new FacingBlock(facingWoodBlock(), 0.0, 0.0, 0.0, 1.0, 1.0, 1.0));
    public static final Block DOM_033_ICEBOX = registerBlock("dom_033_icebox", new FacingBlock(stoneBlock(), 0.0, 0.0, 0.0, 1.0, 1.0, 1.0));
    public static final Block DOM_034_CERAMIC_STORAGE_JAR = registerBlock("dom_034_ceramic_storage_jar", new FacingBlock(stoneBlock(), 0.0, 0.0, 0.0, 1.0, 1.0, 1.0));
    public static final List<Block> ALL_NEW_BLOCKS = new ArrayList<>();
    static {
        ALL_NEW_BLOCKS.add(NEW_045_SPINNING_WHEEL);
        ALL_NEW_BLOCKS.add(NEW_046_SEWING_TABLE);
        ALL_NEW_BLOCKS.add(NEW_047_POTTERY_WHEEL);
        ALL_NEW_BLOCKS.add(NEW_048_SOAP_VAT);
        ALL_NEW_BLOCKS.add(LOG_001_SETTLEMENT_BOARD);
        ALL_NEW_BLOCKS.add(DOM_001_DINING_TABLE);
        ALL_NEW_BLOCKS.add(DOM_002_KITCHEN_TABLE);
        ALL_NEW_BLOCKS.add(DOM_003_BENCH_STOOL);
        ALL_NEW_BLOCKS.add(DOM_004_ARMCHAIR);
        ALL_NEW_BLOCKS.add(DOM_005_NIGHTSTAND);
        ALL_NEW_BLOCKS.add(DOM_006_WOVEN_RUG);
        ALL_NEW_BLOCKS.add(DOM_007_WALL_SHELF);
        ALL_NEW_BLOCKS.add(DOM_008_HOME_HEARTH);
        ALL_NEW_BLOCKS.add(DOM_009_WATER_BARREL);
        ALL_NEW_BLOCKS.add(DOM_011_WASHBASIN);
        ALL_NEW_BLOCKS.add(DOM_014_RIVER_WATER_DOCK);
        ALL_NEW_BLOCKS.add(DOM_015_LAUNDRY_BASKET);
        ALL_NEW_BLOCKS.add(DOM_016_WASH_TUB);
        ALL_NEW_BLOCKS.add(DOM_017_DRYING_RACK);
        ALL_NEW_BLOCKS.add(DOM_018_CLOTHESLINE);
        ALL_NEW_BLOCKS.add(DOM_020_IRONING_BOARD);
        ALL_NEW_BLOCKS.add(DOM_025_TRASH_BIN);
        ALL_NEW_BLOCKS.add(DOM_026_OUTDOOR_WASTE_CONTAINER);
        ALL_NEW_BLOCKS.add(DOM_031_BREADBOX);
        ALL_NEW_BLOCKS.add(DOM_032_BEVERAGE_KEG);
        ALL_NEW_BLOCKS.add(DOM_033_ICEBOX);
        ALL_NEW_BLOCKS.add(DOM_034_CERAMIC_STORAGE_JAR);
    }
    private static Block registerBlock(String name, Block block) {
        return Registry.register(Registries.BLOCK, Identifier.of(NpcLifeMod.MOD_ID, name), block);
    }
}
