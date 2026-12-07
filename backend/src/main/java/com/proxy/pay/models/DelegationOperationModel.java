package com.proxy.pay.models;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
public class DelegationOperationModel {

	private Long delegationOperationId;

	private java.time.LocalDateTime delegationOperationDate;

	private String delegationOperationInfoLibre;

	private Long typeOperationId;

	private Long categorieAgentPaiId;

	private Long niveauCompteId;

	private String SysUser;
	private String SysAction;
	private String SysAdresseIp;
	private java.time.LocalDate SysDate;

}


