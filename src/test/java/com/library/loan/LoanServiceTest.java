package com.library.loan;
import com.library.book.Book;
import com.library.book.BookRepository;
import com.library.common.ConflictException;
import com.library.member.Member;
import com.library.member.MemberRepository;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoanServiceTest {
    @Mock LoanRepository loans;
    @Mock BookRepository books;
    @Mock MemberRepository members;
    @Mock Book book;
    @Mock Member member;
    LoanService service;

    @BeforeEach void setUp() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-14T12:00:00Z"), ZoneOffset.UTC);
        service = new LoanService(loans, books, members, clock);
    }

    private void availableBookAndMember() {
        when(books.findLockedById(1L)).thenReturn(Optional.of(book));
        when(members.findById(2L)).thenReturn(Optional.of(member));
        when(book.getId()).thenReturn(1L);
        when(member.getId()).thenReturn(2L);
    }

    @Test void createsLoanWithServerDates() {
        availableBookAndMember();
        when(book.getCopies()).thenReturn(1);
        when(loans.save(any(Loan.class))).thenAnswer(invocation -> invocation.getArgument(0));
        LoanResponse response = service.create(new LoanRequest(1L, 2L));
        assertEquals(LocalDate.of(2026, 12, 14), response.borrowedOn());
        assertEquals(LocalDate.of(2026, 12, 28), response.dueOn());
        assertFalse(response.returned());
    }

    @Test void rejectsSecondActiveLoanForSameMemberAndBook() {
        availableBookAndMember();
        when(loans.existsByBookIdAndMemberIdAndReturnedFalse(1L, 2L)).thenReturn(true);
        assertThrows(ConflictException.class, () -> service.create(new LoanRequest(1L, 2L)));
        verify(loans, never()).save(any());
    }

    @Test void rejectsLoanWhenAllCopiesAreOut() {
        availableBookAndMember();
        when(book.getCopies()).thenReturn(1);
        when(loans.countByBookIdAndReturnedFalse(1L)).thenReturn(1L);
        assertThrows(ConflictException.class, () -> service.create(new LoanRequest(1L, 2L)));
        verify(loans, never()).save(any());
    }

    @Test void cannotReturnTwice() {
        Loan loan = mock(Loan.class);
        when(loans.findById(3L)).thenReturn(Optional.of(loan));
        when(loan.isReturned()).thenReturn(true);
        assertThrows(ConflictException.class, () -> service.returnBook(3L));
        verify(loan, never()).markReturned();
    }
}
