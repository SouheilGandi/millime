package com.proxy.pay.models;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
public class FormeJuridiqueModel {
	
	/** The id. */
	private Long formeJuridiqueId;

	/** code */
	private String formeJuridiqueCode;



	/** designation*/
	private String formeJuridiqueDsg;

	private String SysUser;
	private String SysAction;
	private String SysAdresseIp;
	private java.time.LocalDate SysDate;

}
