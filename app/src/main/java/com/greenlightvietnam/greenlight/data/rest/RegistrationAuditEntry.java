package com.greenlightvietnam.greenlight.data.rest;

import androidx.annotation.Nullable;
import java.time.Instant;

public final class RegistrationAuditEntry {
    public final RegistrationEvent event;
    public final String actorName;
    public final @Nullable DemoStore.Status status;
    public final @Nullable String reason;
    public final @Nullable String walletEntryId;
    public final @Nullable Long amount;
    public final String createdAt;
    public final @Nullable String completedOn;
    public final @Nullable String completionSource;

    public RegistrationAuditEntry(
            RegistrationEvent event, String actorName, DemoStore.Status status, String reason,
            String walletEntryId, Long amount, String createdAt, String completedOn,
            String completionSource
    ) {
        this.event = event;
        this.actorName = actorName;
        this.status = status;
        this.reason = reason;
        this.walletEntryId = walletEntryId;
        this.amount = amount;
        this.createdAt = createdAt;
        this.completedOn = completedOn;
        this.completionSource = completionSource;
    }

    public RegistrationAuditEntry(RegistrationEvent event, String actorName, DemoStore.Status status, String reason) {
        this(event, actorName, status, reason, null, null, Instant.now().toString(), null, null);
    }

    public static RegistrationAuditEntry created(String actorName, String createdAt) {
        return new RegistrationAuditEntry(RegistrationEvent.CREATED, actorName, DemoStore.Status.UNPAID,
                null, null, null, createdAt, null, null);
    }

    public static RegistrationAuditEntry walletEntry(
            RegistrationEvent event, String actorName, DemoStore.Status status, String walletEntryId,
            long amount, String createdAt
    ) {
        return new RegistrationAuditEntry(event, actorName, status, null, walletEntryId, amount,
                createdAt, null, null);
    }

    public static RegistrationAuditEntry completionDate(String actorName, String completedOn, String source) {
        return new RegistrationAuditEntry(RegistrationEvent.COMPLETION_DATE_ADDED, actorName,
                DemoStore.Status.COMPLETED, null, null, null, Instant.now().toString(), completedOn, source);
    }
}
