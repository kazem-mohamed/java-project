package com.example.library.dto;

import com.example.library.model.Loan;
import java.time.LocalDate;

public record LoanResponse(Long id, Long bookId, Long memberId, LocalDate borrowedOn, LocalDate dueOn, boolean returned) {
    public static LoanResponse from(Loan loan) {
        return new LoanResponse(loan.getId(), loan.getBook().getId(), loan.getMember().getId(), loan.getBorrowedOn(), loan.getDueOn(), loan.isReturned());
    }
}
