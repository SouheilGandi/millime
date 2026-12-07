package com.proxy.pay.models;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
public class DeviseModel {

	/** The id. */
	private Long deviseId;

	/** code */
	private String deviseCodeNum;

	/** code Alpha */
    private String deviseCodeAlpha;

    private String deviseLangue;

	/** designation*/
	private String deviseDsg;

    private int deviseNbrUnite;

    private int deviseNbrDec;

    private String deviseUniteX1;
    private String deviseUniteX2;
    private String deviseUniteX3;

    private String deviseFractionX1;
    private String deviseFractionX2;
    private String deviseFractionX3;

    private boolean deviseBoolPai;

    private String SysUser;
    private String SysAction;
    private String SysAdresseIp;
    private LocalDate SysDate;



}
