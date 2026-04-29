package com.chama.system.entity;

import com.chama.system.enums.ChamaStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "chamas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Chama {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String name;

    private String description;

    @Column(unique = true)
    private String paybill;

    @Column(unique = true)
    private String tillNumber;

    @Column(unique = true)
    private String accountNumber;

    @Enumerated(EnumType.STRING)
    private ChamaStatus status = ChamaStatus.PENDING;

    private LocalDateTime registrationDate = LocalDateTime.now();

    private BigDecimal totalSavings = BigDecimal.ZERO;

    private BigDecimal totalLoans = BigDecimal.ZERO;

    private BigDecimal totalProfit = BigDecimal.ZERO;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "settings_id")
    private ChamaSettings settings;

    @OneToMany(mappedBy = "chama", cascade = CascadeType.ALL)
    private List<User> members = new ArrayList<>();
}
