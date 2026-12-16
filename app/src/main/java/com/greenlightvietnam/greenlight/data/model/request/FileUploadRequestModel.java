package com.greenlightvietnam.greenlight.data.model.request;

import java.util.Objects;

public final class FileUploadRequestModel {
    public final String name_file;

    public FileUploadRequestModel(String name_file) {
        this.name_file = name_file;
    }

    @Override
    public boolean equals(Object value) {
        if (this == value) return true;
        if (!(value instanceof FileUploadRequestModel other)) return false;
        return Objects.equals(name_file, other.name_file);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name_file);
    }
}
