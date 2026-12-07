package com.proxy.pay.entities;

import java.time.LocalDate;
import java.util.List;

import jakarta.persistence.*;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.proxy.pay.config.ExceptionConstantes;
import com.proxy.pay.exception.MimException;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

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
@Table(name = "xStatutDemande")
public class StatutDemandeEntity  implements Serializable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	/** The id. */
	@Column(name = "xStatutDemandeId")
	private Long statutDemandeId;

	/** code */
	@NotNull
	@Column(name = "xStatutDemandeCode", length = 8, unique = true)
	private String statutDemandeCode;

	/** designation */
	@NotNull
	@Column(name = "xStatutDemandeDsg", length = 64)
	private String statutDemandeDsg;

	/** statutDemandeBoolNewCompte */
	@NotNull
	@Column(name = "xStatutDemandeBoolNewCompte")
	private Boolean statutDemandeBoolNewCompte;

	/** statutDemandeBoolCloCompte */
	@NotNull
	@Column(name = "xStatutDemandeBoolCloCompte")
	private Boolean statutDemandeBoolCloCompte;

	/** statutDemandeBoolNewMand */
	@NotNull
	@Column(name = "xStatutDemandeBoolNewMand")
	private Boolean statutDemandeBoolNewMand;

	/** statutDemandeBoolNewAdrTitu */
	@NotNull
	@Column(name = "xStatutDemandeBoolNewAdrTitu")
	private Boolean statutDemandeBoolNewAdrTitu;

	
	@NotNull
	@Column(name = "xStatutDemandeBoolFinActivite")
	private Boolean statutDemandeBoolFinActivite;

	@Column(name = "xStatutDemandeBoolVerrou")
	private Boolean statutDemandeBoolVerrou;

	@PrePersist
    @PreUpdate
    private void validateAtLeastOneNotNull() throws MimException {
		if ( statutDemandeDsg==null)
			throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.PARAM_OBG_NUL);



        if (statutDemandeBoolFinActivite || statutDemandeBoolNewAdrTitu || statutDemandeBoolNewMand || 
		statutDemandeBoolCloCompte || statutDemandeBoolNewCompte  ) 
		return;
		
		throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.PARAM_OBG_NUL);

        
    }

	// @JsonIgnoreProperties(value={"personnep","personnem","modeOuvCompte","niveauCompte","uniteGestion","statutDemande"},
	// allowSetters=true, allowGetters=false)
	// @OneToMany(mappedBy =
	// "statutDemande",cascade=CascadeType.PERSIST,fetch = FetchType.LAZY)
	// @JsonIgnore
	// private List<DemandeOuvCompteEntity> demandeOuvComptes;

	@JsonIgnoreProperties(value = { "niveauCompte", "uniteGestion", "statutDemande",
			"modeOuvCompte" }, allowSetters = true, allowGetters = false)
	@OneToMany(mappedBy = "statutDemandeOuvCompte", fetch = FetchType.LAZY)
	@JsonIgnore

	private List<DemNewCompteEntity> demOuvCompteMands;

	@JsonIgnoreProperties(value = { "niveauCompte", "uniteGestion", "statutDemande",
			"modeOuvCompte" }, allowSetters = true, allowGetters = false)
	@OneToMany(mappedBy = "statutDemande", fetch = FetchType.LAZY)
	@JsonIgnore

	private List<DemCloCompteEntity> demCloComptes;

	@JsonIgnoreProperties(value={"personnep","personnem"}, allowSetters=true, allowGetters=false)
    @OneToMany(mappedBy = "statutDemande",fetch = FetchType.LAZY)
	@JsonIgnore

	private List<DemNewAdrTituEntity> demNewAdrTitus;

	@JsonIgnoreProperties(value={"personnep","personnem"}, allowSetters=true, allowGetters=false)
    @OneToMany(mappedBy = "statutDemande",fetch = FetchType.LAZY)
	@JsonIgnore

	private List<DemNewMandEntity> demNewMands;

	@JsonIgnoreProperties(value={"personnep","personnem"}, allowSetters=true, allowGetters=false)
    @OneToMany(mappedBy = "statutDemande",fetch = FetchType.LAZY)
	@JsonIgnore

	private List<DemFinActiviteEntity> demFinActivites;

	
	@Column(name = "SysUser", length = 32)
      private String SysUser;
     @Column(name = "SysAction", length = 32)
      private String SysAction;
     @Column(name = "SysAdresseIp", length = 32)
      private String SysAdresseIp;
     @Column(name = "SysDate" )
      private LocalDate SysDate;
	

}
