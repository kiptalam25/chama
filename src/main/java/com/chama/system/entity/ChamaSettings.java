package com.chama.system.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "chama_settings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChamaSettings {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private BigDecimal mandatoryWeeklyDeposit = BigDecimal.ZERO;

    private BigDecimal latePenaltyAmount = BigDecimal.valueOf(100);

    private BigDecimal transactionFee = BigDecimal.valueOf(10);

    private BigDecimal loanInterestRate = BigDecimal.valueOf(10); // Percentage

    private Integer loanDurationMonths = 12;

    private BigDecimal registrationFee = BigDecimal.ZERO;
}
