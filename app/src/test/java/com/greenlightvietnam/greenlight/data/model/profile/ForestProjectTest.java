package com.greenlightvietnam.greenlight.data.model.profile;

import static org.junit.Assert.assertEquals;

import java.util.List;
import java.util.stream.Collectors;
import org.junit.Test;

public class ForestProjectTest {
    @Test
    public void groupsGiftAndFundedTreesByProjectIdEvenWhenTheNameChanges() {
        ForestModel.History gift = order("gift", "lam-dong", "Phục hồi rừng Lâm Đồng", 5, true);
        ForestModel.History funded = order("funded", "lam-dong", "Tên cũ của dự án", 1, false);
        ForestModel.History other = order("other", "quang-nam", "Phục hồi rừng Lâm Đồng", 16, false);
        List<ForestProject> projects = ForestProject.groupByProject(List.of(gift, funded, other));

        assertEquals(2, projects.size());
        assertEquals(22L, projects.stream().mapToLong(project -> project.trees).sum());
        ForestProject first = projects.get(0);
        assertEquals(6L, first.trees);
        assertEquals(1L, first.fundedTrees);
        assertEquals(5L, first.giftTrees);
        assertEquals(List.of("gift", "funded"),
                first.orders.stream().map(item -> item.id).collect(Collectors.toList()));
    }

    @Test
    public void addsTreesToExistingProjectOrCreatesAnotherProject() {
        ForestModel.History funded = order("funded", "lam-dong", "Lâm Đồng", 1, false);
        ForestModel.History same = order("gift-same", "lam-dong", "Lâm Đồng", 5, true);
        ForestModel.History other = order("gift-new", "dong-nai", "Đồng Nai", 3, true);

        assertEquals(List.of(6L), totals(ForestProject.groupByProject(List.of(funded, same))));
        assertEquals(List.of(6L, 3L), totals(ForestProject.groupByProject(List.of(funded, same, other))));
    }

    @Test
    public void countsReceivedSeedGiftOnlyOnce() {
        var gift = new ForestModel.History(5, "gift", "Lâm Đồng", null, null, null, true, "lam-dong", 5000);
        var seed = new ForestModel.History(2, "seed", "Lâm Đồng", null, null, null, false, "lam-dong", 2000);
        var funded = order("funded", "lam-dong", "Lâm Đồng", 1, false);

        ForestProject project = ForestProject.groupByProject(List.of(gift, seed, funded)).get(0);
        assertEquals(8L, project.trees);
        assertEquals(5L, project.giftTrees);
        assertEquals(2L, project.seedTrees);
        assertEquals(1L, project.fundedTrees);
    }

    private static List<Long> totals(List<ForestProject> projects) {
        return projects.stream().map(project -> project.trees).collect(Collectors.toList());
    }

    private static ForestModel.History order(
            String id, String projectId, String name, int count, boolean gift
    ) {
        return new ForestModel.History(count, id, name, null, null, null, gift, projectId, 0);
    }
}
