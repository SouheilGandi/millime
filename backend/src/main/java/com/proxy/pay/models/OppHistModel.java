package com.proxy.pay.models;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
public class OppHistModel {
	
	/** The id. */
	private Long xOppHistId;

	/** code */
	private String xOppHistCode;


	/** designation*/
	private String xOppHistDsg;
}

// xOppHistId
// xOppHistCode
// xOppHistDsg
// SysUser
// SysAction
// SysDate
