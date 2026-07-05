package com.nextalk.fileservice.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Central place for file-service storage settings. Also makes sure the
 * uploads/ directory actually exists before the first request comes in.
 */
@Configuration
public class FileStorageConfig {

    private static final Logger log = LoggerFactory.getLogger(FileStorageConfig.class);

    @Value("${nextalk.file.upload-dir}")
    private String uploadDir;

    @Value("${nextalk.file.base-url}")
    private String baseUrl;

    @Value("${nextalk.file.max-size-bytes}")
    private long maxSizeBytes;

    @Value("${nextalk.file.allowed-extensions}")
    private String allowedExtensionsRaw;

    public Path getUploadPath() {
        return Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public long getMaxSizeBytes() {
        return maxSizeBytes;
    }

    public Set<String> getAllowedExtensions() {
        List<String> extensions = Arrays.stream(allowedExtensionsRaw.split(","))
                .map(String::trim)
                .map(String::toLowerCase)
                .collect(Collectors.toList());
        return Set.copyOf(extensions);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void ensureUploadDirectoryExists() {
        Path path = getUploadPath();
        try {
            if (!Files.exists(path)) {
                Files.createDirectories(path);
                log.info("Created upload directory at {}", path);
            } else {
                log.info("Using existing upload directory at {}", path);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not create upload directory: " + path, e);
        }
    }
}
