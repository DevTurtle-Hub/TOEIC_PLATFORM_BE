package com.toeic.platform.modules.course.service.impl;

import com.toeic.platform.common.dto.response.PageResponse;
import com.toeic.platform.common.enumeration.ErrorCode;
import com.toeic.platform.common.exception.AppException;
import com.toeic.platform.common.utils.SecurityUtil;
import com.toeic.platform.modules.auth.entity.User;
import com.toeic.platform.modules.course.dto.request.CourseScheduleRequest;
import com.toeic.platform.modules.course.dto.request.CourseUpsertRequest;
import com.toeic.platform.modules.course.dto.response.CourseResponse;
import com.toeic.platform.modules.course.entity.Course;
import com.toeic.platform.modules.course.entity.CourseEnrollment;
import com.toeic.platform.modules.course.entity.CourseSchedule;
import com.toeic.platform.modules.course.enumeration.CourseContentType;
import com.toeic.platform.modules.course.enumeration.CourseStatus;
import com.toeic.platform.modules.course.enumeration.CourseType;
import com.toeic.platform.modules.course.mapper.CourseMapper;
import com.toeic.platform.modules.course.repository.CourseEnrollmentRepository;
import com.toeic.platform.modules.course.repository.CourseRepository;
import com.toeic.platform.modules.course.service.CourseAccessPolicy;
import com.toeic.platform.modules.course.service.CourseLookupService;
import com.toeic.platform.modules.notification.dto.request.NotificationCreateRequest;
import com.toeic.platform.modules.notification.enumeration.NotificationType;
import com.toeic.platform.modules.notification.service.NotificationService;
import com.toeic.platform.modules.rabbitmq.dto.request.CourseEventRequest;
import com.toeic.platform.modules.rabbitmq.enumeration.CourseEventType;
import com.toeic.platform.modules.rabbitmq.producer.CourseEventProducer;
import com.toeic.platform.modules.teacher.entity.Teacher;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Slf4j
public class CourseManagementService {

    private final CourseRepository courseRepository;
    private final CourseEnrollmentRepository courseEnrollmentRepository;
    private final CourseMapper courseMapper;
    private final CourseLookupService lookupService;
    private final CourseAccessPolicy accessPolicy;
    private final CourseEventProducer courseEventProducer;
    private final NotificationService notificationService;

    @Transactional(readOnly = true)
    public PageResponse<CourseResponse> getPublicCourses(
            int page,
            int size,
            CourseContentType contentType,
            String toeicBand,
            String searchQuery
    ) {
        Page<Course> coursePage = courseRepository.findAll(
                publicCourseSpec(contentType, normalizeFilter(toeicBand), normalizeFilter(searchQuery)),
                createPageable(page, size)
        );
        return toPageResponse(coursePage);
    }

    @Transactional(readOnly = true)
    public CourseResponse getCourseDetail(Integer courseId) {
        Course course = lookupService.getCourse(courseId);
        accessPolicy.validateCourseDetailAccess(course);
        return courseMapper.toResponse(course);
    }

    @Transactional(readOnly = true)
    public PageResponse<CourseResponse> getTeacherCourses(int page, int size) {
        Teacher teacher = accessPolicy.getCurrentTeacherForCourseWrite();
        Page<Course> coursePage = courseRepository.findByTeacher(teacher, createPageable(page, size));
        return toPageResponse(coursePage);
    }

    @Transactional
    public CourseResponse createCourse(CourseUpsertRequest request) {
        validateCoursePrice(request);

        Course course = new Course();
        course.setTeacher(accessPolicy.getCurrentTeacherForCourseWrite());
        applyCourseRequest(course, request);

        Course savedCourse = courseRepository.save(course);
        publishCourseEvent(savedCourse, CourseEventType.COURSE_CREATED);
        notifyTeacherCourseChanged(savedCourse, NotificationType.COURSE_CREATED,
                "Đã tạo khóa học",
                "Bạn vừa tạo khóa học: " + savedCourse.getTitle() + ".");
        if (savedCourse.getStatus() == CourseStatus.ACTIVE) {
            publishCourseEvent(savedCourse, CourseEventType.COURSE_APPROVED);
        }
        return courseMapper.toResponse(savedCourse);
    }

    @Transactional
    public CourseResponse updateCourse(Integer courseId, CourseUpsertRequest request) {
        validateCoursePrice(request);

        Course course = lookupService.getCourse(courseId);
        accessPolicy.validateTeacherOwnership(course);
        CourseStatus previousStatus = course.getStatus();
        applyCourseRequest(course, request);

        Course savedCourse = courseRepository.save(course);
        publishCourseEvent(savedCourse, CourseEventType.COURSE_UPDATED);
        notifyTeacherCourseChanged(savedCourse, NotificationType.COURSE_UPDATED,
                "Đã cập nhật khóa học",
                "Bạn vừa cập nhật khóa học: " + savedCourse.getTitle() + ".");
        if (previousStatus != CourseStatus.ACTIVE && savedCourse.getStatus() == CourseStatus.ACTIVE) {
            publishCourseEvent(savedCourse, CourseEventType.COURSE_APPROVED);
        }
        return courseMapper.toResponse(savedCourse);
    }

    @Transactional
    public void deleteCourse(Integer courseId) {
        Course course = lookupService.getCourse(courseId);
        accessPolicy.validateTeacherOwnership(course);
        publishCourseEvent(course, CourseEventType.COURSE_DELETED);
        notifyTeacherCourseChanged(course, NotificationType.COURSE_DELETED,
                "Đã xóa khóa học",
                "Bạn vừa xóa khóa học: " + course.getTitle() + ".");
        courseRepository.delete(course);
    }

    @Transactional(readOnly = true)
    public PageResponse<CourseResponse> getMyCourses(int page, int size) {
        User user = SecurityUtil.getCurrentUserEntity();
        List<CourseResponse> courses = courseEnrollmentRepository.findByUser(user)
                .stream()
                .map(CourseEnrollment::getCourse)
                .map(courseMapper::toResponse)
                .toList();

        int pageSize = Math.max(size, 1);
        int currentPage = Math.max(page, 0);
        int fromIndex = Math.min(currentPage * pageSize, courses.size());
        int toIndex = Math.min(fromIndex + pageSize, courses.size());

        return PageResponse.<CourseResponse>builder()
                .currentPage(currentPage)
                .pageSize(pageSize)
                .totalElements(courses.size())
                .totalPages((int) Math.ceil((double) courses.size() / pageSize))
                .data(courses.subList(fromIndex, toIndex))
                .build();
    }

    private void applyCourseRequest(Course course, CourseUpsertRequest request) {
        course.setTitle(request.getTitle());
        course.setDescription(request.getDescription());
        course.setImageUrl(request.getImageUrl());
        course.setPromotionalVideoUrl(request.getPromotionalVideoUrl());
        course.setRequirements(defaultText(request.getRequirements(), "[]"));
        course.setCourseType(request.getCourseType());
        course.setContentType(request.getContentType());
        course.setToeicBand(request.getToeicBand());
        course.setTopic(request.getTopic());
        course.setDurationHours(defaultNumber(request.getDurationHours(), 0));
        course.setPrice(defaultMoney(request.getPrice()));
        course.setOriginalPrice(request.getOriginalPrice());
        course.setHot(request.isHot());
        course.getTags().clear();
        if (request.getTags() != null) {
            course.getTags().addAll(request.getTags());
        }
        course.setStatus(parseStatus(request.getStatus()));
        applySchedule(course, request.getSchedule());
    }

    private void applySchedule(Course course, CourseScheduleRequest request) {
        if (request == null) {
            course.setSchedule(null);
            return;
        }

        CourseSchedule schedule = course.getSchedule();
        if (schedule == null) {
            schedule = new CourseSchedule();
            schedule.setCourse(course);
            course.setSchedule(schedule);
        }

        schedule.setDeliveryMode(request.getDeliveryMode());
        schedule.setShift(request.getShift());
        schedule.getWeekdays().clear();
        if (request.getWeekdays() != null) {
            schedule.getWeekdays().addAll(request.getWeekdays());
        }
        schedule.setStartTime(request.getStartTime());
        schedule.setEndTime(request.getEndTime());
        schedule.setLocation(request.getLocation());
        schedule.setMeetingUrl(request.getMeetingUrl());
        schedule.setStartDate(request.getStartDate());
        schedule.setEndDate(request.getEndDate());
        schedule.setMaxStudents(request.getMaxStudents());
    }

    private PageResponse<CourseResponse> toPageResponse(Page<Course> coursePage) {
        return PageResponse.<CourseResponse>builder()
                .currentPage(coursePage.getNumber())
                .pageSize(coursePage.getSize())
                .totalElements(coursePage.getTotalElements())
                .totalPages(coursePage.getTotalPages())
                .data(coursePage.map(courseMapper::toResponse).getContent())
                .build();
    }

    private Pageable createPageable(int page, int size) {
        return PageRequest.of(
                Math.max(page, 0),
                Math.max(size, 1),
                Sort.by(Sort.Direction.DESC, "createdAt")
        );
    }

    private Specification<Course> publicCourseSpec(
            CourseContentType contentType,
            String toeicBand,
            String searchQuery
    ) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.equal(root.get("status"), CourseStatus.ACTIVE));

            if (contentType != null) {
                predicates.add(criteriaBuilder.equal(root.get("contentType"), contentType));
            }

            if (toeicBand != null) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("toeicBand")),
                        "%" + toeicBand.toLowerCase(Locale.ROOT) + "%"
                ));
            }

            if (searchQuery != null) {
                String keyword = "%" + searchQuery.toLowerCase(Locale.ROOT) + "%";
                predicates.add(criteriaBuilder.or(
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("title")), keyword),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("description")), keyword)
                ));
            }

            return criteriaBuilder.and(predicates.toArray(Predicate[]::new));
        };
    }

    private void validateCoursePrice(CourseUpsertRequest request) {
        if (request.getCourseType() == CourseType.PAID_SCHEDULED
                && defaultMoney(request.getPrice()).compareTo(BigDecimal.ZERO) <= 0) {
            throw new AppException(ErrorCode.COURSE_PRICE_INVALID);
        }
    }

    private CourseStatus parseStatus(String status) {
        if (status == null || status.isBlank()) {
            return CourseStatus.ACTIVE;
        }

        String normalized = status.trim()
                .replace("-", "_")
                .toUpperCase(Locale.ROOT);
        return switch (normalized) {
            case "DRAFT", "PRIVATE" -> CourseStatus.DRAFT;
            case "PENDING", "PENDING_REVIEW", "COMPLETE", "COMPLETED", "SUBMIT", "SUBMITTED" -> CourseStatus.PENDING_REVIEW;
            case "ACTIVE", "PUBLISHED", "PUBLIC" -> CourseStatus.ACTIVE;
            default -> CourseStatus.ACTIVE;
        };
    }

    private String normalizeFilter(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private String defaultText(String value, String defaultValue) {
        return value == null || value.isBlank() ? defaultValue : value;
    }

    private Integer defaultNumber(Integer value, Integer defaultValue) {
        return value == null ? defaultValue : value;
    }

    private BigDecimal defaultMoney(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private void publishCourseEvent(Course course, CourseEventType type) {
        Teacher teacher = course.getTeacher();
        User teacherUser = teacher == null ? null : teacher.getUser();

        courseEventProducer.publishAfterCommit(CourseEventRequest.builder()
                .type(type)
                .courseId(course.getCourseId())
                .courseTitle(course.getTitle())
                .price(course.getPrice())
                .teacherName(teacherUser == null ? null : teacherUser.getFullName())
                .teacherEmail(teacherUser == null ? null : teacherUser.getEmail())
                .build());
    }

    private void notifyTeacherCourseChanged(
            Course course,
            NotificationType type,
            String title,
            String message
    ) {
        Teacher teacher = course.getTeacher();
        User teacherUser = teacher == null ? null : teacher.getUser();
        if (teacherUser == null) {
            log.warn("Skip course notification because teacher user is missing courseId={} teacherId={}",
                    course.getCourseId(), teacher == null ? null : teacher.getTeacherId());
            return;
        }

        log.info("Scheduling course notification recipientUserId={} courseId={} type={}",
                teacherUser.getUserId(), course.getCourseId(), type);
        notificationService.notifyUser(teacherUser.getUserId(), NotificationCreateRequest.builder()
                .type(type)
                .title(title)
                .message(message)
                .linkUrl(type == NotificationType.COURSE_DELETED
                        ? "/teacher/courses"
                        : "/teacher/courses/" + course.getCourseId())
                .courseId(course.getCourseId())
                .actorUserId(teacherUser.getUserId())
                .actorName(teacherUser.getFullName())
                .build());
    }
}
