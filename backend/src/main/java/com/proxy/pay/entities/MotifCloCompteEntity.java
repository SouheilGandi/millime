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
@Table(name = "xMotifCloCompte")
public class MotifCloCompteEntity implements Serializable {

	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	/** The id. */
	@Column(name = "xMotifCloCompteId")
	private Long motifCloCompteId;

	/** code*/
	@NotNull
	@Column(name = "xMotifCloCompteCode",length=8,unique=true)
	private String motifCloCompteCode;

	/** designation */
	@NotNull
	@Column(name = "xMotifCloCompteDsg",length=64)
	private String motifCloCompteDsg;

	@JsonIgnoreProperties(value={"personnep","personnem","statutDemandeCloCompte","uniteGestion","comptey","motifCloCompte","modeCloCompte"}, allowSetters=true, allowGetters=false)
    @OneToMany(mappedBy = "motifCloCompte",fetch = FetchType.LAZY)
	@JsonIgnore


	private List<DemCloCompteEntity> demandeCloComptes;

	@Column(name = "SysUser", length = 32)
      private String SysUser;
     @Column(name = "SysAction", length = 32)
      private String SysAction;
     @Column(name = "SysAdresseIp", length = 32)
      private String SysAdresseIp;
     @Column(name = "SysDate" )
      private LocalDate SysDate;
	

}
