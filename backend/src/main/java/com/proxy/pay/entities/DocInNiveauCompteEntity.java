package com.proxy.pay.entities;

import java.io.Serializable;

import java.time.LocalDate;
import java.util.List;

import jakarta.persistence.*;
import lombok.Data;

import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.proxy.pay.models.DocInNiveauCompteModel;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * The Class Activity.
 * 
 * @author brz
 */
@ToString
@Data // setter & getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Table(name = "xDocInNiveauCompte")
public class DocInNiveauCompteEntity implements Serializable {

	
	@Id
	@Column(name = "xDocInNiveauCompteId")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	/** The id. */
	private Long docInNiveauCompteId;

// xNiveauCompteIdFk
// xDocInIdFk

	@JsonIgnoreProperties(value={"docInNiveauComptes"}, allowSetters=true, allowGetters=false)
	@ManyToOne(fetch = FetchType.LAZY )
	@JoinColumn(name = "xTypeOpIdFk", foreignKey = @ForeignKey(name = "FK_DOCINNIVCPTE_TYPEOP"),insertable = false, updatable=true)
	private TypeOpEntity operation;
		
	@JsonIgnoreProperties(value={"docInNiveauComptes","comptey"}, allowSetters=true, allowGetters=false)
	@ManyToOne(fetch = FetchType.LAZY )
	@JoinColumn(name = "xNiveauCompteIdFk", foreignKey = @ForeignKey(name = "FK_DOCINNIVCPTE_NIVCPTE"),insertable = false, updatable=true)
	private NiveauCompteEntity niveauCompte;

	@JsonIgnoreProperties(value={"dociny","docInNiveauComptes","demOuvCompteMandDocs"}, allowSetters=true, allowGetters=false)
    @ManyToOne(fetch = FetchType.LAZY )
	@JoinColumn(name = "xDocInIdFk", foreignKey = @ForeignKey(name = "FK_DOCINNIVCPTE_DOCIN"),insertable = false, updatable=true)
	private DocInEntity docIn;

	@Column(name = "SysUser", length = 32)
      private String SysUser;
     @Column(name = "SysAction", length = 32)
      private String SysAction;
     @Column(name = "SysAdresseIp", length = 32)
      private String SysAdresseIp;
     @Column(name = "SysDate" )
           private LocalDate SysDate;
    
     public DocInNiveauCompteModel toModel() {
     	DocInNiveauCompteModel model = new DocInNiveauCompteModel();
     	model.setNiveauCompte(this.niveauCompte != null ? this.niveauCompte.toModel() : null);
     	model.setDocIn(this.docIn != null ? this.docIn.toModel() : null);
     	model.setSysUser(this.SysUser);
     	model.setSysAction(this.SysAction);
     	model.setSysDate(this.SysDate);
     	return model;
     }
    
    }
