package com.library.author;
import com.library.book.BookResponse;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/authors")
public class AuthorController {
    private final AuthorService service;
    public AuthorController(AuthorService service) { this.service = service; }
    @GetMapping public List<AuthorResponse> all() { return service.all(); }
    @GetMapping("/{id}") public AuthorResponse one(@PathVariable Long id) { return service.one(id); }
    @GetMapping("/{id}/books") public List<BookResponse> books(@PathVariable Long id) { return service.books(id); }
    @PostMapping public ResponseEntity<AuthorResponse> create(@Valid @RequestBody AuthorRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }
    @PutMapping("/{id}") public AuthorResponse update(@PathVariable Long id, @Valid @RequestBody AuthorRequest request) { return service.update(id, request); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().header("X-Message", "Author deleted successfully").build();
    }
}
