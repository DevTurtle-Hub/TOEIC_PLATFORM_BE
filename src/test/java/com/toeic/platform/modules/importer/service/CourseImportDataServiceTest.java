package com.toeic.platform.modules.importer.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.toeic.platform.common.exception.AppException;
import com.toeic.platform.modules.importer.dto.ImportedRow;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CourseImportDataServiceTest {

    private final CourseImportDataService service = new CourseImportDataService(
            new ObjectMapper(),
            new QuestionImportDataService()
    );

    @Test
    void buildVocabularyDataDetectsBilingualHeaders() {
        JsonNode data = service.buildVocabularyData(List.of(row(Map.of(
                "STT", "1",
                "Từ vựng (Word)", "Accomplish",
                "Phát âm (IPA)", "/əˈkʌm.plɪʃ/",
                "Ý nghĩa (Meaning)", "Hoàn thành, đạt được",
                "Ví dụ tiếng Anh (Example)", "She accomplished everything she set out to do.",
                "Dịch nghĩa ví dụ (Translation)", "Cô ấy đã hoàn thành mọi thứ mà cô ấy đã định ra."
        ))));

        JsonNode item = data.get(0);
        assertEquals("Accomplish", item.path("word").asText());
        assertEquals("/əˈkʌm.plɪʃ/", item.path("phonetic").asText());
        assertEquals("Hoàn thành, đạt được", item.path("meaning").asText());
        assertEquals("She accomplished everything she set out to do.", item.path("example").asText());
        assertEquals("Cô ấy đã hoàn thành mọi thứ mà cô ấy đã định ra.", item.path("exampleMeaning").asText());
    }

    @Test
    void buildVocabularyDataDoesNotTreatExampleTranslationAsWordMeaning() {
        ImportedRow row = row(Map.of(
                "Từ vựng (Word)", "Accomplish",
                "Dịch nghĩa ví dụ (Translation)", "Cô ấy đã hoàn thành mọi thứ mà cô ấy đã định ra."
        ));

        assertThrows(AppException.class, () -> service.buildVocabularyData(List.of(row)));
    }

    @Test
    void buildReadingDataDetectsVietnameseQuestionHeaders() {
        JsonNode data = service.buildReadingData(List.of(row(Map.of(
                "STT", "1",
                "Nội Dung Câu Hỏi", "Hành tinh nào trong Hệ Mặt Trời được mệnh danh là 'Hành tinh đỏ'?",
                "Lựa Chọn A", "Sao Kim",
                "Lựa Chọn B", "Sao Hỏa",
                "Lựa Chọn C", "Sao Mộc",
                "Lựa Chọn D", "Sao Thổ",
                "Đáp Án Đúng", "B",
                "Giải Thích Chi Tiết", "Sao Hỏa được gọi là Hành tinh đỏ do bề mặt chứa nhiều sắt oxit."
        ))), "Mars is called the red planet.", null);

        JsonNode question = data.get(0).path("questions").get(0);
        assertEquals("1", question.path("id").asText());
        assertEquals("Hành tinh nào trong Hệ Mặt Trời được mệnh danh là 'Hành tinh đỏ'?", question.path("question").asText());
        assertEquals("Sao Kim", question.path("options").get(0).asText());
        assertEquals("Sao Hỏa", question.path("options").get(1).asText());
        assertEquals("Sao Mộc", question.path("options").get(2).asText());
        assertEquals("Sao Thổ", question.path("options").get(3).asText());
        assertEquals("B", question.path("correctOption").asText());
        assertEquals("Sao Hỏa được gọi là Hành tinh đỏ do bề mặt chứa nhiều sắt oxit.", question.path("explanation").asText());
    }

    @Test
    void buildReadingDataAllowsQuestionOnlyDrafts() {
        JsonNode data = service.buildReadingData(List.of(row(Map.of(
                "STT", "1",
                "Question", "Choose the correct answer.",
                "Option A", "A",
                "Option B", "B",
                "Correct Answer", "A"
        ))), null, null);

        JsonNode item = data.get(0);
        assertEquals("QUESTION_SET", item.path("itemType").asText());
        assertTrue(item.path("passageText").isMissingNode());
        assertTrue(item.path("imageUrl").isMissingNode());
        assertEquals(1, item.path("questions").size());
        assertEquals("Choose the correct answer.", item.path("questions").get(0).path("question").asText());
    }

    private ImportedRow row(Map<String, String> rawValues) {
        Map<String, String> normalizedValues = new LinkedHashMap<>();
        rawValues.forEach((key, value) -> normalizedValues.put(ImportedRow.normalizeKey(key), value));
        return new ImportedRow(2, normalizedValues);
    }
}
