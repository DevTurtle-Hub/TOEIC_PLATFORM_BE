package com.toeic.platform.common.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileUploadResponse {
    private String publicId;
    private String secureUrl;
    private String originalFilename;
    private String contentType;
    private Long size;
    private String format;
    private Integer width;
    private Integer height;
}
