package com.proxy.pay.entities;

import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonInclude;

import jakarta.persistence.*;

import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;


import lombok.*;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

/**
 * The Class PersonnePhysique.
 * 
 * @author brz
 */
@Data // setter & getter
@NoArgsConstructor
@AllArgsConstructor
@Builder

@JsonInclude(JsonInclude.Include.NON_EMPTY)


public class CompteExtended {

    @Id
    @Column(name = "yCompteId")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long compteId;

    @NonNull
    // @Digits(integer = 20, fraction = 0)
    @Column(name = "yCompteRib", length = 20, unique = true)
    private String compteRib;

    @NotNull
    @Column(name = "yCompteIntitule", length = 64)
    private String compteIntitule;

    // @NotNull
    // @Column(name = "yCompteOuvMode")
    // private Character compteOuvMode;

    /** Delivery date of the piece. */
    @NotNull
    @Column(name = "yCompteOuvDate")
    private LocalDate compteOuvDate;

    @Column(name = "yCompteOuvInfo", length = 64)
    private String compteOuvInfo;

    @Column(name = "yDocInDateExpire")
    private LocalDate docInDateExpire;

    @Column(name = "yCompteCloDate")
    private LocalDate compteCloDate;

    @Column(name = "yCompteCloMotif", length = 64)
    private String compteCloMotif;

    @Column(name = "yCompteCloInfo", length = 64)
    private String compteCloInfo;

    @NonNull
    @Digits(integer = 18, fraction = 3)
    @Column(name = "yCompteSolde")
    private Float compteSolde;

        @Column(name = "SysUser", length = 32)
      private String SysUser;
     @Column(name = "SysAction", length = 32)
      private String SysAction;
     @Column(name = "SysAdresseIp", length = 32)
      private String SysAdresseIp;
     @Column(name = "SysDate" )
      private LocalDate SysDate;
      

    //@JsonIgnoreProperties(value = { "comptePersonnePMand","comptePersonnePTitu", "nationalite","profession","pieceIdentite" }, allowSetters = true, allowGetters = false)
    @JsonIgnoreProperties(value = { "comptePersonnePMand","comptePersonnePTitu", }, allowSetters = true, allowGetters = false)

    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "yPpIdTituFk",foreignKey = @ForeignKey(name = "FK_COMPTE_PP"), insertable = false, updatable = true)
    private PPEntity personnePTitu;


    @JsonIgnoreProperties(value = { "comptePersonnePMand","comptePersonnePTitu"}, allowSetters = true, allowGetters = false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "yPpIdMandFk",foreignKey = @ForeignKey(name = "FK_COMPTE_PPMAND"), insertable = false, updatable = true)
    private PPEntity personnePMand;

    @JsonIgnoreProperties(value = { "comptePersonneMtitu" }, allowSetters = true, allowGetters = false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "yPmIdTituFk",foreignKey = @ForeignKey(name = "FK_COMPTE_PM"), insertable = false, updatable = true)
    private PMEntity personneMTitu;

    @JsonIgnoreProperties(value = "comptey", allowSetters = true, allowGetters = false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xStatutCompteIdFk",foreignKey = @ForeignKey(name = "FK_STATUT_COMPTE"), insertable = false, updatable = true)
    private StatutCompteEntity statutCompte;

    @JsonIgnoreProperties(value = { "comptey" }, allowSetters = true, allowGetters = false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xDeviseIdFk", foreignKey = @ForeignKey(name = "FK_COMPTE_DEVISE"), insertable = false, updatable = true)

    private DeviseEntity devise;

    @JsonIgnoreProperties(value = { "comptey" }, allowSetters = true, allowGetters = false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xNiveauCompteIdFk",foreignKey = @ForeignKey(name = "FK_COMPTE_NIVCOMPTE"), insertable = false, updatable = true)
    private NiveauCompteEntity niveauCompte;

  
    @JsonIgnoreProperties(value = { "demOuvCompteMands", "modeOuvCloCompte", "comptey", "demandeOuvComptes" }, allowSetters = true, allowGetters = false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xModeOuvCompteIdFk", foreignKey = @ForeignKey(name = "FK_COMPTE_MODOUV_COMPTE"),insertable = false, updatable = true)
    private ModeOuvCompteEntity modeOuvCompte;

    @JsonIgnoreProperties(value = { "comptey" }, allowSetters = true, allowGetters = false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xModeCloCompteIdFk", foreignKey = @ForeignKey(name = "FK_MODCLO_COMPTE"),insertable = false, updatable = true)
    private ModeCloCompteEntity modeCloCompte;

    @JsonIgnoreProperties(value = { "personnep", "personnem", "statutDemandeCloCompte", "uniteGestion", "comptey",
            "motifCloCompte", "modeCloCompte" }, allowSetters = true, allowGetters = false)
    @OneToMany(mappedBy = "comptey", fetch = FetchType.LAZY)
    private List<DemCloCompteEntity> demandeCloComptes;

   // @JsonIgnoreProperties(value = { "compte" }, allowSetters = true, allowGetters = false)
    @OneToOne(mappedBy = "compte", fetch = FetchType.LAZY)
    //@JsonIgnore

    private WalletEntity wallet;


    @JsonIgnoreProperties(value = { "comptey" }, allowSetters = true, allowGetters = false)
    @OneToMany(mappedBy = "comptey", fetch = FetchType.LAZY)
    @JsonIgnore

    private List<DocInYEntity> dociny;
    
}
