package com.proxy.pay.models;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.*;

@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
public class ProfessionModel {
	
	/** The id. */
	private Long professionId;

	/** code */
	private String professionCode;

	/** Designation */
	   private String professionDsg;

	   private String SysUser;
	   private String SysAction;
	   private String SysAdresseIp;
	   private java.time.LocalDate SysDate;

}
