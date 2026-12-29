package com.zyumie.megachest.ui;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.event.EventRegistration;
import com.hypixel.hytale.protocol.packets.interface_.CustomPageLifetime;
import com.hypixel.hytale.protocol.packets.interface_.CustomUIEventBindingType;
import com.hypixel.hytale.server.core.entity.entities.player.pages.InteractiveCustomUIPage;
import com.hypixel.hytale.server.core.inventory.InventoryComponent;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.inventory.container.ItemContainer;
import com.hypixel.hytale.server.core.modules.block.BlockModule;
import com.hypixel.hytale.server.core.modules.block.components.ItemContainerBlock;
import com.hypixel.hytale.server.core.ui.builder.EventData;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import javax.annotation.Nonnull;

/** Coffre + inventaire du joueur. Un clic transfère la pile d'un côté à l'autre. */
public class MegaChestPage extends InteractiveCustomUIPage<MegaChestPage.Data> {

    public static class Data {
        public static final BuilderCodec<Data> CODEC = BuilderCodec.builder(Data.class, Data::new)
                .append(new KeyedCodec<>("Side", Codec.STRING), (d, v) -> d.side = v, d -> d.side).add()
                .append(new KeyedCodec<>("Slot", Codec.STRING), (d, v) -> d.slot = v, d -> d.slot).add()
                .build();

        private String side;
        private String slot;
    }

    private static final int COLUMNS = ScrollableChestUI.COLUMNS;

    private final Ref<ChunkStore> blockRef;
    private String[] shownChest = new String[0];
    private String[] shownPlayer = new String[0];
    private EventRegistration<Void, ?> listener;

    public MegaChestPage(@Nonnull PlayerRef playerRef, @Nonnull Ref<ChunkStore> blockRef) {
        super(playerRef, CustomPageLifetime.CanDismiss, Data.CODEC);
        this.blockRef = blockRef;
    }

    @Override
    public void build(@Nonnull Ref<EntityStore> ref, @Nonnull UICommandBuilder commands,
                      @Nonnull UIEventBuilder events, @Nonnull Store<EntityStore> store) {
        commands.append("MegaChestPage.ui");
        ItemContainer chest = chest();
        if (chest == null) {
            commands.set("#CapacityLabel.Text", "Coffre indisponible");
            return;
        }
        ItemContainer inventory = inventory(ref, store);
        commands.set("#CapacityLabel.Text", "MegaChest - " + chest.getCapacity() + " emplacements");
        shownChest = new String[chest.getCapacity()];
        shownPlayer = new String[inventory.getCapacity()];
        createGrid(commands, events, "#ChestGrid", "chest", shownChest.length);
        createGrid(commands, events, "#PlayerGrid", "player", shownPlayer.length);
        fill(commands, "#ChestGrid", chest, shownChest);
        fill(commands, "#PlayerGrid", inventory, shownPlayer);

        unlisten();
        // Autre joueur sur le même coffre : on rafraîchit l'affichage.
        listener = chest.registerChangeEvent(event -> {
            if (ref.isValid()) {
                refresh(ref, store);
            }
        });
    }

    @Override
    public void handleDataEvent(@Nonnull Ref<EntityStore> ref, @Nonnull Store<EntityStore> store,
                                @Nonnull Data data) {
        ItemContainer chest = chest();
        if (chest == null) {
            unlisten();
            close();
            return;
        }
        ItemContainer inventory = inventory(ref, store);
        boolean fromChest = "chest".equals(data.side);
        ItemContainer source = fromChest ? chest : inventory;
        ItemContainer target = fromChest ? inventory : chest;
        int slot = parse(data.slot);

        if (slot >= 0 && slot < source.getCapacity() && !ItemStack.isEmpty(source.getItemStack((short) slot))) {
            // Transfert natif : ce qui ne rentre pas reste à sa place.
            source.moveItemStackFromSlot((short) slot, target);
            BlockModule.BlockStateInfo info =
                    blockRef.getStore().getComponent(blockRef, BlockModule.BlockStateInfo.getComponentType());
            if (info != null) {
                info.markNeedsSaving();
            }
        }
        refresh(ref, store); // toujours répondre, sinon "Loading..."
    }

    @Override
    public void onDismiss(@Nonnull Ref<EntityStore> ref, @Nonnull Store<EntityStore> store) {
        unlisten();
    }

    private void refresh(Ref<EntityStore> ref, Store<EntityStore> store) {
        ItemContainer chest = chest();
        if (chest == null) {
            return;
        }
        ItemContainer inventory = inventory(ref, store);
        // Capacité changée (sac à dos par exemple) : reconstruire la page.
        if (chest.getCapacity() != shownChest.length || inventory.getCapacity() != shownPlayer.length) {
            rebuild();
            return;
        }
        UICommandBuilder commands = new UICommandBuilder();
        fill(commands, "#ChestGrid", chest, shownChest);
        fill(commands, "#PlayerGrid", inventory, shownPlayer);
        sendUpdate(commands); // mise à jour partielle : la barre ne bouge pas
    }

    private static void createGrid(UICommandBuilder commands, UIEventBuilder events,
                                   String grid, String side, int capacity) {
        int rows = (capacity + COLUMNS - 1) / COLUMNS;
        for (int row = 0; row < rows; row++) {
            commands.append(grid, "MegaChestRow.ui");
        }
        for (int slot = 0; slot < rows * COLUMNS; slot++) {
            if (slot >= capacity) {
                commands.set(selector(grid, slot) + ".Visible", false);
                continue;
            }
            events.addEventBinding(CustomUIEventBindingType.Activating, selector(grid, slot),
                    EventData.of("Side", side).append("Slot", Integer.toString(slot)), false);
        }
    }

    /** N'envoie que les cases dont le contenu a changé. */
    private static void fill(UICommandBuilder commands, String grid, ItemContainer container, String[] shown) {
        for (int slot = 0; slot < shown.length; slot++) {
            ItemStack stack = container.getItemStack((short) slot);
            boolean empty = ItemStack.isEmpty(stack);
            String key = empty ? "" : stack.getItemId() + ":" + stack.getQuantity();
            if (key.equals(shown[slot])) {
                continue;
            }
            shown[slot] = key;
            String base = selector(grid, slot);
            commands.set(base + " #Icon.Visible", !empty);
            if (!empty) {
                commands.set(base + " #Icon.ItemId", stack.getItemId());
            }
            commands.set(base + " #Qty.Text",
                    !empty && stack.getQuantity() > 1 ? Integer.toString(stack.getQuantity()) : "");
        }
    }

    private static String selector(String grid, int slot) {
        return grid + "[" + (slot / COLUMNS) + "] #S" + (slot % COLUMNS);
    }

    private ItemContainer chest() {
        if (!blockRef.isValid()) {
            return null;
        }
        ItemContainerBlock block =
                blockRef.getStore().getComponent(blockRef, ItemContainerBlock.getComponentType());
        return block == null ? null : block.getItemContainer();
    }

    private static ItemContainer inventory(Ref<EntityStore> ref, Store<EntityStore> store) {
        return InventoryComponent.getCombined(store, ref, InventoryComponent.HOTBAR_STORAGE_BACKPACK);
    }

    private static int parse(String value) {
        try {
            return value == null ? -1 : Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private void unlisten() {
        if (listener != null) {
            listener.unregister();
            listener = null;
        }
    }
}
