package com.example.library.interfaces.rest;

import com.example.library.application.dto.command.BookCommand;
import com.example.library.application.dto.query.BookQuery;
import com.example.library.application.dto.view.BookView;
import com.example.library.application.dto.view.PageView;
import com.example.library.application.service.BookApplicationService;
import com.example.library.interfaces.rest.dto.ApiResponse;
import com.example.library.interfaces.rest.dto.BookRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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
@RequiredArgsConstructor
public class BookController {

    private final BookApplicationService bookService;

    @GetMapping
    public ApiResponse<PageView<BookView>> page(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "false") boolean onlyAvailable,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.ok(bookService.page(new BookQuery(keyword, categoryId, onlyAvailable, page, size)));
    }

    @GetMapping("/available")
    public ApiResponse<List<BookView>> available(@RequestParam(defaultValue = "20") int limit) {
        return ApiResponse.ok(bookService.available(limit));
    }

    @GetMapping("/{id}")
    public ApiResponse<BookView> get(@PathVariable Long id) {
        return ApiResponse.ok(bookService.get(id));
    }

    @PostMapping
    public ApiResponse<BookView> create(@Valid @RequestBody BookRequest request) {
        return ApiResponse.ok(bookService.create(toCommand(request)));
    }

    @PutMapping("/{id}")
    public ApiResponse<BookView> update(@PathVariable Long id, @Valid @RequestBody BookRequest request) {
        return ApiResponse.ok(bookService.update(id, toCommand(request)));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        bookService.delete(id);
        return ApiResponse.ok();
    }

    private BookCommand toCommand(BookRequest request) {
        return new BookCommand(
                request.getIsbn(),
                request.getTitle(),
                request.getAuthor(),
                request.getPublisher(),
                request.getPublishDate(),
                request.getCategoryId(),
                request.getPrice(),
                request.getTotalCopies(),
                request.getDescription(),
                request.getCoverColor()
        );
    }
}
