package com.proxy.pay.models;


import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
public class RoleModel {

	private Long roleId;
	private String roleMatricule;
	private String rolePrenom;
	private String roleNom;

    private boolean roleBoolStatut;

    private boolean roleBoolGuichetier;

    private boolean roleBoolCaissier;

    private boolean roleBoolBackOffice;

    private boolean roleBoolClient;
    
	private String SysUser;

	private String SysAction;

	private String SysAdresseIp;

	private LocalDate SysDate;
    
    private UniteGestionModel uniteGestion;
    private AgentModel agentPai;
    private CaisseModel caisse;

}


