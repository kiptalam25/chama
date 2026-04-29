package com.chama.system.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class StkPushRequest {
    private String phoneNumber;
    private BigDecimal amount;
    private String accountReference;
    private String transactionDesc;
}
