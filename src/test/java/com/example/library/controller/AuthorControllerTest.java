package com.example.library.controller;

import com.example.library.dto.AuthorRequest;
import com.example.library.dto.AuthorResponse;
import com.example.library.exception.ApiExceptionHandler;
import com.example.library.exception.NotFoundException;
import com.example.library.service.AuthorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AuthorControllerTest {
    AuthorService service;
    MockMvc mvc;

    @BeforeEach void setUp() {
        service = mock(AuthorService.class);
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mvc = MockMvcBuilders.standaloneSetup(new AuthorController(service))
                .setControllerAdvice(new ApiExceptionHandler()).setValidator(validator).build();
    }

    @Test void postReturns201() throws Exception {
        when(service.create(any(AuthorRequest.class))).thenReturn(new AuthorResponse(3L, "New Author", "Egypt"));
        mvc.perform(post("/api/authors").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"New Author\",\"country\":\"Egypt\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").value(3));
    }

    @Test void invalidNameReturnsFieldError() throws Exception {
        mvc.perform(post("/api/authors").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"\",\"country\":\"Egypt\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.fields.name").exists());
        verifyNoInteractions(service);
    }

    @Test void missingAuthorReturns404() throws Exception {
        when(service.one(99L)).thenThrow(new NotFoundException("Author", 99L));
        mvc.perform(get("/api/authors/99")).andExpect(status().isNotFound());
    }

    @Test void nonNumericIdReturns400() throws Exception {
        mvc.perform(get("/api/authors/not-a-number"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test void deleteReturns204() throws Exception {
        mvc.perform(delete("/api/authors/3")).andExpect(status().isNoContent());
        verify(service).delete(3L);
    }
}
