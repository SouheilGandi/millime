package com.proxy.pay.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
public class StatutTransModel {
	
	/** The id. */
	private Long xStatutTransId;

	/** code */
	private String xStatutTransCode;


	/** designation*/
	private String xStatutTransDsg;
}

// xStatutTransId
// xStatutTransCode
// xStatutTransDsg
// SysUser
// SysAction
// SysDate
