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
        Category category = new Category();
        category.rename(command.name(), command.description());
        if (categoryRepository.existsByName(category.getName())) {
            throw new DomainException("分类名称已存在");
        }
        return toView(categoryRepository.save(category));
    }

    public CategoryView update(Long id, CategoryCommand command) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("分类不存在"));
        String candidateName = command.name() == null ? "" : command.name().trim();
        if (candidateName.isEmpty()) {
            throw new DomainException("分类名称不能为空");
        }
        if (categoryRepository.existsByNameExcludingId(candidateName, id)) {
            throw new DomainException("分类名称已存在");
        }
        category.rename(candidateName, command.description());
        return toView(categoryRepository.update(category));
    }

    public void delete(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("分类不存在"));
        category.ensureCanDelete(bookRepository.countByCategoryId(id));
        categoryRepository.deleteById(id);
    }

    private CategoryView toView(Category category) {
        return new CategoryView(category.getId(), category.getName(), category.getDescription(),
                bookRepository.countByCategoryId(category.getId()), category.getCreatedAt());
    }
}
