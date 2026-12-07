package com.proxy.pay.models;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.*;

@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
public class StatutDemandeModel {

	private Long statutDemandeId;

	private String statutDemandeCode;

	private String statutDemandeDsg;

	private Boolean statutDemandeBoolNewCompte;

	private Boolean statutDemandeBoolCloCompte;

	private Boolean statutDemandeBoolNewMand;

	private Boolean statutDemandeBoolNewAdrTitu;

	private Boolean statutDemandeBoolFinActivite;

	private Boolean statutDemandeBoolVerrou;

	private String SysUser;
    private String SysAction;
    private String SysAdresseIp;
    private LocalDate SysDate;

}
