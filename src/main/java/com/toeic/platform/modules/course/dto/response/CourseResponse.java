package com.toeic.platform.modules.course.dto.response;

import com.toeic.platform.modules.course.enumeration.CourseContentType;
import com.toeic.platform.modules.course.enumeration.CourseStatus;
import com.toeic.platform.modules.course.enumeration.CourseTag;
import com.toeic.platform.modules.course.enumeration.CourseType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseResponse {
    private Integer id;
    private String title;
    private String description;
    private String imageUrl;
    private String promotionalVideoUrl;
    private String requirements;
    private CourseType courseType;
    private CourseContentType contentType;
    private String toeicBand;
    private String topic;
    private Integer durationHours;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private boolean hot;
    private Set<CourseTag> tags;
    private String status;
    private CourseStatus rawStatus;
    private String teacher;
    private TeacherProfileResponse teacherProfile;
    private List<EnrolledStudentResponse> enrolledStudents;
    private BigDecimal rating;
    private Integer studentsCount;
    private List<StageResponse> stages;
    private CourseScheduleResponse schedule;
}
