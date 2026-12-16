package com.greenlightvietnam.greenlight.data.model.profile;

import androidx.annotation.Nullable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ForestProject {
    @Nullable public final String title;
    public final List<ForestModel.History> orders;
    public final long trees;
    public final long giftTrees;
    public final long seedTrees;
    public final long fundedTrees;

    private ForestProject(List<ForestModel.History> orders) {
        this.orders = orders;
        String projectTitle = null;
        long allTrees = 0;
        long gifts = 0;
        long rewards = 0;
        for (ForestModel.History order : orders) {
            if (projectTitle == null) {
                projectTitle = nonBlankTitle(order.project);
            }
            allTrees += order.count_tree;
            if (order.received_gift) {
                gifts += order.count_tree;
            } else if (order.seed_cost > 0) {
                rewards += order.count_tree;
            }
        }
        title = projectTitle;
        trees = allTrees;
        giftTrees = gifts;
        seedTrees = rewards;
        fundedTrees = trees - giftTrees - seedTrees;
    }

    public static List<ForestProject> groupByProject(List<ForestModel.History> orders) {
        Map<String, List<ForestModel.History>> groups = new LinkedHashMap<>();
        for (ForestModel.History order : orders) {
            groups.computeIfAbsent(projectKey(order), key -> new ArrayList<>()).add(order);
        }
        List<ForestProject> projects = new ArrayList<>(groups.size());
        for (List<ForestModel.History> group : groups.values()) {
            projects.add(new ForestProject(group));
        }
        return projects;
    }

    private static String projectKey(ForestModel.History order) {
        if (order.project_id != null && !order.project_id.trim().isEmpty()) {
            return "id:" + order.project_id;
        }
        String title = nonBlankTitle(order.project);
        return title == null ? "order:" + order.id : "title:" + title;
    }

    private static String nonBlankTitle(String title) {
        if (title == null) {
            return null;
        }
        String trimmed = title.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
