package com.example.library.controller;

import com.example.library.common.ApiResponse;
import com.example.library.dto.BookDto;
import com.example.library.dto.BookRequest;
import com.example.library.dto.PageResponse;
import com.example.library.service.BookService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public ApiResponse<PageResponse<BookDto>> page(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "false") boolean onlyAvailable,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.ok(bookService.page(keyword, categoryId, onlyAvailable, page, size));
    }

    @GetMapping("/available")
    public ApiResponse<List<BookDto>> available(@RequestParam(defaultValue = "20") int limit) {
        return ApiResponse.ok(bookService.available(limit));
    }

    @GetMapping("/{id}")
    public ApiResponse<BookDto> get(@PathVariable Long id) {
        return ApiResponse.ok(bookService.get(id));
    }

    @PostMapping
    public ApiResponse<BookDto> create(@Valid @RequestBody BookRequest request) {
        return ApiResponse.ok(bookService.create(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<BookDto> update(@PathVariable Long id, @Valid @RequestBody BookRequest request) {
        return ApiResponse.ok(bookService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        bookService.delete(id);
        return ApiResponse.ok();
    }
}
