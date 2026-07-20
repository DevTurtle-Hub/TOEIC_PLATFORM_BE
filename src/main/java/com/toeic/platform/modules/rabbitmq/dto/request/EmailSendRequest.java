package com.toeic.platform.modules.rabbitmq.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
public class EmailSendRequest {

    @NotBlank(message = "Sender email is required.")
    @Email(message = "Sender email is invalid.")
    private String senderEmail;

    @NotBlank(message = "Receiver email is required.")
    @Email(message = "Receiver email is invalid.")
    private String receiverEmail;

    @NotBlank(message = "Email subject is required.")
    @Size(max = 255, message = "Email subject must not exceed 255 characters.")
    private String subject;

    @NotBlank(message = "Email body is required.")
    @Size(max = 10000, message = "Email body must not exceed 10000 characters.")
    private String body;

    @NotNull(message = "Email timestamp is required.")
    private Instant timestamp;
}
