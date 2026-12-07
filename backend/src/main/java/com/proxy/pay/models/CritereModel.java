package com.proxy.pay.models;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
public class CritereModel {

	/** The id. */
	private Long critereId;

	/** code */
	private String critereCode;

	/** designation*/
	private String critereDsg;

	private String critereInfoLibre;

	private String SysUser;
	private String SysAction;
	private String SysAdresseIp;
	private java.time.LocalDate SysDate;
}

// xCritereId
// xCritereCode
// xCritereDsg
// SysUser
// SysAction
// SysDate
