package com.proxy.pay.models;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
public class OppModel {
	
	/** The id. */
	private Long xOppId;

	/** code */
	private String xOppCode;


	/** designation*/
	private String xOppDsg;
}

// xOppId
// xOppCode
// xOppDsg
// SysUser
// SysAction
// SysDate
