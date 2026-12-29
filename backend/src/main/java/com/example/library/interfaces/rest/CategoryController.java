package com.example.library.interfaces.rest;

import com.example.library.application.dto.command.CategoryCommand;
import com.example.library.application.dto.view.CategoryView;
import com.example.library.application.service.CategoryApplicationService;
import com.example.library.interfaces.rest.dto.ApiResponse;
import com.example.library.interfaces.rest.dto.CategoryRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryApplicationService categoryService;

    @GetMapping
    public ApiResponse<List<CategoryView>> list() {
        return ApiResponse.ok(categoryService.listAll());
    }

    @PostMapping
    public ApiResponse<CategoryView> create(@Valid @RequestBody CategoryRequest request) {
        return ApiResponse.ok(categoryService.create(new CategoryCommand(request.getName(), request.getDescription())));
    }

    @PutMapping("/{id}")
    public ApiResponse<CategoryView> update(@PathVariable Long id, @Valid @RequestBody CategoryRequest request) {
        return ApiResponse.ok(categoryService.update(id, new CategoryCommand(request.getName(), request.getDescription())));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return ApiResponse.ok();
    }
}
