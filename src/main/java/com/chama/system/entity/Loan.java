package com.chama.system.entity;

import com.chama.system.enums.LoanStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "loans")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Loan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chama_id")
    private Chama chama;

    private BigDecimal principalAmount;

    private BigDecimal interestRate;

    private BigDecimal totalRepayable;

    private BigDecimal amountPaid = BigDecimal.ZERO;

    private BigDecimal balance;

    @Enumerated(EnumType.STRING)
    private LoanStatus status = LoanStatus.PENDING;

    private LocalDateTime applicationDate = LocalDateTime.now();

    private LocalDateTime approvalDate;

    private LocalDateTime dueDate;

    private String purpose;
}
