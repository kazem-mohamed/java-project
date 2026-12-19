package com.library.author;
import com.library.book.BookRepository;
import com.library.book.BookResponse;
import com.library.common.ConflictException;
import com.library.common.NotFoundException;

import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service @Transactional
public class AuthorService {
    private final AuthorRepository authors;
    private final BookRepository books;
    public AuthorService(AuthorRepository authors, BookRepository books) { this.authors = authors; this.books = books; }
    @Transactional(readOnly = true) public List<AuthorResponse> all() { return authors.findAll().stream().map(AuthorResponse::from).toList(); }
    @Transactional(readOnly = true) public AuthorResponse one(Long id) { return AuthorResponse.from(find(id)); }
    @Transactional(readOnly = true) public List<BookResponse> books(Long id) {
        find(id);
        return books.findByAuthorId(id).stream().map(BookResponse::from).toList();
    }
    public AuthorResponse create(AuthorRequest request) { return AuthorResponse.from(authors.save(new Author(request.name(), request.country()))); }
    public AuthorResponse update(Long id, AuthorRequest request) {
        Author author = find(id);
        author.update(request.name(), request.country());
        return AuthorResponse.from(author);
    }
    public void delete(Long id) {
        Author author = find(id);
        if (books.existsByAuthorId(id)) throw new ConflictException("Cannot delete this author because one or more books still reference them.");
        try { authors.delete(author); authors.flush(); }
        catch (DataIntegrityViolationException ex) { throw new ConflictException("Cannot delete this author because one or more books still reference them."); }
    }
    public Author find(Long id) { return authors.findById(id).orElseThrow(() -> new NotFoundException("Author", id)); }
}
