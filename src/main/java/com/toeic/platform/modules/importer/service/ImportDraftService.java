package com.toeic.platform.modules.importer.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.toeic.platform.common.enumeration.ErrorCode;
import com.toeic.platform.common.exception.AppException;
import com.toeic.platform.modules.importer.dto.response.ImportDraftResponse;
import com.toeic.platform.modules.importer.entity.ImportDraft;
import com.toeic.platform.modules.importer.enumeration.ImportDraftStatus;
import com.toeic.platform.modules.importer.repository.ImportDraftRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ImportDraftService {

    private final ImportDraftRepository importDraftRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public ImportDraftResponse createDraft(String importType, String targetType, String targetId, String title, JsonNode data) {
        ImportDraft draft = new ImportDraft();
        draft.setDraftId(UUID.randomUUID().toString());
        draft.setImportType(importType);
        draft.setTargetType(targetType);
        draft.setTargetId(targetId);
        draft.setTitle(title);
        draft.setPayloadJson(writeJson(data));
        draft.setStatus(ImportDraftStatus.DRAFT);

        return toResponse(importDraftRepository.save(draft));
    }

    @Transactional(readOnly = true)
    public ImportDraft getDraft(String draftId) {
        return importDraftRepository.findByDraftIdAndStatus(draftId, ImportDraftStatus.DRAFT)
                .orElseThrow(() -> new AppException(ErrorCode.INVALID_TOKEN, "Import draft is invalid, saved, cancelled, or expired."));
    }

    @Transactional(readOnly = true)
    public ImportDraftResponse getDraftResponse(String draftId) {
        return toResponse(getDraft(draftId));
    }

    @Transactional
    public void markSaved(String draftId) {
        ImportDraft draft = getDraft(draftId);
        draft.setStatus(ImportDraftStatus.SAVED);
        importDraftRepository.save(draft);
    }

    @Transactional
    public ImportDraftResponse cancelDraft(String draftId) {
        ImportDraft draft = getDraft(draftId);
        draft.setStatus(ImportDraftStatus.CANCELLED);
        return toResponse(importDraftRepository.save(draft));
    }

    public ImportDraftResponse toResponse(ImportDraft draft) {
        return ImportDraftResponse.builder()
                .draftId(draft.getDraftId())
                .importType(draft.getImportType())
                .targetType(draft.getTargetType())
                .targetId(draft.getTargetId())
                .title(draft.getTitle())
                .data(readJson(draft.getPayloadJson()))
                .status(draft.getStatus())
                .build();
    }

    public JsonNode readPayload(ImportDraft draft) {
        return readJson(draft.getPayloadJson());
    }

    private String writeJson(JsonNode data) {
        try {
            return objectMapper.writeValueAsString(data);
        } catch (JsonProcessingException e) {
            throw new AppException(ErrorCode.FILE_IMPORT_ERROR);
        }
    }

    private JsonNode readJson(String payloadJson) {
        try {
            return objectMapper.readTree(payloadJson);
        } catch (JsonProcessingException e) {
            throw new AppException(ErrorCode.FILE_IMPORT_ERROR);
        }
    }
}
