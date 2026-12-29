package com.zyumie.megachest;

import com.hypixel.hytale.server.core.modules.interaction.interaction.config.server.OpenCustomUIInteraction;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.zyumie.megachest.storage.ChestTier;
import com.zyumie.megachest.ui.MegaChestPage;
import com.zyumie.megachest.ui.ScrollableChestUI;
import com.zyumie.megachest.upgrade.UpgradeManager;
import java.util.logging.Level;
import javax.annotation.Nonnull;

public class MegaChestPlugin extends JavaPlugin {

    public static final String GROUP = "Zyumie";
    public static final String NAME = "MegaChest";
    public static final String AUTHOR = "Zyumie";
    public static final String VERSION = "2.0.0";

    private static MegaChestPlugin instance;

    private final UpgradeManager upgradeManager = new UpgradeManager();
    private final ScrollableChestUI scrollableUI = new ScrollableChestUI();
    private volatile boolean active = false;

    public MegaChestPlugin(@Nonnull JavaPluginInit init) {
        super(init);
        instance = this;
    }

    public static MegaChestPlugin getInstance() {
        return instance;
    }

    @Override
    protected void setup() {
        super.setup();
        OpenCustomUIInteraction.registerBlockEntityCustomPage(this, MegaChestPage.class, "MegaChest", MegaChestPage::new);
        getLogger().at(Level.INFO).log(
                "[" + NAME + "] Setup de " + NAME + " v" + VERSION + " (Auteur : " + AUTHOR + ", paliers : " + ChestTier.values().length + ")"
        );
    }

    @Override
    protected void start() {
        super.start();
        this.active = true;
        getLogger().at(Level.INFO).log(
                "[" + NAME + "] Démarrage actif (" + ChestTier.COPPER.getCapacity() + " à " + ChestTier.ONYXIUM.getCapacity() + " emplacements)."
        );
    }

    @Override
    protected void shutdown() {
        this.active = false;
        getLogger().at(Level.INFO).log("[" + NAME + "] Arrêt propre de " + NAME + ".");
        super.shutdown();
    }

    public boolean isActive() {
        return active;
    }

    public UpgradeManager getUpgradeManager() {
        return upgradeManager;
    }

    public ScrollableChestUI getScrollableUI() {
        return scrollableUI;
    }
}
