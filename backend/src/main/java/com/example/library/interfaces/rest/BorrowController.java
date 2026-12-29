package com.example.library.interfaces.rest;

import com.example.library.application.dto.command.BorrowCommand;
import com.example.library.application.dto.query.BorrowQuery;
import com.example.library.application.dto.view.BorrowRecordView;
import com.example.library.application.dto.view.PageView;
import com.example.library.application.service.BorrowApplicationService;
import com.example.library.domain.model.BorrowStatus;
import com.example.library.interfaces.rest.dto.ApiResponse;
import com.example.library.interfaces.rest.dto.BorrowRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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
@RequiredArgsConstructor
public class BorrowController {

    private final BorrowApplicationService borrowService;

    @GetMapping
    public ApiResponse<PageView<BorrowRecordView>> page(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) BorrowStatus status,
            @RequestParam(required = false) Long readerId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.ok(borrowService.page(new BorrowQuery(keyword, status, readerId, page, size)));
    }

    @GetMapping("/{id}")
    public ApiResponse<BorrowRecordView> get(@PathVariable Long id) {
        return ApiResponse.ok(borrowService.get(id));
    }

    @PostMapping
    public ApiResponse<BorrowRecordView> borrow(@Valid @RequestBody BorrowRequest request, Authentication authentication) {
        return ApiResponse.ok(borrowService.borrow(
                new BorrowCommand(request.getBookId(), request.getReaderId(), request.getBorrowDays(), request.getRemark()),
                authentication.getName()));
    }

    @PostMapping("/{id}/return")
    public ApiResponse<BorrowRecordView> returnBook(@PathVariable Long id) {
        return ApiResponse.ok(borrowService.returnBook(id));
    }
}
