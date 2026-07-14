package com.toeic.platform.modules.importer.dto.response;

import com.fasterxml.jackson.databind.JsonNode;
import com.toeic.platform.modules.importer.enumeration.ImportDraftStatus;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ImportDraftResponse {
    private String draftId;
    private String importType;
    private String targetType;
    private String targetId;
    private String title;
    private JsonNode data;
    private ImportDraftStatus status;
}
