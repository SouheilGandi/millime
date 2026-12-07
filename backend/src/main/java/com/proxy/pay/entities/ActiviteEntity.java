package com.proxy.pay.entities;

import java.io.Serializable;

import java.time.LocalDateTime;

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

@Table(name = "xActivite", uniqueConstraints = @UniqueConstraint(name = "UK_ACTIVITE_UNIQUE_CODE", columnNames = "xActiviteCode"))

public class ActiviteEntity implements Serializable,IAuditable {

	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	/** The id. */
	@Column(name = "xActiviteId")
	private Long activiteId;

	// @Override
    // public Object getId() {
    //     return activiteId;
    // }

	/** code*/
	@NotNull
	@Column(name = "xActiviteCode",length=8)
	private String activiteCode;

	/** designation */
	@NotNull
	@Column(name = "xActiviteDsg",length=64)
	private String activiteDsg;

	//private String designationActiviteAr;
	///Ajouter entité famille d'activités	


	@Column(name = "SysUser", length = 32)
	private String SysUser;
    @Column(name = "SysAction", length = 32)
	private String SysAction;
    @Column(name = "SysAdresseIp", length = 32)
	private String SysAdresseIp;
    @Column(name = "SysDate" )
	private LocalDateTime SysDate;
      
	

	@JsonIgnoreProperties(value={"situationJudiciaire","nationalite","pieceIdentite","formeJuridique","activite" }, allowSetters=true, allowGetters=false)
	@OneToMany(mappedBy = "activite",fetch = FetchType.LAZY)
	@JsonIgnore

	private List<PMEntity> personnesm;
}
