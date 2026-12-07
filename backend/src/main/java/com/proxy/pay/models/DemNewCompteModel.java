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
public class DemNewCompteModel {
    
    private Long demNewCompteId;

    private LocalDate demNewCompteEmisDate;

    private String demNewCompteInfoLibre;

    private String tituPpPieceIdentiteCode;

    private String tituPpPieceIdentiteNo;

    private LocalDate tituPpPieceIdentiteDelivDate;

    private String tituPpPieceIdentiteDelivLieu;

    private String tituPpPieceIdentiteAutorite;

    private LocalDate tituPpPieceIdentiteExpireDate;

    private String tituPpNom;

    private String tituPpPrenom;

    private String tituPpAlias;

    private LocalDate tituPpNaissanceDate;

    private String tituPpNaissanceLieu;

    private String tituPpNationaliteCodeNum;

    private String tituPpProfessionCode;

    private Character tituPpGenre;

    private String tituPpAdresse;

    private String tituPpEmail;

    private String tituPpTelMobileNo;

    private boolean tituPpBoolTun;

    private boolean tituPpBoolResident;

    private boolean tituPpBoolAssujettiTva;

    private boolean tituPpBoolAssujettiRs;

    private boolean tituPpBoolPep;

    private boolean tituPpBoolHandicap;

    private String tituPpMotifHandicap;

    private String tituPpInfoLibre;

    private String tituPmPieceIdentiteCode;

    private String tituPmPieceIdentiteNo;

    private LocalDate tituPmPieceIdentiteDelivDate;

    private String tituPmPieceIdentiteDelivLieu;


    private String tituPmPieceIdentiteAutorite;

    private LocalDate tituPmPieceIdentiteExpireDate;

    private String tituPmRaisonSociale;

    private String tituPmSigle;

    private LocalDate tituPmCreationDate;

    private String tituPmCreationLieu;

    private String tituPmNationaliteCodeNum;

    private String tituPmFormeJuridiqueCode;


    private String tituPmActiviteCode;

    private String tituPmSituationJudiciaireCode;

    private String tituPmAdresse;

    private String tituPmEmail;

    private String tituPmTelNo;

    private Character tituPmBoolTun;

    private Character tituPmBoolResident;

    private Character tituPmBoolAssujettiTva;

    private Character tituPmBoolAssujettiRS;

    private String tituPmInfoLibre; 

    private String mandPpPieceIdentiteCode;

    private String mandPpPieceIdentiteNo;

    private boolean mandPpBoolPep;


    private LocalDate mandPpPieceIdentiteDelivDate;

    private String mandPpPieceIdentiteDelivLieu;

    private String mandPpPieceIdentiteAutorite;

    private LocalDate mandPpPieceIdentiteExpireDate;

    private String mandPpNom;

    private String mandPpPrenom;

    private String mandPpAlias;

    private LocalDate mandPpNaissanceDate;

    private String mandPpNaissanceLieu;

    private String mandPpNationaliteCodeNum;

    private String mandPpProfessionCode;

    private String mandPpAdresse;

    private String mandPpEmail;

    private String mandPpTelMobileNo;   

    private Character mandPpGenre;

    private Character mandPpBoolTun;

    private Character mandPpBoolResident;

    private Character mandPpBoolAssujettiTva;

    private Character mandPpBoolAssujettiRS;

    private Character mandPpBoolHandicapSign;

    private String mandPpMotifHandicapSign;

    private String mandPpInfoLibre;   

    private String walletNoTelGestion;

    private String walletEmailGestion;    

    private String demNewCompteGesSecours;

    private String demNewCompteEmailSecours;  
    
    private StatutDemandeModel statutDemandeOuvCompteModel;

    private UniteGestionModel uniteGestion;

    private NiveauCompteModel niveauCompte;

    private ModeOuvCloCompteModel modeOuvCloCompte;

    private DemOuvCompteMandDocModel demOuvCompteMandDoc;

    private AgentModel agent;

    
      private String SysUser;
      private String SysAction;
      private String SysAdresseIp;
      private LocalDate SysDate;
      

}
