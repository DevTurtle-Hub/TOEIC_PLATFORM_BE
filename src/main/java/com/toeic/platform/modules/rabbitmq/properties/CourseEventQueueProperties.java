package com.toeic.platform.modules.rabbitmq.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.rabbitmq.course-event")
public class CourseEventQueueProperties {

    private String queueName = "course_event_queue";
    private String exchangeName = "course_event_exchange";
    private String routingKey = "course.event";
    private String deadLetterQueueName = "course_event_queue.dlq";
    private String deadLetterExchangeName = "course_event_dlx";
    private String deadLetterRoutingKey = "course.event.failed";
    private boolean consumerEnabled = true;
}
