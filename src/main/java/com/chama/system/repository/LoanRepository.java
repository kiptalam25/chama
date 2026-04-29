package com.chama.system.repository;

import com.chama.system.entity.Loan;
import com.chama.system.enums.LoanStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LoanRepository extends JpaRepository<Loan, Long> {
    List<Loan> findByUserId(Long userId);
    List<Loan> findByChamaId(Long chamaId);
    List<Loan> findByStatus(LoanStatus status);
}
