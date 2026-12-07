package com.proxy.pay.models;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
public class CompteIndicCompteYModel {
	
	/** The id. */
	private Long indicCompteYId;

	/** code */
	private String indicCompteYCode;

	/** designation*/
	private String indicCompteYDsg;

	private String indicCompteInfoLibre;

}

// xIndicCompteYId
// xIndicCompteYCode
// xIndicCompteYDsg
// SysUser
// SysAction
// SysDate
