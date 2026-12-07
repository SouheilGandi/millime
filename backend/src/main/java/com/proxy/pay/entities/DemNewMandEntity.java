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

@ToString(of={"demNewMandId","newMandPpTypePieceIdentNo"})
@Data // setter & getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Table(name = "wDemNewMand")
public class DemNewMandEntity  implements Serializable {
    
    @Id
    @Column(name = "wDemNewMandId")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long demNewMandId;

    @NotNull
    @Column(name = "wDemNewMandEmisDate")
    private LocalDate demNewMandEmisDate;

    @Column(name = "wDemNewMandInfoLibre", length = 64)
    private String demNewMandInfoLibre;

    @Column(name = "wDemNewMandGesMobile", length = 13)
    private String demNewMandGesMobile;

    @Column(name = "wDemNewMandGesEmail", length = 64)
    private String demNewMandGesEmail;

    @Column(name = "wDemNewMandSecMobile", length = 13)
    private String demNewMandSecMobile;

    @Column(name = "wDemNewMandSecEmail", length = 64)
    private String demNewMandSecEmail;    

    @Column(name = "wNewMandPpTypePieceIdentCode", length = 8)
    private String newMandPpTypePieceIdentCode;

    @Column(name = "wNewMandPpPieceIdentNo", length = 20)
    private String  newMandPpTypePieceIdentNo;

    @Column(name = "wNewMandPpPieceIdentDelivDate")
    private LocalDate newMandPpTypePieceIdentDelivDate;

    @Column(name = "wNewMandPpPieceIdentDelivLieu", length = 64)
    private String newMandPpTypePieceIdentDelivLieu;

    @Column(name = "wNewMandPpPieceIdentAutorite", length = 64)
    private String newMandPpTypePieceIdentAutorite;

    @Column(name = "wNewMandPpPieceIdentExpireDate")
    private LocalDate newMandPpTypePieceIdentExpireDateDate;

    @Column(name = "wNewMandPpNom", length = 64)
    private String newMandPpNom;

    @Column(name = "wNewMandPpPrenom", length = 64)
    private String newMandPpPrenom;

    @Column(name = "wNewMandPpAlias", length = 64)
    private String newMandPpAlias;

    @Column(name = "wNewMandPpNaissanceDate")

    private LocalDate newMandPpNaissanceDate;

    @Column(name = "wNewMandPpNaissanceLieu", length = 64)
    private String  newMandPpNaissanceLieu;

    @Column(name = "wNewMandPpGenre")
    private Character  newMandPpGenre;

    @Column(name = "wNewMandPpAdresse", length = 64)
    private String  newMandPpAdresse;

    @Column(name = "wNewMandPpEmail", length = 64)
    private String newMandPpEmail;

    @Column(name = "wNewMandPpTelMobileNo", length = 13)
    private String newMandPpTelMobileNo;

    @Column(name = "wNewMandPpBoolTun")
    private Character newMandPpBoolTun;

    @Column(name = "wNewMandPpBoolRes")
    private Character newMandPpBoolRes;
    

    @Column(name = "wNewMandPpBoolExemptTva")
    private Character newMandPpBoolAssujettiTva;

 
    @Column(name = "wNewMandPpBoolExemptRs")
    private Character newMandPpBoolAssujettiRs;
             
    @Column(name = "wNewMandPpBoolHandicapSign")
    private Character  newMandPpBoolHandicapSign;


    @Column(name = "wNewMandPpMotifHandicapSign")
    private Character  newMandPpMotifHandicapSign;

    @Column(name = "wNewMandPpBoolPep")
    private boolean  newMandPpBoolPep;

    @Column(name = "wNewMandPpInfoLibre", length = 20)
    private String newMandPpInfoLibre;

    @Column(name = "wNewMandPpBoolVip")
    private boolean  newMandPpBoolVip;

    @Column(name = "wNewMandPpBoolExemptFatca")
    private boolean  newMandPpBoolFatca;


    @Column(name = "wNewMandPpResident")
    private boolean newMandPpResident;


    @NotNull
    @Column(name = "wDemNewMandCanal", length = 8)
    private String demNewMandCanal;
    

    @Column(name = "wNewMandPpExemptTvaExpireDate", length = 8)
    private String newMandPpExemptTvaExpireDate;

    @Column(name = "wNewMandPpExemptRsExpireDate", length = 8)
    private String newMandPpExemptRsExpireDate;

    @Column(name = "wNewMandPpxNationaliteCodeNum", length = 3)
    private String newMandPpxNationaliteCodeNum;

    @Column(name = "wNewMandPpxProfessionCode", length = 8)
    private String newMandPpxProfessionCode;

    @JsonIgnoreProperties(value={"demNewMand"}, allowSetters=true, allowGetters=false)
    @OneToMany(mappedBy = "demNewMand",cascade=CascadeType.PERSIST,fetch = FetchType.LAZY)
    private List<DemOuvCompteMandDocEntity> demOuvCompteMandDocs;                                         
        
	@JsonIgnoreProperties(value = { "demOuvCompteMand,demNewMand" }, allowSetters = true, allowGetters = false)
	@ManyToOne(fetch = FetchType.LAZY)

	@JoinColumn(name = "xStatutDemNewMandIdFk",foreignKey=@ForeignKey(name="FK_WDEMNEWMAND_STATUTDEM"), insertable = false, updatable = true)
	private StatutDemandeEntity statutDemande;

    @JsonIgnoreProperties(value = { "demOuvCompteMand,demNewMand" }, allowSetters = true, allowGetters = false)
	@ManyToOne(fetch = FetchType.LAZY)

	@JoinColumn(name = "xUniteGestionIdFk",foreignKey=@ForeignKey(name="FK_WDEMNEWMAND_UNITE_GESTION"), insertable = false, updatable = true)
	private UniteGestionEntity uniteGestion;

    @JsonIgnoreProperties(value = { "demOuvCompteMand,demNewMand" }, allowSetters = true, allowGetters = false)
	@ManyToOne(fetch = FetchType.LAZY)

	@JoinColumn(name = "yCompteIdFk",foreignKey=@ForeignKey(name="FK_WDEMNEWMAND_COMPTE"),insertable = false, updatable = true)
    private CompteEntity compte;
    
    
    // @JsonIgnoreProperties(value = { "demOuvCompteMand,demNewMand" }, allowSetters = true, allowGetters = false)
	// @ManyToOne(fetch = FetchType.LAZY)
	// @JoinColumn(name = "yPpIdFkNewMand",foreignKey=@ForeignKey(name="FK_WDEMNEWMAND_PPMAND"), insertable = false, updatable = true)
	// private PPEntity ppNewMand;

    @JsonIgnoreProperties(value = { "demOuvCompteMand,demNewMand" }, allowSetters = true, allowGetters = false)
	@ManyToOne(fetch = FetchType.LAZY)

	@JoinColumn(name = "yPmIdFkTitu",foreignKey=@ForeignKey(name="FK_WDEMNEWMAND_PMTITU"), insertable = false, updatable = true)
	private PMEntity pmTitu;

    @JsonIgnoreProperties(value = { "demOuvCompteMand,demNewMand" }, allowSetters = true, allowGetters = false)
	@ManyToOne(fetch = FetchType.LAZY)

	@JoinColumn(name = "yPpIdFkTitu",foreignKey=@ForeignKey(name="FK_WDEMNEWMAND_PPTITU"), insertable = false, updatable = true)
	private PPEntity ppTitu;

    @JsonIgnoreProperties(value = { "demOuvCompteMand,demNewMand" }, allowSetters = true, allowGetters = false)
	@ManyToOne(fetch = FetchType.LAZY)

	@JoinColumn(name = "yPpIdFkOldMand",foreignKey=@ForeignKey(name="FK_WDEMNEWMAND_PPOLDMAND"), insertable = false, updatable = true)
	private PPEntity ppOldMand;


        @Column(name = "SysUser", length = 32)
      private String SysUser;
     @Column(name = "SysAction", length = 32)
      private String SysAction;
     @Column(name = "SysAdresseIp", length = 32)
      private String SysAdresseIp;
     @Column(name = "SysDate" )
      private LocalDate SysDate;
      
    

}