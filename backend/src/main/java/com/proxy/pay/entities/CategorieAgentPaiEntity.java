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
 * The Class CategorieAgentPaiEntity.
 * 
 * @author brz
 */
@Data // setter & getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Table(name = "xCategorieAgentPai")

public class CategorieAgentPaiEntity implements Serializable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	/** The id. */
	@Column(name = "xCategorieAgentPaiId")
	private Long categorieAgentPaiId;

	/** code */
	@NotNull
	@Column(name = "xCategorieAgentPaiCode", length = 8, unique = true)
	private String categorieAgentPaiCode;

	/** designation */
	@NotNull
	@Column(name = "xCategorieAgentPaiDsg", length = 64)
	private String categorieAgentPaiDsg;

	@Column(name = "xCategorieAgentPaiInfoLibre", length = 64)
	private String categorieAgentPaiInfoLibre;


	
	@Column(name = "SysUser", length = 32)
	private String SysUser;
   @Column(name = "SysAction", length = 32)
	private String SysAction;
   @Column(name = "SysAdresseIp", length = 32)
	private String SysAdresseIp;
   @Column(name = "SysDate" )
	private LocalDate SysDate;

	@JsonIgnoreProperties(value = {"categorieAgentPai"}, allowSetters = true, allowGetters = false)
	@OneToMany(mappedBy = "categorieAgentPai", fetch = FetchType.LAZY)
	@JsonIgnore

	private List<DelegationOperationEntity> delegationOperations;



	@JsonIgnoreProperties(value = { "categorieAgentPai" }, allowSetters = true, allowGetters = false)
	@OneToMany(mappedBy = "categorieAgentPai", fetch = FetchType.LAZY)
	@JsonIgnore

	private List<AgentEntity> agentPais;

}
