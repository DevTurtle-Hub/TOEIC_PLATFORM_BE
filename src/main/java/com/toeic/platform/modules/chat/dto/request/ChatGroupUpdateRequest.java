package com.toeic.platform.modules.chat.dto.request;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChatGroupUpdateRequest {

    @Size(max = 150, message = "groupName must be at most 150 characters")
    private String groupName;

    private String groupAvatarUrl;
}
