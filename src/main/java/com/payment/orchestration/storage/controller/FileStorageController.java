package com.payment.orchestration.storage.controller;

import com.payment.orchestration.auth.security.AdminPrincipal;
import com.payment.orchestration.common.response.ApiResponse;
import com.payment.orchestration.storage.dto.FileUploadResponse;
import com.payment.orchestration.storage.enums.FileReferenceType;
import com.payment.orchestration.storage.service.FileStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/admin/files")
@RequiredArgsConstructor
@Tag(name = "File Storage", description = "Upload, download, and manage stored files")
public class FileStorageController {

    private final FileStorageService fileStorageService;

    @PostMapping("/upload")
    @Operation(summary = "Upload a file with optional reference linkage")
    public ApiResponse<FileUploadResponse> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) UUID referenceId,
            @RequestParam(required = false) FileReferenceType referenceType,
            @AuthenticationPrincipal AdminPrincipal principal) {
        return ApiResponse.success(
                fileStorageService.store(file, principal.getId(), referenceId, referenceType));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get file metadata")
    public ApiResponse<FileUploadResponse> getById(@PathVariable UUID id) {
        return ApiResponse.success(fileStorageService.getById(id));
    }

    @GetMapping("/{id}/download")
    @Operation(summary = "Download file content")
    public ResponseEntity<Resource> download(@PathVariable UUID id) {
        FileUploadResponse meta = fileStorageService.getById(id);
        Resource resource = fileStorageService.load(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + meta.getFileName() + "\"")
                .contentType(MediaType.parseMediaType(
                        meta.getContentType() != null ? meta.getContentType() : "application/octet-stream"))
                .body(resource);
    }

    @GetMapping
    @Operation(summary = "List files by reference")
    public ApiResponse<List<FileUploadResponse>> listByReference(
            @RequestParam UUID referenceId,
            @RequestParam FileReferenceType referenceType) {
        return ApiResponse.success(fileStorageService.listByReference(referenceId, referenceType));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a file from storage and DB")
    public ApiResponse<Void> delete(@PathVariable UUID id) {
        fileStorageService.delete(id);
        return ApiResponse.success(null);
    }
}
