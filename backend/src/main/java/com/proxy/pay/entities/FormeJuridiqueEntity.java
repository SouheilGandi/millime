package com.proxy.pay.entities;

import java.io.Serializable;

import java.time.LocalDate;
import jakarta.persistence.*;
import lombok.Data;
import java.util.*;
import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import com.proxy.pay.models.FormeJuridiqueModel;

/**
 * The Class xFormeJuridique.
 * 
 * @author brz
 */
@Data // setter & getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Table(name = "xFormeJuridique")
public class FormeJuridiqueEntity implements Serializable {

   @Id
   @GeneratedValue(strategy = GenerationType.IDENTITY)
   @Column(name = "xFormeJuridiqueId")
	/** The id. */
	private Long formeJuridiqueId;

	/** FormeJuridique code*/
	@NotNull
	@Column(name = "xFormeJuridiqueCode",length=8,unique=true)
	private String formeJuridiqueCode;

	/** FormeJuridique Description*/
	@NotNull
	@Column(name = "xFormeJuridiqueDsg",length=64)
	private String formeJuridiqueDsg;
	
	
	@Column(name = "SysUser", length = 32)
      private String SysUser;
     @Column(name = "SysAction", length = 32)
      private String SysAction;
     @Column(name = "SysAdresseIp", length = 32)
      private String SysAdresseIp;
     @Column(name = "SysDate" )
      private LocalDate SysDate;
	

	@JsonIgnoreProperties
	(value={"situationJudiciaire","nationalite","pieceIdentite","formeJuridique","activite" }, allowSetters=true, allowGetters=false)
	@OneToMany(mappedBy = "formeJuridique",fetch = FetchType.LAZY)
	private List<PMEntity> personnesm;

	public FormeJuridiqueModel toModel() {
		FormeJuridiqueModel model = new FormeJuridiqueModel();
		model.setFormeJuridiqueId(this.formeJuridiqueId);
		model.setFormeJuridiqueCode(this.formeJuridiqueCode);
		model.setFormeJuridiqueDsg(this.formeJuridiqueDsg);
		return model;
	}

}
