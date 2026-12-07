package com.proxy.pay.entities;

import java.io.Serializable;

import java.time.LocalDate;
import java.util.List;

import jakarta.persistence.*;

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
@Table(name = "xStatutCompte")
public class StatutCompteEntity implements Serializable {

	
	@Id
	@Column(name = "xStatutCompteId")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	/** The id. */
	private Long statutCompteId;

	/** code*/
	@NotNull
	@Column(name = "xStatutCompteCode",length=8,unique=true)
	private String statutCompteCode;

	/** designation */
	@NotNull
	@Column(name = "xStatutCompteDsg",length=64)
	private String statutCompteDsg;

	//private String designationActiviteAr;
	///Ajouter entité famille d'activités	


	@Column(name = "xStatutCompteBoolVerrou")
	private Character statutCompteBoolVerrou;



	@Column(name = "SysUser", length = 32)
      private String SysUser;
     @Column(name = "SysAction", length = 32)
      private String SysAction;
     @Column(name = "SysAdresseIp", length = 32)
      private String SysAdresseIp;
     @Column(name = "SysDate" )
      private LocalDate SysDate;
	

	@JsonIgnoreProperties(value={"personneP","personneM","statutCompte","devise","niveauCompte","modeOuvCompte","modeCloCompte"}, allowSetters=true, allowGetters=false)
    @OneToMany(mappedBy = "statutCompte",fetch = FetchType.LAZY)
	@JsonIgnore

    private List<CompteEntity> comptey;
}
