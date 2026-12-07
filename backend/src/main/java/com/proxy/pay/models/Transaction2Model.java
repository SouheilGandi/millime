package com.proxy.pay.models;

import java.math.BigDecimal;

import jakarta.persistence.Column;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@ToString
@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
public class Transaction2Model {

//paiement facture debut	
	private String ribBeneficiaire;
	private String facturierCode;
	private String critereCode;
	private String transFacturierCritereValue;
	private Long transAgregateurId;
//paiement facture fin
	private Long transId;
	private String telDonneur;
	private String telPassDonneur;

	private String telBeneficiaire;
	private String telPassBeneficiaire;


	private String pprDonneur;
	private String pprBeneficiaire;
	private String rprDonneur;
	private String rprBeneficiaire;


	private String institutionBenificiaire;
	private String institutionEmetteur;
	private String codeOperation;
	private String transTypeOpRef;

	private float soldeAvant;// soldes du
	private float soldeApres;// donneur d'ordre
	private float soldeBeneficiaireAvant;
	private float soldeBeneficiaireApres;

	private Boolean caissierGuichetier;

	private float montant;
	private float tva;
	private float commHT;
	private float transCommTtc;
	private float transCommNet;

	

	private float transCommTtcDO;
	private float transCommTtcBEN;

	private float transCommAgentPai;
	private float transCommInterchangeIn;
	private float transCommInterchangeOut;

	private float transCommSwitchPai;	
	private float transCommSwitchAgregateur;		
	
	

	private String transInfoLibre;
	private String paymentReference;
	private String receiverReference;

	private String transReference;

	private String nomBeneficiaire;
	private String prenomBeneficiaire;

	private String paymentDatetime;

	private String statusCode;
	private String montantEnLettres;

	private String transDoPassTypeIdent;
	private String transDoPassNomPrenom;
	private String transDoPassIdent;
	private String transDoPassTelMobileNo;


	private String transBenPassIdent;
	private String transBenPassTypeIdent;
	private String transBenPassNomPrenom;
	private String transBenPassTelMobileNo;

	private String transOTP;
	private String transJetonEmisExpireDate;
	private String transDoClientLettrageInfo;
	private String transProviderTerminalNo;

	private String canal;
	private String codeOp;

	private String qrCode;
	private String typeOpBoolQuiPaieCom;

    private float transCaisseSoldeAvant; 
    private float transCaisseSoldeApres; 

	 private String transClearingInCompte;
	 private BigDecimal transClearingInSoldeAvant;
	 private BigDecimal transClearingInSoldeApres;
	 private String transClearingOutCompte;
	 private BigDecimal transClearingOutSoldeAvant;
	 private BigDecimal transClearingOutSoldeApres;

	
}
