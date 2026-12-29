package com.example.library.dto;

import java.util.List;

public record PageResponse<T>(
        List<T> content,
        long totalElements,
        int totalPages,
        int page,
        int size
) {
    public static <T> PageResponse<T> of(List<T> content, long totalElements, int totalPages, int page, int size) {
        return new PageResponse<>(content, totalElements, totalPages, page, size);
    }
}
