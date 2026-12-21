package ru.auracode.aurapassport.model;

import java.util.UUID;

public class DemandRequest {
    private final UUID officer;
    private final UUID target;
    private final long createdAt;

    public DemandRequest(UUID officer, UUID target, long createdAt) {
        this.officer = officer;
        this.target = target;
        this.createdAt = createdAt;
    }

    public UUID getOfficer() {
        return this.officer;
    }

    public UUID getTarget() {
        return this.target;
    }

    public long getCreatedAt() {
        return this.createdAt;
    }
}
