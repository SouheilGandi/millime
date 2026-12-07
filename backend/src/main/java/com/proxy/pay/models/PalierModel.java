package com.proxy.pay.models;


import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
public class PalierModel {

	private Long comPalierId;

	private int comPalierNo;

	private double comPalierConstante;

	private double comPalierCoefDirect;

	private java.math.BigDecimal comPalierBorneInf;

	private java.math.BigDecimal comPalierBorneSup;

	private Long comId;

	private String SysUser;
    private String SysAction;
    private String SysAdresseIp;
    private LocalDate SysDate;

}


