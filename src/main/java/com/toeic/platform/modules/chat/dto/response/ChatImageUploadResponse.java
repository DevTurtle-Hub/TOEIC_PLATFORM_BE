package com.toeic.platform.modules.chat.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ChatImageUploadResponse {
    private String imageUrl;
}
