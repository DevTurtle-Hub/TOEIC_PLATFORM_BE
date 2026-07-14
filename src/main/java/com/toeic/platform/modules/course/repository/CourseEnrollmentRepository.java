package com.toeic.platform.modules.course.repository;

import com.toeic.platform.modules.auth.entity.User;
import com.toeic.platform.modules.course.entity.Course;
import com.toeic.platform.modules.course.entity.CourseEnrollment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseEnrollmentRepository extends JpaRepository<CourseEnrollment, Integer> {
    Optional<CourseEnrollment> findByCourseAndUser(Course course, User user);

    List<CourseEnrollment> findByUser(User user);

    Page<CourseEnrollment> findByCourse(Course course, Pageable pageable);

    long countByCourse(Course course);
}
