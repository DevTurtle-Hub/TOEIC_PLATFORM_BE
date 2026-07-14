package com.toeic.platform.modules.course.service.impl;

import com.toeic.platform.modules.course.dto.request.LearningModuleUpsertRequest;
import com.toeic.platform.modules.course.dto.response.LearningModuleResponse;
import com.toeic.platform.modules.course.entity.CourseStage;
import com.toeic.platform.modules.course.entity.LearningModule;
import com.toeic.platform.modules.course.mapper.CourseMapper;
import com.toeic.platform.modules.course.repository.LearningModuleRepository;
import com.toeic.platform.modules.course.service.CourseAccessPolicy;
import com.toeic.platform.modules.course.service.CourseLookupService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CourseLearningModuleService {

    private final LearningModuleRepository learningModuleRepository;
    private final CourseMapper courseMapper;
    private final CourseLookupService lookupService;
    private final CourseAccessPolicy accessPolicy;

    @Transactional
    public LearningModuleResponse upsertModule(String stageId, LearningModuleUpsertRequest request) {
        CourseStage stage = lookupService.getStage(stageId);
        accessPolicy.validateTeacherOwnership(stage.getCourse());

        LearningModule module = lookupService.findModuleForUpsert(stage, request.getId())
                .orElseGet(LearningModule::new);

        if (module.getModuleId() == null) {
            module.setStage(stage);
            module.setExternalId(lookupService.generateExternalId("module"));
            stage.getModules().add(module);
        }

        module.setTitle(request.getTitle());
        module.setDescription(request.getDescription());
        module.setOrderIndex(defaultNumber(request.getOrderIndex(), stage.getModules().size() + 1));
        module.setLocked(request.isLocked());

        return courseMapper.toLearningModuleResponse(learningModuleRepository.save(module));
    }

    @Transactional
    public void deleteModule(String moduleId) {
        LearningModule module = lookupService.getModule(moduleId);
        accessPolicy.validateTeacherOwnership(module.getStage().getCourse());
        module.getStage().getModules().remove(module);
        learningModuleRepository.delete(module);
    }

    private Integer defaultNumber(Integer value, Integer defaultValue) {
        return value == null ? defaultValue : value;
    }
}
