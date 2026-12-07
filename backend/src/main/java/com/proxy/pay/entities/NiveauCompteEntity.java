package com.proxy.pay.entities;

import java.io.Serializable;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;

import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonIgnore;

import com.fasterxml.jackson.annotation.JsonInclude;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import com.proxy.pay.models.NiveauCompteModel;

/**
 * The Class Activity.
 * 
 * @author brz
 */

@ToString
@Data // setter & getter
@NoArgsConstructor
@AllArgsConstructor
//@Builder
@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@EqualsAndHashCode(exclude = {"modeOuvCloCompte"})

@Table(name = "xNiveauCompte")
public class NiveauCompteEntity implements Serializable {  

	

	@Override
    public int hashCode() {
        return 1;
    }

	
	@Id
	@Column(name = "xNiveauCompteId")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	/** The id. */
	private Long niveauCompteId;

	/** code*/
	@NotNull
	@Column(name = "xNiveauCompteCode",length=8,unique=true)
	private String niveauCompteCode;

	/** designation */
	@NotNull
	@Column(name = "xNiveauCompteDsg",length=64)
	private String niveauCompteDsg;


	@NotNull
    @Column(name = "xNiveauCompteBoolEnrolPp")
    private Character niveauCompteBoolEnrolPp;

	@NotNull
    @Column(name = "xNiveauCompteBoolEnrolPm")
    private Character niveauCompteBoolEnrolPm;

	@NotNull
    @Column(name = "xNiveauCompteBoolEnrolEkyc")
    private Character niveauCompteBoolEnrolEkyc;

	@NotNull
    @Column(name = "xNiveauCompteBoolEnrolKyc")
    private Character niveauCompteBoolEnrolKyc;

	@NotNull
    @Column(name = "xNiveauCompteBoolEnrolAgentD")
    private Character niveauCompteBoolEnrolAgentD;

	@NotNull
    @Column(name = "xNiveauCompteBoolEnrolAgentP")
    private Character niveauCompteBoolEnrolAgentP;

	@NotNull
    @Column(name = "xNiveauCompteBoolEnrolAgence")
    private Character niveauCompteBoolEnrolAgence;

	
	@Column(name = "SysUser", length = 32)
      private String SysUser;
     @Column(name = "SysAction", length = 32)
      private String SysAction;
     @Column(name = "SysAdresseIp", length = 32)
      private String SysAdresseIp;
     @Column(name = "SysDate" )
      private LocalDate SysDate;
	


	@Override
	public boolean equals(Object o) {
	System.out.println("comparing Niveau compte "+this.niveauCompteId );

    if (o == null || this.getClass() != o.getClass()) {
        return false;
	}
    return ((NiveauCompteEntity)o).niveauCompteId.equals(this.niveauCompteId);
}
	

	@OneToMany(mappedBy = "niveauCompte",fetch = FetchType.LAZY)
	//@JsonIgnoreProperties(value={"personneP","personneM","statutCompte","devise","niveauCompte","modeOuvCompte","modeCloCompte"}, allowSetters=true, allowGetters=false)
	@JsonIgnore

	private List<CompteEntity> comptey;
	@JsonIgnoreProperties(value={"niveauCompte","uniteGestion","statutDemandeOuvCompte","modeOuvCompte","demOuvCompteMandDocs"}, allowSetters=true, allowGetters=false)
    @OneToMany(mappedBy = "niveauCompte",fetch = FetchType.LAZY)
	@JsonIgnore

	private List<DemNewCompteEntity> demOuvCompteMands  = new ArrayList<>();

	@JsonIgnoreProperties(value={"docIn","personnep","personnem","modeOuvCompte","niveauCompte","uniteGestion","statutDemandeOuvCompte"}, allowSetters=true, allowGetters=false)
    @OneToMany(mappedBy = "niveauCompte",fetch = FetchType.LAZY, cascade=CascadeType.PERSIST)
	@JsonIgnore

	private List<DocInNiveauCompteEntity> docInNiveauComptes;
	
	@JsonIgnoreProperties(value={"niveauCompte,modeOuvCloCompte" }, allowSetters=true, allowGetters=false)
	@OneToMany(mappedBy = "niveauCompte",fetch = FetchType.LAZY)
	@JsonIgnore

	private List<ModeOuvCloCompteEntity> modeOuvCloCompte;
	 
	@JsonIgnoreProperties(value={"niveauCompte" }, allowSetters=true, allowGetters=false)
	@OneToMany(mappedBy = "niveauCompte",fetch = FetchType.LAZY)
	@JsonIgnore

	private List<NiveauCompteIndicCompteEntity> niveauCompteIndicComptes;

	@JsonIgnoreProperties(value={"niveauCompte" }, allowSetters=true, allowGetters=false)
	@OneToMany(mappedBy = "niveauCompte",fetch = FetchType.LAZY)
	@JsonIgnore

	private List<DelegationOperationEntity> delegations;


	public NiveauCompteModel toModel() {
		NiveauCompteModel model = new NiveauCompteModel();
		model.setNiveauCompteId(this.niveauCompteId);
		model.setNiveauCompteCode(this.niveauCompteCode);
		model.setNiveauCompteDsg(this.niveauCompteDsg);
		model.setNiveauCompteBoolEnrolPp(this.niveauCompteBoolEnrolPp);
		model.setNiveauCompteBoolEnrolPm(this.niveauCompteBoolEnrolPm);
		model.setNiveauCompteBoolEnrolEkyc(this.niveauCompteBoolEnrolEkyc);
		model.setNiveauCompteBoolEnrolKyc(this.niveauCompteBoolEnrolKyc);
		model.setNiveauCompteBoolEnrolAgentD(this.niveauCompteBoolEnrolAgentD);
		model.setNiveauCompteBoolEnrolAgentP(this.niveauCompteBoolEnrolAgentP);
		model.setNiveauCompteBoolEnrolAgence(this.niveauCompteBoolEnrolAgence);
		model.setSysUser(this.SysUser);
		model.setSysAction(this.SysAction);
		model.setSysDate(this.SysDate);
		return model;
	}


}
