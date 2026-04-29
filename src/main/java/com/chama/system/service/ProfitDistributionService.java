package com.chama.system.service;

import com.chama.system.entity.*;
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
public class ProfitDistributionService {
    private final ChamaRepository chamaRepository;
    private final SavingsRepository savingsRepository;
    private final TransactionRepository transactionRepository;

    @Transactional
    public void distributeProfit(Long chamaId) {
        Chama chama = chamaRepository.findById(chamaId).orElseThrow();
        BigDecimal totalProfit = chama.getTotalProfit();
        BigDecimal totalSavings = chama.getTotalSavings();

        if (totalProfit.compareTo(BigDecimal.ZERO) <= 0 || totalSavings.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }

        List<Savings> allSavings = savingsRepository.findByChamaId(chamaId);

        for (Savings savings : allSavings) {
            // Profit share = (Member Savings / Total Chama Savings) * Total Profit
            BigDecimal memberShare = savings.getBalance()
                    .multiply(totalProfit)
                    .divide(totalSavings, 2, BigDecimal.ROUND_HALF_UP);

            if (memberShare.compareTo(BigDecimal.ZERO) > 0) {
                savings.setBalance(savings.getBalance().add(memberShare));
                savingsRepository.save(savings);

                // Record transaction
                Transaction transaction = new Transaction();
                transaction.setUser(savings.getUser());
                transaction.setChama(chama);
                transaction.setAmount(memberShare);
                transaction.setType(TransactionType.PROFIT_DISTRIBUTION);
                transaction.setStatus(TransactionStatus.COMPLETED);
                transaction.setTimestamp(LocalDateTime.now());
                transactionRepository.save(transaction);
            }
        }

        // Reset Chama profit after distribution
        chama.setTotalProfit(BigDecimal.ZERO);
        chamaRepository.save(chama);
    }
}
