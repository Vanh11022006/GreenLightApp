package com.greenlightvietnam.greenlight.data.model.gift;

import com.greenlightvietnam.greenlight.data.model.base.ResponseBase;
import java.util.Objects;

public final class CheckGiftModel extends ResponseBase {
    public final boolean gift;
    public final User user;

    public CheckGiftModel(boolean gift, User user) {
        this.gift = gift;
        this.user = user;
    }

    @Override
    public boolean equals(Object value) {
        if (this == value) return true;
        if (!(value instanceof CheckGiftModel other)) return false;
        return gift == other.gift
                && Objects.equals(user, other.user);
    }

    @Override
    public int hashCode() {
        return Objects.hash(gift, user);
    }

    public static final class User {
        public final int count_tree;
        public final String id;
        public final String message;
        public final String name;
        public final String project_title;
        public final String tree_image;
        public final long total;
        public final boolean opened;

        public User(int count_tree, String id, String message, String name, String project_title, String tree_image, long total, boolean opened) {
            this.count_tree = count_tree;
            this.id = id;
            this.message = message;
            this.name = name;
            this.project_title = project_title;
            this.tree_image = tree_image;
            this.total = total;
            this.opened = opened;
        }

        public User(int count_tree, String id, String message, String name, String project_title, String tree_image, long total) {
            this(count_tree, id, message, name, project_title, tree_image, total, false);
        }

        @Override
        public boolean equals(Object value) {
            if (this == value) return true;
            if (!(value instanceof User other)) return false;
            return count_tree == other.count_tree
                    && Objects.equals(id, other.id)
                    && Objects.equals(message, other.message)
                    && Objects.equals(name, other.name)
                    && Objects.equals(project_title, other.project_title)
                    && Objects.equals(tree_image, other.tree_image)
                    && total == other.total
                    && opened == other.opened;
        }

        @Override
        public int hashCode() {
            return Objects.hash(count_tree, id, message, name, project_title, tree_image, total, opened);
        }
    }
}
