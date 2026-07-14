package com.toeic.platform.modules.importer.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.toeic.platform.common.enumeration.ErrorCode;
import com.toeic.platform.common.exception.AppException;
import com.toeic.platform.modules.importer.dto.ImportedRow;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseImportDataService {

    private final ObjectMapper objectMapper;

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

        if (!hasPassageText && !hasImageUrl) {
            throw new AppException(ErrorCode.COURSE_CONTENT_INVALID, "passageText, imageUrl, or both are required for reading import.");
        }

        if (hasPassageText) {
            item.put("itemType", "READING_PASSAGE");
            item.put("passageText", passageText.trim());
        } else {
            item.put("itemType", "READING_IMAGE");
        }

        if (hasImageUrl) {
            item.put("imageUrl", imageUrl.trim());
        }

        ArrayNode questions = objectMapper.createArrayNode();
        for (ImportedRow row : rows) {
            questions.add(buildQuestion(row, "rq-" + row.rowNumber()));
        }
        item.set("questions", questions);

        ArrayNode data = objectMapper.createArrayNode();
        data.add(item);
        return data;
    }

    private ObjectNode buildQuestion(ImportedRow row, String defaultId) {
        ObjectNode question = objectMapper.createObjectNode();
        question.put("id", defaultText(row.value(
                "id", "questionId", "question id", "ma cau hoi", "ma so cau hoi", "stt"
        ), defaultId));
        question.put("question", required(row,
                "question", "question content", "content", "prompt",
                "cau hoi", "noi dung cau hoi", "noi dung", "de bai"
        ));

        ArrayNode options = objectMapper.createArrayNode();
        addOption(options, row.value(
                "optionA", "option a", "choiceA", "choice a", "answerA", "answer a",
                "dap an a", "cau tra loi a", "cau tra loi 1", "lua chon a", "lua chon 1"
        ));
        addOption(options, row.value(
                "optionB", "option b", "choiceB", "choice b", "answerB", "answer b",
                "dap an b", "cau tra loi b", "cau tra loi 2", "lua chon b", "lua chon 2"
        ));
        addOption(options, row.value(
                "optionC", "option c", "choiceC", "choice c", "answerC", "answer c",
                "dap an c", "cau tra loi c", "cau tra loi 3", "lua chon c", "lua chon 3"
        ));
        addOption(options, row.value(
                "optionD", "option d", "choiceD", "choice d", "answerD", "answer d",
                "dap an d", "cau tra loi d", "cau tra loi 4", "lua chon d", "lua chon 4"
        ));
        addCombinedOptions(options, row.value(
                "options", "answer options", "choices", "answers",
                "cau tra loi", "cac cau tra loi", "cac dap an", "lua chon", "cac lua chon"
        ));
        if (options.size() < 2) {
            throw new AppException(ErrorCode.IMPORT_ROW_INVALID, "Row " + row.rowNumber() + " must contain at least 2 answer options.");
        }
        question.set("options", options);

        question.put("correctOption", required(row,
                "correctOption", "correct option", "correct answer", "correct", "answer",
                "dap an dung", "dap an chinh xac", "cau tra loi dung"
        ));
        putIfPresent(question, "explanation", row.value(
                "explanation", "detailed explanation", "detail explanation", "answer explanation",
                "giai thich", "giai thich chi tiet", "giai thich dap an", "loi giai"
        ));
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

    private void addOption(ArrayNode options, String value) {
        if (value != null && !value.isBlank()) {
            options.add(value.trim());
        }
    }

    private void addCombinedOptions(ArrayNode options, String value) {
        if (value == null || value.isBlank()) {
            return;
        }

        String[] parts = value.split("\\r?\\n|\\||;|,");
        for (String part : parts) {
            addOption(options, part);
        }
    }

    private String defaultText(String value, String defaultValue) {
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
