package enums;

public enum VisitorType {
    WALK_IN("Walk-in Visitor"),
    PARENT_GUARDIAN("Parent / Guardian"),
    EVENT_GUEST("Event Guest"),
    VENDOR("Service / Vendor");

    private final String label;

    VisitorType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
