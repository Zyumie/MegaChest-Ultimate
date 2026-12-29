package com.zyumie.megachest.ui;

import com.zyumie.megachest.storage.MegaChestData;
import java.util.Objects;

public class ScrollableChestUI {

    public static final String UI_LAYOUT_PATH = "MegaChestPage.ui";
    public static final int COLUMNS = 9;
    public static final int VISIBLE_ROWS = 6;
    public static final int VISIBLE_SLOTS = COLUMNS * VISIBLE_ROWS;

    public int getTotalRows(int capacity) {
        if (capacity <= 0) {
            return 0;
        }
        return (capacity + COLUMNS - 1) / COLUMNS;
    }

    public int getTotalRows(MegaChestData chest) {
        Objects.requireNonNull(chest, "Le coffre ne peut pas être nul.");
        return getTotalRows(chest.getCapacity());
    }

    public int getMaxScrollRow(int capacity) {
        int totalRows = getTotalRows(capacity);
        return Math.max(0, totalRows - VISIBLE_ROWS);
    }

    public int getMaxScrollRow(MegaChestData chest) {
        Objects.requireNonNull(chest, "Le coffre ne peut pas être nul.");
        return getMaxScrollRow(chest.getCapacity());
    }

    public int clampScrollRow(int capacity, int requestedRow) {
        int maxRow = getMaxScrollRow(capacity);
        if (requestedRow <= 0) {
            return 0;
        }
        return Math.min(requestedRow, maxRow);
    }

    public int clampScrollRow(MegaChestData chest, int requestedRow) {
        Objects.requireNonNull(chest, "Le coffre ne peut pas être nul.");
        return clampScrollRow(chest.getCapacity(), requestedRow);
    }

    public int toRealSlotIndex(int capacity, int scrollRow, int visibleSlotIndex) {
        if (capacity <= 0 || visibleSlotIndex < 0 || visibleSlotIndex >= VISIBLE_SLOTS) {
            return -1;
        }
        int safeRow = clampScrollRow(capacity, scrollRow);
        int realIndex = (safeRow * COLUMNS) + visibleSlotIndex;
        if (realIndex < 0 || realIndex >= capacity) {
            return -1;
        }
        return realIndex;
    }

    public int toRealSlotIndex(MegaChestData chest, int scrollRow, int visibleSlotIndex) {
        Objects.requireNonNull(chest, "Le coffre ne peut pas être nul.");
        return toRealSlotIndex(chest.getCapacity(), scrollRow, visibleSlotIndex);
    }

    public boolean isVisibleSlotActive(int capacity, int scrollRow, int visibleSlotIndex) {
        return toRealSlotIndex(capacity, scrollRow, visibleSlotIndex) >= 0;
    }

    public int getThumbTopOffset(int capacity, int scrollRow, int trackHeight, int thumbHeight) {
        int maxRow = getMaxScrollRow(capacity);
        int availableTravel = Math.max(0, trackHeight - thumbHeight);
        if (maxRow <= 0 || availableTravel <= 0) {
            return 0;
        }
        int safeRow = clampScrollRow(capacity, scrollRow);
        return (int) Math.round(((double) safeRow / maxRow) * availableTravel);
    }
}
