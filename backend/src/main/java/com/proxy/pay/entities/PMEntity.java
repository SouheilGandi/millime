package com.proxy.pay.entities;

import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.proxy.pay.repositories.enc.EncryptionEntityListener;

import jakarta.persistence.*;
import java.io.Serializable;


import lombok.*;

import jakarta.validation.constraints.NotNull;

/**
 * The Class PersonnePhysique.
 * 
 * @author brz
 */
@EntityListeners(EncryptionEntityListener.class)

@Data // setter & getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Table(name = "yPm", uniqueConstraints = {
        @UniqueConstraint(name = "UK_NUMPIECE_PM", columnNames = { "yPmPieceIdentiteNo",
                "xPieceIdentiteIdFk" }),

})

public class PMEntity  implements Serializable {

    @Id
    @Column(name = "yPmId")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long pmId;

    /** . */

    @NotNull
    @Column(name = "yPmPieceIdentiteNo", length = 20)
    private String pmNoPieceIdentite;

    /** Delivery date of the piece. */
    @NotNull
    @Column(name = "yPmPieceIdentiteDelivDate")
    private LocalDate pmDateDelivPieceIdentite;

    /** Delivery Place. */
    @NotNull
    @Column(name = "yPmPieceIdentiteDelivLieu", length = 64)
    private String pmLieuDelivPieceIdentite;

    /** Delivery authorithy. */
    @NotNull
    @Column(name = "yPmPieceIdentiteAutorite", length = 64)
    private String pmAutoritePieceIdentite;

    /** End of Validity date of the piece. */
    @Column(name = "yPmPieceIdentiteExpireDate")
    private LocalDate pmDateExpirePieceIdentite;

    /** The name. */
    @NotNull
    @Column(name = "yPmRaisonSociale", length = 64)
    private String pmRaisonSociale;

    /** The last name. */
   // @NotNull
    @Column(name = "yPmSigle", length = 64)
    private String pmSigle;

//     @Column(name = "yPmRaisonSocialeAr", length = 64)
//     private String pmRaisonSocialeAr;

//     /** The last name. */

//     @Column(name = "yPmSigleAr", length = 64)
//     private String pmSigleAr;

    @NotNull
    @Column(name = "yPmCreationDate")
    private LocalDate pmDateCreation;

    @NotNull
    @Column(name = "yPmCreationLieu", length = 64)
    private String pmLieuCreation;

    /** The adress Postal. */
    @NotNull
    @Column(name = "yPmAdresse", length = 64)
    private String pmAdresse;

    /** The mail. */
    @Column(name = "yPmEmail", length = 64)
    private String pmEmail;

    /** Mobile Number. */
    @NotNull

    @Column(name = "yPmTelNo", length = 13)
    private String pmNoTel;

    @Column(name = "yPmBoolTun")
    private boolean pmBoolTun;

    @Column(name = "yPmBoolResident")
    private boolean pmBoolResident;

    // @Column(name = "yPmBoolAssujettiRs")
    // private boolean pmBoolAssujettiRs;

    // @Column(name = "yPmBoolAssujettiTva")
    // private boolean pmBoolAssujettiTva;

    @Column(name = "yPmCessationActiviteDate")
    private LocalDate pmDateFinActivite;


    @Column(name = "yPmBoolTituExemptTva")
    private boolean pmBoolTituExemptTva;

    @Column(name = "yPmTituExemptTvaDateExpire")
    private LocalDate pmTituExemptTvaDateExpire;


    @Column(name = "yPmBoolTituExemptRs")
    private boolean pmBoolTituExemptRs;

    @Column(name = "yPmTituExemptRsDateExpire")
    private LocalDate pmTituExemptRsDateExpire;

    //pmMatriculeFiscal, pmVille, pmSiteWeb, pmBoolFatca 24/01/2024
    @Column(name = "yPmMatriculeFiscal")
    private String pmMatriculeFiscal;

    @Column(name = "yPmAffiliationNo", length = 20)
    private String pmAffiliationNo;

    @Column(name = "yPmMcc", length = 4)
    private String pmMcc;


    @Column(name = "yPmVille")
    private String pmVille;

    @Column(name = "yPmSiteWeb")
    private String pmSiteWeb;

    @Column(name = "yPmBoolFatca")
    private boolean pmBoolFatca;


    @Column(name = "yPmBoolCommerce")
    private boolean pmBoolCommerce;
    

    @Column(name = "yPmInfoLibre", length = 64)
    private String pmInfoLibre;

      @Column(name = "SysUser", length = 32)
      private String SysUser;
      @Column(name = "SysAction", length = 32)
      private String SysAction;
      @Column(name = "SysAdresseIp", length = 32)
      private String SysAdresseIp;
      @Column(name = "SysDate" )
      private LocalDate SysDate;
      

    @JsonIgnoreProperties(value = "personesp", allowSetters = true, allowGetters = false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xNationaliteIdFk",foreignKey = @ForeignKey(name = "FK_PM_NATIONALITE") , insertable = false, updatable = true)
    private NationaliteEntity nationalite;

    @JsonIgnoreProperties(value = { "personesm" }, allowSetters = true, allowGetters = false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xActiviteIdFk", foreignKey = @ForeignKey(name = "FK_PM_ACTIVITE") ,insertable = false, updatable = true)
    private ActiviteEntity activite;

    @JsonIgnoreProperties(value = { "personesm" }, allowSetters = true, allowGetters = false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xSituationJudiciaireIdFk",foreignKey = @ForeignKey(name = "FK_PM_SITUATIONJUDICIAIRE") , insertable = false, updatable = true)
    private SituationJudiciaireEntity situationJudiciaire;

    @JsonIgnoreProperties(value = { "personesm" }, allowSetters = true, allowGetters = false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xFormeJuridiqueIdFk",foreignKey = @ForeignKey(name = "FK_PM_FORMEJURIDIQUE") , insertable = false, updatable = true)
    private FormeJuridiqueEntity formeJuridique;

    @JsonIgnoreProperties(value = { "personesm" }, allowSetters = true, allowGetters = false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xPieceIdentiteIdFk",foreignKey = @ForeignKey(name = "FK_PM_PIECEIDENTITE") ,insertable = false, updatable = true)
    private PieceIdentiteEntity pieceIdentite;

    @JsonIgnoreProperties(value = { "docinx", "personnemTitu", "personnepTitu",
            "personnepMand" }, allowSetters = true, allowGetters = false)
    @OneToMany(mappedBy = "personnemTitu", fetch = FetchType.LAZY)
    @JsonIgnore

    private List<DocInYEntity> dociny;

    @JsonIgnoreProperties(value = { "personnep", "personnem" }, allowSetters = true, allowGetters = false)
    @OneToOne(mappedBy = "personnem", fetch = FetchType.LAZY)
    private AgentEntity agent;

	@JsonIgnoreProperties(value={"personnemTitu"}, allowSetters=true, allowGetters=false)
    @OneToMany(mappedBy = "personnemTitu",fetch = FetchType.LAZY)
	@JsonIgnore

	private List<DemNewAdrTituEntity> demNewAdrTitus;

    // @OneToMany(mappedBy = "pm",fetch = FetchType.LAZY)
	// @JsonIgnore
	// private List<PmAffiliationEntity> affiliations;


    @OneToMany(mappedBy = "personnem", fetch = FetchType.LAZY)
    @JsonIgnore

    private List<DemFinActiviteEntity> demFinActivites;


}
