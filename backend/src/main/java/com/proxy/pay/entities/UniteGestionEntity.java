package com.proxy.pay.entities;

import java.io.Serializable;

import java.time.LocalDate;
import java.util.List;

import jakarta.persistence.*;
import lombok.Data;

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
@Table(name = "xUniteGestion")
public class UniteGestionEntity implements Serializable {

	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	/** The id. */
	@Column(name = "xUniteGestionId")
	private Long uniteGestionId;

	/** code*/
	@NotNull
	@Column(name = "xUniteGestionCode",length=8,unique=true)
	private String uniteGestionCode;

	/** designation */
	@NotNull
	@Column(name = "xUniteGestionDsg",length=64)
	private String uniteGestionDsg;

    @JsonIgnoreProperties(value={"uniteGestion","insFin"}, allowSetters=true, allowGetters=false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xAgenceIdFk", foreignKey = @ForeignKey(name = "FK_UNITEGESTION_AGENCE"),insertable = false, updatable=true)
    private AgenceEntity agence;


	@ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xStatutUniteOrgIdFk", foreignKey = @ForeignKey(name = "FK_UNITEGESTION_STATUTUNITEORG"), insertable = false, updatable = true)
    private StatutUniteOrgEntity statut;


    @JsonIgnoreProperties(value={"devise","uniteGestion"}, allowSetters=true, allowGetters=false)
    @OneToMany(mappedBy = "uniteGestion",fetch = FetchType.LAZY)
	@JsonIgnore

	private List<CaisseEntity> caisses;

    @JsonIgnoreProperties(value={"personnep","personnem","modeOuvCompte","niveauCompte","uniteGestion","statutDemandeOuvCompte"}, allowSetters=true, allowGetters=false)
    @OneToMany(mappedBy = "uniteGestion",fetch = FetchType.LAZY)
	@JsonIgnore

	private List<DemNewCompteEntity> demandeOuvComptes;

	@JsonIgnoreProperties(value={"personnep","personnem","modeOuvCompte","niveauCompte","uniteGestion","statutDemandeOuvCompte"}, allowSetters=true, allowGetters=false)
    @OneToMany(mappedBy = "uniteGestion",fetch = FetchType.LAZY)
	@JsonIgnore

	private List<DemNewMandEntity> demNewMands;
	
	@JsonIgnoreProperties(value={"personnep","personnem","uniteGestion","comptey","motifCloCompte","modeCloCompte"}, allowSetters=true, allowGetters=false)
    @OneToMany(mappedBy = "uniteGestion",fetch = FetchType.LAZY)
	@JsonIgnore

	private List<DemCloCompteEntity> demandeCloComptes;

	@JsonIgnoreProperties(value={"personnep","personnem","uniteGestion"}, allowSetters=true, allowGetters=false)
    @OneToMany(mappedBy = "uniteGestion",fetch = FetchType.LAZY)
	@JsonIgnore

	private List<DemNewAdrTituEntity> demNewAdrTitus;

	@JsonIgnoreProperties(value={"personnep","personnem","uniteGestion"}, allowSetters=true, allowGetters=false)
    @OneToMany(mappedBy = "uniteGestion",fetch = FetchType.LAZY)
	@JsonIgnore

	private List<DemFinActiviteEntity> demFinActivites;


	@JsonIgnoreProperties(value={"uniteGestionProvider"}, allowSetters=true, allowGetters=false)
    @OneToMany(mappedBy = "uniteGestionProvider",fetch = FetchType.LAZY)
	@JsonIgnore

	private List<TransactionEntity> uniteGestionProviders;

	// @JsonIgnoreProperties(value={"uniteGestionProvider"}, allowSetters=true, allowGetters=false)
    // @OneToMany(mappedBy = "uniteGestionReceiver",fetch = FetchType.LAZY)
	// @JsonIgnore
	// private List<TransactionEntity> uniteGestionReceivers;

	@JsonIgnoreProperties(value={"uniteGestionProvider"}, allowSetters=true, allowGetters=false)
    @OneToMany(mappedBy = "uniteGestion",fetch = FetchType.LAZY)
	@JsonIgnore

	private List<RoleEntity> roles;

	@OneToMany(mappedBy = "uniteGestion",fetch = FetchType.LAZY)
    @JsonIgnore

    private List<ReclamEntity> reclams;



	@Column(name = "SysUser", length = 32)
    private String SysUser;
    @Column(name = "SysAction", length = 32)
    private String SysAction;
    @Column(name = "SysAdresseIp", length = 32)
    private String SysAdresseIp;
    @Column(name = "SysDate" )
    private LocalDate SysDate;
	

}
