package com.example.library.dto;

import jakarta.validation.constraints.*;

public record BookRequest(@NotBlank @Size(max = 255) String title,
                          @NotBlank @Size(max = 20) String isbn,
                          @NotNull @Min(1450) @Max(2100) Integer publishedYear,
                          @NotNull @Min(1) Integer copies,
                          @NotNull Long authorId) {}
