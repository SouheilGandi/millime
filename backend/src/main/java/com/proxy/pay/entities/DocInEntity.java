package com.proxy.pay.entities;


import jakarta.persistence.*;

import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonInclude;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDate;
import java.util.*;
import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.*;
import com.proxy.pay.models.DocInModel;

@ToString
@Data // setter & getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Table(name = "xDocIn")

public class DocInEntity  implements Serializable {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "xDocInId")
    private Long docInId ;

   
	@NotNull
	@Column(name = "xDocInCode",length=8,unique=true)
	/**  code*/
	private String docInCode;

	@NotNull
	@Column(name = "xDocInDsg",length=64)
	/** Description*/
	private String docInDsg;
////////présence
    @NotNull
    @Column(name = "xDocInBoolPresencePpTituSign")
    private Character docInBoolSignTitul;

    //@NotNull
    @Column(name = "xDocInBoolPresencePpTituOnly")
    private Character docInBoolPresencePpTituOnly;
      
    @NotNull
    @Column(name = "xDocInBoolPresencePmTitu")
    private Character docInBoolPm;

    @NotNull
    @Column(name = "xDocInBoolPresencePpMand")
    private Character docInBoolMandataire;
  
    @NotNull
    @Column(name = "xDocInBoolPresencePpHeritier")
    private Character docInBoolHeritier;

    // @NotNull
    // @Column(name = "xDocInBoolDistant")
    // private boolean docInBoolDistant;

    //18 sept 22
    //O P N respect Obligatoire oPtionnel Non requis
   // @Builder.Default
////////ligne
    @NotNull
    @Column(name = "xDocInBoolLignePpTituSign")
    private Character docInBoolLignePpTituSign;

   // @Builder.Default
    @NotNull
    @Column(name = "xDocInBoolLignePpTituOnly")
    private Character docInBoolLignePpTituOnly;

    //@Builder.Default
    @NotNull
    @Column(name = "xDocInBoolLignePmTitu")
    private Character docInBoolLignePmTitu;

   // @Builder.Default
    @NotNull
    @Column(name = "xDocInBoolLignePpMand")
    private Character docInBoolLignePpMand;

    @Column(name = "xDocInParam")
    private int docInParam;

    //@NotNull
    @Column(name = "xDocInRelanceNbrJour")
    @Max(999)
    private Integer docInDelaiRelance;

    @NotNull
    @Column(name = "xDocInBoolTypePieceIdent")
    private Character docInBoolTypePieceIdent;

    @Column(name = "SysUser", length = 32)
    private String SysUser;
    @Column(name = "SysAction", length = 32)
    private String SysAction;
    @Column(name = "SysAdresseIp", length = 32)
    private String SysAdresseIp;
    @Column(name = "SysDate" )
    private LocalDate SysDate;

   // @NotNull
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "xTypePieceIdentIdFk",foreignKey = @ForeignKey(name = "FK_DOCIN_TYPEPIECEIDENT") , updatable = true)
    private PieceIdentiteEntity pieceIdentite;

    

    @JsonIgnoreProperties(value={"docInx","demOuvCompteMand"}, allowSetters=true, allowGetters=false)
    @OneToMany(mappedBy = "docInx",fetch = FetchType.LAZY)
    private List<DemOuvCompteMandDocEntity> demOuvCompteMandDocs;
     
    @JsonIgnoreProperties(value={"personnem","personnep"}, allowSetters=true, allowGetters=false)
    @OneToMany(mappedBy = "docin",fetch = FetchType.LAZY)
    private List<DocInYEntity> dociny;

    @JsonIgnoreProperties(value={"docIn","demOuvCompteMand"}, allowSetters=true, allowGetters=false)
    @OneToMany(mappedBy = "docIn",fetch = FetchType.LAZY,  cascade=CascadeType.PERSIST )
 private List<DocInNiveauCompteEntity> docInNiveauComptes;

 public DocInModel toModel() {
  DocInModel model = new DocInModel();
  model.setDocInId(this.docInId);
  model.setDocInCode(this.docInCode);
  model.setDocInDsg(this.docInDsg);
  model.setDocInBoolSignTitul(this.docInBoolSignTitul == 'O');
  model.setDocInBoolPm(this.docInBoolPm == 'O');
  model.setDocInBoolMandataire(this.docInBoolMandataire == 'O');
  model.setDocInBoolHeritier(this.docInBoolHeritier == 'O');
  model.setDocInDelaiRelance(this.docInDelaiRelance);
  model.setSysUser(this.SysUser);
  model.setSysAction(this.SysAction);
  model.setSysAdresseIp(this.SysAdresseIp);
  model.setSysDate(this.SysDate);
  return model;
 }

}
