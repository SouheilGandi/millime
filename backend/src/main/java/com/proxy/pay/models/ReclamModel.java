package com.proxy.pay.models;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
public class ReclamModel {
	
	/** The id. */
	private Long xReclamId;

	/** code */
	private String xReclamCode;


	/** designation*/
	private String xReclamDsg;
}

// xReclamId
// xReclamCode
// xReclamDsg
// SysUser
// SysAction
// SysDate
