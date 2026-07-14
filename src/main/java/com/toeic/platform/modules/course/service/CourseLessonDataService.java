package com.toeic.platform.modules.course.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.toeic.platform.common.dto.response.FileUploadResponse;
import com.toeic.platform.common.enumeration.ErrorCode;
import com.toeic.platform.common.exception.AppException;
import com.toeic.platform.modules.course.enumeration.LearningModuleContentType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CourseLessonDataService {

    public static final String DEFAULT_TOPIC_DATA = "[]";

    private final ObjectMapper objectMapper;

    public String writeJson(JsonNode jsonNode, String defaultValue) {
        if (jsonNode == null || jsonNode.isNull()) {
            return defaultValue;
        }

        try {
            return objectMapper.writeValueAsString(jsonNode);
        } catch (JsonProcessingException e) {
            throw new AppException(ErrorCode.INVALID_KEY);
        }
    }

    public JsonNode readJson(String json) {
        try {
            return json == null || json.isBlank() ? objectMapper.createArrayNode() : objectMapper.readTree(json);
        } catch (Exception ignored) {
            return objectMapper.createArrayNode();
        }
    }

    public JsonNode mergeVocabularyData(JsonNode existingData, JsonNode incomingData) {
        ArrayNode merged = objectMapper.createArrayNode();
        appendVocabularyItems(merged, existingData);
        appendVocabularyItems(merged, incomingData);
        return merged;
    }

    public JsonNode normalizeAndValidate(LearningModuleContentType contentType, JsonNode data) {
        JsonNode normalizedData = normalizeTopicData(contentType, data);
        validateTopicData(contentType, normalizedData);
        return normalizedData;
    }

    public ArrayNode buildGrammarDocumentData(String title, FileUploadResponse upload) {
        ObjectNode item = objectMapper.createObjectNode();
        item.put("itemType", "GRAMMAR_DOCUMENT");
        item.put("title", title);
        item.put("documentName", upload.getOriginalFilename());
        item.put("documentUrl", upload.getSecureUrl());

        ArrayNode data = objectMapper.createArrayNode();
        data.add(item);
        return data;
    }

    private JsonNode normalizeTopicData(LearningModuleContentType contentType, JsonNode data) {
        if (contentType != LearningModuleContentType.LISTENING || data == null || !data.isArray() || data.isEmpty()) {
            return data;
        }

        ArrayNode normalized = objectMapper.createArrayNode();
        boolean changed = false;
        for (JsonNode item : data) {
            String itemType = item.path("itemType").asText("");
            if (!"LISTENING_AUDIO".equals(itemType)) {
                normalized.add(item);
                continue;
            }

            changed = true;
            JsonNode questions = item.path("questions");
            if (!questions.isArray() || questions.isEmpty()) {
                throw new AppException(ErrorCode.COURSE_CONTENT_INVALID, "LISTENING_AUDIO.questions must be a non-empty array.");
            }

            for (int index = 0; index < questions.size(); index++) {
                JsonNode question = questions.get(index);
                ObjectNode normalizedQuestion = objectMapper.createObjectNode();
                normalizedQuestion.put("itemType", "LISTENING_QUESTION");
                putIfPresent(normalizedQuestion, "title", firstText(question, item, "title"));
                putIfPresent(normalizedQuestion, "audioUrl", firstText(question, item, "audioUrl"));
                putIfPresent(normalizedQuestion, "imageUrl", firstText(question, item, "imageUrl"));
                putIfPresent(normalizedQuestion, "question", question.path("question").asText(null));
                if (question.has("options")) {
                    normalizedQuestion.set("options", question.get("options"));
                }
                putIfPresent(normalizedQuestion, "correctOption", question.path("correctOption").asText(null));
                putIfPresent(normalizedQuestion, "explanation", question.path("explanation").asText(null));
                normalized.add(normalizedQuestion);
            }
        }

        return changed ? normalized : data;
    }

    private void validateTopicData(LearningModuleContentType contentType, JsonNode data) {
        if (data == null || !data.isArray() || data.isEmpty()) {
            throw new AppException(ErrorCode.COURSE_CONTENT_INVALID, "Topic data must be a non-empty array.");
        }

        switch (contentType) {
            case VOCABULARY -> validateVocabularyData(data);
            case GRAMMAR -> validateGrammarData(data);
            case READING -> validateReadingData(data);
            case LISTENING -> validateListeningData(data);
        }
    }

    private void validateVocabularyData(JsonNode data) {
        for (int index = 0; index < data.size(); index++) {
            JsonNode item = data.get(index);
            requireText(item, "word", "data[" + index + "].word is required.");
            requireText(item, "meaning", "data[" + index + "].meaning is required.");
        }
    }

    private void appendVocabularyItems(ArrayNode target, JsonNode source) {
        if (source == null || !source.isArray()) {
            return;
        }

        for (JsonNode item : source) {
            String word = item.path("word").asText("").trim();
            if (word.isBlank()) {
                target.add(item);
                continue;
            }

            removeExistingWord(target, word);
            target.add(item);
        }
    }

    private void removeExistingWord(ArrayNode target, String word) {
        for (int index = target.size() - 1; index >= 0; index--) {
            String existingWord = target.get(index).path("word").asText("").trim();
            if (existingWord.equalsIgnoreCase(word)) {
                target.remove(index);
            }
        }
    }

    private void validateGrammarData(JsonNode data) {
        JsonNode item = data.get(0);
        String itemType = requireText(item, "itemType", "data[0].itemType is required.");
        if (!"GRAMMAR_DOCUMENT".equals(itemType)) {
            throw new AppException(ErrorCode.COURSE_CONTENT_INVALID, "Grammar only supports GRAMMAR_DOCUMENT. Upload the document and store documentUrl.");
        }
        requireText(item, "documentName", "data[0].documentName is required.");
        requireText(item, "documentUrl", "data[0].documentUrl is required.");
    }

    private void validateReadingData(JsonNode data) {
        JsonNode item = data.get(0);
        String itemType = requireText(item, "itemType", "data[0].itemType is required.");
        if (!"READING_PASSAGE".equals(itemType) && !"READING_IMAGE".equals(itemType)) {
            throw new AppException(ErrorCode.COURSE_CONTENT_INVALID, "Reading itemType must be READING_PASSAGE or READING_IMAGE.");
        }
        String passageText = item.path("passageText").asText("");
        String imageUrl = item.path("imageUrl").asText("");
        if (passageText.isBlank() && imageUrl.isBlank()) {
            throw new AppException(ErrorCode.COURSE_CONTENT_INVALID, "Reading content requires passageText, imageUrl, or both.");
        }
        validateQuestionArray(item.path("questions"), "data[0].questions");
    }

    private void validateListeningData(JsonNode data) {
        for (int index = 0; index < data.size(); index++) {
            JsonNode item = data.get(index);
            String prefix = "data[" + index + "]";
            requireText(item, "itemType", prefix + ".itemType is required.");
            requireText(item, "audioUrl", prefix + ".audioUrl is required.");
            requireText(item, "imageUrl", prefix + ".imageUrl is required.");
            requireText(item, "question", prefix + ".question is required.");
            validateOptions(item.path("options"), prefix + ".options");
            requireText(item, "correctOption", prefix + ".correctOption is required.");
        }
    }

    private void validateQuestionArray(JsonNode questions, String path) {
        if (!questions.isArray() || questions.isEmpty()) {
            throw new AppException(ErrorCode.COURSE_CONTENT_INVALID, path + " must be a non-empty array.");
        }
        for (int index = 0; index < questions.size(); index++) {
            JsonNode question = questions.get(index);
            String prefix = path + "[" + index + "]";
            requireText(question, "question", prefix + ".question is required.");
            validateOptions(question.path("options"), prefix + ".options");
            requireText(question, "correctOption", prefix + ".correctOption is required.");
        }
    }

    private void validateOptions(JsonNode options, String path) {
        if (!options.isArray() || options.size() < 2) {
            throw new AppException(ErrorCode.COURSE_CONTENT_INVALID, path + " must contain at least 2 options.");
        }
    }

    private String requireText(JsonNode node, String field, String message) {
        if (node == null || node.path(field).asText("").isBlank()) {
            throw new AppException(ErrorCode.COURSE_CONTENT_INVALID, message);
        }
        return node.path(field).asText().trim();
    }

    private void putIfPresent(ObjectNode node, String field, String value) {
        if (value != null && !value.isBlank()) {
            node.put(field, value.trim());
        }
    }

    private String firstText(JsonNode primary, JsonNode fallback, String field) {
        String primaryValue = primary.path(field).asText("");
        if (!primaryValue.isBlank()) {
            return primaryValue;
        }
        String fallbackValue = fallback.path(field).asText("");
        return fallbackValue.isBlank() ? null : fallbackValue;
    }
}
