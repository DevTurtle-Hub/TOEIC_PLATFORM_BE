package com.toeic.platform.modules.course.service;

import com.toeic.platform.common.enumeration.ErrorCode;
import com.toeic.platform.common.exception.AppException;
import com.toeic.platform.common.security.CustomUserDetails;
import com.toeic.platform.common.utils.SecurityUtil;
import com.toeic.platform.modules.auth.entity.User;
import com.toeic.platform.modules.auth.enumeration.UserRole;
import com.toeic.platform.modules.course.entity.Course;
import com.toeic.platform.modules.course.enumeration.CourseStatus;
import com.toeic.platform.modules.teacher.entity.Teacher;
import com.toeic.platform.modules.teacher.repository.TeacherRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CourseAccessPolicy {

    private final TeacherRepository teacherRepository;

    public Teacher getCurrentTeacherForCourseWrite() {
        CustomUserDetails currentUser = SecurityUtil.getCurrentUserDetails()
                .orElseThrow(() -> new AppException(ErrorCode.UNAUTHENTICATED));

        if (currentUser.getUser().getRole() != UserRole.TEACHER) {
            throw new AppException(ErrorCode.UNAUTHORIZED, "Only teachers can manage courses.");
        }

        return teacherRepository.findByUserId(currentUser.getUserId())
                .orElseThrow(() -> new AppException(ErrorCode.UNAUTHORIZED, "Teacher profile is required before managing courses."));
    }

    public void validateTeacherOwnership(Course course) {
        CustomUserDetails currentUser = SecurityUtil.getCurrentUserDetails()
                .orElseThrow(() -> new AppException(ErrorCode.UNAUTHENTICATED));

        if (currentUser.getUser().getRole() != UserRole.TEACHER) {
            throw new AppException(ErrorCode.UNAUTHORIZED, "Only teachers can manage courses.");
        }

        Teacher teacher = course.getTeacher();
        User owner = teacher == null ? null : teacher.getUser();
        if (owner == null || !owner.getUserId().equals(currentUser.getUserId())) {
            throw new AppException(ErrorCode.UNAUTHORIZED, "You can only manage your own courses.");
        }
    }

    public void validateCourseDetailAccess(Course course) {
        if (course.getStatus() == CourseStatus.ACTIVE) {
            return;
        }

        CustomUserDetails currentUser = SecurityUtil.getCurrentUserDetails()
                .orElseThrow(() -> new AppException(ErrorCode.COURSE_NOT_FOUND));
        Teacher teacher = course.getTeacher();
        User owner = teacher == null ? null : teacher.getUser();
        if (currentUser.getUser().getRole() != UserRole.TEACHER
                || owner == null
                || !owner.getUserId().equals(currentUser.getUserId())) {
            throw new AppException(ErrorCode.COURSE_NOT_FOUND);
        }
    }
}
