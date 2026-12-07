package com.proxy.pay.models;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
public class SwitchModel {

	/** The id. */
	private Long switchPaiId;

	/** code */
	private String switchPaiCode;

	/** designation*/
	private String switchPaiDsg;

	private boolean switchPaiBoolSibtel;

	private boolean switchPaiBoolMonetique;

	private boolean switchPaiBoolMobile;

	private String switchPaiInfoLibre;

	private String SysUser;
	private String SysAction;
	private String SysAdresseIp;
	private java.time.LocalDate SysDate;

}

// xSwitchId
// xSwitchCode
// xSwitchDsg
// SysUser
// SysAction
// SysDate
