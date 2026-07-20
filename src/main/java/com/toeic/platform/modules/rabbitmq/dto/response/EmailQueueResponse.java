package com.toeic.platform.modules.rabbitmq.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmailQueueResponse {

    private String queueName;
    private String routingKey;
    private Instant queuedAt;
}
