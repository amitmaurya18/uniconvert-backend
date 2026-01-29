package com.uni.convert.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.File;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class TempFileCleanupService {

    private static final Logger log =
            LoggerFactory.getLogger(TempFileCleanupService.class);

    private static final String TEMP_DIR = "temp-files";
    private static final long MAX_AGE_MINUTES = 15;

    // Runs every 5 minutes
    @Scheduled(fixedRate = 5 * 60 * 1000)
    public void cleanOldFiles() {

        File dir = new File(TEMP_DIR);

        if (!dir.exists() || !dir.isDirectory()) {
            return;
        }

        Instant cutoffTime =
                Instant.now().minus(MAX_AGE_MINUTES, ChronoUnit.MINUTES);

        File[] files = dir.listFiles();

        if (files == null) return;

        for (File file : files) {
            Instant lastModified =
                    Instant.ofEpochMilli(file.lastModified());

            if (lastModified.isBefore(cutoffTime)) {
                boolean deleted = file.delete();

                if (deleted) {
                    log.info("Deleted temp file: {}", file.getName());
                } else {
                    log.warn("Failed to delete temp file: {}", file.getName());
                }
            }
        }
    }
}
