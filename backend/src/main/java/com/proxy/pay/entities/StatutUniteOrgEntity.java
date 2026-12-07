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
@Table(name = "xStatutUniteOrg")
public class StatutUniteOrgEntity implements Serializable {

	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	/** The id. */
	@Column(name = "xStatutUniteOrgId")
	private Long statutUniteOrgId;

	/** code*/
	@NotNull
	@Column(name = "xStatutUniteOrgCode",length=8,unique=true)
	private String statutUniteOrgCode;

	/** designation */
	@NotNull
	@Column(name = "xStatutUniteOrgDsg",length=64)
	private String statutUniteOrgDsg;

	@Column(name = "xStatutUniteOrgBoolInsFin")
	private boolean statutUniteOrgBoolInsFin;

	@Column(name = "xStatutUniteOrgBoolUniteGestion")
	private boolean statutUniteOrgBoolUniteGestion;

	@Column(name = "xStatutUniteOrgBoolAgence")
	private boolean statutUniteOrgBoolAgence;

	
    

	@Column(name = "SysUser", length = 32)
	private String SysUser;
    @Column(name = "SysAction", length = 32)
	private String SysAction;
    @Column(name = "SysAdresseIp", length = 32)
	private String SysAdresseIp;
    @Column(name = "SysDate" )
	private LocalDate SysDate;
      	
	@OneToMany(mappedBy = "statut",fetch = FetchType.LAZY)
	@JsonIgnore

	private List<AgenceEntity> agences;

	@OneToMany(mappedBy = "statut",fetch = FetchType.LAZY)
	@JsonIgnore

	private List<UniteGestionEntity> unites;

	@OneToMany(mappedBy = "statut",fetch = FetchType.LAZY)
	@JsonIgnore

	private List<InsFinEntity> insFins;
}
