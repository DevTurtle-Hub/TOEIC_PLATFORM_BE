package com.toeic.platform.modules.chat.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ChatGroupCreateRequest {

    @NotBlank(message = "groupName is required")
    @Size(max = 150, message = "groupName must be at most 150 characters")
    private String groupName;

    private String groupAvatarUrl;

    @NotEmpty(message = "memberUserIds is required")
    private List<Integer> memberUserIds;
}
