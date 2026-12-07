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
public class AgentModel {
  private Long agentPaiId;
     
   private Character agentPaiCategorie;
   
   private String agentPaiCodeRegulateur;
    
   private String agentPaiCodeEtabPai;



   private LocalDate agentPaiDateDebRelation;
   
    
   private LocalDate agentPaiDateFinRelation;
   
    
   private String SysUser;
   private String SysAction;
   private LocalDate SysDate;


   
   private PpModel personnep;


   private PmModel personnem;

  
}
