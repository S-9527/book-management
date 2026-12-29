package com.example.library.domain.event;

public final class LibraryTopics {

    private LibraryTopics() {
    }

    public static final String BORROW_CREATED = "borrow.created";
    public static final String BORROW_RETURNED = "borrow.returned";
    public static final String BORROW_OVERDUE = "borrow.overdue";
}
