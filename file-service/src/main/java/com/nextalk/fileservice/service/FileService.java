package com.nextalk.fileservice.service;

import com.nextalk.fileservice.config.FileStorageConfig;
import com.nextalk.fileservice.dto.FileUploadResponse;
import com.nextalk.fileservice.exception.FileNotFoundStorageException;
import com.nextalk.fileservice.exception.FileValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

@Service
public class FileService {

    private static final Logger log = LoggerFactory.getLogger(FileService.class);

    private static final Set<String> IMAGE_EXTENSIONS = Set.of("jpg", "jpeg", "png", "gif", "webp");

    private final FileStorageConfig storageConfig;

    public FileService(FileStorageConfig storageConfig) {
        this.storageConfig = storageConfig;
    }

    public FileUploadResponse store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new FileValidationException("Uploaded file is empty");
        }
        if (file.getSize() > storageConfig.getMaxSizeBytes()) {
            throw new FileValidationException(
                    "File exceeds the maximum allowed size of " + (storageConfig.getMaxSizeBytes() / (1024 * 1024)) + "MB");
        }

        String originalName = sanitizeOriginalName(file.getOriginalFilename());
        String extension = extractExtension(originalName);

        if (!storageConfig.getAllowedExtensions().contains(extension)) {
            throw new FileValidationException(
                    "File type ." + extension + " is not allowed. Allowed types: " + storageConfig.getAllowedExtensions());
        }

        String storedFileName = UUID.randomUUID() + "." + extension;
        Path targetPath = storageConfig.getUploadPath().resolve(storedFileName).normalize();

        // Defence in depth: even though storedFileName is a fresh UUID we
        // control, make sure the resolved path never escapes the upload dir.
        if (!targetPath.getParent().equals(storageConfig.getUploadPath())) {
            throw new FileValidationException("Invalid file path");
        }

        try {
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new FileValidationException("Failed to store file: " + e.getMessage());
        }

        log.info("Stored file {} ({} bytes) as {}", originalName, file.getSize(), storedFileName);

        String fileUrl = storageConfig.getBaseUrl() + "/" + storedFileName;
        return new FileUploadResponse(fileUrl, storedFileName, extension, file.getSize());
    }

    public Resource loadAsResource(String fileName) {
        try {
            Path filePath = resolveExistingFile(fileName);
            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new FileNotFoundStorageException("File not found: " + fileName);
            }
            return resource;
        } catch (MalformedURLException e) {
            throw new FileNotFoundStorageException("File not found: " + fileName);
        }
    }

    public void delete(String fileName) {
        Path filePath = resolveExistingFile(fileName);
        try {
            Files.delete(filePath);
            log.info("Deleted file {}", fileName);
        } catch (IOException e) {
            throw new FileValidationException("Failed to delete file: " + e.getMessage());
        }
    }

    public boolean isImage(String fileName) {
        return IMAGE_EXTENSIONS.contains(extractExtension(fileName));
    }

    public MediaType resolveMediaType(String fileName) {
        String extension = extractExtension(fileName);
        return switch (extension) {
            case "jpg", "jpeg" -> MediaType.IMAGE_JPEG;
            case "png" -> MediaType.IMAGE_PNG;
            case "gif" -> MediaType.IMAGE_GIF;
            case "webp" -> MediaType.valueOf("image/webp");
            case "pdf" -> MediaType.APPLICATION_PDF;
            case "docx" -> MediaType.valueOf("application/vnd.openxmlformats-officedocument.wordprocessingml.document");
            case "txt" -> MediaType.TEXT_PLAIN;
            default -> MediaType.APPLICATION_OCTET_STREAM;
        };
    }

    private Path resolveExistingFile(String fileName) {
        // Strip any path components the caller might sneak in - we only
        // ever want the bare file name inside the upload directory.
        String safeName = Path.of(fileName).getFileName().toString();
        Path filePath = storageConfig.getUploadPath().resolve(safeName).normalize();

        if (!filePath.getParent().equals(storageConfig.getUploadPath()) || !Files.exists(filePath)) {
            throw new FileNotFoundStorageException("File not found: " + fileName);
        }
        return filePath;
    }

    private String sanitizeOriginalName(String originalName) {
        if (originalName == null || originalName.isBlank()) {
            throw new FileValidationException("Uploaded file has no name");
        }
        return Path.of(originalName).getFileName().toString();
    }

    private String extractExtension(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == fileName.length() - 1) {
            throw new FileValidationException("File must have an extension");
        }
        return fileName.substring(dotIndex + 1).toLowerCase();
    }
}
