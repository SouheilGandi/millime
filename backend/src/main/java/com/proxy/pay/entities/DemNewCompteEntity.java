package com.proxy.pay.entities;


import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.io.Serializable;

import jakarta.persistence.*;

import lombok.*;
import jakarta.validation.constraints.NotNull;


/**
 * The Class PersonnePhysique.
 * 
 * @author brz
 */
//@ToString
@Data // setter & getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Table(name = "wDemNewCompte")
public class DemNewCompteEntity  implements Serializable {

    @Id
    @Column(name = "wDemNewCompteId")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long demOuvCompteMandId;

    @NotNull
    @Column(name = "wDemNewCompteEmisDate")
   // @JsonFormat(pattern = "dd-MM-yyyy")

    private LocalDate demOuvCompteMandEmisDate;

    @Column(name = "wDemNewCompteInfoLibre", length = 64)
    private String demOuvCompteMandInfoLibre;

    @Column(name = "wTituPpTypePieceIdentCode", length = 8)
    private String tituPpPieceIdentiteCode;

    @Column(name = "wTituPpPieceIdentNo", length = 20)
    private String tituPpPieceIdentiteNo;

    @Column(name = "wTituPpPieceIdentDelivDate")
    private LocalDate tituPpPieceIdentiteDelivDate;


    @Column(name = "wTituPpPieceIdentDelivLieu", length = 64)
    private String tituPpPieceIdentiteDelivLieu;
    @Column(name = "wDemNewComptePpBoolBlack")
    private boolean wDemNewComptePpBoolBlack;

    @Column(name = "wDemNewComptePmBoolBlack")
    private boolean wDemNewComptePmBoolBlack;

    @Column(name = "wDemNewComptePpMandBoolBlack")
    private boolean wDemNewComptePpMandBoolBlack;

    @Column(name = "wTituPpPieceIdentAutorite", length = 64)
    private String tituPpPieceIdentiteAutorite;

    @Column(name = "wTituPpPieceIdentExpireDate")
    private LocalDate tituPpPieceIdentiteExpireDate;


    @Column(name = "wTituPpNom", length = 64)
    private String tituPpNom;

    @Column(name = "wTituPpPrenom", length = 64)
    private String tituPpPrenom;

    @Column(name = "wTituPpAlias", length = 64)
    private String tituPpAlias;

    @Column(name = "wTituPpNaissanceDate")
    private LocalDate tituPpNaissanceDate;

    @Column(name = "wTituPpNaissanceLieu", length = 64)
    private String tituPpNaissanceLieu;

    @Column(name = "wTituPpNationaliteCodeNum", length = 3)
    private String tituPpNationaliteCodeNum;

    @Column(name = "wTituPpProfessionCode", length = 8)
    private String tituPpProfessionCode;

    @Column(name = "wTituPpGenre")
    private Character tituPpGenre;

    @Column(name = "wTituPpAdresse", length = 64)
    private String tituPpAdresse;
    @Column(name = "wTituPpEmail", length = 64)
    private String tituPpEmail;

    @Column(name = "wTituPpTelNo", length = 13)
    private String tituPpTelMobileNo;

    @Column(name = "wTituPpBoolTun")
    private boolean tituPpBoolTun;

    @Column(name = "wTituPpBoolResident")
    private boolean tituPpBoolResident;



    @Column(name = "wTituPpBoolExemptTva")
    private boolean tituPpBoolExemptTva;
    
    @Column(name = "wTituPpBoolExemptRs")
    private boolean tituPpBoolExemptRs;
    
    @Column(name = "wTituPpBoolPep")
    private boolean tituPpBoolPep;

    @Column(name = "wTituPpBoolVip")
    private boolean tituPpBoolVip;
      
    @Column(name = "wTituPpBoolExemptFatca")
    private boolean tituPpBoolFatca;


/////////////////08 juin 2022/////////////

    @Column(name = "wTituPpBoolHandicapSign")
    private boolean tituPpBoolHandicap;

             
    @Column(name = "wTituPpMotifHandicapSign")
    private String tituPpMotifHandicap;

/////////////////08 juin 2022/////////////

             
@Column(name = "wTituPpBoolCommerce")
private Boolean  tituPpBoolCommerce;
             
@Column(name = "wTituPmBoolCommerce")
private Boolean  tituPmBoolCommerce;
             
@Column(name = "wMandPpBoolCommerce")
private Boolean  mandPpBoolCommerce;



    @Column(name = "wTituPpInfoLibre", length = 64)
    private String tituPpInfoLibre;

    @Column(name = "wTituPmTypePieceIdentCode", length = 8)
    private String tituPmPieceIdentiteCode;

    @Column(name = "wTituPmPieceIdentNo", length = 20)
    private String tituPmPieceIdentiteNo;

    

    @Column(name = "wTituPmPieceIdentDelivDate")
    private LocalDate tituPmPieceIdentiteDelivDate;


    @Column(name = "wTituPmPieceIdentDelivLieu", length = 64)
    private String tituPmPieceIdentiteDelivLieu;

    @Column(name = "wTituPmPieceIdentAutorite", length = 64)
    private String tituPmPieceIdentiteAutorite;
    
    
    @Column(name = "wTituPmPieceIdentExpireDate")
    private LocalDate tituPmPieceIdentiteExpireDate;


    @Column(name = "wTituPmRaisonSociale", length = 64)
    private String tituPmRaisonSociale;

    @Column(name = "wTituPmSigle", length = 64)
    private String tituPmSigle;

    
    @Column(name = "wTituPmCreationDate")
    private LocalDate tituPmCreationDate;
    
    @Column(name = "wTituPmCreationLieu", length = 64)
    private String tituPmCreationLieu;
    
    @Column(name = "wTituPmNationaliteCodeNum", length = 3)
    private String tituPmNationaliteCodeNum;
    
    
       
    @Column(name = "wTituPmFormeJuridiqueCode", length = 8)
    private String tituPmFormeJuridiqueCode;
    
    @Column(name = "wTituPmActiviteCode", length = 8)
    private String tituPmActiviteCode;
    
    @Column(name = "wTituPmSituationJudiciaireCode", length = 8)
    private String tituPmSituationJudiciaireCode;
    
    @Column(name = "wTituPmAdresse", length = 64)
    private String tituPmAdresse;
    
    @Column(name = "wTituPmEmail", length = 64)
    private String tituPmEmail;
    
    @Column(name = "wTituPmTelNo", length = 13)
    private String tituPmTelNo;
    
    @Column(name = "wTituPmBoolTun")
    private Character tituPmBoolTun;

    @Column(name = "wTituPmBoolResident")
    private Character tituPmBoolResident;
  
    @Column(name = "wTituPmInfoLibre", length = 64)
    private String tituPmInfoLibre; 
    ///////////25 01 2024
    @Column(name = "wTituPmMatriculeFiscal")
    private String tituPmMatriculeFiscal;
    
    ///////////21 07 2024
    @Column(name = "wTituPmAffiliationNo")
    private String tituPmAffiliationNo;

    @Column(name = "wTituPmMcc")
    private String tituPmMcc;        

    @Column(name = "wTituPmVille")
    private String tituPmVille;

    @Column(name = "wTituPmSiteWeb")
    private String tituPmSiteWeb;

    @Column(name = "wTituPmBoolExemptFatca")
    private boolean tituPmBoolFatca;


    @Column(name = "wTituPmBoolExemptTva")
    private boolean tituPmBoolExemptTva;

    @Column(name = "wTituPmBoolExemptRs")
    private boolean tituPmBoolExemptRS;

    /////////////////
    
    @NotNull
    @Column(name = "wMandPpTypePieceIdentCode", length = 8)
    private String mandPpPieceIdentiteCode;
    @NotNull
    @Column(name = "wMandPpPieceIdentNo", length = 8)
    private String mandPpPieceIdentiteNo;

  
    @Column(name = "wMandPpBoolExemptTva")
    private boolean mandPpBoolExemptTva;

    @Column(name = "wMandPpBoolExemptRs")
    private boolean mandPpBoolExemptRs;

    @Column(name = "wMandPpBoolPep")
    private boolean mandPpBoolPep;
      
    @Column(name = "wMandPpBoolVip")
    private boolean mandPpBoolVip;
      
    @Column(name = "wMandPpBoolExemptFatca")
    private boolean mandPpBoolFatca;
  
    @Column(name = "wMandPpPieceIdentDelivDate")
    private LocalDate mandPpPieceIdentiteDelivDate;

  
    @Column(name = "wMandPpPieceIdentDelivLieu",length = 64)
    private String mandPpPieceIdentiteDelivLieu;
   
    
    @Column(name = "wMandPpPieceIdentAutorite",length = 64)
    private String mandPpPieceIdentiteAutorite;
    
    
 
    @Column(name = "wMandPpPieceIdentExpireDate")
   // @JsonFormat(pattern = "dd-MM-yyyy")

    private LocalDate mandPpPieceIdentiteExpireDate;
    
    @NotNull
    @Column(name = "wMandPpNom",length = 64)
    private String mandPpNom;
    
    @NotNull
    @Column(name = "wMandPpPrenom",length = 64)
    private String mandPpPrenom;
    
    @Column(name = "wMandPpAlias",length = 64)
    private String mandPpAlias;
    
    @NotNull
    @Column(name = "wMandPpNaissanceDate")
    //@JsonFormat(pattern = "dd-MM-yyyy")

    private LocalDate mandPpNaissanceDate;
    
    @Column(name = "wMandPpNaissanceLieu",length = 64)
    private String mandPpNaissanceLieu;
    
    
    @Column(name = "wMandPpNationaliteCodeNum",length = 3)
    private String mandPpNationaliteCodeNum;

    @Column(name = "wMandPpProfessionCode",length = 8)
    private String mandPpProfessionCode;
    @Column(name = "wMandPpAdresse",length = 64)
    private String mandPpAdresse;
    @Column(name = "wMandPpEmail",length = 64)
    private String mandPpEmail;
    @Column(name = "wMandPpTelMobileNo",length = 13)
    private String mandPpTelMobileNo;   
                                         
    @Column(name = "wMandPpGenre")
    private Character mandPpGenre;
                                         
    @Column(name = "wMandPpBoolTun")
    private Character mandPpBoolTun;
                                         
    @Column(name = "wMandPpBoolResident")
    private Character mandPpBoolResident;
       
    @Column(name = "wMandPpBoolHandicapSign")
    private Character mandPpBoolHandicapSign;


    @Column(name = "wMandPpMotifHandicapSign",length = 64)
    private String mandPpMotifHandicapSign;


    @Column(name = "wMandPpInfoLibre",length = 64)
    private String mandPpInfoLibre;   

    @NonNull        
    @Column(name = "wDemNewCompteGesMobile",length=13)
    private String walletNoTelGestion;

    @Column(name = "wDemNewCompteGesEmail",length = 64)
    private String walletEmailGestion;    

    
    @Column(name = "wDemNewCompteSecMobile",length=13)
    private String demNewCompteGesSecours;

    @Column(name = "wDemNewCompteSecEmail",length = 64)
    private String demNewCompteEmailSecours;   


    // @Column(name = "wMandPpBoolExemptTvaExpireDate",length = 8)
    // private String mandPpBoolExemptTvaExpireDate;  

    // @Column(name = "wMandPpBoolExemptRsExpireDate",length = 8)
    // private String mandPpBoolExemptRsExpireDate;  

    // @Column(name = "wTituPpBoolExemptTvaExpireDate",length = 8)
    // private String tituPpBoolExemptTvaExpireDate;  

    // @Column(name = "wTituPpBoolExemptRsExpireDate",length = 8)
    // private String tituPpBoolExemptRsExpireDate;  

    // @Column(name = "wTituPmBoolExemptTvaExpireDate",length = 8)
    // private String tituPmBoolExemptTvaExpireDate;  

    // @Column(name = "wTituPmBoolExemptRsExpireDate",length = 8)
    // private String tituPmBoolExemptRsExpireDate;  
    
    @Transient
    private String demNewCompteLang;

    //@Transient
    private String params;


    @JsonIgnoreProperties(value = { "demOuvCompteMands" }, allowSetters = true, allowGetters = false)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "xStatutDemandeIdFk", foreignKey = @ForeignKey(name = "FK_WDEM_STATUTDEM"), updatable = true)
    private StatutDemandeEntity statutDemandeOuvCompte;
    @JsonIgnoreProperties(value = { "demandeOuvComptes" }, allowSetters = true, allowGetters = false)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "xUniteGestionIdFk", foreignKey = @ForeignKey(name = "FK_WDEM_UNITE_GESTION"), insertable = false, updatable = true)
    private UniteGestionEntity uniteGestion;

    @JsonIgnoreProperties(value = { "demOuvCompteMands" }, allowSetters = true, allowGetters = false)
	@ManyToOne(fetch = FetchType.LAZY)

	@JoinColumn(name = "xNiveauCompteIdFk",foreignKey=@ForeignKey(name="FK_WDEM_NIVCOMPTE"),insertable = false, updatable = true)
    private NiveauCompteEntity niveauCompte;
    
    public void setNiveauCompte(NiveauCompteEntity n){

        if( n.getDemOuvCompteMands() == null )
                n.setDemOuvCompteMands(new ArrayList<DemNewCompteEntity>());

        n.getDemOuvCompteMands().add(this);
        this.niveauCompte=n;

        

    }


	// @PrePersist
	// private void prePersist() {
    //     //
    //     if (niveauCompte!=null ){
    //      if( niveauCompte.getDemOuvCompteMands() == null )
    //         niveauCompte.setDemOuvCompteMands(new ArrayList<DemNewCompteNewMandEntity>());
        
    //         niveauCompte.getDemOuvCompteMands().add(this);
         
          
            

	// 	System.out.println("prePersist called");
    //     //demOuvCompteMands.forEach(c -> c.setNiveauCompte(this));
    //     }
	// }


    @JsonIgnoreProperties(value = { "demOuvCompteMands" }, allowSetters = true, allowGetters = false)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "xModeOuvCompteIdFk", foreignKey = @ForeignKey(name = "FK_WDEM_MODEOUV"), insertable = false, updatable = true)
    private ModeOuvCompteEntity modeOuvCompte;
////////////////////////    

    @JsonIgnoreProperties(value={"demNewCompte"}, allowSetters=true, allowGetters=false)
    @OneToMany(mappedBy = "demNewCompte",cascade=CascadeType.PERSIST,fetch = FetchType.LAZY)
    private List<DemOuvCompteMandDocEntity> demOuvCompteMandDocs;

////nov 2022
    // @JsonIgnoreProperties(value={"demande"}, allowSetters=true, allowGetters=false)
    // @OneToMany(mappedBy = "demande",cascade=CascadeType.PERSIST,fetch = FetchType.LAZY)
    // private List<AgentEntity> agent;

    @JsonIgnoreProperties(value={"demandes"}, allowSetters=true, allowGetters=false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "yAgentPaiIdFk",foreignKey=@ForeignKey(name="FK_WDEM_AGENT"),insertable = false, updatable=true)
    private AgentEntity agent;


     @Column(name = "SysUser", length = 32)
      private String SysUser;
     @Column(name = "SysAction", length = 32)
      private String SysAction;
     @Column(name = "SysAdresseIp", length = 32)
      private String SysAdresseIp;
     @Column(name = "SysDate" )
      private LocalDate SysDate;
      

}
