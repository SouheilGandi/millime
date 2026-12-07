package com.proxy.pay.models;


import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class TicketPurchaseRequestDto {
    @NotBlank
    private String operator;

    @NotNull
    @DecimalMin("1.00")
    private BigDecimal amount;

    @NotNull
    @Min(1)
    @Max(500)
    private Integer numberOfVouchers;

    private String purchaseReference;
}