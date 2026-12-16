package com.greenlightvietnam.greenlight.data.rest;

import androidx.annotation.Nullable;
import java.util.List;

public final class AdminRegistrationAudit {
    public final List<RegistrationAuditEntry> data;
    public final @Nullable String completionDateMin;

    public AdminRegistrationAudit(List<RegistrationAuditEntry> data, String completionDateMin) {
        this.data = data;
        this.completionDateMin = completionDateMin;
    }
}
