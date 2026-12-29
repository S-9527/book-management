package com.example.library.interfaces.rest;

import com.example.library.application.dto.command.ReaderCommand;
import com.example.library.application.dto.query.ReaderQuery;
import com.example.library.application.dto.view.PageView;
import com.example.library.application.dto.view.ReaderView;
import com.example.library.application.service.ReaderApplicationService;
import com.example.library.interfaces.rest.dto.ApiResponse;
import com.example.library.interfaces.rest.dto.ReaderRequest;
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
@RequestMapping("/api/readers")
@RequiredArgsConstructor
public class ReaderController {

    private final ReaderApplicationService readerService;

    @GetMapping
    public ApiResponse<PageView<ReaderView>> page(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.ok(readerService.page(new ReaderQuery(keyword, page, size)));
    }

    @GetMapping("/all")
    public ApiResponse<List<ReaderView>> all() {
        return ApiResponse.ok(readerService.listAll());
    }

    @GetMapping("/{id}")
    public ApiResponse<ReaderView> get(@PathVariable Long id) {
        return ApiResponse.ok(readerService.get(id));
    }

    @PostMapping
    public ApiResponse<ReaderView> create(@Valid @RequestBody ReaderRequest request) {
        return ApiResponse.ok(readerService.create(toCommand(request)));
    }

    @PutMapping("/{id}")
    public ApiResponse<ReaderView> update(@PathVariable Long id, @Valid @RequestBody ReaderRequest request) {
        return ApiResponse.ok(readerService.update(id, toCommand(request)));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        readerService.delete(id);
        return ApiResponse.ok();
    }

    private ReaderCommand toCommand(ReaderRequest request) {
        return new ReaderCommand(request.getCardNo(), request.getName(), request.getPhone(),
                request.getEmail(), request.getStatus());
    }
}
