package com.toeic.platform.modules.course.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StageUpsertRequest {
    private String id;
    @NotBlank
    private String title;
    private String description;
    private Integer orderIndex;
}
