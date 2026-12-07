package com.proxy.pay.entities;

import java.io.Serializable;

import java.time.LocalDate;
import java.util.List;

import jakarta.persistence.*;
import lombok.Data;

import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonIgnore;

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
@Table(name = "xModeCloCompte")
public class ModeCloCompteEntity implements Serializable {

	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	/** The id. */
	@Column(name = "xModeCloCompteId")
	private Long modeCloCompteId;

	/** code*/
	@NotNull
	@Column(name = "xModeCloCompteCode",length=8,unique=true)
	private String modeCloCompteCode;

	/** designation */
	@NotNull
	@Column(name = "xModeCloCompteDsg",length=64)
	private String modeCloCompteDsg;

	@Column(name = "xModeCloCompteInfoLibre",length=64)
	private String modeCloCompteInfoLibre;
	
	// @JsonIgnoreProperties(value={"modeCloCompte"}, allowSetters=true, allowGetters=false)
    // @ManyToOne(fetch = FetchType.LAZY)

    // @JoinColumn(name = "xModeOuvCompteIdFk",insertable = false, updatable=true)
    // private ModeOuvCompteEntity modeOuvCompte;


	@JsonIgnoreProperties(value={"personneP","personneM","statutCompte","devise","niveauCompte","modeOuvCompte","modeCloCompte"}, allowSetters=true, allowGetters=false)
    @OneToMany(mappedBy = "modeCloCompte",fetch = FetchType.LAZY)
	@JsonIgnore

	private List<CompteEntity> comptey;

	@JsonIgnoreProperties(value={"personnep","personnem","statutDemandeCloCompte","uniteGestion","comptey","motifCloCompte","modeCloCompte"}, allowSetters=true, allowGetters=false)
    @OneToMany(mappedBy = "modeCloCompte",fetch = FetchType.LAZY)
	@JsonIgnore


	private List<DemCloCompteEntity> demandeCloComptes;

	@JsonIgnoreProperties(value={"modeCloCompte","modeOuvCloCompte" }, allowSetters=true, allowGetters=false)
	@OneToMany(mappedBy = "modeCloCompte",fetch = FetchType.LAZY)
	@JsonIgnore


	private List<ModeOuvCloCompteEntity> modeOuvCloCompte;
	 

	@Column(name = "SysUser", length = 32)
      private String SysUser;
     @Column(name = "SysAction", length = 32)
      private String SysAction;
     @Column(name = "SysAdresseIp", length = 32)
      private String SysAdresseIp;
     @Column(name = "SysDate" )
      private LocalDate SysDate;
	
}
