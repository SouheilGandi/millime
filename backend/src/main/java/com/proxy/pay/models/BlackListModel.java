package com.proxy.pay.models;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
public class BlackListModel {
	
	/** The id. */
	private Long xBlackListId;

	/** code */
	private String xBlackListCode;


	/** designation*/
	private String xBlackListDsg;
}

// xBlackListId
// xBlackListCode
// xBlackListDsg
// SysUser
// SysAction
// SysDate
