package model;

import enums.ZoneCategory;

public class CampusZone {
    private final ZoneCategory category;
    private int currentOccupancy;

    public CampusZone(ZoneCategory category) {
        this.category = category;
        this.currentOccupancy = 0;
    }

    public ZoneCategory getCategory() {
        return category;
    }

    public int getMaxCapacity() {
        return category.getMaxCapacity();
    }

    public int getCurrentOccupancy() {
        return currentOccupancy;
    }

    public void setCurrentOccupancy(int currentOccupancy) {
        this.currentOccupancy = Math.max(0, currentOccupancy);
    }

    public boolean hasCapacity() {
        return currentOccupancy < category.getMaxCapacity();
    }

    public void incrementOccupancy() {
        currentOccupancy++;
    }

    public void decrementOccupancy() {
        if (currentOccupancy > 0) {
            currentOccupancy--;
        }
    }
}
