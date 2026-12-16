package com.greenlightvietnam.greenlight.data.model.wallet;

public final class SeedRedemptionRequest {
    private final String projectId;
    private final String packId;
    private final String treeId;
    private final int points;
    private final String requestId;

    public SeedRedemptionRequest(String projectId, String packId, String treeId, int points, String requestId) {
        this.projectId = projectId;
        this.packId = packId;
        this.treeId = treeId;
        this.points = points;
        this.requestId = requestId;
    }
}
