package com.example.library.controller;

import com.example.library.dto.*;
import com.example.library.service.LoanService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/loans")
public class LoanController {
    private final LoanService service;
    public LoanController(LoanService service) { this.service = service; }
    @GetMapping public List<LoanResponse> all() { return service.all(); }
    @GetMapping("/{id}") public LoanResponse one(@PathVariable Long id) { return service.one(id); }
    @PostMapping public ResponseEntity<LoanResponse> create(@Valid @RequestBody LoanRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }
    @PutMapping("/{id}/return") public LoanResponse returnBook(@PathVariable Long id) { return service.returnBook(id); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id) { service.delete(id); return ResponseEntity.noContent().build(); }
}
