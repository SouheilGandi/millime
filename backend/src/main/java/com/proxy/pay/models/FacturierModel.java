package com.proxy.pay.models;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
public class FacturierModel {
	
	/** The id. */
	private Long xFacturierId;

	/** code */
	private String xFacturierCode;


	/** designation*/
	private String xFacturierDsg;

	private AgregateurModel agregateur;
}

// xFacturierId
// xFacturierCode
// xFacturierDsg
// SysUser
// SysAction
// SysDate
