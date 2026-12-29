package com.example.library.application.dto.command;

public record ReaderCommand(
        String cardNo,
        String name,
        String phone,
        String email,
        Boolean status
) {
}
