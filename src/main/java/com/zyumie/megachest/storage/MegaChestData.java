package com.zyumie.megachest.storage;

import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.inventory.container.SimpleItemContainer;
import com.hypixel.hytale.server.core.modules.block.components.ItemContainerBlock;
import java.util.Objects;

public class MegaChestData {

    private ChestTier tier;
    private final ItemContainerBlock blockComponent;

    public MegaChestData(ChestTier tier, ItemContainerBlock blockComponent) {
        this.tier = Objects.requireNonNull(tier, "Le palier du coffre ne peut pas être nul.");
        this.blockComponent = Objects.requireNonNull(blockComponent, "Le composant ItemContainerBlock ne peut pas être nul.");
        ensureContainerCapacity(tier.getCapacity());
    }

    public synchronized ChestTier getTier() {
        return tier;
    }

    public synchronized int getCapacity() {
        return tier.getCapacity();
    }

    public synchronized SimpleItemContainer getContainer() {
        return blockComponent.getItemContainer();
    }

    public synchronized ItemStack getItemAt(int slotIndex) {
        validateSlot(slotIndex);
        SimpleItemContainer container = blockComponent.getItemContainer();
        if (container == null) {
            return null;
        }
        return container.getItemStack((short) slotIndex);
    }

    public synchronized boolean setItemAt(int slotIndex, ItemStack stack) {
        validateSlot(slotIndex);
        SimpleItemContainer container = ensureContainerCapacity(tier.getCapacity());
        return container.setItemStackForSlot((short) slotIndex, stack).succeeded();
    }

    public synchronized boolean resizeAndPreserve(ChestTier newTier) {
        Objects.requireNonNull(newTier, "Le nouveau palier ne peut pas être nul.");
        if (newTier.getCapacity() < this.tier.getCapacity()) {
            throw new IllegalArgumentException("Impossible de réduire la capacité de " + this.tier.getCapacity() + " à " + newTier.getCapacity());
        }

        SimpleItemContainer oldContainer = blockComponent.getItemContainer();
        SimpleItemContainer resized = new SimpleItemContainer((short) newTier.getCapacity());

        if (oldContainer != null) {
            short oldCapacity = oldContainer.getCapacity();
            for (short slot = 0; slot < oldCapacity; slot++) {
                ItemStack existing = oldContainer.getItemStack(slot);
                if (existing != null && !ItemStack.isEmpty(existing)) {
                    if (!resized.setItemStackForSlot(slot, existing).succeeded()) {
                        return false;
                    }
                }
            }
        }

        blockComponent.setItemContainer(resized);
        this.tier = newTier;
        return true;
    }

    private SimpleItemContainer ensureContainerCapacity(int targetCapacity) {
        SimpleItemContainer current = blockComponent.getItemContainer();
        if (current == null) {
            SimpleItemContainer created = new SimpleItemContainer((short) targetCapacity);
            blockComponent.setItemContainer(created);
            return created;
        }
        if (current.getCapacity() < targetCapacity) {
            SimpleItemContainer expanded = new SimpleItemContainer((short) targetCapacity);
            for (short slot = 0; slot < current.getCapacity(); slot++) {
                ItemStack existing = current.getItemStack(slot);
                if (existing != null && !ItemStack.isEmpty(existing)) {
                    expanded.setItemStackForSlot(slot, existing);
                }
            }
            blockComponent.setItemContainer(expanded);
            return expanded;
        }
        return current;
    }

    private void validateSlot(int slotIndex) {
        int max = tier.getCapacity();
        if (slotIndex < 0 || slotIndex >= max) {
            throw new IndexOutOfBoundsException("Index de slot invalide : " + slotIndex + " (bornes : 0.." + (max - 1) + ")");
        }
    }
}
