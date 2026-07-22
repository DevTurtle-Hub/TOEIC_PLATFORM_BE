package com.toeic.platform.modules.importer.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.toeic.platform.common.enumeration.ErrorCode;
import com.toeic.platform.common.exception.AppException;
import com.toeic.platform.modules.importer.dto.ImportedRow;
import com.toeic.platform.modules.importer.service.QuestionImportDataService.ParsedOption;
import com.toeic.platform.modules.importer.service.QuestionImportDataService.ParsedQuestion;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseImportDataService {

    private final ObjectMapper objectMapper;
    private final QuestionImportDataService questionImportDataService;

    public ArrayNode buildVocabularyData(List<ImportedRow> rows) {
        ArrayNode data = objectMapper.createArrayNode();
        for (ImportedRow row : rows) {
            String word = required(row,
                    "word", "vocabulary", "english", "tu vung", "tuvung", "tu moi", "tu tieng anh",
                    "cau tieng anh", "cum tu tieng anh");
            String meaning = required(row,
                    "meaning", "definition", "vietnamese", "y nghia", "nghia", "nghia tieng viet",
                    "nghia tieng viet cua tu", "nghia tieng viet cua cau");

            ObjectNode item = objectMapper.createObjectNode();
            item.put("word", word);
            putIfPresent(item, "phonetic", row.value(
                    "ipa", "phonetic", "pronunciation", "phat am", "phien am", "phien am ipa"));
            item.put("meaning", meaning);
            putIfPresent(item, "example", row.value(
                    "example", "example sentence", "english example", "vi du", "vi du tieng anh",
                    "vi du cau tieng anh", "cau vi du tieng anh"));
            putIfPresent(item, "exampleMeaning", row.value(
                    "translation", "example translation", "example meaning", "exampleMeaning",
                    "dich nghia vi du", "dich nghia cau vi du", "dich nghia", "nghia vi du",
                    "nghia cau vi du", "nghia cau tieng viet", "nghia cau tieng viet do", "nghia cau do"));
            putIfPresent(item, "note", row.value("note", "ghi chu", "part of speech", "tu loai"));
            data.add(item);
        }
        return data;
    }

    public ArrayNode buildReadingData(List<ImportedRow> rows, String passageText, String imageUrl) {
        ObjectNode item = objectMapper.createObjectNode();
        boolean hasPassageText = passageText != null && !passageText.isBlank();
        boolean hasImageUrl = imageUrl != null && !imageUrl.isBlank();

        if (hasPassageText) {
            item.put("itemType", "READING_PASSAGE");
            item.put("passageText", passageText.trim());
        } else if (hasImageUrl) {
            item.put("itemType", "READING_IMAGE");
        } else {
            item.put("itemType", "QUESTION_SET");
        }

        if (hasImageUrl) {
            item.put("imageUrl", imageUrl.trim());
        }

        ArrayNode questions = objectMapper.createArrayNode();
        for (ParsedQuestion question : questionImportDataService.parseQuestions(rows, "rq")) {
            questions.add(buildQuestion(question));
        }
        item.set("questions", questions);

        ArrayNode data = objectMapper.createArrayNode();
        data.add(item);
        return data;
    }

    private ObjectNode buildQuestion(ParsedQuestion parsedQuestion) {
        ObjectNode question = objectMapper.createObjectNode();
        question.put("id", parsedQuestion.id());
        question.put("question", parsedQuestion.questionText());

        ArrayNode options = objectMapper.createArrayNode();
        for (ParsedOption option : parsedQuestion.options()) {
            options.add(option.text());
        }
        question.set("options", options);

        question.put("correctOption", parsedQuestion.correctOption());
        putIfPresent(question, "explanation", parsedQuestion.explanation());
        return question;
    }

    private String required(ImportedRow row, String... aliases) {
        String value = row.value(aliases);
        if (value == null || value.isBlank()) {
            throw new AppException(ErrorCode.IMPORT_ROW_INVALID, "Row " + row.rowNumber() + " is missing required field: " + aliases[0] + ".");
        }
        return value;
    }

    private void putIfPresent(ObjectNode node, String field, String value) {
        if (value != null && !value.isBlank()) {
            node.put(field, value.trim());
        }
    }

    private String defaultText(String value, String defaultValue) {
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
