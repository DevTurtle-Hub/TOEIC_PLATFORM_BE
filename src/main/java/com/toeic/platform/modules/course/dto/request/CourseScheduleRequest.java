package com.toeic.platform.modules.course.dto.request;

import com.toeic.platform.modules.course.enumeration.CourseShift;
import com.toeic.platform.modules.course.enumeration.DeliveryMode;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class CourseScheduleRequest {
    @NotNull
    private DeliveryMode deliveryMode;
    @NotNull
    private CourseShift shift;
    private List<String> weekdays = new ArrayList<>();
    @NotNull
    private LocalTime startTime;
    @NotNull
    private LocalTime endTime;
    private String location;
    private String meetingUrl;
    @NotNull
    private LocalDate startDate;
    @NotNull
    private LocalDate endDate;
    @NotNull
    private Integer maxStudents;
}
