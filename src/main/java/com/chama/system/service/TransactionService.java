package com.chama.system.service;

import com.chama.system.entity.*;
import com.chama.system.enums.TransactionStatus;
import com.chama.system.enums.TransactionType;
import com.chama.system.repository.ChamaRepository;
import com.chama.system.repository.SavingsRepository;
import com.chama.system.repository.TransactionRepository;
import com.chama.system.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionService {
    private final TransactionRepository transactionRepository;
    private final SavingsRepository savingsRepository;
    private final UserRepository userRepository;
    private final ChamaRepository chamaRepository;

    @Transactional
    public Transaction deposit(Long userId, BigDecimal amount, String reference, boolean isCash) {
        User user = userRepository.findById(userId).orElseThrow();
        Chama chama = user.getChama();
        
        Savings savings = savingsRepository.findByUserId(userId)
                .orElseGet(() -> {
                    Savings s = new Savings();
                    s.setUser(user);
                    s.setChama(chama);
                    return s;
                });

        Transaction transaction = new Transaction();
        transaction.setUser(user);
        transaction.setChama(chama);
        transaction.setAmount(amount);
        transaction.setType(TransactionType.DEPOSIT);
        transaction.setStatus(TransactionStatus.COMPLETED);
        transaction.setReference(reference);
        transaction.setDescription(isCash ? "Cash deposit to treasurer" : "M-Pesa deposit");
        transaction.setTimestamp(LocalDateTime.now());

        savings.setBalance(savings.getBalance().add(amount));
        savings.setTotalDeposited(savings.getTotalDeposited().add(amount));
        savings.setLastDepositDate(LocalDateTime.now());

        chama.setTotalSavings(chama.getTotalSavings().add(amount));

        savingsRepository.save(savings);
        chamaRepository.save(chama);
        return transactionRepository.save(transaction);
    }

    @Transactional
    public Transaction withdraw(Long userId, BigDecimal amount) {
        User user = userRepository.findById(userId).orElseThrow();
        Savings savings = savingsRepository.findByUserId(userId).orElseThrow();
        Chama chama = user.getChama();

        if (savings.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient balance");
        }

        Transaction transaction = new Transaction();
        transaction.setUser(user);
        transaction.setChama(chama);
        transaction.setAmount(amount);
        transaction.setType(TransactionType.WITHDRAWAL);
        transaction.setStatus(TransactionStatus.COMPLETED);
        transaction.setTimestamp(LocalDateTime.now());

        savings.setBalance(savings.getBalance().subtract(amount));
        savings.setTotalWithdrawn(savings.getTotalWithdrawn().add(amount));
        savings.setLastWithdrawalDate(LocalDateTime.now());

        chama.setTotalSavings(chama.getTotalSavings().subtract(amount));

        savingsRepository.save(savings);
        chamaRepository.save(chama);
        return transactionRepository.save(transaction);
    }

    @Transactional
    public Transaction transfer(Long fromUserId, Long toUserId, BigDecimal amount) {
        User fromUser = userRepository.findById(fromUserId).orElseThrow();
        User toUser = userRepository.findById(toUserId).orElseThrow();
        
        if (!fromUser.getChama().getId().equals(toUser.getChama().getId())) {
            throw new RuntimeException("Members must be in the same Chama");
        }

        Savings fromSavings = savingsRepository.findByUserId(fromUserId).orElseThrow();
        Savings toSavings = savingsRepository.findByUserId(toUserId)
                .orElseGet(() -> {
                    Savings s = new Savings();
                    s.setUser(toUser);
                    s.setChama(toUser.getChama());
                    return s;
                });

        BigDecimal fee = fromUser.getChama().getSettings().getTransactionFee();
        BigDecimal totalDeduction = amount.add(fee);

        if (fromSavings.getBalance().compareTo(totalDeduction) < 0) {
            throw new RuntimeException("Insufficient balance for transfer and fee");
        }

        Transaction transaction = new Transaction();
        transaction.setUser(fromUser);
        transaction.setRecipient(toUser);
        transaction.setChama(fromUser.getChama());
        transaction.setAmount(amount);
        transaction.setFee(fee);
        transaction.setType(TransactionType.TRANSFER);
        transaction.setStatus(TransactionStatus.COMPLETED);
        transaction.setTimestamp(LocalDateTime.now());

        fromSavings.setBalance(fromSavings.getBalance().subtract(totalDeduction));
        toSavings.setBalance(toSavings.getBalance().add(amount));

        Chama chama = fromUser.getChama();
        chama.setTotalProfit(chama.getTotalProfit().add(fee));

        savingsRepository.save(fromSavings);
        savingsRepository.save(toSavings);
        chamaRepository.save(chama);
        return transactionRepository.save(transaction);
    }

    public List<Transaction> getTransactionsByUser(Long userId) {
        return transactionRepository.findByUserId(userId);
    }

    public List<Transaction> getTransactionsByChama(Long chamaId) {
        return transactionRepository.findByChamaId(chamaId);
    }

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    @Transactional
    public Transaction simulateStkPush(Long userId, BigDecimal amount, String phoneNumber) {
        User user = userRepository.findById(userId).orElseThrow();
        Chama chama = user.getChama();
        
        // In a real scenario, this would call Safaricom API
        // For simulation, we'll create a pending transaction and then complete it
        String reference = "STK" + System.currentTimeMillis();
        
        Transaction transaction = new Transaction();
        transaction.setUser(user);
        transaction.setChama(chama);
        transaction.setAmount(amount);
        transaction.setType(TransactionType.DEPOSIT);
        transaction.setStatus(TransactionStatus.COMPLETED); // Auto-complete for simulation
        transaction.setReference(reference);
        transaction.setDescription("M-Pesa STK Push from " + phoneNumber);
        transaction.setTimestamp(LocalDateTime.now());

        Savings savings = savingsRepository.findByUserId(userId)
                .orElseGet(() -> {
                    Savings s = new Savings();
                    s.setUser(user);
                    s.setChama(chama);
                    return s;
                });

        savings.setBalance(savings.getBalance().add(amount));
        savings.setTotalDeposited(savings.getTotalDeposited().add(amount));
        savings.setLastDepositDate(LocalDateTime.now());

        chama.setTotalSavings(chama.getTotalSavings().add(amount));

        savingsRepository.save(savings);
        chamaRepository.save(chama);
        return transactionRepository.save(transaction);
    }
}
