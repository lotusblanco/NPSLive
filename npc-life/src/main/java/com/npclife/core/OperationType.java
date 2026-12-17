package com.npclife.core;

/**
 * Six production operation categories (Stage 15.1).
 * Domestic tasks (4B) and warehouse logistics (4C) are strictly separated from these.
 */
public enum OperationType {
    OP_01_CREATE,
    OP_02_PROCESS_RAW,
    OP_03_REFINE_MATERIAL,
    OP_04_COOK_FOOD,
    OP_05_SMELT_FIRE,
    OP_06_REPAIR
}
