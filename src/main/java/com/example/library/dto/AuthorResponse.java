package com.example.library.dto;

import com.example.library.model.Author;

public record AuthorResponse(Long id, String name, String country) {
    public static AuthorResponse from(Author author) { return new AuthorResponse(author.getId(), author.getName(), author.getCountry()); }
}
