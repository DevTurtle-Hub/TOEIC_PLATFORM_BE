package com.toeic.platform.modules.course.dto.request;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LearningModuleUpsertRequest {
    private String id;
    @NotBlank
    private String title;
    private String description;
    private Integer orderIndex;
    @JsonAlias("isLocked")
    private boolean locked;
}
