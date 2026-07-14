package com.toeic.platform.modules.course.dto.request;

import com.toeic.platform.modules.course.enumeration.CourseContentType;
import com.toeic.platform.modules.course.enumeration.CourseTag;
import com.toeic.platform.modules.course.enumeration.CourseType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@Setter
public class CourseUpsertRequest {
    @NotBlank
    private String title;
    private String description;
    private String imageUrl;
    private String promotionalVideoUrl;
    private String requirements = "[]";
    @NotNull
    private CourseType courseType;
    @NotNull
    private CourseContentType contentType;
    @NotBlank
    private String toeicBand;
    private String topic;
    private Integer durationHours = 0;
    private BigDecimal price = BigDecimal.ZERO;
    private BigDecimal originalPrice;
    private boolean hot;
    private Set<CourseTag> tags = new LinkedHashSet<>();
    private String status = "active";
    private CourseScheduleRequest schedule;
}
