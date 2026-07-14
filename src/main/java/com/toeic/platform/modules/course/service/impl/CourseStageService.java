package com.toeic.platform.modules.course.service.impl;

import com.toeic.platform.modules.course.dto.request.StageUpsertRequest;
import com.toeic.platform.modules.course.dto.response.StageResponse;
import com.toeic.platform.modules.course.entity.Course;
import com.toeic.platform.modules.course.entity.CourseStage;
import com.toeic.platform.modules.course.mapper.CourseMapper;
import com.toeic.platform.modules.course.repository.CourseStageRepository;
import com.toeic.platform.modules.course.service.CourseAccessPolicy;
import com.toeic.platform.modules.course.service.CourseLookupService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CourseStageService {

    private final CourseStageRepository courseStageRepository;
    private final CourseMapper courseMapper;
    private final CourseLookupService lookupService;
    private final CourseAccessPolicy accessPolicy;

    @Transactional
    public StageResponse upsertStage(Integer courseId, StageUpsertRequest request) {
        Course course = lookupService.getCourse(courseId);
        accessPolicy.validateTeacherOwnership(course);

        CourseStage stage = lookupService.findStageForUpsert(course, request.getId())
                .orElseGet(CourseStage::new);

        if (stage.getStageId() == null) {
            stage.setCourse(course);
            stage.setExternalId(lookupService.generateExternalId("stage"));
            course.getStages().add(stage);
        }

        stage.setTitle(request.getTitle());
        stage.setDescription(request.getDescription());
        stage.setOrderIndex(defaultNumber(request.getOrderIndex(), course.getStages().size() + 1));

        return courseMapper.toStageResponse(courseStageRepository.save(stage));
    }

    @Transactional
    public void deleteStage(String stageId) {
        CourseStage stage = lookupService.getStage(stageId);
        accessPolicy.validateTeacherOwnership(stage.getCourse());
        stage.getCourse().getStages().remove(stage);
        courseStageRepository.delete(stage);
    }

    private Integer defaultNumber(Integer value, Integer defaultValue) {
        return value == null ? defaultValue : value;
    }
}
