package com.greenlightvietnam.greenlight.data.rest;

import java.util.List;

public final class AdminCatalog {
    public final List<DemoStore.Project> projects;
    public final List<DemoStore.Pack> packs;

    public AdminCatalog(List<DemoStore.Project> projects, List<DemoStore.Pack> packs) {
        this.projects = projects;
        this.packs = packs;
    }
}
