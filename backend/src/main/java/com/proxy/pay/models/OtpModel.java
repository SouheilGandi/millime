package com.proxy.pay.models;


import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
public class OtpModel {

	private Long otpId;
	private String otpNo;
    private LocalDateTime otpCreationDateTime; 
    private int otpExpireDelaiSwitch;

    private int otpExpireDelaiInsFin;
    private BigDecimal otpMontAutorise;
    private WalletModel wallet;
	
}

