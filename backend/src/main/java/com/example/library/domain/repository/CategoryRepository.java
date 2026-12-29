package com.example.library.domain.repository;

import com.example.library.domain.model.Category;

import java.util.Optional;

/**
 * 分类聚合仓储。
 */
public interface CategoryRepository {

    Optional<Category> findById(Long id);

    Category save(Category category);

    void deleteById(Long id);
}
