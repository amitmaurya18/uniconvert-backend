package com.uni.convert.util;

import java.io.File;

public class FileUtil {

    private static final String TEMP_DIR = "temp-files";

    public static File createTempFile(String fileName) {
        File dir = new File(TEMP_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return new File(dir, fileName);
    }

    public static String cleanFileName(String name) {
        return name
                .replaceAll("\\s+", "_")
                .replaceAll("[^a-zA-Z0-9_\\.]", "");
    }

}
