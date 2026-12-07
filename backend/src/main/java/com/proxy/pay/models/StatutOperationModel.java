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
public class StatutOperationModel {
	
	/** The id. */
	private Long statutOperationId;

	/** code */
	private String statutOperationCode;

	/** Designation */
	   private String statutOperationDsg;

	   private Character statutTypeOpBoolVerrou;

	   private String SysUser;
	   private String SysAction;
	   private String SysAdresseIp;
	   private java.time.LocalDate SysDate;

}
