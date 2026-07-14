package com.toeic.platform.modules.course.repository;

import com.toeic.platform.modules.course.entity.Course;
import com.toeic.platform.modules.course.enumeration.CourseContentType;
import com.toeic.platform.modules.course.enumeration.CourseStatus;
import com.toeic.platform.modules.teacher.entity.Teacher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CourseRepository extends JpaRepository<Course, Integer>, JpaSpecificationExecutor<Course> {

    // @Query("SELECT c FROM Course c LEFT JOIN FETCH c.sections s WHERE c.courseId = :courseId AND c.status != 'DELETED'")
    // Optional<Course> findCourseDetailById(@Param("courseId") Integer courseId);

    // Truy vấn phân trang danh sách khóa học (Tránh JOIN FETCH trực tiếp ở đây vì gây lỗi Page trong bộ nhớ memory)
    @Query("SELECT c FROM Course c WHERE c.status = :status")
    Page<Course> findAllByStatus(@Param("status") CourseStatus status, Pageable pageable);

    @Query("""
            SELECT c FROM Course c
            WHERE c.status = :status
              AND (:contentType IS NULL OR c.contentType = :contentType)
              AND (:toeicBand IS NULL OR LOWER(c.toeicBand) LIKE LOWER(CONCAT('%', :toeicBand, '%')))
              AND (:searchQuery IS NULL OR LOWER(c.title) LIKE LOWER(CONCAT('%', :searchQuery, '%'))
                   OR LOWER(c.description) LIKE LOWER(CONCAT('%', :searchQuery, '%')))
            """)
    Page<Course> searchPublicCourses(
            @Param("status") CourseStatus status,
            @Param("contentType") CourseContentType contentType,
            @Param("toeicBand") String toeicBand,
            @Param("searchQuery") String searchQuery,
            Pageable pageable
    );

    Page<Course> findByTeacher(Teacher teacher, Pageable pageable);
}

