package com.example.library.mq;

import com.example.library.entity.NotificationType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LibraryEvent {

    private NotificationType type;
    private String title;
    private String content;
    private Long refId;
    private Instant occurredAt;
}
