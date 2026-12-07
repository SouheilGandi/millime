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
public class DemNewMandModel {

private Long demNewMandId;

private LocalDate       demNewMandEmisDate;

private String          demNewMandInfoLibre;

private String          demNewMandGesMobile;

private String          demNewMandGesEmail;

private String          demNewMandSecMobile;

private String          demNewMandSecEmail;

private String  newMandPpTypePieceIdentCode;

private String      newMandPpTypePieceIdentNo;

private LocalDate   newMandPpTypePieceIdentDelivDate;

private String      newMandPpTypePieceIdentDelivLieu;

 private String     newMandPpTypePieceIdentAutorite;

private LocalDate   newMandPpTypePieceIdentExpireDateDate;

private String      newMandPpNom;

private String      newMandPpPrenom;

private String newMandPpAlias;

private LocalDate newMandPpNaissanceDate;

private String  newMandPpNaissanceLieu;

private Character  newMandPpGenre;

private String  newMandPpAdresse;

private String newMandPpEmail;

private String newMandPpTelMobileNo;

private Character newMandPpBoolTun;

private Character newMandPpBoolRes;

private Character newMandPpBoolAssujettiTva;

private Character newMandPpBoolAssujettiRs;

private Character  newMandPpBoolHandicapSign;

private Character  newMandPpMotifHandicapSign;

private String  newMandPpBoolPep;

private String newMandPpInfoLibre;

private StatutDemandeModel statutDemandeOuvCompte;

private UniteGestionModel uniteGestion;

private CompteModel compte;

private PpModel ppNewMand;

private PmModel pm;

private PpModel ppOldMand;

private String SysUser;
private String SysAction;
private LocalDate SysDate;
  
}
