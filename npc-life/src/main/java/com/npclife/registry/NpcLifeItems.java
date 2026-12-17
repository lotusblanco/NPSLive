package com.npclife.registry;

import com.npclife.NpcLifeMod;
import com.npclife.wardrobe.ClothingItem;
import com.npclife.wardrobe.OutfitSlot;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.Item.Settings;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

public class NpcLifeItems {
    private static Item registerItem(String name, Item item) {
        return Registry.register(Registries.ITEM, Identifier.of(NpcLifeMod.MOD_ID, name), item);
    }

    /**
     * Регистрирует предмет одежды как {@link ClothingItem} (ArmorItem + ModClothingItem),
     * чтобы его можно было надеть в классические ячейки брони и в гардероб.
     */
    private static Item registerClothing(String name, EquipmentSlot slot, OutfitSlot outfitSlot, Settings settings) {
        return registerItem(name, new ClothingItem(slot, outfitSlot, settings));
    }

    private static BlockItem registerBlockItem(String name, BlockItem item) {
        return Registry.register(Registries.ITEM, Identifier.of(NpcLifeMod.MOD_ID, name), item);
    }

    public static final List<Item> ALL_ITEMS = new ArrayList<>();

    // ========== CATEGORY 1: TOOLS ==========
    public static final Item NEW_002_SAW = registerItem("saw", new Item(new Item.Settings()));
    public static final Item NEW_004_HAMMER = registerItem("hammer", new Item(new Item.Settings()));
    public static final Item NEW_005_KNIFE = registerItem("knife", new Item(new Item.Settings()));
    public static final Item NEW_006_NEEDLE = registerItem("needle", new Item(new Item.Settings()));
    public static final Item NEW_007_MORTAR_AND_PESTLE = registerItem("mortar_and_pestle", new Item(new Item.Settings()));
    public static final Item TOOL_001_BLACKSMITH_TONGS = registerItem("blacksmith_tongs", new Item(new Item.Settings()));
    public static final Item TOOL_002_HEAVY_SMITHING_HAMMER = registerItem("heavy_smithing_hammer", new Item(new Item.Settings()));
    public static final Item TOOL_003_METAL_FILE = registerItem("metal_file", new Item(new Item.Settings()));
    public static final Item TOOL_004_PUNCH_AND_CHISEL = registerItem("punch_and_chisel", new Item(new Item.Settings()));
    public static final Item TOOL_005_HAND_PLANE = registerItem("hand_plane", new Item(new Item.Settings()));
    public static final Item TOOL_006_WOOD_CHISEL = registerItem("wood_chisel", new Item(new Item.Settings()));
    public static final Item TOOL_007_WOODEN_MALLET = registerItem("wooden_mallet", new Item(new Item.Settings()));
    public static final Item TOOL_008_CARPENTER_SQUARE = registerItem("carpenter_square", new Item(new Item.Settings()));
    public static final Item TOOL_009_ROLLING_PIN = registerItem("rolling_pin", new Item(new Item.Settings()));
    public static final Item TOOL_010_FLOUR_SIEVE = registerItem("flour_sieve", new Item(new Item.Settings()));
    public static final Item TOOL_011_BAKING_PAN = registerItem("baking_pan", new Item(new Item.Settings()));
    public static final Item TOOL_012_BREAD_PEEL = registerItem("bread_peel", new Item(new Item.Settings()));
    public static final Item TOOL_013_CHEF_KNIFE = registerItem("kitchen_knife", new Item(new Item.Settings()));
    public static final Item TOOL_014_CUTTING_BOARD = registerItem("cutting_board", new Item(new Item.Settings()));
    public static final Item TOOL_015_FRYYING_PAN = registerItem("frying_pan", new Item(new Item.Settings()));
    public static final Item TOOL_016_POT_AND_LADLE = registerItem("cooking_pot_ladle", new Item(new Item.Settings()));
    public static final Item TOOL_017_CARDING_COMBS = registerItem("carding_combs", new Item(new Item.Settings()));
    public static final Item TOOL_018_HAND_SPINDLE = registerItem("hand_spindle", new Item(new Item.Settings()));
    public static final Item TOOL_019_WEAVING_SHUTTLE = registerItem("weaving_shuttle", new Item(new Item.Settings()));
    public static final Item TOOL_020_TAILOR_SHEARS = registerItem("tailor_shears", new Item(new Item.Settings()));
    public static final Item TOOL_021_THIMBLE = registerItem("thimble", new Item(new Item.Settings()));
    public static final Item TOOL_022_LEATHER_AWL = registerItem("leather_awl", new Item(new Item.Settings()));
    public static final Item TOOL_023_MEASURING_TAPE_CHALK = registerItem("measuring_tape_chalk", new Item(new Item.Settings()));
    public static final Item TOOL_024_STONE_CHISEL_MALLET = registerItem("stone_chisel_mallet", new Item(new Item.Settings()));
    public static final Item TOOL_025_TROWEL = registerItem("trowel", new Item(new Item.Settings()));
    public static final Item TOOL_026_BRICK_MOLD = registerItem("brick_mold", new Item(new Item.Settings()));
    public static final Item TOOL_027_GLASS_CUTTER_SCRAPER = registerItem("glass_cutter_scraper", new Item(new Item.Settings()));
    public static final Item TOOL_028_STIRRING_PADDLE = registerItem("wooden_paddle", new Item(new Item.Settings()));
    public static final Item TOOL_029_SOAP_CANDLE_MOLD = registerItem("soap_mold", new Item(new Item.Settings()));
    public static final Item TOOL_030_SOAP_WIRE_CUTTER = registerItem("soap_wire_cutter", new Item(new Item.Settings()));
    public static final Item TOOL_031_FILTER_MEASURING_CUP = registerItem("filter_measuring_cup", new Item(new Item.Settings()));

    // ========== COMPONENTS (NEW-008..044, NEW-054..060) ==========
    public static final Item NEW_008_IRON_PLATE = registerItem("iron_plate", new Item(new Item.Settings()));
    public static final Item NEW_009_GOLD_PLATE = registerItem("gold_plate", new Item(new Item.Settings()));
    public static final Item NEW_010_COPPER_PLATE = registerItem("copper_plate", new Item(new Item.Settings()));
    public static final Item NEW_011_NAILS = registerItem("nails", new Item(new Item.Settings()));
    public static final Item NEW_012_BRACKETS = registerItem("brackets", new Item(new Item.Settings()));
    public static final Item NEW_013_HINGES = registerItem("hinges", new Item(new Item.Settings()));
    public static final Item NEW_014_RIVETS = registerItem("rivets", new Item(new Item.Settings()));
    public static final Item NEW_015_METAL_FASTENERS = registerItem("metal_fasteners", new Item(new Item.Settings()));
    public static final Item NEW_016_METAL_HANDLE = registerItem("metal_handle", new Item(new Item.Settings()));
    public static final Item NEW_017_IRON_PICKAXE_HEAD = registerItem("iron_pickaxe_head", new Item(new Item.Settings()));
    public static final Item NEW_018_IRON_BLADE = registerItem("iron_blade", new Item(new Item.Settings()));
    public static final Item NEW_019_ARROWHEAD = registerItem("arrowhead", new Item(new Item.Settings()));
    public static final Item NEW_020_WOODEN_PIN = registerItem("wooden_pin", new Item(new Item.Settings()));
    public static final Item NEW_021_WOODEN_HANDLE = registerItem("wooden_handle", new Item(new Item.Settings()));
    public static final Item NEW_022_THIN_PLANKS = registerItem("thin_planks", new Item(new Item.Settings()));
    public static final Item NEW_023_WOODEN_FRAME = registerItem("wooden_frame", new Item(new Item.Settings()));
    public static final Item NEW_024_FURNITURE_LEGS = registerItem("furniture_legs", new Item(new Item.Settings()));
    public static final Item NEW_025_WOODEN_BLANK = registerItem("wooden_blank", new Item(new Item.Settings()));
    public static final Item NEW_026_WOODEN_FASTENERS = registerItem("wooden_fasteners", new Item(new Item.Settings()));
    public static final Item NEW_027_YARN = registerItem("yarn", new Item(new Item.Settings()));
    public static final Item NEW_029_ROPE = registerItem("rope", new Item(new Item.Settings()));
    public static final Item NEW_030_CLOTH = registerItem("cloth", new Item(new Item.Settings()));
    public static final Item NEW_031_HEAVY_CLOTH = registerItem("heavy_cloth", new Item(new Item.Settings()));
    public static final Item NEW_032_LEATHER_STRAPS = registerItem("leather_straps", new Item(new Item.Settings()));
    public static final Item NEW_033_TEXTILE_PATTERN = registerItem("textile_pattern", new Item(new Item.Settings()));
    public static final Item NEW_034_FLOUR = registerItem("flour", new Item(new Item.Settings()));
    public static final Item NEW_035_STARTER = registerItem("starter", new Item(new Item.Settings()));
    public static final Item NEW_036_DOUGH = registerItem("dough", new Item(new Item.Settings()));
    public static final Item NEW_037_SWEET_DOUGH = registerItem("sweet_dough", new Item(new Item.Settings()));
    public static final Item NEW_038_BUTTER = registerItem("butter", new Item(new Item.Settings()));
    public static final Item NEW_039_LYE = registerItem("lye", new Item(new Item.Settings()));
    public static final Item NEW_040_FAT_BASE = registerItem("fat_base", new Item(new Item.Settings()));
    public static final Item NEW_041_SOAP = registerItem("soap", new Item(new Item.Settings()));
    public static final Item NEW_042_HYGIENE_KIT = registerItem("hygiene_kit", new Item(new Item.Settings()));
    public static final Item NEW_043_CLEANING_AGENT = registerItem("cleaning_agent", new Item(new Item.Settings()));
    public static final Item NEW_044_HOUSEHOLD_SOLUTION = registerItem("utility_solution", new Item(new Item.Settings()));
    public static final Item NEW_054_SHOE_SOLE = registerItem("sole", new Item(new Item.Settings()));
    public static final Item NEW_055_METAL_BUCKLE = registerItem("buckle_clasp", new Item(new Item.Settings()));
    public static final Item NEW_056_LACE_TRIM = registerItem("lace_trim", new Item(new Item.Settings()));
    public static final Item NEW_057_JEWELRY_CHAIN = registerItem("jewelry_chain", new Item(new Item.Settings()));
    public static final Item NEW_058_CERAMIC_BEADS = registerItem("ceramic_beads", new Item(new Item.Settings()));
    public static final Item NEW_059_GLASS_LENS = registerItem("glass_lens", new Item(new Item.Settings()));
    public static final Item NEW_060_WOODEN_FRAME_BLANK = registerItem("wooden_frame_blank", new Item(new Item.Settings()));

    // ========== DYES (DYE-001..007) ==========
    public static final Item DYE_001_CREAM_DYE = registerItem("cream_dye", new Item(new Item.Settings()));
    public static final Item DYE_002_LINEN_DYE = registerItem("linen_dye", new Item(new Item.Settings()));
    public static final Item DYE_003_BEIGE_DYE = registerItem("beige_dye", new Item(new Item.Settings()));
    public static final Item DYE_004_DARK_BROWN_DYE = registerItem("dark_brown_dye", new Item(new Item.Settings()));
    public static final Item DYE_005_LIGHT_BROWN_DYE = registerItem("light_brown_dye", new Item(new Item.Settings()));
    public static final Item DYE_006_SAND_DYE = registerItem("sand_dye", new Item(new Item.Settings()));
    public static final Item DYE_007_FLESH_DYE = registerItem("flesh_dye", new Item(new Item.Settings()));
    // ========== BYPRODUCTS (BYP-001..008) ==========
    public static final Item BYP_001_SAWDUST = registerItem("wood_sawdust", new Item(new Item.Settings()));
    public static final Item BYP_002_FABRIC_SCRAPS = registerItem("fabric_scraps", new Item(new Item.Settings()));
    public static final Item BYP_003_LEATHER_SCRAPS = registerItem("leather_scraps", new Item(new Item.Settings()));
    public static final Item BYP_004_WOOD_ASH = registerItem("wood_ash", new Item(new Item.Settings()));
    public static final Item BYP_005_ORGANIC_SCRAPS = registerItem("organic_scraps", new Item(new Item.Settings()));
    public static final Item BYP_006_SPOILED_FOOD = registerItem("spoiled_food", new Item(new Item.Settings()));
    public static final Item BYP_007_SCRAP_METAL = registerItem("scrap_metal", new Item(new Item.Settings()));
    public static final Item BYP_008_BROKEN_POTTERY = registerItem("broken_pottery", new Item(new Item.Settings()));

    // ========== CATEGORY 2: ACCESSORIES (ACC-001..032) ==========
    public static final Item ACC_001_BEADED_NECKLACE = registerItem("beaded_necklace", new Item(new Item.Settings()));
    public static final Item ACC_002_METAL_CHAIN = registerItem("metal_chain", new Item(new Item.Settings()));
    public static final Item ACC_003_METAL_PENDANT = registerItem("metal_pendant", new Item(new Item.Settings()));
    public static final Item ACC_004_GEMSTONE_PENDANT = registerItem("gemstone_pendant", new Item(new Item.Settings()));
    public static final Item ACC_005_METAL_EARRINGS = registerItem("metal_earrings", new Item(new Item.Settings()));
    public static final Item ACC_006_CERAMIC_EARRINGS = registerItem("ceramic_earrings", new Item(new Item.Settings()));
    public static final Item ACC_007_METAL_BRACELET = registerItem("metal_bracelet", new Item(new Item.Settings()));
    public static final Item ACC_008_WOODEN_LEATHER_BRACELET = registerItem("wooden_leather_bracelet", new Item(new Item.Settings()));
    public static final Item ACC_009_METAL_RING = registerItem("metal_ring", new Item(new Item.Settings()));
    public static final Item ACC_010_DECORATIVE_BROOCH = registerItem("decorative_brooch", new Item(new Item.Settings()));
    public static final Item ACC_011_WOODEN_PENDANT_AMULET = registerItem("wooden_amulet", new Item(new Item.Settings()));
    public static final Item ACC_012_LEATHER_BELT = registerItem("leather_belt", new Item(new Item.Settings()));
    public static final Item ACC_013_FABRIC_BELT = registerItem("fabric_belt", new Item(new Item.Settings()));
    public static final Item ACC_014_LEATHER_GLOVES = registerItem("leather_gloves", new Item(new Item.Settings()));
    public static final Item ACC_015_KNITTED_GLOVES = registerItem("knitted_gloves", new Item(new Item.Settings()));
    public static final Item ACC_016_SCARF = registerItem("scarf", new Item(new Item.Settings()));
    public static final Item ACC_017_NECKERCHIEF = registerItem("neckerchief", new Item(new Item.Settings()));
    public static final Item ACC_018_NECKTIE = registerItem("necktie", new Item(new Item.Settings()));
    public static final Item ACC_019_BOW_TIE = registerItem("neck_bow", new Item(new Item.Settings()));
    public static final Item ACC_020_BELT_POUCH = registerItem("waist_pouch", new Item(new Item.Settings()));
    public static final Item ACC_021_COIN_PURSE = registerItem("small_coin_purse", new Item(new Item.Settings()));
    public static final Item ACC_022_DECORATIVE_RIBBON = registerItem("decorative_clothing_ribbon", new Item(new Item.Settings()));
    public static final Item ACC_023_WOOD_HAIRPIN = registerItem("wooden_hairpin", new Item(new Item.Settings()));
    public static final Item ACC_024_METAL_HAIRPIN = registerItem("metal_hairpin", new Item(new Item.Settings()));
    public static final Item ACC_025_HAIR_RIBBON = registerItem("hair_ribbon", new Item(new Item.Settings()));
    public static final Item ACC_026_HAIR_TIE = registerItem("hair_tie", new Item(new Item.Settings()));
    public static final Item ACC_027_HEADBAND = registerItem("headband_arch", new Item(new Item.Settings()));
    public static final Item ACC_028_DECORATIVE_COMB = registerItem("decorative_hair_comb", new Item(new Item.Settings()));
    public static final Item ACC_029_METAL_GLASSES = registerItem("metal_glasses", new Item(new Item.Settings()));
    public static final Item ACC_030_WOOD_GLASSES = registerItem("wooden_glasses", new Item(new Item.Settings()));
    public static final Item ACC_031_DECORATIVE_MASK = registerItem("decorative_mask", new Item(new Item.Settings()));
    public static final Item ACC_032_WATCH = registerItem("wristwatch", new Item(new Item.Settings()));

    // ========== CATEGORY 3: CLOTHING (CLO-001..077) ==========
    public static final Item CLO_001_CASUAL_SHIRT = registerClothing("shirt_everyday", EquipmentSlot.CHEST, OutfitSlot.TORSO, new Item.Settings());
    public static final Item CLO_002_WORK_SHIRT = registerClothing("shirt_work", EquipmentSlot.CHEST, OutfitSlot.TORSO, new Item.Settings());
    public static final Item CLO_003_FESTIVE_SHIRT = registerClothing("shirt_festive", EquipmentSlot.CHEST, OutfitSlot.TORSO, new Item.Settings());
    public static final Item CLO_004_T_SHIRT = registerClothing("tshirt", EquipmentSlot.CHEST, OutfitSlot.TORSO, new Item.Settings());
    public static final Item CLO_005_TANK_TOP = registerClothing("tank_top", EquipmentSlot.CHEST, OutfitSlot.TORSO, new Item.Settings());
    public static final Item CLO_006_CASUAL_VEST = registerClothing("vest_everyday", EquipmentSlot.CHEST, OutfitSlot.TORSO, new Item.Settings());
    public static final Item CLO_007_WORK_VEST = registerClothing("vest_work", EquipmentSlot.CHEST, OutfitSlot.TORSO, new Item.Settings());
    public static final Item CLO_008_TUNIC = registerClothing("tunic", EquipmentSlot.CHEST, OutfitSlot.TORSO, new Item.Settings());
    public static final Item CLO_009_KNITTED_CARDIGAN = registerClothing("knitted_cardigan", EquipmentSlot.CHEST, OutfitSlot.TORSO, new Item.Settings());
    public static final Item CLO_010_WARM_SWEATER = registerClothing("warm_sweater", EquipmentSlot.CHEST, OutfitSlot.TORSO, new Item.Settings());
    public static final Item CLO_011_LEATHER_JACKET = registerClothing("leather_jacket", EquipmentSlot.CHEST, OutfitSlot.TORSO, new Item.Settings());
    public static final Item CLO_012_INSULATED_JACKET = registerClothing("insulated_jacket", EquipmentSlot.CHEST, OutfitSlot.TORSO, new Item.Settings());
    public static final Item CLO_013_TRAVEL_CLOAK = registerClothing("travel_cloak", EquipmentSlot.CHEST, OutfitSlot.TORSO, new Item.Settings());
    public static final Item CLO_014_WINTER_COAT = registerClothing("winter_coat", EquipmentSlot.CHEST, OutfitSlot.TORSO, new Item.Settings());
    public static final Item CLO_015_HOUSEHOLD_APRON = registerClothing("household_apron", EquipmentSlot.CHEST, OutfitSlot.TORSO, new Item.Settings());
    public static final Item CLO_016_LEATHER_WORK_APRON = registerClothing("leather_work_apron", EquipmentSlot.CHEST, OutfitSlot.TORSO, new Item.Settings());
    public static final Item CLO_017_BATHROBE = registerClothing("bathrobe", EquipmentSlot.CHEST, OutfitSlot.TORSO, new Item.Settings());
    public static final Item CLO_018_PONCHO = registerClothing("poncho", EquipmentSlot.CHEST, OutfitSlot.TORSO, new Item.Settings());
    public static final Item CLO_019_BLOUSE = registerClothing("blouse", EquipmentSlot.CHEST, OutfitSlot.TORSO, new Item.Settings());
    public static final Item CLO_020_FESTIVE_BLOUSE = registerClothing("festive_blouse", EquipmentSlot.CHEST, OutfitSlot.TORSO, new Item.Settings());
    public static final Item CLO_021_CORSET = registerClothing("corset", EquipmentSlot.CHEST, OutfitSlot.TORSO, new Item.Settings());
    public static final Item CLO_022_REGULAR_PANTS = registerClothing("trousers_everyday", EquipmentSlot.LEGS, OutfitSlot.LEGS, new Item.Settings());
    public static final Item CLO_023_WORK_PANTS = registerClothing("trousers_work", EquipmentSlot.LEGS, OutfitSlot.LEGS, new Item.Settings());
    public static final Item CLO_024_SLIM_PANTS = registerClothing("trousers_slim", EquipmentSlot.LEGS, OutfitSlot.LEGS, new Item.Settings());
    public static final Item CLO_025_WIDE_PANTS = registerClothing("trousers_wide", EquipmentSlot.LEGS, OutfitSlot.LEGS, new Item.Settings());
    public static final Item CLO_026_SHORTS = registerClothing("shorts", EquipmentSlot.LEGS, OutfitSlot.LEGS, new Item.Settings());
    public static final Item CLO_027_LOUNGE_PANTS = registerClothing("home_pants", EquipmentSlot.LEGS, OutfitSlot.LEGS, new Item.Settings());
    public static final Item CLO_028_CLASSIC_SKIRT = registerClothing("skirt_classic", EquipmentSlot.LEGS, OutfitSlot.LEGS, new Item.Settings());
    public static final Item CLO_029_LONG_SKIRT = registerClothing("skirt_long", EquipmentSlot.LEGS, OutfitSlot.LEGS, new Item.Settings());
    public static final Item CLO_030_SHORT_SKIRT = registerClothing("skirt_short", EquipmentSlot.LEGS, OutfitSlot.LEGS, new Item.Settings());

    public static final Item CLO_031_CASUAL_DRESS = registerClothing("dress_everyday", EquipmentSlot.CHEST, OutfitSlot.TORSO, new Item.Settings());
    public static final Item CLO_032_FESTIVE_DRESS = registerClothing("dress_festive", EquipmentSlot.CHEST, OutfitSlot.TORSO, new Item.Settings());
    public static final Item CLO_033_SUMMER_SUNDRESS = registerClothing("summer_sundress", EquipmentSlot.CHEST, OutfitSlot.TORSO, new Item.Settings());
    public static final Item CLO_034_WORK_OVERALLS = registerClothing("work_coveralls", EquipmentSlot.CHEST, OutfitSlot.TORSO, new Item.Settings());
    public static final Item CLO_035_SLIPPERS = registerClothing("slippers", EquipmentSlot.FEET, OutfitSlot.FOOTWEAR, new Item.Settings());
    public static final Item CLO_036_SANDALS = registerClothing("sandals", EquipmentSlot.FEET, OutfitSlot.FOOTWEAR, new Item.Settings());
    public static final Item CLO_037_CASUAL_SHOES = registerClothing("shoes_everyday", EquipmentSlot.FEET, OutfitSlot.FOOTWEAR, new Item.Settings());
    public static final Item CLO_038_DRESS_SHOES = registerClothing("shoes_festive", EquipmentSlot.FEET, OutfitSlot.FOOTWEAR, new Item.Settings());
    public static final Item CLO_039_ANKLE_BOOTS = registerClothing("ankle_boots", EquipmentSlot.FEET, OutfitSlot.FOOTWEAR, new Item.Settings());
    public static final Item CLO_040_LEATHER_BOOTS = registerClothing("leather_boots", EquipmentSlot.FEET, OutfitSlot.FOOTWEAR, new Item.Settings());
    public static final Item CLO_041_WORK_BOOTS = registerClothing("work_boots", EquipmentSlot.FEET, OutfitSlot.FOOTWEAR, new Item.Settings());
    public static final Item CLO_042_TALL_BOOTS = registerClothing("tall_boots", EquipmentSlot.FEET, OutfitSlot.FOOTWEAR, new Item.Settings());
    public static final Item CLO_043_CLASSIC_BRA = registerClothing("bra_classic", EquipmentSlot.CHEST, OutfitSlot.BRA, new Item.Settings());
    public static final Item CLO_044_SPORTS_BRA = registerClothing("bra_sports", EquipmentSlot.CHEST, OutfitSlot.BRA, new Item.Settings());
    public static final Item CLO_045_SOFT_BRA = registerClothing("bra_soft", EquipmentSlot.CHEST, OutfitSlot.BRA, new Item.Settings());
    public static final Item CLO_046_LACE_BRA = registerClothing("bra_lace", EquipmentSlot.CHEST, OutfitSlot.BRA, new Item.Settings());
    public static final Item CLO_047_TIE_BRA = registerClothing("bra_simple_tie", EquipmentSlot.CHEST, OutfitSlot.BRA, new Item.Settings());
    public static final Item CLO_048_CLASSIC_BRIEFS = registerClothing("briefs_classic", EquipmentSlot.LEGS, OutfitSlot.UNDERWEAR, new Item.Settings());
    public static final Item CLO_049_BOYSHORTS = registerClothing("briefs_boyshorts", EquipmentSlot.LEGS, OutfitSlot.UNDERWEAR, new Item.Settings());
    public static final Item CLO_050_FITTED_BRIEFS = registerClothing("briefs_fitted", EquipmentSlot.LEGS, OutfitSlot.UNDERWEAR, new Item.Settings());
    public static final Item CLO_051_LOOSE_BRIEFS = registerClothing("briefs_loose", EquipmentSlot.LEGS, OutfitSlot.UNDERWEAR, new Item.Settings());
    public static final Item CLO_052_HIGH_WAIST_BRIEFS = registerClothing("briefs_high_waist", EquipmentSlot.LEGS, OutfitSlot.UNDERWEAR, new Item.Settings());
    public static final Item CLO_053_LOW_RISE_BRIEFS = registerClothing("briefs_low_waist", EquipmentSlot.LEGS, OutfitSlot.UNDERWEAR, new Item.Settings());
    public static final Item CLO_054_SPORTS_BRIEFS = registerClothing("briefs_sports", EquipmentSlot.LEGS, OutfitSlot.UNDERWEAR, new Item.Settings());
    public static final Item CLO_055_MENS_CLASSIC_BRIEFS = registerClothing("briefs_mens_classic", EquipmentSlot.LEGS, OutfitSlot.UNDERWEAR, new Item.Settings());
    public static final Item CLO_056_LOOSE_BOXERS = registerClothing("briefs_mens_boxers_loose", EquipmentSlot.LEGS, OutfitSlot.UNDERWEAR, new Item.Settings());
    public static final Item CLO_057_FITTED_BOXERS = registerClothing("briefs_mens_boxers_fitted", EquipmentSlot.LEGS, OutfitSlot.UNDERWEAR, new Item.Settings());
    public static final Item CLO_058_THERMAL_LONGJOHNS = registerClothing("thermal_longjohns", EquipmentSlot.LEGS, OutfitSlot.UNDERWEAR, new Item.Settings());
    public static final Item CLO_059_SIMPLE_SOCKS = registerClothing("socks_simple", EquipmentSlot.FEET, OutfitSlot.SOCKS, new Item.Settings());
    public static final Item CLO_060_ANKLE_SOCKS = registerClothing("socks_short", EquipmentSlot.FEET, OutfitSlot.SOCKS, new Item.Settings());
    public static final Item CLO_061_WARM_SOCKS = registerClothing("socks_warm", EquipmentSlot.FEET, OutfitSlot.SOCKS, new Item.Settings());
    public static final Item CLO_062_KNEE_HIGH_SOCKS = registerClothing("socks_knee_high", EquipmentSlot.FEET, OutfitSlot.SOCKS, new Item.Settings());
    public static final Item CLO_063_STOCKINGS = registerClothing("stockings", EquipmentSlot.FEET, OutfitSlot.SOCKS, new Item.Settings());
    public static final Item CLO_064_REGULAR_HAT = registerClothing("hat_regular", EquipmentSlot.HEAD, OutfitSlot.HEAD, new Item.Settings());
    public static final Item CLO_065_STRAW_HAT = registerClothing("hat_straw", EquipmentSlot.HEAD, OutfitSlot.HEAD, new Item.Settings());
    public static final Item CLO_066_WIDE_BRIM_HAT = registerClothing("hat_wide_brim", EquipmentSlot.HEAD, OutfitSlot.HEAD, new Item.Settings());
    public static final Item CLO_067_CAP = registerClothing("cap", EquipmentSlot.HEAD, OutfitSlot.HEAD, new Item.Settings());
    public static final Item CLO_068_BERET = registerClothing("beret", EquipmentSlot.HEAD, OutfitSlot.HEAD, new Item.Settings());
    public static final Item CLO_069_HOOD = registerClothing("hood", EquipmentSlot.HEAD, OutfitSlot.HEAD, new Item.Settings());
    public static final Item CLO_070_CLOTH_HEADBAND = registerClothing("headband_cloth", EquipmentSlot.HEAD, OutfitSlot.HEADWEAR, new Item.Settings());
    public static final Item CLO_071_BANDANA = registerClothing("bandana", EquipmentSlot.HEAD, OutfitSlot.HEADWEAR, new Item.Settings());
    public static final Item CLO_072_HEADSCARF = registerClothing("headscarf", EquipmentSlot.HEAD, OutfitSlot.HEADWEAR, new Item.Settings());
    public static final Item CLO_073_KNITTED_BEANIE = registerClothing("beanie_knitted", EquipmentSlot.HEAD, OutfitSlot.HEAD, new Item.Settings());
    public static final Item CLO_074_WINTER_HAT = registerClothing("winter_hat", EquipmentSlot.HEAD, OutfitSlot.HEAD, new Item.Settings());
    public static final Item CLO_075_WORK_CAP = registerClothing("work_cap", EquipmentSlot.HEAD, OutfitSlot.HEAD, new Item.Settings());
    public static final Item CLO_076_FESTIVE_HAT_WREATH = registerClothing("festive_hat_wreath", EquipmentSlot.HEAD, OutfitSlot.HEADWEAR, new Item.Settings());
    public static final Item CLO_077_HEAD_RIBBON_BOW = registerClothing("head_ribbon_bow", EquipmentSlot.HEAD, OutfitSlot.HEADWEAR, new Item.Settings());

    // ========== EXISTING BLOCKS (already have resources in assets/) ==========
    public static final Block STN_001_CARPENTERS_ASSEMBLY_TABLE = registerBlock("stn_001_carpenters_assembly_table", new Block(woodBlock()));
    public static final Block STN_002_SAWHORSE = registerBlock("stn_002_sawhorse", new Block(woodBlock()));
    public static final Block STN_003_BLACKSMITH_WORKBENCH = registerBlock("stn_003_blacksmith_workbench", new Block(woodBlock()));
    public static final Block STN_004_DOUGH_KNEADING_STATION = registerBlock("stn_004_dough_kneading_station", new Block(woodBlock()));
    public static final Block STN_005_DOUGH_ROLLING_TABLE = registerBlock("stn_005_dough_rolling_table", new Block(woodBlock()));
    public static final Block STN_006_PASTRY_COOLING_RACK = registerBlock("stn_006_pastry_cooling_rack", new Block(woodBlock()));
    public static final Block STN_007_CHEFS_CHOPPING_BLOCK = registerBlock("stn_007_chefs_chopping_block", new Block(woodBlock()));
    public static final Block STN_008_KITCHEN_PREP_COUNTER = registerBlock("stn_008_kitchen_prep_counter", new Block(woodBlock()));
    public static final Block STN_009_TAILORS_CUTTING_TABLE = registerBlock("stn_009_tailors_cutting_table", new Block(woodBlock()));
    public static final Block STN_010_TAILORS_MANNEQUIN = registerBlock("stn_010_tailors_mannequin", new Block(woodBlock()));
    public static final Block STN_011_CLOTHING_REPAIR_STATION = registerBlock("stn_011_clothing_repair_station", new Block(woodBlock()));
    public static final Block STN_012_BRICK_POTTERY_DRYING_RACK = registerBlock("stn_012_brick_pottery_drying_rack", new Block(stoneBlock()));
    public static final Block STN_013_LYE_FILTERING_TABLE = registerBlock("stn_013_lye_filtering_table", new Block(woodBlock()));
    public static final Block STN_014_SOAP_CURING_RACK = registerBlock("stn_014_soap_curing_rack", new Block(woodBlock()));
    public static final Block STN_015_DYE_VAT = registerBlock("stn_015_dye_vat", new Block(woodBlock()));
    public static final Block STR_001_WALL_TOOL_RACK = registerBlock("str_001_wall_tool_rack", new Block(woodBlock()));
    public static final Block STR_002_SMALL_PARTS_ORGANIZER = registerBlock("str_002_small_parts_box", new Block(woodBlock()));
    public static final Block STR_003_EQUIPMENT_PATTERN_CABINET = registerBlock("str_003_equipment_pattern_cabinet", new Block(woodBlock()));
    public static final Block STR_004_LUMBER_PLANK_RACK = registerBlock("str_004_lumber_rack", new Block(woodBlock()));
    public static final Block STR_005_METAL_INGOT_RACK = registerBlock("str_005_metal_stock_rack", new Block(woodBlock()));
    public static final Block STR_006_FABRIC_FIBER_RACK = registerBlock("str_006_textile_rack", new Block(woodBlock()));
    public static final Block STR_007_FLOUR_GRAIN_BIN = registerBlock("str_007_ingredient_bin", new Block(woodBlock()));
    public static final Block STR_008_PASTRY_DISH_SHELF = registerBlock("str_008_prepared_food_shelf", new Block(woodBlock()));
    public static final Block STR_009_CONSTRUCTION_MATERIALS_CRATE = registerBlock("str_009_masonry_material_container", new Block(woodBlock()));
    public static final Block NEW_049_WOODEN_TABLE = registerBlock("new_049_wooden_table", new Block(woodBlock()));
    public static final Block NEW_050_WOODEN_CHAIR = registerBlock("new_050_wooden_chair", new Block(woodBlock()));
    public static final Block NEW_051_WARDROBE = registerBlock("new_051_wardrobe", new Block(woodBlock()));
    public static final Block NEW_052_TOILET = registerBlock("toilet", new Block(woodBlock()));
    public static final Block NEW_053_SHOWER = registerBlock("shower", new Block(woodBlock()));

    // ========== BLOCKITEM FOR NEW BLOCKS (cat4_new_blocks) ==========
    public static final BlockItem ITEM_NEW_045_SPINNING_WHEEL = registerBlockItem("new_045_spinning_wheel", new BlockItem(NpcLifeBlocks.NEW_045_SPINNING_WHEEL, new Item.Settings()));
    public static final BlockItem ITEM_NEW_046_SEWING_TABLE = registerBlockItem("new_046_sewing_table", new BlockItem(NpcLifeBlocks.NEW_046_SEWING_TABLE, new Item.Settings()));
    public static final BlockItem ITEM_NEW_047_POTTERY_WHEEL = registerBlockItem("new_047_pottery_wheel", new BlockItem(NpcLifeBlocks.NEW_047_POTTERY_WHEEL, new Item.Settings()));
    public static final BlockItem ITEM_NEW_048_SOAP_VAT = registerBlockItem("new_048_soap_vat", new BlockItem(NpcLifeBlocks.NEW_048_SOAP_VAT, new Item.Settings()));
    public static final BlockItem ITEM_LOG_001_SETTLEMENT_BOARD = registerBlockItem("log_001_settlement_board", new BlockItem(NpcLifeBlocks.LOG_001_SETTLEMENT_BOARD, new Item.Settings()));
    public static final BlockItem ITEM_DOM_001_DINING_TABLE = registerBlockItem("dom_001_dining_table", new BlockItem(NpcLifeBlocks.DOM_001_DINING_TABLE, new Item.Settings()));
    public static final BlockItem ITEM_DOM_002_KITCHEN_TABLE = registerBlockItem("dom_002_kitchen_table", new BlockItem(NpcLifeBlocks.DOM_002_KITCHEN_TABLE, new Item.Settings()));
    public static final BlockItem ITEM_DOM_003_BENCH_STOOL = registerBlockItem("dom_003_bench_stool", new BlockItem(NpcLifeBlocks.DOM_003_BENCH_STOOL, new Item.Settings()));
    public static final BlockItem ITEM_DOM_004_ARMCHAIR = registerBlockItem("dom_004_armchair", new BlockItem(NpcLifeBlocks.DOM_004_ARMCHAIR, new Item.Settings()));
    public static final BlockItem ITEM_DOM_005_NIGHTSTAND = registerBlockItem("dom_005_nightstand", new BlockItem(NpcLifeBlocks.DOM_005_NIGHTSTAND, new Item.Settings()));
    public static final BlockItem ITEM_DOM_006_WOVEN_RUG = registerBlockItem("dom_006_woven_rug", new BlockItem(NpcLifeBlocks.DOM_006_WOVEN_RUG, new Item.Settings()));
    public static final BlockItem ITEM_DOM_007_WALL_SHELF = registerBlockItem("dom_007_wall_shelf", new BlockItem(NpcLifeBlocks.DOM_007_WALL_SHELF, new Item.Settings()));
    public static final BlockItem ITEM_DOM_008_HOME_HEARTH = registerBlockItem("dom_008_home_hearth", new BlockItem(NpcLifeBlocks.DOM_008_HOME_HEARTH, new Item.Settings()));
    public static final BlockItem ITEM_DOM_009_WATER_BARREL = registerBlockItem("dom_009_water_barrel", new BlockItem(NpcLifeBlocks.DOM_009_WATER_BARREL, new Item.Settings()));
    public static final BlockItem ITEM_DOM_011_WASHBASIN = registerBlockItem("dom_011_washbasin", new BlockItem(NpcLifeBlocks.DOM_011_WASHBASIN, new Item.Settings()));
    public static final BlockItem ITEM_DOM_014_RIVER_WATER_DOCK = registerBlockItem("dom_014_river_water_dock", new BlockItem(NpcLifeBlocks.DOM_014_RIVER_WATER_DOCK, new Item.Settings()));
    public static final BlockItem ITEM_DOM_015_LAUNDRY_BASKET = registerBlockItem("dom_015_laundry_basket", new BlockItem(NpcLifeBlocks.DOM_015_LAUNDRY_BASKET, new Item.Settings()));
    public static final BlockItem ITEM_DOM_016_WASH_TUB = registerBlockItem("dom_016_wash_tub", new BlockItem(NpcLifeBlocks.DOM_016_WASH_TUB, new Item.Settings()));
    public static final BlockItem ITEM_DOM_017_DRYING_RACK = registerBlockItem("dom_017_drying_rack", new BlockItem(NpcLifeBlocks.DOM_017_DRYING_RACK, new Item.Settings()));
    public static final BlockItem ITEM_DOM_018_CLOTHESLINE = registerBlockItem("dom_018_clothesline", new BlockItem(NpcLifeBlocks.DOM_018_CLOTHESLINE, new Item.Settings()));
    public static final BlockItem ITEM_DOM_020_IRONING_BOARD = registerBlockItem("dom_020_ironing_board", new BlockItem(NpcLifeBlocks.DOM_020_IRONING_BOARD, new Item.Settings()));
    public static final BlockItem ITEM_DOM_025_TRASH_BIN = registerBlockItem("dom_025_trash_bin", new BlockItem(NpcLifeBlocks.DOM_025_TRASH_BIN, new Item.Settings()));
    public static final BlockItem ITEM_DOM_026_OUTDOOR_WASTE_CONTAINER = registerBlockItem("dom_026_outdoor_waste_container", new BlockItem(NpcLifeBlocks.DOM_026_OUTDOOR_WASTE_CONTAINER, new Item.Settings()));
    public static final BlockItem ITEM_DOM_031_BREADBOX = registerBlockItem("dom_031_breadbox", new BlockItem(NpcLifeBlocks.DOM_031_BREADBOX, new Item.Settings()));
    public static final BlockItem ITEM_DOM_032_BEVERAGE_KEG = registerBlockItem("dom_032_beverage_keg", new BlockItem(NpcLifeBlocks.DOM_032_BEVERAGE_KEG, new Item.Settings()));
    public static final BlockItem ITEM_DOM_033_ICEBOX = registerBlockItem("dom_033_icebox", new BlockItem(NpcLifeBlocks.DOM_033_ICEBOX, new Item.Settings()));
    public static final BlockItem ITEM_DOM_034_CERAMIC_STORAGE_JAR = registerBlockItem("dom_034_ceramic_storage_jar", new BlockItem(NpcLifeBlocks.DOM_034_CERAMIC_STORAGE_JAR, new Item.Settings()));

    // ========== BLOCKITEM FOR EXISTING BLOCKS ==========
    public static final BlockItem ITEM_STN_001_CARPENTERS_ASSEMBLY_TABLE = registerBlockItem("stn_001_carpenters_assembly_table", new BlockItem(STN_001_CARPENTERS_ASSEMBLY_TABLE, new Item.Settings()));
    public static final BlockItem ITEM_STN_002_SAWHORSE = registerBlockItem("stn_002_sawhorse", new BlockItem(STN_002_SAWHORSE, new Item.Settings()));
    public static final BlockItem ITEM_STN_003_BLACKSMITH_WORKBENCH = registerBlockItem("stn_003_blacksmith_workbench", new BlockItem(STN_003_BLACKSMITH_WORKBENCH, new Item.Settings()));
    public static final BlockItem ITEM_STN_004_DOUGH_KNEADING_STATION = registerBlockItem("stn_004_dough_kneading_station", new BlockItem(STN_004_DOUGH_KNEADING_STATION, new Item.Settings()));
    public static final BlockItem ITEM_STN_005_DOUGH_ROLLING_TABLE = registerBlockItem("stn_005_dough_rolling_table", new BlockItem(STN_005_DOUGH_ROLLING_TABLE, new Item.Settings()));
    public static final BlockItem ITEM_STN_006_PASTRY_COOLING_RACK = registerBlockItem("stn_006_pastry_cooling_rack", new BlockItem(STN_006_PASTRY_COOLING_RACK, new Item.Settings()));
    public static final BlockItem ITEM_STN_007_CHEFS_CHOPPING_BLOCK = registerBlockItem("stn_007_chefs_chopping_block", new BlockItem(STN_007_CHEFS_CHOPPING_BLOCK, new Item.Settings()));
    public static final BlockItem ITEM_STN_008_KITCHEN_PREP_COUNTER = registerBlockItem("stn_008_kitchen_prep_counter", new BlockItem(STN_008_KITCHEN_PREP_COUNTER, new Item.Settings()));
    public static final BlockItem ITEM_STN_009_TAILORS_CUTTING_TABLE = registerBlockItem("stn_009_tailors_cutting_table", new BlockItem(STN_009_TAILORS_CUTTING_TABLE, new Item.Settings()));
    public static final BlockItem ITEM_STN_010_TAILORS_MANNEQUIN = registerBlockItem("stn_010_tailors_mannequin", new BlockItem(STN_010_TAILORS_MANNEQUIN, new Item.Settings()));
    public static final BlockItem ITEM_STN_011_CLOTHING_REPAIR_STATION = registerBlockItem("stn_011_clothing_repair_station", new BlockItem(STN_011_CLOTHING_REPAIR_STATION, new Item.Settings()));
    public static final BlockItem ITEM_STN_012_BRICK_POTTERY_DRYING_RACK = registerBlockItem("stn_012_brick_pottery_drying_rack", new BlockItem(STN_012_BRICK_POTTERY_DRYING_RACK, new Item.Settings()));
    public static final BlockItem ITEM_STN_013_LYE_FILTERING_TABLE = registerBlockItem("stn_013_lye_filtering_table", new BlockItem(STN_013_LYE_FILTERING_TABLE, new Item.Settings()));
    public static final BlockItem ITEM_STN_014_SOAP_CURING_RACK = registerBlockItem("stn_014_soap_curing_rack", new BlockItem(STN_014_SOAP_CURING_RACK, new Item.Settings()));
    public static final BlockItem ITEM_STN_015_DYE_VAT = registerBlockItem("stn_015_dye_vat", new BlockItem(STN_015_DYE_VAT, new Item.Settings()));
    public static final BlockItem ITEM_STR_001_WALL_TOOL_RACK = registerBlockItem("str_001_wall_tool_rack", new BlockItem(STR_001_WALL_TOOL_RACK, new Item.Settings()));
    public static final BlockItem ITEM_STR_002_SMALL_PARTS_ORGANIZER = registerBlockItem("str_002_small_parts_box", new BlockItem(STR_002_SMALL_PARTS_ORGANIZER, new Item.Settings()));
    public static final BlockItem ITEM_STR_003_EQUIPMENT_PATTERN_CABINET = registerBlockItem("str_003_equipment_pattern_cabinet", new BlockItem(STR_003_EQUIPMENT_PATTERN_CABINET, new Item.Settings()));
    public static final BlockItem ITEM_STR_004_LUMBER_PLANK_RACK = registerBlockItem("str_004_lumber_rack", new BlockItem(STR_004_LUMBER_PLANK_RACK, new Item.Settings()));
    public static final BlockItem ITEM_STR_005_METAL_INGOT_RACK = registerBlockItem("str_005_metal_stock_rack", new BlockItem(STR_005_METAL_INGOT_RACK, new Item.Settings()));
    public static final BlockItem ITEM_STR_006_FABRIC_FIBER_RACK = registerBlockItem("str_006_textile_rack", new BlockItem(STR_006_FABRIC_FIBER_RACK, new Item.Settings()));
    public static final BlockItem ITEM_STR_007_FLOUR_GRAIN_BIN = registerBlockItem("str_007_ingredient_bin", new BlockItem(STR_007_FLOUR_GRAIN_BIN, new Item.Settings()));
    public static final BlockItem ITEM_STR_008_PASTRY_DISH_SHELF = registerBlockItem("str_008_prepared_food_shelf", new BlockItem(STR_008_PASTRY_DISH_SHELF, new Item.Settings()));
    public static final BlockItem ITEM_STR_009_CONSTRUCTION_MATERIALS_CRATE = registerBlockItem("str_009_masonry_material_container", new BlockItem(STR_009_CONSTRUCTION_MATERIALS_CRATE, new Item.Settings()));
    public static final BlockItem ITEM_NEW_049_WOODEN_TABLE = registerBlockItem("new_049_wooden_table", new BlockItem(NEW_049_WOODEN_TABLE, new Item.Settings()));
    public static final BlockItem ITEM_NEW_050_WOODEN_CHAIR = registerBlockItem("new_050_wooden_chair", new BlockItem(NEW_050_WOODEN_CHAIR, new Item.Settings()));
    public static final BlockItem ITEM_NEW_051_WARDROBE = registerBlockItem("new_051_wardrobe", new BlockItem(NEW_051_WARDROBE, new Item.Settings()));
    public static final BlockItem ITEM_NEW_052_TOILET = registerBlockItem("toilet", new BlockItem(NEW_052_TOILET, new Item.Settings()));
    public static final BlockItem ITEM_NEW_053_SHOWER = registerBlockItem("shower", new BlockItem(NEW_053_SHOWER, new Item.Settings()));

    private static AbstractBlock.Settings woodBlock() {
        return AbstractBlock.Settings.create().mapColor(MapColor.OAK_TAN).hardness(2.0f).resistance(3.0f).nonOpaque();
    }

    private static AbstractBlock.Settings stoneBlock() {
        return AbstractBlock.Settings.create().mapColor(MapColor.STONE_GRAY).hardness(3.5f).resistance(6.0f).nonOpaque();
    }

    private static Block registerBlock(String name, Block block) {
        return Registry.register(Registries.BLOCK, Identifier.of(NpcLifeMod.MOD_ID, name), block);
    }
}
