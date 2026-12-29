package com.example.library.application.dto.view;

import lombok.Data;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationView {

    private Long id;
    private String type;
    private String title;
    private String content;
    private Long refId;
    private boolean read;
    private Instant createdAt;
}
