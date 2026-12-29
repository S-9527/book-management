package com.example.library.application.port.query;

import com.example.library.application.dto.view.CategoryView;

import java.util.List;

/**
 * 读侧端口：分类列表及其图书数量。
 */
public interface CategoryQueryPort {

    List<CategoryView> findAllWithBookCount();

    CategoryView findWithBookCount(Long id);

    long countBooks(Long categoryId);

}
