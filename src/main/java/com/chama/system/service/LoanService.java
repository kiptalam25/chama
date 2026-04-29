package com.chama.system.service;

import com.chama.system.entity.*;
import com.chama.system.enums.LoanStatus;
import com.chama.system.enums.TransactionStatus;
import com.chama.system.enums.TransactionType;
import com.chama.system.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LoanService {
    private final LoanRepository loanRepository;
    private final SavingsRepository savingsRepository;
    private final TransactionRepository transactionRepository;
    private final ChamaRepository chamaRepository;
    private final UserRepository userRepository;

    @Transactional
    public Loan applyForLoan(Long userId, BigDecimal amount, String purpose) {
        User user = userRepository.findById(userId).orElseThrow();
        Chama chama = user.getChama();
        
        Savings savings = savingsRepository.findByUserId(userId).orElseThrow();
        
        // Example rule: loan cannot exceed 3x savings
        if (amount.compareTo(savings.getBalance().multiply(BigDecimal.valueOf(3))) > 0) {
            throw new RuntimeException("Loan amount exceeds 3x your savings");
        }

        Loan loan = new Loan();
        loan.setUser(user);
        loan.setChama(chama);
        loan.setPrincipalAmount(amount);
        loan.setInterestRate(chama.getSettings().getLoanInterestRate());
        
        BigDecimal interest = amount.multiply(loan.getInterestRate()).divide(BigDecimal.valueOf(100));
        loan.setTotalRepayable(amount.add(interest));
        loan.setBalance(loan.getTotalRepayable());
        loan.setPurpose(purpose);
        loan.setStatus(LoanStatus.PENDING);
        loan.setApplicationDate(LocalDateTime.now());

        return loanRepository.save(loan);
    }

    @Transactional
    public Loan approveLoan(Long loanId) {
        Loan loan = loanRepository.findById(loanId).orElseThrow();
        Chama chama = loan.getChama();

        if (chama.getTotalSavings().compareTo(loan.getPrincipalAmount()) < 0) {
            throw new RuntimeException("Insufficient Chama funds to disburse loan");
        }

        loan.setStatus(LoanStatus.APPROVED);
        loan.setApprovalDate(LocalDateTime.now());
        loan.setDueDate(LocalDateTime.now().plusMonths(chama.getSettings().getLoanDurationMonths()));

        // Disburse loan to member's savings
        Savings savings = savingsRepository.findByUserId(loan.getUser().getId()).orElseThrow();
        savings.setBalance(savings.getBalance().add(loan.getPrincipalAmount()));
        savingsRepository.save(savings);

        // Record transaction
        Transaction transaction = new Transaction();
        transaction.setUser(loan.getUser());
        transaction.setChama(chama);
        transaction.setAmount(loan.getPrincipalAmount());
        transaction.setType(TransactionType.LOAN_DISBURSEMENT);
        transaction.setStatus(TransactionStatus.COMPLETED);
        transaction.setTimestamp(LocalDateTime.now());
        transactionRepository.save(transaction);

        chama.setTotalLoans(chama.getTotalLoans().add(loan.getPrincipalAmount()));
        chama.setTotalSavings(chama.getTotalSavings().subtract(loan.getPrincipalAmount()));
        chamaRepository.save(chama);

        return loanRepository.save(loan);
    }

    @Transactional
    public Loan repayLoan(Long loanId, BigDecimal amount) {
        Loan loan = loanRepository.findById(loanId).orElseThrow();
        User user = loan.getUser();
        Savings savings = savingsRepository.findByUserId(user.getId()).orElseThrow();

        if (savings.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient savings to repay loan");
        }

        loan.setAmountPaid(loan.getAmountPaid().add(amount));
        loan.setBalance(loan.getBalance().subtract(amount));

        if (loan.getBalance().compareTo(BigDecimal.ZERO) <= 0) {
            loan.setStatus(LoanStatus.PAID);
        }

        savings.setBalance(savings.getBalance().subtract(amount));
        savingsRepository.save(savings);

        // Record transaction
        Transaction transaction = new Transaction();
        transaction.setUser(user);
        transaction.setChama(loan.getChama());
        transaction.setAmount(amount);
        transaction.setType(TransactionType.LOAN_REPAYMENT);
        transaction.setStatus(TransactionStatus.COMPLETED);
        transaction.setTimestamp(LocalDateTime.now());
        transactionRepository.save(transaction);

        // Update Chama totals
        Chama chama = loan.getChama();
        chama.setTotalSavings(chama.getTotalSavings().add(amount));
        
        // Calculate interest portion for profit
        BigDecimal principalPortion = amount.multiply(loan.getPrincipalAmount()).divide(loan.getTotalRepayable(), 2, BigDecimal.ROUND_HALF_UP);
        BigDecimal interestPortion = amount.subtract(principalPortion);
        chama.setTotalProfit(chama.getTotalProfit().add(interestPortion));
        chama.setTotalLoans(chama.getTotalLoans().subtract(principalPortion));
        chamaRepository.save(chama);

        return loanRepository.save(loan);
    }

    public List<Loan> getLoansByUser(Long userId) {
        return loanRepository.findByUserId(userId);
    }

    public List<Loan> getLoansByChama(Long chamaId) {
        return loanRepository.findByChamaId(chamaId);
    }
}
