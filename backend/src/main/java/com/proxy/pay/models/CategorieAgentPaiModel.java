package com.proxy.pay.models;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
public class CategorieAgentPaiModel {
	
	/** The id. */
	private Long xCategorieAgentPaiId;

	/** code */
	private String xCategorieAgentPaiCode;


	/** designation*/
	private String xCategorieAgentPaiDsg;

	private String xCategorieAgentPaiInfoLibre;
}

// xCategorieAgentPaiId
// xCategorieAgentPaiCode
// xCategorieAgentPaiDsg
// SysUser
// SysAction
// SysDate
