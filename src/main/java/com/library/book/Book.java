package com.library.book;
import com.library.author.Author;

import jakarta.persistence.*;

@Entity @Table(name = "books")
public class Book {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(length = 255) private String title;
    @Column(length = 20) private String isbn;
    @Column(name = "published_year", nullable = false) private int publishedYear;
    @Column(nullable = false) private int copies;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "author_id", nullable = false) private Author author;
    protected Book() {}
    public Book(String title, String isbn, int publishedYear, int copies, Author author) { update(title, isbn, publishedYear, copies, author); }
    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getIsbn() { return isbn; }
    public int getPublishedYear() { return publishedYear; }
    public int getCopies() { return copies; }
    public Author getAuthor() { return author; }
    public void update(String title, String isbn, int publishedYear, int copies, Author author) {
        this.title = title; this.isbn = isbn; this.publishedYear = publishedYear; this.copies = copies; this.author = author;
    }
}
