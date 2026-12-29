package com.example.library.controller;

import com.example.library.common.ApiResponse;
import com.example.library.dto.PageResponse;
import com.example.library.dto.ReaderDto;
import com.example.library.dto.ReaderRequest;
import com.example.library.service.ReaderService;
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
@RequestMapping("/api/readers")
public class ReaderController {

    private final ReaderService readerService;

    public ReaderController(ReaderService readerService) {
        this.readerService = readerService;
    }

    @GetMapping
    public ApiResponse<PageResponse<ReaderDto>> page(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.ok(readerService.page(keyword, page, size));
    }

    @GetMapping("/all")
    public ApiResponse<List<ReaderDto>> all() {
        return ApiResponse.ok(readerService.listAll());
    }

    @GetMapping("/{id}")
    public ApiResponse<ReaderDto> get(@PathVariable Long id) {
        return ApiResponse.ok(readerService.get(id));
    }

    @PostMapping
    public ApiResponse<ReaderDto> create(@Valid @RequestBody ReaderRequest request) {
        return ApiResponse.ok(readerService.create(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<ReaderDto> update(@PathVariable Long id, @Valid @RequestBody ReaderRequest request) {
        return ApiResponse.ok(readerService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        readerService.delete(id);
        return ApiResponse.ok();
    }
}
