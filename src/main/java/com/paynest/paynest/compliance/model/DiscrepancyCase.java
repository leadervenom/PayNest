package com.paynest.paynest.compliance.model;

import java.time.LocalDateTime;

public record DiscrepancyCase(long id,
        long runId, String payoutNo, String description, String status, String resolution, LocalDateTime updatedAt) {
    public long getId() { return id; }
    public long getRunId() { return runId; }
    public String getPayoutNo() { return payoutNo; }
    public String getDescription() { return description; }
    public String getStatus() { return status; }
    public String getResolution() { return resolution; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
