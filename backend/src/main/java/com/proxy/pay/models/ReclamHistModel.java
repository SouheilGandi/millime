package com.proxy.pay.models;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
public class ReclamHistModel {
	
	/** The id. */
	private Long xReclamHistId;

	/** code */
	private String xReclamHistCode;


	/** designation*/
	private String xReclamHistDsg;
}

// xReclamHistId
// xReclamHistCode
// xReclamHistDsg
// SysUser
// SysAction
// SysDate
