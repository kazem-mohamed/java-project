package com.library.book;
import com.library.author.Author;
import com.library.author.AuthorRepository;
import com.library.common.ConflictException;
import com.library.common.NotFoundException;
import com.library.loan.LoanRepository;

import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service @Transactional
public class BookService {
    private final BookRepository books;
    private final AuthorRepository authors;
    private final LoanRepository loans;
    public BookService(BookRepository books, AuthorRepository authors, LoanRepository loans) {
        this.books = books; this.authors = authors; this.loans = loans;
    }
    @Transactional(readOnly = true) public List<BookResponse> all() { return books.findAll().stream().map(BookResponse::from).toList(); }
    @Transactional(readOnly = true) public BookResponse one(Long id) { return BookResponse.from(find(id)); }
    public BookResponse create(BookRequest request) {
        Author author = author(request.authorId());
        if (books.existsByIsbn(request.isbn())) throw new ConflictException("A book with this ISBN already exists.");
        return BookResponse.from(books.save(new Book(request.title(), request.isbn(), request.publishedYear(), request.copies(), author)));
    }
    public BookResponse update(Long id, BookRequest request) {
        Book book = books.findLockedById(id).orElseThrow(() -> new NotFoundException("Book", id));
        Author author = author(request.authorId());
        if (books.existsByIsbnAndIdNot(request.isbn(), id)) throw new ConflictException("A book with this ISBN already exists.");
        if (request.copies() < loans.countByBookIdAndReturnedFalse(id)) throw new ConflictException("Copies cannot be reduced below the number of active loans for this book.");
        book.update(request.title(), request.isbn(), request.publishedYear(), request.copies(), author);
        return BookResponse.from(book);
    }
    public void delete(Long id) {
        Book book = find(id);
        if (loans.existsByBookId(id)) throw new ConflictException("Cannot delete this book because one or more loans still reference it.");
        try { books.delete(book); books.flush(); }
        catch (DataIntegrityViolationException ex) { throw new ConflictException("Cannot delete this book because one or more loans still reference it."); }
    }
    public Book find(Long id) { return books.findById(id).orElseThrow(() -> new NotFoundException("Book", id)); }
    private Author author(Long id) { return authors.findById(id).orElseThrow(() -> new NotFoundException("Author", id)); }
}
