package com.example.library.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record MemberRequest(@NotBlank @Size(max = 255) String name, @Email @Size(max = 255) String email, LocalDate joinedOn) {}
