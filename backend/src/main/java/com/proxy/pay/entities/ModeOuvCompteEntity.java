package com.proxy.pay.entities;

import java.io.Serializable;

import java.time.LocalDate;
import java.util.List;

import jakarta.persistence.*;
import lombok.Data;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * The Class Activity.
 * 
 * @author brz
 */

@Data // setter & getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Table(name = "xModeOuvCompte")
public class ModeOuvCompteEntity implements Serializable {

	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	/** The id. */
	@Column(name = "xModeOuvCompteId")
	private Long modeOuvCompteId;

	/** code*/
	@NotNull
	@Column(name = "xModeOuvCompteCode",length=8,unique=true)
	private String modeOuvCompteCode;

	/** designation */
	@NotNull
	@Column(name = "xModeOuvCompteDsg",length=64)
	private String modeOuvCompteDsg;



	@Column(name = "xModeOuvCompteInfoLibre",length=64)
	private String modeOuvCompteInfoLibre;






	//@JsonIgnoreProperties(value={"personneP","personneM","statutCompte","devise","niveauCompte","modeOuvCompte","modeCloCompte"}, allowSetters=true, allowGetters=false)
	@OneToMany(mappedBy = "modeOuvCompte",fetch = FetchType.LAZY)
	@JsonIgnore


	private List<CompteEntity> comptey;


	@JsonIgnoreProperties(value={"modeOuvCompte","modeOuvCloCompte" }, allowSetters=true, allowGetters=false)
	@OneToMany(mappedBy = "modeOuvCompte",fetch = FetchType.LAZY)
	@JsonIgnore


	private List<ModeOuvCloCompteEntity> modeOuvCloCompte;




	@JsonIgnoreProperties(value={"niveauCompte","uniteGestion","statutDemandeOuvCompte","modeOuvCompte"}, allowSetters=true, allowGetters=false)
    @OneToMany(mappedBy = "modeOuvCompte",fetch = FetchType.LAZY)
	@JsonIgnore


	private List<DemNewCompteEntity> demOuvCompteMands;

	@Column(name = "SysUser", length = 32)
      private String SysUser;
     @Column(name = "SysAction", length = 32)
      private String SysAction;
     @Column(name = "SysAdresseIp", length = 32)
      private String SysAdresseIp;
     @Column(name = "SysDate" )
      private LocalDate SysDate;
	

}
