package com.proxy.pay.entities;

import java.io.Serializable;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Data;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.*;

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
@Table(name = "zReclam", uniqueConstraints = {
	@UniqueConstraint(name = "UK_RECLAMNO"    , columnNames = { "zReclamNo" })}
)
public class ReclamEntity implements Serializable {

	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "zReclamId")
	private Long reclamId;

	@Column(name = "zTransRef",length=30)
	private String transRef;

	@NotNull
	@Column(name = "zReclamDeclarant",length=64)
	private String reclamDeclarant;

	@NotNull
	@Column(name = "zReclamTexte",length=255)
	private String reclamTexte;

	@NotNull
	@Column(name = "zReclamNo",length=20)
	private String reclamNo;
	@JsonIgnoreProperties(value = "reclams", allowSetters = true, allowGetters = false)
	@ManyToOne(fetch = FetchType.LAZY)

	@JoinColumn(name = "xStatutReclamIdFk", foreignKey = @ForeignKey(name = "FK_RECLAM_STATUTRECLAM"), updatable = true)
	private StatutReclamEntity  statutReclam;

	// @NotNull
	// @Column(name = "zReclamCanal",length=8)
	// private String reclamCanal;

	
	@Column(name = "zReclamRepondant",length=64)
	private String reclamRepondant;

	@NotNull
	@Column(name = "zReclamEmisDate")
	private LocalDateTime reclamEmisDate;


	@Column(name = "zReclamReponseTexte",length=255)
	private String reclamReponseTexte;
	

	@Column(name = "zReclamReponseDate")
	private LocalDateTime reclamReponseDate;

	@Column(name = "SysUser", length = 32)
	private String SysUser;
    @Column(name = "SysAction", length = 32)
	private String SysAction;
    @Column(name = "SysAdresseIp", length = 32)
	private String SysAdresseIp;
    @Column(name = "SysDate" )
	private LocalDate SysDate;

    @ManyToOne(fetch = FetchType.LAZY,cascade = CascadeType.ALL)
    @JoinColumn(name = "xTypeReclamIdFk",   foreignKey = @ForeignKey(name = "FK_RECLAM_TYPERECLAM") , insertable = false, updatable = true)
    private TypeReclamEntity typeReclam; 

	@ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xUniteGestionIdFk",foreignKey = @ForeignKey(name = "FK_RECLAM_UG") , insertable = false, updatable = true)
    private UniteGestionEntity uniteGestion; 

	@ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "yAgentPaiIdFk",foreignKey = @ForeignKey(name = "FK_RECLAM_AGENT") , insertable = false, updatable = true)
    private AgentEntity agentPai; 

	@ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "yWalletIdFk",foreignKey = @ForeignKey(name = "FK_RECLAM_WALLET") , insertable = false, updatable = true)
    private WalletEntity wallet; 

	@ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "zTransIdFk",foreignKey = @ForeignKey(name = "FK_RECLAM_TRANS") , insertable = false, updatable = true)
    private TransactionEntity  trans; 

	// @OneToOne(mappedBy = "reclam",fetch = FetchType.LAZY)
    // @JsonIgnore
    // private ReclamHistEntity reclam;
	
}
