package com.library.loan;
import com.library.book.Book;
import com.library.member.Member;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity @Table(name = "loans")
public class Loan {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "book_id", nullable = false) private Book book;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "member_id", nullable = false) private Member member;
    @Column(name = "borrowed_on") private LocalDate borrowedOn;
    @Column(name = "due_on") private LocalDate dueOn;
    @Column(nullable = false) private boolean returned;
    protected Loan() {}
    public Loan(Book book, Member member, LocalDate borrowedOn) {
        this.book = book; this.member = member; this.borrowedOn = borrowedOn;
        this.dueOn = borrowedOn.plusDays(14); this.returned = false;
    }
    public Long getId() { return id; }
    public Book getBook() { return book; }
    public Member getMember() { return member; }
    public LocalDate getBorrowedOn() { return borrowedOn; }
    public LocalDate getDueOn() { return dueOn; }
    public boolean isReturned() { return returned; }
    public void markReturned() { this.returned = true; }
}
