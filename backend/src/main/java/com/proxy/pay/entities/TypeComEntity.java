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
@Table(name = "xTypeCom")
public class TypeComEntity implements Serializable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	/** The id. */
	@Column(name = "xTypeComId")
	private Long typeComId;

	/** code */
	@NotNull
	@Column(name = "xTypeComCode", length = 20, unique = true)
	private String typeComCode;

	/** designation */
	@NotNull
	@Column(name = "xTypeComDsg", length = 64)
	private String typeComDsg;


	@Column(name = "xTypeComInfoLibre", length = 64)
	private String typeComInfoLibre;





	@JsonIgnoreProperties(value = {"typeCom"}, allowSetters = true, allowGetters = false)
	@OneToMany(mappedBy = "typeCom", fetch = FetchType.LAZY)
	@JsonIgnore

	private List<ComEntity> coms;

	// private String designationTypeComAr;
	/// Ajouter entité famille d'activités

	@Column(name = "SysUser", length = 32)
      private String SysUser;
     @Column(name = "SysAction", length = 32)
      private String SysAction;
     @Column(name = "SysAdresseIp", length = 32)
      private String SysAdresseIp;
     @Column(name = "SysDate" )
      private LocalDate SysDate;
	

	// @JsonIgnoreProperties(value = { "situationJudiciaire", "nationalite", "pieceIdentite", "formeJuridique",
	// 		"typeCom" }, allowSetters = true, allowGetters = false)
	// @OneToMany(mappedBy = "typeCom", fetch = FetchType.LAZY)
	// @JsonIgnore
	// private List<PMEntity> personnesm;
}
