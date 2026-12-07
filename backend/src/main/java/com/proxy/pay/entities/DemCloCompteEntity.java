package com.proxy.pay.entities;

import java.io.Serializable;

import java.time.LocalDate;

import jakarta.persistence.*;

import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;
import lombok.*;



@Data // setter & getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Table(name = "wDemCloCompte")
public class DemCloCompteEntity implements Serializable {

	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "wDemCloCompteId")
	private Long demCloCompteId;

	// @NotNull
	// @Column(name = "yDemandeCloCompteInitiateur")
	// private String demCloCompteInitiateur;

	@NotNull
	@Column(name="wDemCloCompteEmisDate")
	private LocalDate demCloCompteEmisDate;

	// @NotNull
	// @Column(name="yDemandeOuvCompteStatutDate")
	// private LocalDate demandeOuvCompteStatutDate;
	                
	@Column(name = "wDemCloCompteInfoLibre",length=64)
	private String  demCloCompteInfoLibre;

	@NotNull
	@Column(name = "wDemCloCompteCanal",length=8)
	private String  demCloCompteCanal;

	

	@JsonIgnoreProperties(value={"demandeCloComptes"}, allowSetters=true, allowGetters=false)
    @ManyToOne(fetch = FetchType.LAZY)

	@JoinColumn(name = "xStatutDemandeIdFk", foreignKey = @ForeignKey(name = "FK_DEMCLO_STATUTDEM"),insertable = false, updatable=true)
	private StatutDemandeEntity statutDemande;
	
	@JsonIgnoreProperties(value={"demandeCloComptes"}, allowSetters=true, allowGetters=false)
    @ManyToOne(fetch = FetchType.LAZY)

	@JoinColumn(name = "xUniteGestionIdFk", foreignKey = @ForeignKey(name = "FK_DEMCLO_UNITEGESTION"),insertable = false, updatable=true)
	private UniteGestionEntity uniteGestion;
	
		

	@JsonIgnoreProperties(value={"demandeCloComptes"}, allowSetters=true, allowGetters=false)
    @ManyToOne(fetch = FetchType.LAZY)

	@JoinColumn(name = "yCompteIdFk", foreignKey = @ForeignKey(name = "FK_DEMCLO_COMPTE"),insertable = false, updatable=true)
	private CompteEntity comptey;

	@JsonIgnoreProperties(value={"demandeCloComptes"}, allowSetters=true, allowGetters=false)
	@ManyToOne(fetch = FetchType.LAZY)

	@JoinColumn(name = "xMotifCloCompteIdFk", foreignKey = @ForeignKey(name = "FK_DEMCLO_MOTIFCLOCPTE"),insertable = false, updatable=true)
	private MotifCloCompteEntity motifCloCompte;




	@JsonIgnoreProperties(value={"demandeCloComptes"}, allowSetters=true, allowGetters=false)
    @ManyToOne(fetch = FetchType.LAZY)

	@JoinColumn(name = "xModeCloCompteIdFk", foreignKey = @ForeignKey(name = "FK_DEMCLO_MODECLOCPTE"),insertable = false, updatable=true)
	private ModeCloCompteEntity modeCloCompte;
	
	
	
	@Column(name = "SysUser", length = 32)
      private String SysUser;
     @Column(name = "SysAction", length = 32)
      private String SysAction;
     @Column(name = "SysAdresseIp", length = 32)
      private String SysAdresseIp;
     @Column(name = "SysDate" )
      private LocalDate SysDate;
	

}
