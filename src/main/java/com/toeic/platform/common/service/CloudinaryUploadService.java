package com.toeic.platform.common.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.toeic.platform.common.dto.response.FileUploadResponse;
import com.toeic.platform.common.enumeration.ErrorCode;
import com.toeic.platform.common.exception.AppException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CloudinaryUploadService {

    private final Cloudinary cloudinary;

    @Value("${cloudinary.upload-folder}")
    private String uploadFolder;

    public FileUploadResponse uploadImage(MultipartFile file) {
        validateImage(file);
        return upload(file, "image");
    }

    public FileUploadResponse uploadAudio(MultipartFile file) {
        validateAudio(file);
        return upload(file, "video");
    }

    public FileUploadResponse uploadDocument(MultipartFile file) {
        validateDocument(file);
        return upload(file, "raw");
    }

    private FileUploadResponse upload(MultipartFile file, String resourceType) {

        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> uploadResult = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap(
                            "folder", uploadFolder,
                            "resource_type", resourceType,
                            "use_filename", true,
                            "unique_filename", true
                    )
            );

            return FileUploadResponse.builder()
                    .publicId(toString(uploadResult.get("public_id")))
                    .secureUrl(toString(uploadResult.get("secure_url")))
                    .originalFilename(file.getOriginalFilename())
                    .contentType(file.getContentType())
                    .size(file.getSize())
                    .format(toString(uploadResult.get("format")))
                    .width(toInteger(uploadResult.get("width")))
                    .height(toInteger(uploadResult.get("height")))
                    .build();
        } catch (IOException e) {
            throw new AppException(ErrorCode.FILE_UPLOAD_ERROR);
        }
    }

    private void validateImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new AppException(ErrorCode.INVALID_FILE_FORMAT);
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new AppException(ErrorCode.INVALID_FILE_FORMAT);
        }
    }

    private void validateAudio(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new AppException(ErrorCode.INVALID_FILE_FORMAT);
        }

        String contentType = file.getContentType();
        String filename = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        boolean validContentType = contentType != null && contentType.startsWith("audio/");
        boolean validExtension = filename.endsWith(".mp3")
                || filename.endsWith(".wav")
                || filename.endsWith(".m4a")
                || filename.endsWith(".ogg");
        if (!validContentType && !validExtension) {
            throw new AppException(ErrorCode.UNSUPPORTED_UPLOAD_FILE_TYPE, "Only audio files are supported.");
        }
    }

    private void validateDocument(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new AppException(ErrorCode.INVALID_FILE_FORMAT);
        }

        String contentType = file.getContentType();
        String filename = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        boolean validContentType = "application/pdf".equals(contentType)
                || "application/msword".equals(contentType)
                || "application/vnd.openxmlformats-officedocument.wordprocessingml.document".equals(contentType);
        boolean validExtension = filename.endsWith(".pdf")
                || filename.endsWith(".doc")
                || filename.endsWith(".docx");
        if (!validContentType && !validExtension) {
            throw new AppException(ErrorCode.UNSUPPORTED_UPLOAD_FILE_TYPE, "Only PDF, DOC, or DOCX documents are supported.");
        }
    }

    private String toString(Object value) {
        return value == null ? null : value.toString();
    }

    private Integer toInteger(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        return null;
    }
}
