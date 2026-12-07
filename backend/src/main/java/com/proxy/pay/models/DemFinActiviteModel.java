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
public class DemFinActiviteModel {

private Long demFinActiviteId;

private LocalDate       demFinActiviteEmisDate;



private String  newMandPpTypePieceIdentCode;

private String newMandPpTelMobileNo;

private Character newMandPpBoolTun;

private Character newMandPpBoolRes;


private StatutDemandeModel statutDemandeOuvCompte;

private UniteGestionModel uniteGestion;

private PpModel ppNewMand;

private PmModel pm;


private String SysUser;
private String SysAction;
private LocalDate SysDate;
  
}
