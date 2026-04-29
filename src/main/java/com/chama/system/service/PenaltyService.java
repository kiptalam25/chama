package com.chama.system.service;

import com.chama.system.entity.*;
import com.chama.system.enums.TransactionStatus;
import com.chama.system.enums.TransactionType;
import com.chama.system.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PenaltyService {
    private final ChamaRepository chamaRepository;
    private final SavingsRepository savingsRepository;
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    // Run every Sunday at midnight
    @Scheduled(cron = "0 0 0 * * SUN")
    @Transactional
    public void checkWeeklyDeposits() {
        List<Chama> chamas = chamaRepository.findAll();
        for (Chama chama : chamas) {
            if (chama.getSettings().getMandatoryWeeklyDeposit().compareTo(BigDecimal.ZERO) > 0) {
                applyPenalties(chama);
            }
        }
    }

    @Transactional
    public void applyPenalties(Chama chama) {
        List<User> members = userRepository.findByChamaId(chama.getId());
        BigDecimal penaltyAmount = chama.getSettings().getLatePenaltyAmount();

        for (User member : members) {
            Savings savings = savingsRepository.findByUserId(member.getId()).orElse(null);
            
            // Check if member has deposited this week
            boolean hasDepositedThisWeek = false;
            if (savings != null && savings.getLastDepositDate() != null) {
                hasDepositedThisWeek = savings.getLastDepositDate().isAfter(LocalDateTime.now().minusDays(7));
            }

            if (!hasDepositedThisWeek) {
                if (savings == null) {
                    savings = new Savings();
                    savings.setUser(member);
                    savings.setChama(chama);
                }

                // Deduct penalty from savings
                savings.setBalance(savings.getBalance().subtract(penaltyAmount));
                savingsRepository.save(savings);

                // Record penalty transaction
                Transaction transaction = new Transaction();
                transaction.setUser(member);
                transaction.setChama(chama);
                transaction.setAmount(penaltyAmount);
                transaction.setType(TransactionType.PENALTY);
                transaction.setStatus(TransactionStatus.COMPLETED);
                transaction.setDescription("Penalty for missing weekly deposit");
                transaction.setTimestamp(LocalDateTime.now());
                transactionRepository.save(transaction);

                // Add penalty to Chama profit
                chama.setTotalProfit(chama.getTotalProfit().add(penaltyAmount));
                chamaRepository.save(chama);
            }
        }
    }
}
