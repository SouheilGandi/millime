package com.proxy.pay.models;


import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class RechargeRequestDTO {

    @NotBlank
    @Pattern(regexp = "^\\+216[0-9]{8}$", message = "Phone number must be +216XXXXXXXX")
    private String phoneNumber;

    @NotBlank
    private String operator; // TT, OD, OT

    @NotBlank
    private String rechargeType; // LIGHT or TICKET

    @NotNull
    @DecimalMin("1.00")
    @DecimalMax("200.00")
    private BigDecimal amount;

    @Min(1)
    @Max(5)
    private Integer numberOfVouchers = 1;

    private Long walletId;
    private Long agentId;
    private Long agencyId;
}