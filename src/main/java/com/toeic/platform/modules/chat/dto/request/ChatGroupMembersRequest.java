package com.toeic.platform.modules.chat.dto.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ChatGroupMembersRequest {

    @NotEmpty(message = "memberUserIds is required")
    private List<Integer> memberUserIds;
}
