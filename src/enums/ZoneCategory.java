package enums;

public enum ZoneCategory {
    REGISTRAR("Registrar's Office", 15),
    HIGH_SCHOOL_BLDG("High School Building", 25),
    ADMIN_HALL("Administration Hall", 20),
    AUDITORIUM("Campus Auditorium", 60),
    SUPPLY_DOCK("Supply & Delivery Dock", 10);

    private final String displayName;
    private final int maxCapacity;

    ZoneCategory(String displayName, int maxCapacity) {
        this.displayName = displayName;
        this.maxCapacity = maxCapacity;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
