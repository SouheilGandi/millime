package com.proxy.pay.models;


import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class RechargeResponseDto {
    private boolean success;
    private String message;
    private String reference;
    private BigDecimal commissionHt;
    private BigDecimal commissionTtc;
    private BigDecimal tva;
    private List<String> ticketCodes;
    private String chifcoReference;
}