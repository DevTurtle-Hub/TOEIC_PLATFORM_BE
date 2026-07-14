package com.toeic.platform.modules.course.dto.request;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.databind.JsonNode;
import com.toeic.platform.modules.course.enumeration.LearningModuleContentType;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TopicUpsertRequest {
    private String id;
    @NotBlank
    private String title;
    @JsonAlias({"contentType", "type"})
    private LearningModuleContentType topicType;
    private JsonNode data;
    private JsonNode metadata;
}
