package com.toeic.platform.common.controller;

import com.toeic.platform.common.dto.response.ApiResponse;
import com.toeic.platform.common.dto.response.FileUploadResponse;
import com.toeic.platform.common.service.CloudinaryUploadService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/uploads")
@RequiredArgsConstructor
@Tag(name = "File Upload", description = "APIs upload file lên Cloudinary")
public class FileUploadController {

    private final CloudinaryUploadService cloudinaryUploadService;

    @PostMapping(value = "/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload ảnh lên Cloudinary")
    public ResponseEntity<ApiResponse<FileUploadResponse>> uploadImage(
            @RequestPart("file") MultipartFile file
    ) {
        FileUploadResponse response = cloudinaryUploadService.uploadImage(file);
        return ResponseEntity.ok(ApiResponse.success("Upload ảnh thành công!", response));
    }

    @PostMapping(value = "/audio", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload file nghe lên Cloudinary")
    public ResponseEntity<ApiResponse<FileUploadResponse>> uploadAudio(
            @RequestPart("file") MultipartFile file
    ) {
        FileUploadResponse response = cloudinaryUploadService.uploadAudio(file);
        return ResponseEntity.ok(ApiResponse.success("Upload audio thành công!", response));
    }

    @PostMapping(value = "/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload tài liệu ngữ pháp lên Cloudinary")
    public ResponseEntity<ApiResponse<FileUploadResponse>> uploadDocument(
            @RequestPart("file") MultipartFile file
    ) {
        FileUploadResponse response = cloudinaryUploadService.uploadDocument(file);
        return ResponseEntity.ok(ApiResponse.success("Upload tài liệu thành công!", response));
    }
}
