package com.example.library.domain.repository;

import com.example.library.domain.model.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository {

    Optional<Category> findById(Long id);

    List<Category> findAllOrderById();

    boolean existsByName(String name);

    boolean existsByNameExcludingId(String name, Long id);

    Category save(Category category);

    Category update(Category category);

    void deleteById(Long id);

    List<CategoryCount> countBooksByCategory();

    record CategoryCount(String name, long count) {
    }
}
