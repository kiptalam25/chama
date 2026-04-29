package com.chama.system.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "savings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Savings {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chama_id")
    private Chama chama;

    private BigDecimal balance = BigDecimal.ZERO;

    private BigDecimal totalDeposited = BigDecimal.ZERO;

    private BigDecimal totalWithdrawn = BigDecimal.ZERO;

    private LocalDateTime lastDepositDate;

    private LocalDateTime lastWithdrawalDate;
}
