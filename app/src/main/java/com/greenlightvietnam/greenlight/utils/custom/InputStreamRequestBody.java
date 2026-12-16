package com.greenlightvietnam.greenlight.utils.custom;

import android.content.ContentResolver;
import android.net.Uri;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public final class InputStreamRequestBody {
    private final ContentResolver resolver;
    private final Uri uri;

    public InputStreamRequestBody(ContentResolver resolver, Uri uri) {
        this.resolver = resolver;
        this.uri = uri;
    }

    public void writeTo(OutputStream output) throws IOException {
        try (InputStream input = resolver.openInputStream(uri)) {
            if (input == null) throw new IOException("Không đọc được tệp đã chọn.");
            byte[] buffer = new byte[8192];
            for (int size; (size = input.read(buffer)) != -1; ) output.write(buffer, 0, size);
        }
    }
}
