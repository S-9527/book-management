package com.example.library.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.library.common.BusinessException;
import com.example.library.common.NotFoundException;
import com.example.library.dto.CategoryDto;
import com.example.library.dto.CategoryRequest;
import com.example.library.entity.Category;
import com.example.library.mapper.BookMapper;
import com.example.library.mapper.CategoryMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryMapper categoryMapper;
    private final BookMapper bookMapper;

    public CategoryService(CategoryMapper categoryMapper, BookMapper bookMapper) {
        this.categoryMapper = categoryMapper;
        this.bookMapper = bookMapper;
    }

    public List<CategoryDto> listAll() {
        List<Category> categories = categoryMapper.selectList(new LambdaQueryWrapper<Category>()
                .orderByAsc(Category::getId));
        return categories.stream().map(this::toDto).toList();
    }

    public CategoryDto create(CategoryRequest request) {
        String name = request.name().trim();
        if (categoryMapper.selectCount(new LambdaQueryWrapper<Category>()
                .eq(Category::getName, name)) > 0) {
            throw new BusinessException("分类名称已存在");
        }
        Category category = new Category();
        category.setName(name);
        category.setDescription(request.description());
        categoryMapper.insert(category);
        return toDto(categoryMapper.selectById(category.getId()));
    }

    public CategoryDto update(Long id, CategoryRequest request) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new NotFoundException("分类不存在");
        }
        String name = request.name().trim();
        if (categoryMapper.selectCount(new LambdaQueryWrapper<Category>()
                .eq(Category::getName, name)
                .ne(Category::getId, id)) > 0) {
            throw new BusinessException("分类名称已存在");
        }
        category.setName(name);
        category.setDescription(request.description());
        categoryMapper.updateById(category);
        return toDto(categoryMapper.selectById(id));
    }

    public void delete(Long id) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new NotFoundException("分类不存在");
        }
        long bookCount = bookMapper.selectCount(new LambdaQueryWrapper<com.example.library.entity.Book>()
                .eq(com.example.library.entity.Book::getCategoryId, id));
        if (bookCount > 0) {
            throw new BusinessException("该分类下还有 " + bookCount + " 本图书，无法删除");
        }
        categoryMapper.deleteById(id);
    }

    private CategoryDto toDto(Category category) {
        long count = bookMapper.selectCount(new LambdaQueryWrapper<com.example.library.entity.Book>()
                .eq(com.example.library.entity.Book::getCategoryId, category.getId()));
        return new CategoryDto(category.getId(), category.getName(), category.getDescription(), count, category.getCreatedAt());
    }
}
