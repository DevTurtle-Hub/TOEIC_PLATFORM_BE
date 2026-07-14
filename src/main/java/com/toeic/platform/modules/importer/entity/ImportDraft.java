package com.toeic.platform.modules.importer.entity;

import com.toeic.platform.common.entity.BaseEntity;
import com.toeic.platform.modules.importer.enumeration.ImportDraftStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "import_drafts")
@Getter
@Setter
@NoArgsConstructor
public class ImportDraft extends BaseEntity {

    @Id
    @Column(name = "draft_id", nullable = false, length = 36)
    private String draftId;

    @Column(name = "import_type", nullable = false, length = 50)
    private String importType;

    @Column(name = "target_type", nullable = false, length = 50)
    private String targetType;

    @Column(name = "target_id", nullable = false, length = 100)
    private String targetId;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(name = "payload_json", nullable = false, columnDefinition = "TEXT")
    private String payloadJson;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ImportDraftStatus status = ImportDraftStatus.DRAFT;
}
