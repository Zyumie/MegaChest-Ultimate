package com.zyumie.megachest.storage;

public enum ChestTier {
    COPPER(1, "MegaChest_Copper", "Ingredient_Bar_Copper", 2, 48),
    IRON(2, "MegaChest_Iron", "Ingredient_Bar_Iron", 5, 72),
    BRONZE(3, "MegaChest_Bronze", "Ingredient_Bar_Bronze", 8, 108),
    COBALT(4, "MegaChest_Cobalt", "Ingredient_Bar_Cobalt", 12, 156),
    MITHRIL(5, "MegaChest_Mithril", "Ingredient_Bar_Mithril", 18, 216),
    ADAMANTITE(6, "MegaChest_Adamantite", "Ingredient_Bar_Adamantite", 24, 288),
    THORIUM(7, "MegaChest_Thorium", "Ingredient_Bar_Thorium", 32, 384),
    ONYXIUM(8, "MegaChest_Onyxium", "Ingredient_Bar_Onyxium", 45, 576);

    private final int level;
    private final String itemId;
    private final String upgradeMaterialId;
    private final int upgradeMaterialQuantity;
    private final int capacity;

    ChestTier(int level, String itemId, String upgradeMaterialId, int upgradeMaterialQuantity, int capacity) {
        this.level = level;
        this.itemId = itemId;
        this.upgradeMaterialId = upgradeMaterialId;
        this.upgradeMaterialQuantity = upgradeMaterialQuantity;
        this.capacity = capacity;
    }

    public int getLevel() { return level; }
    public String getItemId() { return itemId; }
    public String getUpgradeMaterialId() { return upgradeMaterialId; }
    public int getUpgradeMaterialQuantity() { return upgradeMaterialQuantity; }
    public int getCapacity() { return capacity; }

    public ChestTier next() {
        ChestTier[] values = values();
        return (this.ordinal() + 1 < values.length) ? values[this.ordinal() + 1] : null;
    }

    public static ChestTier fromItemId(String itemId) {
        if (itemId == null) {
            return null;
        }
        for (ChestTier tier : values()) {
            if (tier.itemId.equals(itemId)) {
                return tier;
            }
        }
        return null;
    }
}
