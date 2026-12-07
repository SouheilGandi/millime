package com.proxy.pay.entities;

import java.io.Serializable;

import java.time.LocalDate;
import jakarta.persistence.*;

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
@Table(name = "zReclamHist", uniqueConstraints = {
	  @UniqueConstraint(name = "UK_RECLAMHHISTNO"    , columnNames = { "zReclamHistNo" })}
	  )
public class ReclamHistEntity implements Serializable {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "zReclamHistId")
	private Long reclamHistId;


	@Column(name = "xTypeReclamCode",length=8)
	private String typeReclamCode;

	@Column(name = "xUniteGestionCode",length=8)
	private String uniteGestionCode;
	
	@Column(name = "yAgentPaiInsFinCode",length=20)
	private String agentPaiInsFinCode;
	
	@Column(name = "yAgentPaiRegulateurCode",length=20)
	private String agentPaiRegulateurCode;
	
	@Column(name = "yWalletNo",length=19)
	private String walletNo;

	@Column(name = "zTransRef",length=30)
	private String transRef;

	@NotNull
	@Column(name = "zReclamHistNo",length=20)
	private String reclamHistNo;

	@NotNull
	@Column(name = "zReclamHistDeclarant",length=64)
	private String reclamHistDeclarant;

	@NotNull
	@Column(name = "zReclamHistTexte",length=255)
	private String reclamHistTexte;


	@NotNull
	@Column(name = "zReclamHistEmisDate")
	private LocalDate reclamHistEmisDate;
	

	@NotNull
	@Column(name = "zReclamHistRepondant")
	private String reclamHistRepondant;

	@NotNull
	@Column(name = "zReclamHistReponseTexte",length=255)
	private String reclamHistReponseTexte;

	@NotNull
	@Column(name = "zReclamHistReponseDate")
	private LocalDate reclamHistReponseDate;



	@Column(name = "xTypeReclamHistCode")
	private String typeReclamHistCode;

	
	
	
	


	@Column(name = "SysUser", length = 32)
	private String SysUser;
    @Column(name = "SysAction", length = 32)
	private String SysAction;
    @Column(name = "SysAdresseIp", length = 32)
	private String SysAdresseIp;
    @Column(name = "SysDate" )
	private LocalDate SysDate;

    // @OneToOne(fetch = FetchType.LAZY)
    // @JoinColumn(name = "zReclamIdFk",foreignKey = @ForeignKey(name = "FK_RECLAMHIST_RECLAM") , insertable = false, updatable = true)
    // private ReclamEntity reclam; 
	
}