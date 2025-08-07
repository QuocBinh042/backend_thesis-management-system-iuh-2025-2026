package vn.iuh.fit.file.configurations;

import lombok.SneakyThrows;
import org.apache.commons.io.IOUtils;

import java.io.*;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file InputStreamCollector.java
 * @date 6/13/2025 12:54 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

public class InputStreamCollector {
    private final ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    private long size = 0;

    public InputStreamCollector collectInputStream(InputStream inputStream) {
        try {
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
                size += bytesRead;
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return this;
    }

    public InputStream getStream() {
        return new ByteArrayInputStream(outputStream.toByteArray());
    }

    public long getSize() {
        return size;
    }
}
