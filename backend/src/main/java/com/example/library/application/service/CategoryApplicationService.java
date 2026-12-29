package com.example.library.application.service;

import com.example.library.application.dto.command.CategoryCommand;
import com.example.library.application.dto.view.CategoryView;
import com.example.library.application.port.query.CategoryQueryPort;
import com.example.library.domain.exception.DomainException;
import com.example.library.domain.exception.NotFoundException;
import com.example.library.domain.model.Category;
import com.example.library.domain.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryApplicationService {

    private final CategoryRepository categoryRepository;
    private final CategoryQueryPort categoryQueryPort;

    public List<CategoryView> listAll() {
        return categoryQueryPort.findAllWithBookCount();
    }

    public CategoryView create(CategoryCommand command) {
        Category saved = categoryRepository.save(Category.create(command.name(), command.description()));
        return categoryQueryPort.findWithBookCount(saved.getId());
    }

    public CategoryView update(Long id, CategoryCommand command) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("分类不存在"));
        String candidateName = command.name() == null ? "" : command.name().trim();
        if (candidateName.isEmpty()) {
            throw new DomainException("分类名称 不能为空");
        }
        category.rename(candidateName, command.description());
        categoryRepository.save(category);
        return categoryQueryPort.findWithBookCount(id);
    }

    public void delete(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("分类不存在"));
        category.ensureCanDelete(categoryQueryPort.countBooks(id));
        categoryRepository.deleteById(id);
    }
}
