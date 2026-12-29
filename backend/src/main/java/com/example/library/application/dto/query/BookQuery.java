package com.example.library.application.dto.query;

public record BookQuery(String keyword, Long categoryId, boolean onlyAvailable, int page, int size) {
}
