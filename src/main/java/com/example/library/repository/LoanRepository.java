package com.example.library.repository;

import com.example.library.model.Loan;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanRepository extends JpaRepository<Loan, Long> {
    List<Loan> findByMemberId(Long memberId);
    long countByBookIdAndReturnedFalse(Long bookId);
    boolean existsByBookIdAndMemberIdAndReturnedFalse(Long bookId, Long memberId);
    boolean existsByBookId(Long bookId);
    boolean existsByMemberId(Long memberId);
}
