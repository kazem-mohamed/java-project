package com.example.library.dto;

import com.example.library.model.Book;

public record BookResponse(Long id, String title, String isbn, int publishedYear, int copies, Long authorId) {
    public static BookResponse from(Book book) {
        return new BookResponse(book.getId(), book.getTitle(), book.getIsbn(), book.getPublishedYear(), book.getCopies(), book.getAuthor().getId());
    }
}
