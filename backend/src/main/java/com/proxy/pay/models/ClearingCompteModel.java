package com.proxy.pay.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;


import lombok.Data;


import lombok.*;



@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
public class ClearingCompteModel {
	
	private Long clearingCompteId;

	private String clearingCompteNo;

	private String clearingCompteBoolInOut;

    private BigDecimal clearingCompteMontantAffecte; 

    private BigDecimal clearingCompteMontantApure; 
 
	private TypeOpModel  typeOp;

}
