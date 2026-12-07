package com.proxy.pay.models;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
public class FacturierCritereModel {

	/** The id. */
	private Long facturierCritereId;

	private String facturierCritereCode;

	private String facturierCritereDsg;

	private String facturierCritereType;

	private boolean facturierCritereBoolDefaut;

	private boolean facturierCritereBoolFavori;

	private Long facturierId;

	private Long critereId;

	private String SysUser;
	private String SysAction;
	private String SysAdresseIp;
	private java.time.LocalDate SysDate;
}
