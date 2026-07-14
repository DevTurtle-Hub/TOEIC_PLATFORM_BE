package com.toeic.platform.modules.course.dto.response;

import com.toeic.platform.modules.course.enumeration.CourseShift;
import com.toeic.platform.modules.course.enumeration.DeliveryMode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseScheduleResponse {
    private DeliveryMode deliveryMode;
    private CourseShift shift;
    private List<String> weekdays;
    private LocalTime startTime;
    private LocalTime endTime;
    private String location;
    private String meetingUrl;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer maxStudents;
}
