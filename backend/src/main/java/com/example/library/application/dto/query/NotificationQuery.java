package com.example.library.application.dto.query;

public record NotificationQuery(boolean onlyUnread, int page, int size) {
}
