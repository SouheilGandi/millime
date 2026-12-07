package com.proxy.pay.entities;

import java.io.Serializable;

import java.time.LocalDate;
import jakarta.persistence.*;
import lombok.Data;

import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.*;

import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * The Class SituationJudiciaire.
 * 
 * @author brz
 */
@Data // setter & getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Table(name = "xSituationJudiciaire")
public class SituationJudiciaireEntity implements Serializable {

   @Id
   @Column(name = "xSituationJudiciaireId")
   @GeneratedValue(strategy = GenerationType.IDENTITY)
	/** The id. */
	private Long situationJudiciaireId;

	/** FormeJuridique code*/
	@NotNull
	@Column(name = "xSituationJudiciaireCode",length=8,unique=true)
	private String situationJudiciaireCode;

	/** FormeJuridique Description*/
	@NotNull
	@Column(name = "xSituationJudiciaireDsg",length=64)
	private String situationJudiciaireDsg;

	

	

	@Column(name = "SysUser", length = 32)
      private String SysUser;
     @Column(name = "SysAction", length = 32)
      private String SysAction;
     @Column(name = "SysAdresseIp", length = 32)
      private String SysAdresseIp;
     @Column(name = "SysDate" )
      private LocalDate SysDate;
	
	@JsonIgnoreProperties(value={"situationJudiciaire","nationalite","pieceIdentite","formeJuridique","activite" }, allowSetters=true, allowGetters=false)
	@OneToMany(mappedBy = "situationJudiciaire",fetch = FetchType.LAZY)
	private List<PMEntity> personnesm;

	
}
