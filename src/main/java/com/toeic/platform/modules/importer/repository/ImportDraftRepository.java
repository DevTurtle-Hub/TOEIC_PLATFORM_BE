package com.toeic.platform.modules.importer.repository;

import com.toeic.platform.modules.importer.entity.ImportDraft;
import com.toeic.platform.modules.importer.enumeration.ImportDraftStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ImportDraftRepository extends JpaRepository<ImportDraft, String> {
    Optional<ImportDraft> findByDraftIdAndStatus(String draftId, ImportDraftStatus status);
}
