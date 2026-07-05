package com.nextalk.fileservice.controller;

import com.nextalk.fileservice.dto.FileUploadResponse;
import com.nextalk.fileservice.service.FileService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/files")
public class FileController {

    private final FileService fileService;

    public FileController(FileService fileService) {
        this.fileService = fileService;
    }

    @PostMapping("/upload")
    public ResponseEntity<FileUploadResponse> upload(@RequestParam("file") MultipartFile file) {
        FileUploadResponse response = fileService.store(file);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{fileName}")
    public ResponseEntity<Resource> download(@PathVariable String fileName) {
        Resource resource = fileService.loadAsResource(fileName);
        String disposition = fileService.isImage(fileName) ? "inline" : "attachment";

        return ResponseEntity.ok()
                .contentType(fileService.resolveMediaType(fileName))
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition + "; filename=\"" + fileName + "\"")
                .body(resource);
    }

    /**
     * Admin-only in principle - wire this up behind API Gateway's role
     * check (Module 3b) before exposing it publicly.
     */
    @DeleteMapping("/{fileName}")
    public ResponseEntity<Void> delete(@PathVariable String fileName) {
        fileService.delete(fileName);
        return ResponseEntity.noContent().build();
    }
}
