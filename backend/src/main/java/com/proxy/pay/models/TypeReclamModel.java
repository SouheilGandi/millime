package com.proxy.pay.models;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
public class TypeReclamModel {
	
	/** The id. */
	private Long typeReclamId;

	/** code */
	private String typeReclamCode;


	/** designation*/
	private String typeReclamDsg;

	
}

// xTypeReclamId
// xTypeReclamCode
// xTypeReclamDsg
// SysUser
// SysAction
// SysDate
