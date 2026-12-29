package com.example.library.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Notification {

    private Long id;
    private NotificationType type;
    private String title;
    private String content;
    private Long refId;
    private Boolean isRead;
    private Instant createdAt;
}
