package com.example.library.application.service;

import com.example.library.application.dto.command.CategoryCommand;
import com.example.library.application.dto.view.CategoryView;
import com.example.library.domain.exception.DomainException;
import com.example.library.domain.exception.NotFoundException;
import com.example.library.domain.model.Category;
import com.example.library.domain.repository.BookRepository;
import com.example.library.domain.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryApplicationService {

    private final CategoryRepository categoryRepository;
    private final BookRepository bookRepository;

    public List<CategoryView> listAll() {
        return categoryRepository.findAllOrderById().stream().map(this::toView).toList();
    }

    public CategoryView create(CategoryCommand command) {
        String name = command.name().trim();
        if (categoryRepository.existsByName(name)) {
            throw new DomainException("分类名称已存在");
        }
        Category category = new Category();
        category.setName(name);
        category.setDescription(command.description());
        return toView(categoryRepository.save(category));
    }

    public CategoryView update(Long id, CategoryCommand command) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("分类不存在"));
        String name = command.name().trim();
        if (categoryRepository.existsByNameExcludingId(name, id)) {
            throw new DomainException("分类名称已存在");
        }
        category.setName(name);
        category.setDescription(command.description());
        return toView(categoryRepository.update(category));
    }

    public void delete(Long id) {
        categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("分类不存在"));
        long bookCount = bookRepository.countByCategoryId(id);
        if (bookCount > 0) {
            throw new DomainException("该分类下还有 " + bookCount + " 本图书，无法删除");
        }
        categoryRepository.deleteById(id);
    }

    private CategoryView toView(Category category) {
        return new CategoryView(category.getId(), category.getName(), category.getDescription(),
                bookRepository.countByCategoryId(category.getId()), category.getCreatedAt());
    }
}
