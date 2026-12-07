package com.proxy.pay.models;

import java.util.List;

import com.proxy.pay.entities.CaisseEntity;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserKcDTO {
	private String id; 
    private String email;
    private String mobile;

    private String firstname;
    private String lastname;
    private String username;

    private Status statut;
    
   
    // private String phoneNumber;
    // private String socialId;


    private String agence;
    private String codeAgence;
    private String institution;
    private String codeInstitution;
    private String matricule;
    private String agentPaiCodeRegulateur;


    //private StructureType structureType;
    //private StructureSubtype structureSubtype;
    // private String sotugarFunction;
    // private String partnerCode;
    private String group; 
    
    private List<RoleDto> realmRoles;
    private UniteGestionModel uniteGestion;
    private CaisseModel caisse;
    private AgentModel agent;

    
    //private List<RoleDto> availableRealmRoles;
   
  
}
