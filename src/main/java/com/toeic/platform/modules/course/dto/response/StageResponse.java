package com.toeic.platform.modules.course.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StageResponse {
    private String id;
    private String title;
    private String description;
    private Integer orderIndex;
    private List<LearningModuleResponse> modules;
}
