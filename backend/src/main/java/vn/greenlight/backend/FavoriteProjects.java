package vn.greenlight.backend;

import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class FavoriteProjects {
    private final JdbcClient db;
    private final Catalog catalog;

    FavoriteProjects(JdbcClient db, Catalog catalog) {
        this.db = db;
        this.catalog = catalog;
    }

    List<Catalog.Project> list(String owner) {
        return db.sql("""
                SELECT p.* FROM favorite_project f JOIN project p ON p.id=f.project_id
                WHERE f.owner=? ORDER BY f.created_at DESC,p.id
                """).param(owner).query(Catalog.Project.class).list();
    }

    boolean contains(String owner, String projectId) {
        catalog.project(projectId, false);
        return db.sql("SELECT EXISTS (SELECT 1 FROM favorite_project WHERE owner=? AND project_id=?)")
                .param(owner).param(projectId).query(Boolean.class).single();
    }

    @Transactional
    void add(String owner, String projectId) {
        catalog.project(projectId, true);
        db.sql("INSERT INTO favorite_project(owner,project_id) VALUES (?,?) ON CONFLICT DO NOTHING")
                .param(owner).param(projectId).update();
    }

    void remove(String owner, String projectId) {
        db.sql("DELETE FROM favorite_project WHERE owner=? AND project_id=?")
                .param(owner).param(projectId).update();
    }
}
