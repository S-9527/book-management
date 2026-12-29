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
}
