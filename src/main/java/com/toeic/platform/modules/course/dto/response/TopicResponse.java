package com.toeic.platform.modules.course.dto.response;

import com.fasterxml.jackson.databind.JsonNode;
import com.toeic.platform.modules.course.enumeration.LearningModuleContentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TopicResponse {
    private String id;
    private String title;
    private LearningModuleContentType contentType;
    private JsonNode data;
    private JsonNode metadata;
}
