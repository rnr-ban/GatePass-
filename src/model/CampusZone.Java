package model;

import enums.ZoneCategory;

public class CampusZone {
    private final String code;
    private final String displayName;
    private final ZoneCategory category;
    private final int maxCapacity;
    private int currentOccupancy;

    public CampusZone(String code, String displayName, ZoneCategory category, int maxCapacity) {
        this.code = code;
        this.displayName = displayName;
        this.category = category;
        this.maxCapacity = maxCapacity;
        this.currentOccupancy = 0;
    }

    public boolean isFull() {
        return currentOccupancy >= maxCapacity;
    }

    public void incrementOccupancy() {
        currentOccupancy++;
    }

    public void decrementOccupancy() {
        if (currentOccupancy > 0) {
            currentOccupancy--;
        }
    }

    public String getCode() { return code; }
    public String getDisplayName() { return displayName; }
    public ZoneCategory getCategory() { return category; }
    public int getMaxCapacity() { return maxCapacity; }
    public int getCurrentOccupancy() { return currentOccupancy; }
    public void setCurrentOccupancy(int count) { this.currentOccupancy = Math.max(0, count); }

    @Override
    public String toString() {
        return code + " (" + currentOccupancy + "/" + maxCapacity + ")";
    }
}
