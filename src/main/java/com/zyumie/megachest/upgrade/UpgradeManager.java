package com.zyumie.megachest.upgrade;

import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.inventory.container.ItemContainer;
import com.zyumie.megachest.storage.ChestTier;
import com.zyumie.megachest.storage.MegaChestData;

public class UpgradeManager {

    public static class UpgradeResult {
        public final boolean success;
        public final String message;
        public final ChestTier previousTier;
        public final ChestTier newTier;

        public UpgradeResult(boolean success, String message, ChestTier previousTier, ChestTier newTier) {
            this.success = success;
            this.message = message;
            this.previousTier = previousTier;
            this.newTier = newTier;
        }
    }

    public UpgradeResult tryUpgrade(MegaChestData chest, ItemContainer playerInventory) {
        if (chest == null) {
            return new UpgradeResult(false, "Coffre invalide.", null, null);
        }
        if (playerInventory == null) {
            return new UpgradeResult(false, "Inventaire joueur indisponible.", chest.getTier(), chest.getTier());
        }

        synchronized (chest) {
            ChestTier currentTier = chest.getTier();
            ChestTier nextTier = currentTier.next();

            if (nextTier == null) {
                return new UpgradeResult(false, "Ce coffre est déjà au palier maximal (Onyxium).", currentTier, currentTier);
            }

            String requiredItemId = nextTier.getUpgradeMaterialId();
            int requiredQuantity = nextTier.getUpgradeMaterialQuantity();

            int availableQuantity = countItem(playerInventory, requiredItemId);
            if (availableQuantity < requiredQuantity) {
                return new UpgradeResult(
                        false,
                        "Matériaux insuffisants (" + availableQuantity + "/" + requiredQuantity + " " + requiredItemId + ").",
                        currentTier,
                        currentTier
                );
            }

            ItemStack requirementStack = new ItemStack(requiredItemId, requiredQuantity);
            if (!playerInventory.removeItemStack(requirementStack).succeeded()) {
                return new UpgradeResult(false, "Échec du retrait des matériaux dans l'inventaire.", currentTier, currentTier);
            }

            boolean resized = chest.resizeAndPreserve(nextTier);
            if (!resized) {
                playerInventory.addItemStack(requirementStack);
                return new UpgradeResult(false, "Échec de l'agrandissement du coffre ; matériaux restitués.", currentTier, currentTier);
            }

            return new UpgradeResult(
                    true,
                    "Coffre amélioré de " + currentTier.getCapacity() + " à " + nextTier.getCapacity() + " emplacements.",
                    currentTier,
                    nextTier
            );
        }
    }

    private int countItem(ItemContainer container, String itemId) {
        int total = 0;
        short capacity = container.getCapacity();
        for (short slot = 0; slot < capacity; slot++) {
            ItemStack stack = container.getItemStack(slot);
            if (stack != null && !ItemStack.isEmpty(stack) && itemId.equals(stack.getItemId())) {
                total += stack.getQuantity();
            }
        }
        return total;
    }
}
