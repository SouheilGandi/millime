package com.proxy.pay.models;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
public class ActiviteModel {

	/** The id. */
	private Long activiteId;

	/** code */
	private String activiteCode;

	/** designation*/
	private String activiteDsg;

	private String SysUser;
	private String SysAction;
	private String SysAdresseIp;
	private LocalDateTime SysDate;
}
