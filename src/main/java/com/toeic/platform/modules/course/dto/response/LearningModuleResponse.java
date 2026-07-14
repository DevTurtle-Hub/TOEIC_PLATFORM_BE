package com.toeic.platform.modules.course.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LearningModuleResponse {
    private String id;
    private String title;
    private String description;
    private Integer orderIndex;
    private boolean locked;
    @JsonProperty("isLocked")
    private boolean isLocked;
    private List<TopicResponse> topics;
}
