package com.example.library.application.dto.view;

import lombok.Data;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoryView {

    private Long id;
    private String name;
    private String description;
    private long bookCount;
    private Instant createdAt;

    public static CategoryView of(com.example.library.domain.model.Category c, long bookCount) {
        return new CategoryView(c.getId(), c.getName(), c.getDescription(), bookCount, c.getCreatedAt());
    }
}
