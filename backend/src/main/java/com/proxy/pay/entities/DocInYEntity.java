package com.proxy.pay.entities;



import java.time.LocalDate;


import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonInclude;


import jakarta.persistence.*;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.io.Serializable;

import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import lombok.*;
/**
 * The Class PersonnePhysique.
 * 
 * @author brz */
@Data // setter & getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Table(name = "yDocin"
// indexes = {
// @Index(name = "mulitIndex1", columnList = "yPmIdFkTitu, yPpIdFkMand")
// },

// ,uniqueConstraints={
// @UniqueConstraint(name="UK_DOCIN_PPTITU",   
// columnNames={      //"yWalletIdFk", "yPmIdTituFk",   "yPpIdMandFk",    "yPpIdTituFk", "xDocInIdFk"    
// })

// }

)
public class DocInYEntity  implements Serializable {

    @Id
    @Column(name = "yDocInId")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
     private Long docInId;
    
	/** Delivery date of the piece. */
    @NotNull
    @Column(name = "yDocInDelivDate")
    private LocalDate docInDateDelivrance;

    @Column(name = "yDocInExpireDate")
    private LocalDate docInDateExpire;
   
    @NotNull
    @Column(name = "yDocInImageScanPath")
    private String docInImageScanPath;

    @Transient
    @Column(name = "DocInImageScan",length=100000)
    private byte[] docInYImageScan;

    @NotNull
    @Column(name = "yDocInImageScanFileName")
    private String savedFileName;

    @NotNull
    @Column(name = "yDocInEffetDate")
    private LocalDate docInDateEffet;

    @Column(name = "yDocInRelanceDate")
    private LocalDate docInDateRelance;
  
    @Column(name = "yDocInApprobationDate")
    private LocalDate docInDateApprobation;

    @Column(name = "yDocInBoolApprobation")
    private boolean docInApprouve;

    @Column(name = "SysUser", length = 32)
    private String SysUser;
    @Column(name = "SysAction", length = 32)
    private String SysAction;
    @Column(name = "SysAdresseIp", length = 32)
    private String SysAdresseIp;
    @Column(name = "SysDate" )
    private LocalDate SysDate;
      


    
    //@JsonIgnoreProperties(value={"dociny","docInNiveauComptes","demOuvCompteMandDocs"}, allowSetters=true, allowGetters=false)
    @JsonIgnoreProperties(value={"dociny"}, allowSetters=true, allowGetters=false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xDocInIdFk",foreignKey = @ForeignKey(name = "FK_DOCINY_DOCINX"),insertable=false, updatable=true)
    private DocInEntity docin;

    
	@JsonIgnoreProperties(value={"docinyMand","dociny","nationalite","profession"}, allowSetters=true, allowGetters=false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "yPpIdTituFk",foreignKey = @ForeignKey(name = "FK_DOCINY_PPTITU"),insertable = false, updatable=true)
    private PPEntity personnepTitu;

    @JsonIgnoreProperties(value={"docinyMand","nationalite","profession"}, allowSetters=true, allowGetters=false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "yPpIdMandFk",foreignKey = @ForeignKey(name = "FK_DOCINY_PPMAND"),insertable = false, updatable=true)
    private PPEntity personnepMand;
    
    @JsonIgnoreProperties(value={"docinyMand","dociny","nationalite","profession"}, allowSetters=true, allowGetters=false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "yPmIdTituFk",foreignKey = @ForeignKey(name = "FK_DOCINY_PMTITU"),insertable = false, updatable=true)
    private PMEntity personnemTitu;

    @JsonIgnoreProperties(value={"dociny","demandeCloComptes","niveauCompte","modeOuvCompte","personnePTitu","personneMTitu","personnePMand"}, allowSetters=true, allowGetters=false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "yCompteIdFk",foreignKey = @ForeignKey(name = "FK_DOCINY_COMPTE"),insertable = false, updatable=true)
    private CompteEntity comptey;


    @JsonIgnoreProperties(value={"dociny","demandeCloComptes","niveauCompte","modeOuvCompte","personnePTitu","personneMTitu","personnePMand"}, allowSetters=true, allowGetters=false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "yWalletIdFk",foreignKey = @ForeignKey(name = "FK_DOCINY_WALLET"),insertable = false, updatable=true)
    private WalletEntity wallet;






}
