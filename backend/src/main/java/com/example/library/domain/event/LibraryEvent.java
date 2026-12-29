package com.example.library.domain.event;

import com.example.library.domain.model.NotificationType;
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
