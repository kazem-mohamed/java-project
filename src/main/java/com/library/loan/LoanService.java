package com.library.loan;
import com.library.book.Book;
import com.library.book.BookRepository;
import com.library.common.ConflictException;
import com.library.common.NotFoundException;
import com.library.member.Member;
import com.library.member.MemberRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service @Transactional
public class LoanService {
    private final LoanRepository loans;
    private final BookRepository books;
    private final MemberRepository members;
    private final Clock clock;
    public LoanService(LoanRepository loans, BookRepository books, MemberRepository members, Clock clock) {
        this.loans = loans; this.books = books; this.members = members; this.clock = clock;
    }
    @Transactional(readOnly = true) public List<LoanResponse> all() { return loans.findAll().stream().map(LoanResponse::from).toList(); }
    @Transactional(readOnly = true) public LoanResponse one(Long id) { return LoanResponse.from(find(id)); }
    public LoanResponse create(LoanRequest request) {
        Book book = books.findLockedById(request.bookId()).orElseThrow(() -> new NotFoundException("Book", request.bookId()));
        Member member = members.findById(request.memberId()).orElseThrow(() -> new NotFoundException("Member", request.memberId()));
        if (loans.existsByBookIdAndMemberIdAndReturnedFalse(book.getId(), member.getId()))
            throw new ConflictException("This member already has an active loan for this book.");
        if (loans.countByBookIdAndReturnedFalse(book.getId()) >= book.getCopies())
            throw new ConflictException("No copies of this book are currently available.");
        return LoanResponse.from(loans.save(new Loan(book, member, LocalDate.now(clock))));
    }
    public LoanResponse returnBook(Long id) {
        Loan loan = find(id);
        if (loan.isReturned()) throw new ConflictException("This loan has already been returned.");
        loan.markReturned();
        return LoanResponse.from(loan);
    }
    public void delete(Long id) { loans.delete(find(id)); }
    private Loan find(Long id) { return loans.findById(id).orElseThrow(() -> new NotFoundException("Loan", id)); }
}
