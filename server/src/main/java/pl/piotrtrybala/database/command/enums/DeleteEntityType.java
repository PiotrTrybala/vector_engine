package pl.piotrtrybala.database.command.enums;

public enum DeleteEntityType {
    EMBEDDING("EMBEDDING"),;

    private final String entityType;

    DeleteEntityType(String entityType) {
        this.entityType = entityType;
    }

    public String getEntityType() {
        return entityType;
    }
}
