package com.example.library.controller;

import com.example.library.common.ApiResponse;
import com.example.library.dto.BorrowRecordDto;
import com.example.library.dto.BorrowRequest;
import com.example.library.dto.PageResponse;
import com.example.library.entity.BorrowStatus;
import com.example.library.service.BorrowService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/borrows")
public class BorrowController {

    private final BorrowService borrowService;

    public BorrowController(BorrowService borrowService) {
        this.borrowService = borrowService;
    }

    @GetMapping
    public ApiResponse<PageResponse<BorrowRecordDto>> page(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) BorrowStatus status,
            @RequestParam(required = false) Long readerId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.ok(borrowService.page(keyword, status, readerId, page, size));
    }

    @GetMapping("/{id}")
    public ApiResponse<BorrowRecordDto> get(@PathVariable Long id) {
        return ApiResponse.ok(borrowService.get(id));
    }

    @PostMapping
    public ApiResponse<BorrowRecordDto> borrow(@Valid @RequestBody BorrowRequest request, Authentication authentication) {
        return ApiResponse.ok(borrowService.borrow(request, authentication.getName()));
    }

    @PostMapping("/{id}/return")
    public ApiResponse<BorrowRecordDto> returnBook(@PathVariable Long id) {
        return ApiResponse.ok(borrowService.returnBook(id));
    }
}
