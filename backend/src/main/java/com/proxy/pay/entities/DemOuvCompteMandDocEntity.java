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
@Table(name = "wDocIn")
public class DemOuvCompteMandDocEntity  implements Serializable {

    @Id
    @Column(name = "wDocInId")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long demOuvCompteMandDocId; 
   
    @Column(name = "wDocInTituPpTypePieceIdentCode",length=8)
    private String docInTituPpPieceIdentiteCode;
    
    @Column(name = "wDocInTituPpPieceIdentNo",length=20)
    private String docInTituPpPieceIdentiteNo;
   
    @Column(name = "wDocInTituPmTypePieceIdentCode",length=8)
    private String docInTituPmPieceIdentiteCode;
    @Column(name = "wDocInTituPmPieceIdentNo",length=20)
    private String docInTituPmPieceIdentiteNo;

    @Column(name = "wDocInMandPpTypePieceIdentCode",length=8)
    private String docInMandPpPieceIdentiteCode;        
    @Column(name = "wDocInMandPpPieceIdentNo",length=20)
    private String docInMandPpPieceIdentiteNo;
    
    @Column(name = "wDocInCompteRib",length=20)
    private String docInCompteRib;

    @Column(name = "wDocInImageScanPath",length=128)
    private String docInImageScanPath;


    @Transient
    @Column(name = "wDocInImageScan",length=100000)
    private byte[] docInImageScan;

    @Column(name = "wDocInInfoLibre",length=64)
    private String docInInfoLibre;

    @Column(name = "wDocInDelivDate",length=64)
    LocalDate docInDelivDate;     

    @Column(name = "wDocInExpireDate",length=64)
    LocalDate docInExpireDate;  

    @Column(name = "wDocInEffetDate",length=64)
    LocalDate docInEffetDate;

    @Column(name = "wDocInRelanceDate",length=64)
    LocalDate docInRelanceDate;

    
//@JsonIgnoreProperties(value={"niveauCompte","uniteGestion","statutDemandeOuvCompte","modeOuvCompte"}, allowSetters=true, allowGetters=false)
    @JsonIgnoreProperties(value={"demOuvCompteMandDocs"}, allowSetters=true, allowGetters=false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "wDemNewCompteIdFk",foreignKey = @ForeignKey(name = "FK_DEMOUVCOMPTEMANDDOC_DEMNEWCOMPTE"),insertable = true, updatable=true)
    private DemNewCompteEntity demNewCompte;//demOuvCompteMand;


    @JsonIgnoreProperties(value={"demOuvCompteMandDocs"}, allowSetters=true, allowGetters=false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "wDemNewMandIdFk",foreignKey = @ForeignKey(name = "FK_DEMOUVCOMPTEMANDDOC_DEMNEWMAND"),insertable = true, updatable=true)
    private DemNewMandEntity demNewMand;

    @JsonIgnoreProperties(value={"demOuvCompteMandDocs"}, allowSetters=true, allowGetters=false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "wDemNewAdrTituIdFk",foreignKey = @ForeignKey(name = "FK_DEMOUVCOMPTEMANDDOC_DEMNEWADRTITU"),insertable = true, updatable=true)
    private DemNewAdrTituEntity demNewAdrTitu;

   
   
    @JsonIgnoreProperties(value={"demOuvCompteMandDocs"}, allowSetters=true, allowGetters=false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "wDemFinActiviteIdFk",foreignKey = @ForeignKey(name = "FK_DEMOUVCOMPTEMANDDOC_DEMFINACTIVITE"),insertable = true, updatable=true)
    private DemFinActiviteEntity demFinActivite;
   
    
   
    @JsonIgnoreProperties(value={"demOuvCompteMandDocs","docInNiveauComptes","dociny"}, allowSetters=true, allowGetters=false)
    @ManyToOne   (fetch = FetchType.LAZY)
    @JoinColumn(name = "xDocInIdFk",foreignKey = @ForeignKey(name = "FK_DEMOUVCOMPTEMANDDOC_DOCIN"),insertable = true, updatable=true)
    private DocInEntity docInx;








        @Column(name = "SysUser", length = 32)
      private String SysUser;
     @Column(name = "SysAction", length = 32)
      private String SysAction;
     @Column(name = "SysAdresseIp", length = 32)
      private String SysAdresseIp;
     @Column(name = "SysDate" )
      private LocalDate SysDate;
      
}
