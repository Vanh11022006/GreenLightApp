package com.greenlightvietnam.greenlight.data.rest;

import java.util.List;
import java.util.Map;

public final class AdminRegistrations {
    public final List<DemoStore.Registration> registrations;
    public final Map<String, String> names;

    public AdminRegistrations(List<DemoStore.Registration> registrations, Map<String, String> names) {
        this.registrations = registrations;
        this.names = names;
    }
}
