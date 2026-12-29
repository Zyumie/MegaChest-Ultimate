package com.zyumie.megachest;

import com.zyumie.megachest.storage.ChestTier;
import com.zyumie.megachest.ui.ScrollableChestUI;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MegaChestCoreTest {

    @Test
    void testTierCapacitiesAndOrder() {
        assertEquals(8, ChestTier.values().length);
        assertEquals(48, ChestTier.COPPER.getCapacity());
        assertEquals(72, ChestTier.IRON.getCapacity());
        assertEquals(108, ChestTier.BRONZE.getCapacity());
        assertEquals(156, ChestTier.COBALT.getCapacity());
        assertEquals(216, ChestTier.MITHRIL.getCapacity());
        assertEquals(288, ChestTier.ADAMANTITE.getCapacity());
        assertEquals(384, ChestTier.THORIUM.getCapacity());
        assertEquals(576, ChestTier.ONYXIUM.getCapacity());
    }

    @Test
    void testScrollableSlotsAndThumbOffset() {
        ScrollableChestUI ui = new ScrollableChestUI();
        assertEquals(0, ui.getThumbTopOffset(48, 0, 230, 40));
        assertEquals(0, ui.getThumbTopOffset(576, 0, 230, 40));
        assertEquals(190, ui.getThumbTopOffset(576, 58, 230, 40));
    }
}
