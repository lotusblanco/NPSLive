package com.npclife.registry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Canonical M1 catalog of all custom NPC Life blocks, tools, items, clothing, accessories, dyes,
 * domestic objects (excluding removed DOM-010), and byproducts.
 * Vanilla items (flint, string, shears, bowl, crafting_table, etc.) are intentionally excluded.
 */
public final class NpcLifeCatalog {
    public enum Category {
        TOOL,
        COMPONENT,
        DYE,
        CLOTHING,
        ACCESSORY,
        DOMESTIC_ITEM,
        BYPRODUCT,
        STATION_BLOCK,
        STORAGE_BLOCK,
        DOMESTIC_BLOCK,
        BOARD_BLOCK
    }

    public enum BlockBehavior {
        NONE,
        DECORATIVE_OR_UTILITY,
        NPC_STATION_LOCKED
    }

    public record Entry(
            String canonicalId,
            String registryPath,
            Category category,
            String nameRu,
            String nameEn,
            String textureRef,
            int maxStackSize,
            int maxDamage,
            BlockBehavior blockBehavior
    ) {
        public boolean isBlock() {
            return blockBehavior != BlockBehavior.NONE;
        }

        public boolean isTool() {
            return maxDamage > 0;
        }
    }

    private static final List<Entry> ALL_ENTRIES;
    private static final List<Entry> BLOCK_ENTRIES;
    private static final List<Entry> STANDALONE_ITEM_ENTRIES;
    private static final Map<String, Entry> BY_CANONICAL_ID;
    private static final Map<String, Entry> BY_REGISTRY_PATH;

    static {
        List<Entry> list = new ArrayList<>();

        // === Stage 1 & 4A Custom Tools (tools_4a.json; MOD-023 vanilla shears excluded) ===
        tool(list, "NEW-002", "saw", "Пила", "Saw", "minecraft:item/iron_axe", 220);
        tool(list, "NEW-004", "hammer", "Молоток", "Hammer", "minecraft:item/iron_pickaxe", 260);
        tool(list, "NEW-005", "knife", "Нож", "Knife", "minecraft:item/iron_sword", 180);
        tool(list, "NEW-006", "needle", "Игла", "Needle", "minecraft:item/iron_nugget", 120);
        tool(list, "NEW-007", "mortar_and_pestle", "Ступка и пестик", "Mortar and Pestle", "minecraft:item/bowl", 200);

        tool(list, "TOOL-001", "blacksmith_tongs", "Кузнечные клещи", "Blacksmith Tongs", "minecraft:item/shears", 320);
        tool(list, "TOOL-002", "heavy_smithing_hammer", "Кузнечный молот (тяжёлый)", "Heavy Smithing Hammer", "minecraft:item/iron_pickaxe", 400);
        tool(list, "TOOL-003", "metal_file", "Напильник по металлу", "Metal File", "minecraft:item/iron_ingot", 240);
        tool(list, "TOOL-004", "punch_and_chisel", "Пробойник и кузнечное зубило", "Punch and Chisel", "minecraft:item/iron_shovel", 280);
        tool(list, "TOOL-005", "hand_plane", "Ручной рубанок", "Hand Plane", "minecraft:item/iron_hoe", 240);
        tool(list, "TOOL-006", "wood_chisel", "Стамеска", "Wood Chisel", "minecraft:item/iron_shovel", 220);
        tool(list, "TOOL-007", "wooden_mallet", "Деревянная киянка", "Wooden Mallet", "minecraft:item/wooden_axe", 190);
        tool(list, "TOOL-008", "carpenter_square", "Столярный угольник", "Carpenter Square", "minecraft:item/stick", 350);
        tool(list, "TOOL-009", "rolling_pin", "Скалка", "Rolling Pin", "minecraft:item/stick", 260);
        tool(list, "TOOL-010", "flour_sieve", "Мучное сито", "Flour Sieve", "minecraft:item/bowl", 180);
        tool(list, "TOOL-011", "baking_pan", "Форма для выпечки и противень", "Baking Pan", "minecraft:item/iron_ingot", 360);
        tool(list, "TOOL-012", "bread_peel", "Хлебная лопата", "Bread Peel", "minecraft:item/wooden_shovel", 220);
        tool(list, "TOOL-013", "kitchen_knife", "Кухонный нож", "Kitchen Knife", "minecraft:item/iron_sword", 260);
        tool(list, "TOOL-014", "cutting_board", "Разделочная доска", "Cutting Board", "minecraft:item/bowl", 240);
        tool(list, "TOOL-015", "frying_pan", "Сковорода", "Frying Pan", "minecraft:item/iron_shovel", 380);
        tool(list, "TOOL-016", "cooking_pot_ladle", "Кухонная кастрюля и половник", "Cooking Pot and Ladle", "minecraft:item/cauldron", 400);
        tool(list, "TOOL-017", "carding_combs", "Чесальные гребни", "Carding Combs", "minecraft:item/wooden_hoe", 210);
        tool(list, "TOOL-018", "hand_spindle", "Ручное веретено", "Hand Spindle", "minecraft:item/stick", 240);
        tool(list, "TOOL-019", "weaving_shuttle", "Ткацкий челнок", "Weaving Shuttle", "minecraft:item/stick", 250);
        tool(list, "TOOL-020", "tailor_shears", "Портновские ножницы", "Tailor Shears", "minecraft:item/shears", 270);
        tool(list, "TOOL-021", "thimble", "Напёрсток", "Thimble", "minecraft:item/copper_ingot", 400);
        tool(list, "TOOL-022", "leather_awl", "Шило (кожевенное)", "Leather Awl", "minecraft:item/iron_nugget", 220);
        tool(list, "TOOL-023", "measuring_tape_chalk", "Измерительная лента и мел", "Measuring Tape and Chalk", "minecraft:item/string", 160);
        tool(list, "TOOL-024", "stone_chisel_mallet", "Каменное зубило и киянка", "Stone Chisel and Mallet", "minecraft:item/iron_pickaxe", 280);
        tool(list, "TOOL-025", "trowel", "Мастерок (кельма)", "Trowel", "minecraft:item/iron_shovel", 250);
        tool(list, "TOOL-026", "brick_mold", "Форма для кирпичей и черепицы", "Brick Mold", "minecraft:item/brick", 240);
        tool(list, "TOOL-027", "glass_cutter_scraper", "Стеклорез и скребок керамиста", "Glass Cutter and Scraper", "minecraft:item/amethyst_shard", 200);
        tool(list, "TOOL-028", "wooden_paddle", "Деревянная мешалка (весло)", "Wooden Paddle", "minecraft:item/wooden_shovel", 210);
        tool(list, "TOOL-029", "soap_mold", "Форма для мыла и свечей", "Soap Mold", "minecraft:item/honeycomb", 250);
        tool(list, "TOOL-030", "soap_wire_cutter", "Струнный резак для мыла", "Soap Wire Cutter", "minecraft:item/string", 190);
        tool(list, "TOOL-031", "filter_measuring_cup", "Фильтр и мерная ёмкость", "Filter and Measuring Cup", "minecraft:item/glass_bottle", 180);

        // === Stage 1 Materials & Consumables (NEW-001 flint, NEW-028 string excluded as vanilla) ===
        comp(list, "NEW-008", "iron_plate", "Железная пластина", "Iron Plate", "minecraft:item/iron_ingot");
        comp(list, "NEW-009", "gold_plate", "Золотая пластина", "Gold Plate", "minecraft:item/gold_ingot");
        comp(list, "NEW-010", "copper_plate", "Медная пластина", "Copper Plate", "minecraft:item/copper_ingot");
        comp(list, "NEW-011", "nails", "Гвозди", "Nails", "minecraft:item/iron_nugget");
        comp(list, "NEW-012", "brackets", "Скобы", "Brackets", "minecraft:item/iron_ingot");
        comp(list, "NEW-013", "hinges", "Петли", "Hinges", "minecraft:item/iron_ingot");
        comp(list, "NEW-014", "rivets", "Заклёпки", "Rivets", "minecraft:item/iron_nugget");
        comp(list, "NEW-015", "metal_fasteners", "Металлические крепления", "Metal Fasteners", "minecraft:item/iron_ingot");
        comp(list, "NEW-016", "metal_handle", "Металлическая рукоять", "Metal Handle", "minecraft:item/stick");
        comp(list, "NEW-017", "iron_pickaxe_head", "Наконечник кирки (железный)", "Iron Pickaxe Head", "minecraft:item/iron_ingot");
        comp(list, "NEW-018", "iron_blade", "Железный клинок", "Iron Blade", "minecraft:item/iron_ingot");
        comp(list, "NEW-019", "arrowhead", "Наконечник стрелы", "Arrowhead", "minecraft:item/flint");
        comp(list, "NEW-020", "wooden_pin", "Штифты (деревянные)", "Wooden Pins", "minecraft:item/stick");
        comp(list, "NEW-021", "wooden_handle", "Рукоять (деревянная)", "Wooden Handle", "minecraft:item/stick");
        comp(list, "NEW-022", "thin_planks", "Тонкие доски", "Thin Planks", "minecraft:item/stick");
        comp(list, "NEW-023", "wooden_frame", "Рама (деревянная)", "Wooden Frame", "minecraft:item/item_frame");
        comp(list, "NEW-024", "furniture_legs", "Ножки мебели", "Furniture Legs", "minecraft:item/stick");
        comp(list, "NEW-025", "wooden_blank", "Деревянная заготовка", "Wooden Blank", "minecraft:item/stick");
        comp(list, "NEW-026", "wooden_fasteners", "Деревянные крепления", "Wooden Fasteners", "minecraft:item/stick");
        comp(list, "NEW-027", "yarn", "Пряжа", "Yarn", "minecraft:item/string");
        comp(list, "NEW-029", "rope", "Верёвка", "Rope", "minecraft:item/lead");
        comp(list, "NEW-030", "cloth", "Ткань", "Cloth", "minecraft:item/paper");
        comp(list, "NEW-031", "heavy_cloth", "Плотная ткань", "Heavy Cloth", "minecraft:item/leather");
        comp(list, "NEW-032", "leather_straps", "Кожаные ремешки", "Leather Straps", "minecraft:item/leather");
        comp(list, "NEW-033", "textile_pattern", "Текстильная заготовка", "Textile Pattern", "minecraft:item/paper");
        comp(list, "NEW-034", "flour", "Мука", "Flour", "minecraft:item/sugar");
        comp(list, "NEW-035", "starter", "Закваска", "Sourdough Starter", "minecraft:item/bowl");
        comp(list, "NEW-036", "dough", "Тесто", "Dough", "minecraft:item/bread");
        comp(list, "NEW-037", "sweet_dough", "Сладкое тесто", "Sweet Dough", "minecraft:item/cookie");
        comp(list, "NEW-038", "butter", "Сливочное масло", "Butter", "minecraft:item/honeycomb");
        comp(list, "NEW-039", "lye", "Щёлок", "Lye", "minecraft:item/glass_bottle");
        comp(list, "NEW-040", "fat_base", "Жировая основа", "Fat Base", "minecraft:item/slime_ball");
        comp(list, "NEW-041", "soap", "Мыло", "Soap", "minecraft:item/white_dye");
        comp(list, "NEW-042", "hygiene_kit", "Средство гигиены", "Hygiene Kit", "minecraft:item/white_dye");
        comp(list, "NEW-043", "cleaning_agent", "Средство для уборки", "Cleaning Agent", "minecraft:item/potion");
        comp(list, "NEW-044", "utility_solution", "Хозяйственный раствор", "Utility Solution", "minecraft:item/potion");

        // === Stage 3 Intermediate Components (NEW-054..060) ===
        comp(list, "NEW-054", "sole", "Подошва", "Shoe Sole", "minecraft:item/leather");
        comp(list, "NEW-055", "buckle_clasp", "Пряжка / Металлическая застёжка", "Metal Buckle / Clasp", "minecraft:item/iron_nugget");
        comp(list, "NEW-056", "lace_trim", "Кружевная тесьма", "Lace Trim", "minecraft:item/string");
        comp(list, "NEW-057", "jewelry_chain", "Ювелирная цепочка", "Jewelry Chain", "minecraft:item/gold_nugget");
        comp(list, "NEW-058", "ceramic_beads", "Керамические бусины", "Ceramic Beads", "minecraft:item/clay_ball");
        comp(list, "NEW-059", "glass_lens", "Стеклянная линза", "Glass Lens", "minecraft:item/amethyst_shard");
        comp(list, "NEW-060", "wooden_frame_blank", "Деревянная оправа / заготовка", "Wooden Frame Blank", "minecraft:item/stick");

        // === Stage 3 Natural Dyes (DYE-001..007) ===
        dye(list, "DYE-001", "cream_dye", "Кремовый краситель", "Cream Dye", "minecraft:item/white_dye");
        dye(list, "DYE-002", "linen_dye", "Льняной краситель", "Linen Dye", "minecraft:item/white_dye");
        dye(list, "DYE-003", "beige_dye", "Бежевый краситель", "Beige Dye", "minecraft:item/yellow_dye");
        dye(list, "DYE-004", "dark_brown_dye", "Тёмно-коричневый краситель", "Dark Brown Dye", "minecraft:item/brown_dye");
        dye(list, "DYE-005", "light_brown_dye", "Светло-коричневый краситель", "Light Brown Dye", "minecraft:item/brown_dye");
        dye(list, "DYE-006", "sand_dye", "Песочный краситель", "Sand Dye", "minecraft:item/yellow_dye");
        dye(list, "DYE-007", "flesh_dye", "Телесный краситель", "Flesh Tone Dye", "minecraft:item/orange_dye");

        // === Stage 3 Clothing (CLO-001..077) ===
        clo(list, "CLO-001", "shirt_everyday", "Рубашка повседневная", "Everyday Shirt", "minecraft:item/leather_chestplate");
        clo(list, "CLO-002", "shirt_work", "Рабочая рубашка", "Work Shirt", "minecraft:item/leather_chestplate");
        clo(list, "CLO-003", "shirt_festive", "Праздничная рубашка", "Festive Shirt", "minecraft:item/leather_chestplate");
        clo(list, "CLO-004", "tshirt", "Футболка", "T-Shirt", "minecraft:item/leather_chestplate");
        clo(list, "CLO-005", "tank_top", "Майка", "Tank Top", "minecraft:item/leather_chestplate");
        clo(list, "CLO-006", "vest_everyday", "Жилет повседневный", "Everyday Vest", "minecraft:item/leather_chestplate");
        clo(list, "CLO-007", "vest_work", "Рабочий жилет", "Work Vest", "minecraft:item/leather_chestplate");
        clo(list, "CLO-008", "tunic", "Туника", "Tunic", "minecraft:item/leather_chestplate");
        clo(list, "CLO-009", "knitted_cardigan", "Кофта вязаная", "Knitted Cardigan", "minecraft:item/leather_chestplate");
        clo(list, "CLO-010", "warm_sweater", "Тёплый свитер", "Warm Sweater", "minecraft:item/leather_chestplate");
        clo(list, "CLO-011", "leather_jacket", "Кожаная куртка", "Leather Jacket", "minecraft:item/leather_chestplate");
        clo(list, "CLO-012", "insulated_jacket", "Утеплённая куртка", "Insulated Jacket", "minecraft:item/leather_chestplate");
        clo(list, "CLO-013", "travel_cloak", "Дорожный плащ", "Travel Cloak", "minecraft:item/leather_chestplate");
        clo(list, "CLO-014", "winter_coat", "Зимнее пальто", "Winter Coat", "minecraft:item/leather_chestplate");
        clo(list, "CLO-015", "household_apron", "Бытовой фартук", "Household Apron", "minecraft:item/leather_chestplate");
        clo(list, "CLO-016", "leather_work_apron", "Рабочий кожаный фартук", "Leather Work Apron", "minecraft:item/leather_chestplate");
        clo(list, "CLO-017", "bathrobe", "Домашний халат", "Home Robe", "minecraft:item/leather_chestplate");
        clo(list, "CLO-018", "poncho", "Накидка / Пончо", "Cape / Poncho", "minecraft:item/leather_chestplate");
        clo(list, "CLO-019", "blouse", "Блузка", "Blouse", "minecraft:item/leather_chestplate");
        clo(list, "CLO-020", "festive_blouse", "Праздничная блузка", "Festive Blouse", "minecraft:item/leather_chestplate");
        clo(list, "CLO-021", "corset", "Корсет", "Corset", "minecraft:item/leather_chestplate");

        clo(list, "CLO-022", "trousers_everyday", "Обычные брюки", "Everyday Trousers", "minecraft:item/leather_leggings");
        clo(list, "CLO-023", "trousers_work", "Рабочие брюки", "Work Trousers", "minecraft:item/leather_leggings");
        clo(list, "CLO-024", "trousers_slim", "Узкие брюки", "Slim Trousers", "minecraft:item/leather_leggings");
        clo(list, "CLO-025", "trousers_wide", "Широкие брюки", "Wide Trousers", "minecraft:item/leather_leggings");
        clo(list, "CLO-026", "shorts", "Шорты", "Shorts", "minecraft:item/leather_leggings");
        clo(list, "CLO-027", "home_pants", "Домашние штаны", "Lounge Pants", "minecraft:item/leather_leggings");
        clo(list, "CLO-028", "skirt_classic", "Юбка классическая", "Classic Skirt", "minecraft:item/leather_leggings");
        clo(list, "CLO-029", "skirt_long", "Длинная юбка", "Long Skirt", "minecraft:item/leather_leggings");
        clo(list, "CLO-030", "skirt_short", "Короткая юбка", "Short Skirt", "minecraft:item/leather_leggings");

        clo(list, "CLO-031", "dress_everyday", "Повседневное платье", "Everyday Dress", "minecraft:item/leather_chestplate");
        clo(list, "CLO-032", "dress_festive", "Праздничное платье", "Festive Dress", "minecraft:item/leather_chestplate");
        clo(list, "CLO-033", "summer_sundress", "Летний сарафан", "Summer Sundress", "minecraft:item/leather_chestplate");
        clo(list, "CLO-034", "work_coveralls", "Рабочий комбинезон", "Work Coveralls", "minecraft:item/leather_chestplate");

        clo(list, "CLO-035", "slippers", "Домашние тапочки", "Home Slippers", "minecraft:item/leather_boots");
        clo(list, "CLO-036", "sandals", "Сандалии", "Sandals", "minecraft:item/leather_boots");
        clo(list, "CLO-037", "shoes_everyday", "Повседневные туфли", "Everyday Shoes", "minecraft:item/leather_boots");
        clo(list, "CLO-038", "shoes_festive", "Праздничные туфли", "Festive Shoes", "minecraft:item/leather_boots");
        clo(list, "CLO-039", "ankle_boots", "Короткие ботинки", "Ankle Boots", "minecraft:item/leather_boots");
        clo(list, "CLO-040", "leather_boots", "Кожаные ботинки", "Leather Boots", "minecraft:item/leather_boots");
        clo(list, "CLO-041", "work_boots", "Рабочие ботинки", "Work Boots", "minecraft:item/leather_boots");
        clo(list, "CLO-042", "tall_boots", "Высокие сапоги", "Tall Boots", "minecraft:item/leather_boots");

        clo(list, "CLO-043", "bra_classic", "Классический бюстгальтер", "Classic Bra", "minecraft:item/paper");
        clo(list, "CLO-044", "bra_sports", "Спортивный бюстгальтер", "Sports Bra", "minecraft:item/paper");
        clo(list, "CLO-045", "bra_soft", "Мягкий бюстгальтер", "Soft Bra", "minecraft:item/paper");
        clo(list, "CLO-046", "bra_lace", "Кружевной бюстгальтер", "Lace Bra", "minecraft:item/paper");
        clo(list, "CLO-047", "bra_simple_tie", "Простой тканевый бюстгальтер", "Simple Tie Bra", "minecraft:item/paper");

        clo(list, "CLO-048", "briefs_classic", "Классические трусы", "Classic Briefs", "minecraft:item/paper");
        clo(list, "CLO-049", "boyshorts", "Трусы-шортики", "Boyshorts", "minecraft:item/paper");
        clo(list, "CLO-050", "briefs_fitted", "Облегающие трусы", "Fitted Briefs", "minecraft:item/paper");
        clo(list, "CLO-051", "briefs_loose", "Свободные трусы", "Loose Briefs", "minecraft:item/paper");
        clo(list, "CLO-052", "briefs_high_waist", "Высокие трусы", "High-Waist Briefs", "minecraft:item/paper");
        clo(list, "CLO-053", "briefs_low_waist", "Низкие трусы", "Low-Waist Briefs", "minecraft:item/paper");
        clo(list, "CLO-054", "briefs_sports", "Спортивные трусы", "Sports Briefs", "minecraft:item/paper");
        clo(list, "CLO-055", "mens_briefs_classic", "Мужские классические трусы", "Men's Classic Briefs", "minecraft:item/paper");
        clo(list, "CLO-056", "mens_boxers_loose", "Свободные семейные трусы", "Loose Boxers", "minecraft:item/paper");
        clo(list, "CLO-057", "mens_boxers_fitted", "Облегающие боксеры", "Fitted Boxer Briefs", "minecraft:item/paper");
        clo(list, "CLO-058", "thermal_longjohns", "Утеплённые подштанники", "Thermal Long Johns", "minecraft:item/leather_leggings");

        clo(list, "CLO-059", "socks_simple", "Простые носки", "Simple Socks", "minecraft:item/leather_boots");
        clo(list, "CLO-060", "socks_short", "Короткие носки", "Ankle Socks", "minecraft:item/leather_boots");
        clo(list, "CLO-061", "socks_warm", "Плотные тёплые носки", "Warm Wool Socks", "minecraft:item/leather_boots");
        clo(list, "CLO-062", "socks_knee_high", "Длинные носки (гольфы)", "Knee-High Socks", "minecraft:item/leather_boots");
        clo(list, "CLO-063", "stockings", "Чулки", "Stockings", "minecraft:item/leather_boots");

        clo(list, "CLO-064", "hat_regular", "Обычная шляпа", "Regular Hat", "minecraft:item/leather_helmet");
        clo(list, "CLO-065", "hat_straw", "Соломенная шляпа", "Straw Hat", "minecraft:item/leather_helmet");
        clo(list, "CLO-066", "hat_wide_brim", "Широкополая шляпа", "Wide-Brim Hat", "minecraft:item/leather_helmet");
        clo(list, "CLO-067", "cap", "Кепка", "Cap", "minecraft:item/leather_helmet");
        clo(list, "CLO-068", "beret", "Берет", "Beret", "minecraft:item/leather_helmet");
        clo(list, "CLO-069", "hood", "Капюшон", "Hood", "minecraft:item/leather_helmet");
        clo(list, "CLO-070", "headband_cloth", "Тканевая повязка", "Cloth Headband", "minecraft:item/leather_helmet");
        clo(list, "CLO-071", "bandana", "Бандана", "Bandana", "minecraft:item/leather_helmet");
        clo(list, "CLO-072", "headscarf", "Платок на голову", "Headscarf", "minecraft:item/leather_helmet");
        clo(list, "CLO-073", "beanie_knitted", "Вязаная шапка", "Knitted Beanie", "minecraft:item/leather_helmet");
        clo(list, "CLO-074", "winter_hat", "Зимняя шапка", "Winter Hat", "minecraft:item/leather_helmet");
        clo(list, "CLO-075", "work_cap", "Рабочая шапка / повязка", "Work Cap", "minecraft:item/leather_helmet");
        clo(list, "CLO-076", "festive_hat_wreath", "Праздничная шляпка / венок", "Festive Hat / Wreath", "minecraft:item/leather_helmet");
        clo(list, "CLO-077", "head_ribbon_bow", "Декоративная лента / бант на голову", "Head Ribbon / Bow", "minecraft:item/leather_helmet");

        // === Stage 3 Accessories (ACC-001..032) ===
        acc(list, "ACC-001", "beaded_necklace", "Ожерелье из бусин", "Beaded Necklace", "minecraft:item/gold_nugget");
        acc(list, "ACC-002", "metal_chain", "Металлическая цепочка", "Metal Chain", "minecraft:item/gold_nugget");
        acc(list, "ACC-003", "metal_pendant", "Подвеска металлическая", "Metal Pendant", "minecraft:item/gold_nugget");
        acc(list, "ACC-004", "gemstone_pendant", "Кулон с декоративным камнем", "Gemstone Pendant", "minecraft:item/amethyst_shard");
        acc(list, "ACC-005", "metal_earrings", "Серьги металлические", "Metal Earrings", "minecraft:item/gold_nugget");
        acc(list, "ACC-006", "ceramic_earrings", "Серьги керамические", "Ceramic Earrings", "minecraft:item/clay_ball");
        acc(list, "ACC-007", "metal_bracelet", "Браслет металлический", "Metal Bracelet", "minecraft:item/gold_ingot");
        acc(list, "ACC-008", "wooden_leather_bracelet", "Браслет деревянный / кожаный", "Wooden / Leather Bracelet", "minecraft:item/leather");
        acc(list, "ACC-009", "metal_ring", "Кольцо металлическое", "Metal Ring", "minecraft:item/gold_nugget");
        acc(list, "ACC-010", "decorative_brooch", "Брошь декоративная", "Decorative Brooch", "minecraft:item/amethyst_shard");
        acc(list, "ACC-011", "wooden_amulet", "Деревянный кулон / амулет", "Wooden Pendant / Amulet", "minecraft:item/stick");
        acc(list, "ACC-012", "leather_belt", "Кожаный ремень с пряжкой", "Leather Belt with Buckle", "minecraft:item/leather");
        acc(list, "ACC-013", "fabric_belt", "Тканевый пояс", "Fabric Sash / Belt", "minecraft:item/string");
        acc(list, "ACC-014", "leather_gloves", "Кожаные перчатки", "Leather Gloves", "minecraft:item/leather");
        acc(list, "ACC-015", "knitted_gloves", "Вязаные перчатки", "Knitted Gloves", "minecraft:item/string");
        acc(list, "ACC-016", "scarf", "Шарф", "Scarf", "minecraft:item/paper");
        acc(list, "ACC-017", "neckerchief", "Шейный платок", "Neckerchief", "minecraft:item/paper");
        acc(list, "ACC-018", "necktie", "Галстук", "Necktie", "minecraft:item/paper");
        acc(list, "ACC-019", "neck_bow", "Бант (шейный / грудной)", "Neck / Chest Bow", "minecraft:item/string");
        acc(list, "ACC-020", "waist_pouch", "Поясная сумка", "Waist Pouch", "minecraft:item/leather");
        acc(list, "ACC-021", "small_coin_purse", "Небольшой кошелёк", "Small Coin Purse", "minecraft:item/leather");
        acc(list, "ACC-022", "decorative_clothing_ribbon", "Декоративная лента для одежды", "Decorative Clothing Ribbon", "minecraft:item/string");
        acc(list, "ACC-023", "wooden_hairpin", "Деревянная заколка", "Wooden Hairpin", "minecraft:item/stick");
        acc(list, "ACC-024", "metal_hairpin", "Металлическая шпилька", "Metal Hairpin", "minecraft:item/iron_nugget");
        acc(list, "ACC-025", "hair_ribbon", "Лента для волос", "Hair Ribbon", "minecraft:item/string");
        acc(list, "ACC-026", "hair_tie", "Резинка для волос", "Hair Tie", "minecraft:item/string");
        acc(list, "ACC-027", "headband_arch", "Ободок", "Headband", "minecraft:item/stick");
        acc(list, "ACC-028", "decorative_hair_comb", "Декоративный гребень", "Decorative Hair Comb", "minecraft:item/stick");
        acc(list, "ACC-029", "metal_glasses", "Очки в металлической оправе", "Metal-Framed Glasses", "minecraft:item/spyglass");
        acc(list, "ACC-030", "wooden_glasses", "Деревянные очки", "Wooden Glasses", "minecraft:item/spyglass");
        acc(list, "ACC-031", "decorative_mask", "Декоративная маска", "Decorative Mask", "minecraft:item/paper");
        acc(list, "ACC-032", "wristwatch", "Часы (наручные / карманные)", "Wrist / Pocket Watch", "minecraft:item/clock_00");

        // === Stage 4B Domestic Handheld / Non-block Items ===
        domItem(list, "DOM-012", "water_pitcher_mug", "Водяной кувшин и кружка", "Water Pitcher and Mug", "minecraft:item/flower_pot", 16);
        domItem(list, "DOM-013", "water_carrier_jug", "Водоносный жбан / бадья", "Water Carrier Jug", "minecraft:item/bucket", 1);
        domItem(list, "DOM-019", "clothes_brush", "Щётка для одежды", "Clothes Brush", "minecraft:item/brush", 1);
        domItem(list, "DOM-020", "charcoal_iron_board", "Угольный утюг и гладильная доска", "Charcoal Iron and Board", "minecraft:item/iron_ingot", 1);
        domItem(list, "DOM-021", "stain_remover", "Пятновыводитель (мыльная паста)", "Stain Remover Paste", "minecraft:item/slime_ball", 16);
        domItem(list, "DOM-022", "broom_dustpan", "Метла и совок", "Broom and Dustpan", "minecraft:item/wheat", 1);
        domItem(list, "DOM-023", "mop_bucket", "Швабра и ведро для уборки", "Mop and Cleaning Bucket", "minecraft:item/water_bucket", 1);
        domItem(list, "DOM-024", "cleaning_brush_rags", "Хозяйственная щётка и тряпки", "Cleaning Brush and Rags", "minecraft:item/brush", 16);
        domItem(list, "DOM-027", "plates_bowls", "Тарелки и сервировочные миски", "Plates and Serving Bowls", "minecraft:item/bowl", 16);
        domItem(list, "DOM-028", "mugs_cups", "Кружки и чашки", "Mugs and Cups", "minecraft:item/flower_pot", 16);
        domItem(list, "DOM-029", "cutlery_set", "Столовые приборы (ложка и вилка)", "Cutlery Set", "minecraft:item/iron_nugget", 16);
        domItem(list, "DOM-030", "serving_tray", "Сервировочный поднос", "Serving Tray", "minecraft:item/bowl", 1);
        domItem(list, "DOM-035", "mattress", "Матрас (обычный и пуховый)", "Mattress", "minecraft:item/paper", 1);
        domItem(list, "DOM-036", "pillow_blanket", "Подушка и одеяло", "Pillow and Blanket", "minecraft:item/paper", 1);
        domItem(list, "DOM-037", "bed_sheet", "Постельное бельё (простыня)", "Bed Sheet", "minecraft:item/paper", 16);

        // === Stage 4B / 4C Byproducts (BYP-001..008) ===
        byp(list, "BYP-001", "wood_sawdust", "Древесные опилки", "Wood Sawdust", "minecraft:item/sugar");
        byp(list, "BYP-002", "fabric_scraps", "Обрезки ткани", "Fabric Scraps", "minecraft:item/paper");
        byp(list, "BYP-003", "leather_scraps", "Кожаные обрезки", "Leather Scraps", "minecraft:item/leather");
        byp(list, "BYP-004", "wood_ash", "Древесная зола", "Wood Ash", "minecraft:item/gunpowder");
        byp(list, "BYP-005", "organic_scraps", "Органические и пищевые остатки", "Organic and Food Scraps", "minecraft:item/bone_meal");
        byp(list, "BYP-006", "spoiled_food", "Испорченные продукты", "Spoiled Food", "minecraft:item/rotten_flesh");
        byp(list, "BYP-007", "scrap_metal", "Металлический лом", "Scrap Metal", "minecraft:item/iron_nugget");
        byp(list, "BYP-008", "broken_pottery", "Сломанная керамическая посуда", "Broken Pottery", "minecraft:item/brick");

        // === Stage 1 & 4A Station Blocks (NEW-045..048, STN-001..015) ===
        station(list, "NEW-045", "spinning_wheel", "Прялка", "Spinning Wheel", "minecraft:block/loom_side");
        station(list, "NEW-046", "sewing_bench", "Швейный верстак", "Sewing Bench", "minecraft:block/crafting_table_top");
        station(list, "NEW-047", "potters_wheel", "Гончарный круг", "Potter's Wheel", "minecraft:block/smooth_stone");
        station(list, "NEW-048", "soap_vat", "Мыловаренный чан", "Soap Vat", "minecraft:block/cauldron_side");

        station(list, "STN-001", "carpenter_assembly_table", "Сборочный стол плотника", "Carpenter Assembly Table", "minecraft:block/crafting_table_side");
        station(list, "STN-002", "sawhorse", "Козлы для распила", "Sawhorse", "minecraft:block/oak_log");
        station(list, "STN-003", "smithing_workbench", "Кузнечный верстак", "Smithing Workbench", "minecraft:block/smithing_table_top");
        station(list, "STN-004", "dough_kneading_station", "Тестомесильная станция", "Dough Kneading Station", "minecraft:block/birch_planks");
        station(list, "STN-005", "dough_rolling_table", "Стол для раскатывания теста", "Dough Rolling Table", "minecraft:block/smooth_stone");
        station(list, "STN-006", "baking_cooling_rack", "Стойка для охлаждения выпечки", "Baking Cooling Rack", "minecraft:block/oak_planks");
        station(list, "STN-007", "chef_chopping_table", "Разделочный стол повара", "Chef Chopping Table", "minecraft:block/spruce_planks");
        station(list, "STN-008", "kitchen_counter", "Кухонная рабочая поверхность", "Kitchen Work Counter", "minecraft:block/stone_bricks");
        station(list, "STN-009", "tailor_cutting_table", "Раскройный стол портного", "Tailor Cutting Table", "minecraft:block/loom_top");
        station(list, "STN-010", "clothing_mannequin", "Манекен для одежды", "Clothing Mannequin", "minecraft:block/white_wool");
        station(list, "STN-011", "clothing_repair_station", "Место ремонта одежды", "Clothing Repair Station", "minecraft:block/birch_planks");
        station(list, "STN-012", "brick_drying_yard", "Площадка сушки кирпичей и керамики", "Brick Drying Yard", "minecraft:block/terracotta");
        station(list, "STN-013", "soap_filtering_table", "Фильтрующий стол мыловара", "Soapmaker Filtering Table", "minecraft:block/oak_planks");
        station(list, "STN-014", "soap_drying_rack", "Стеллаж сушки мыла", "Soap Drying Rack", "minecraft:block/spruce_planks");
        station(list, "STN-015", "dye_vat", "Ёмкость для красителей", "Dye Vat", "minecraft:block/barrel_side");

        // === Stage 4A Workshop Storage Blocks (STR-001..009) ===
        storage(list, "STR-001", "tool_wall_rack", "Настенная стойка для инструментов", "Tool Wall Rack", "minecraft:block/oak_planks");
        storage(list, "STR-002", "small_parts_box", "Ящик для мелких деталей", "Small Parts Box", "minecraft:block/barrel_top");
        storage(list, "STR-003", "equipment_pattern_cabinet", "Шкаф для оборудования и выкроек", "Equipment & Pattern Cabinet", "minecraft:block/bookshelf");
        storage(list, "STR-004", "lumber_rack", "Стойка для досок и заготовок", "Lumber & Blank Rack", "minecraft:block/spruce_planks");
        storage(list, "STR-005", "metal_stock_rack", "Стеллаж для металлических заготовок", "Metal Stock Rack", "minecraft:block/smithing_table_top");
        storage(list, "STR-006", "textile_rack", "Стойка для сырья и готовых тканей", "Raw Fiber & Textile Rack", "minecraft:block/loom_side");
        storage(list, "STR-007", "ingredient_bin", "Ларь для муки, зерна и ингредиентов", "Flour & Ingredient Bin", "minecraft:block/barrel_side");
        storage(list, "STR-008", "prepared_food_shelf", "Полка для готовых блюд и выпечки", "Prepared Food Shelf", "minecraft:block/birch_planks");
        storage(list, "STR-009", "masonry_material_container", "Контейнер для строительных заготовок", "Building Material Container", "minecraft:block/stone_bricks");

        // === Stage 1 & 4B Furniture, Sanitation & Settlement Board (DOM-010 REMOVED) ===
        domBlock(list, "NEW-049", "table", "Стол", "Table", "minecraft:block/oak_planks");
        domBlock(list, "NEW-050", "chair", "Стул", "Chair", "minecraft:block/oak_planks");
        domBlock(list, "NEW-051", "wardrobe", "Шкаф (Гардероб)", "Wardrobe", "minecraft:block/dark_oak_planks");
        domBlock(list, "NEW-052", "toilet", "Туалет", "Toilet", "minecraft:block/spruce_planks");
        domBlock(list, "NEW-053", "shower_cabin", "Душевая кабина", "Shower Cabin", "minecraft:block/spruce_planks");

        domBlock(list, "DOM-001", "dining_table", "Обеденный стол", "Dining Table", "minecraft:block/oak_planks");
        domBlock(list, "DOM-002", "kitchen_table", "Кухонный стол", "Kitchen Table", "minecraft:block/birch_planks");
        domBlock(list, "DOM-003", "bench_stool", "Скамейка и табурет", "Bench and Stool", "minecraft:block/oak_planks");
        domBlock(list, "DOM-004", "armchair_sofa", "Мягкое кресло / диван", "Armchair / Sofa", "minecraft:block/white_wool");
        domBlock(list, "DOM-005", "bedside_nightstand", "Прикроватная тумба", "Bedside Nightstand", "minecraft:block/dark_oak_planks");
        domBlock(list, "DOM-006", "woven_rug", "Тканый коврик и дорожка", "Woven Rug", "minecraft:block/white_wool");
        domBlock(list, "DOM-007", "wall_shelf", "Бытовая полка (настенная)", "Wall Shelf", "minecraft:block/oak_planks");
        domBlock(list, "DOM-008", "home_hearth", "Домашний очаг / печь обогрева", "Home Hearth", "minecraft:block/bricks");
        domBlock(list, "DOM-009", "water_barrel", "Накопительная бочка для воды", "Water Storage Barrel", "minecraft:block/barrel_side");
        domBlock(list, "DOM-011", "washbasin", "Умывальник с раковиной", "Washbasin", "minecraft:block/smooth_stone");
        domBlock(list, "DOM-014", "river_water_dock", "Водопойная / наполнительная колода у реки", "Riverside Water Dock", "minecraft:block/oak_log");
        domBlock(list, "DOM-015", "laundry_basket", "Корзина для грязной одежды", "Laundry Basket", "minecraft:block/composter_side");
        domBlock(list, "DOM-016", "wash_tub", "Стиральное корыто", "Wash Tub", "minecraft:block/spruce_planks");
        domBlock(list, "DOM-017", "drying_rack", "Сушильная стойка", "Drying Rack", "minecraft:block/oak_planks");
        domBlock(list, "DOM-018", "clothesline", "Верёвка для сушки одежды", "Clothesline", "minecraft:block/oak_planks");
        domBlock(list, "DOM-025", "trash_bin", "Корзина для мусора и бытовых отходов", "Trash Bin", "minecraft:block/composter_side");
        domBlock(list, "DOM-026", "outdoor_waste_container", "Уличный контейнер / компостный ящик отходов", "Outdoor Waste Container", "minecraft:block/dark_oak_planks");
        domBlock(list, "DOM-031", "breadbox", "Хлебница", "Breadbox", "minecraft:block/birch_planks");
        domBlock(list, "DOM-032", "beverage_keg", "Бочонок для напитков", "Beverage Keg", "minecraft:block/barrel_top");
        domBlock(list, "DOM-033", "cold_chest", "Холодный ларь (ледник)", "Cold Chest (Icebox)", "minecraft:block/snow");
        domBlock(list, "DOM-034", "ceramic_food_jar", "Продуктовый контейнер-банка", "Ceramic Food Jar", "minecraft:block/terracotta");

        list.add(new Entry("LOG-001", "settlement_board", Category.BOARD_BLOCK,
                "Доска заказов поселения", "Settlement Order Board",
                "minecraft:block/lectern_top", 1, 0, BlockBehavior.DECORATIVE_OR_UTILITY));

        Map<String, Entry> byId = new LinkedHashMap<>();
        Map<String, Entry> byPath = new LinkedHashMap<>();
        List<Entry> blocks = new ArrayList<>();
        List<Entry> items = new ArrayList<>();

        for (Entry entry : list) {
            if (byId.put(entry.canonicalId(), entry) != null) {
                throw new IllegalStateException("Duplicate canonical ID in catalog: " + entry.canonicalId());
            }
            if (byPath.put(entry.registryPath(), entry) != null) {
                throw new IllegalStateException("Duplicate registry path in catalog: " + entry.registryPath());
            }
            if (entry.isBlock()) {
                blocks.add(entry);
            } else {
                items.add(entry);
            }
        }

        ALL_ENTRIES = Collections.unmodifiableList(list);
        BLOCK_ENTRIES = Collections.unmodifiableList(blocks);
        STANDALONE_ITEM_ENTRIES = Collections.unmodifiableList(items);
        BY_CANONICAL_ID = Collections.unmodifiableMap(byId);
        BY_REGISTRY_PATH = Collections.unmodifiableMap(byPath);
    }

    private NpcLifeCatalog() {
    }

    private static void tool(List<Entry> list, String id, String path, String ru, String en, String tex, int dur) {
        list.add(new Entry(id, path, Category.TOOL, ru, en, tex, 1, dur, BlockBehavior.NONE));
    }

    private static void comp(List<Entry> list, String id, String path, String ru, String en, String tex) {
        list.add(new Entry(id, path, Category.COMPONENT, ru, en, tex, 64, 0, BlockBehavior.NONE));
    }

    private static void dye(List<Entry> list, String id, String path, String ru, String en, String tex) {
        list.add(new Entry(id, path, Category.DYE, ru, en, tex, 64, 0, BlockBehavior.NONE));
    }

    private static void clo(List<Entry> list, String id, String path, String ru, String en, String tex) {
        list.add(new Entry(id, path, Category.CLOTHING, ru, en, tex, 1, 0, BlockBehavior.NONE));
    }

    private static void acc(List<Entry> list, String id, String path, String ru, String en, String tex) {
        list.add(new Entry(id, path, Category.ACCESSORY, ru, en, tex, 1, 0, BlockBehavior.NONE));
    }

    private static void domItem(List<Entry> list, String id, String path, String ru, String en, String tex, int stack) {
        list.add(new Entry(id, path, Category.DOMESTIC_ITEM, ru, en, tex, stack, 0, BlockBehavior.NONE));
    }

    private static void byp(List<Entry> list, String id, String path, String ru, String en, String tex) {
        list.add(new Entry(id, path, Category.BYPRODUCT, ru, en, tex, 64, 0, BlockBehavior.NONE));
    }

    private static void station(List<Entry> list, String id, String path, String ru, String en, String tex) {
        list.add(new Entry(id, path, Category.STATION_BLOCK, ru, en, tex, 64, 0, BlockBehavior.NPC_STATION_LOCKED));
    }

    private static void storage(List<Entry> list, String id, String path, String ru, String en, String tex) {
        list.add(new Entry(id, path, Category.STORAGE_BLOCK, ru, en, tex, 64, 0, BlockBehavior.DECORATIVE_OR_UTILITY));
    }

    private static void domBlock(List<Entry> list, String id, String path, String ru, String en, String tex) {
        list.add(new Entry(id, path, Category.DOMESTIC_BLOCK, ru, en, tex, 64, 0, BlockBehavior.DECORATIVE_OR_UTILITY));
    }

    public static List<Entry> allEntries() {
        return ALL_ENTRIES;
    }

    public static List<Entry> blockEntries() {
        return BLOCK_ENTRIES;
    }

    public static List<Entry> standaloneItemEntries() {
        return STANDALONE_ITEM_ENTRIES;
    }

    public static Optional<Entry> findByCanonicalId(String canonicalId) {
        return Optional.ofNullable(BY_CANONICAL_ID.get(canonicalId));
    }

    public static Optional<Entry> findByRegistryPath(String path) {
        return Optional.ofNullable(BY_REGISTRY_PATH.get(path));
    }
}
