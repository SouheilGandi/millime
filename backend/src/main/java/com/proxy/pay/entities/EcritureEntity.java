package com.proxy.pay.entities;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import jakarta.persistence.*;
import lombok.Data;

import com.fasterxml.jackson.annotation.*;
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
@Table(name = "zEcriture")
public class EcritureEntity implements Serializable {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "zEcritureId")
	private Long ecritureId;
	
	// @NotNull
	// @Column(name = "yCompteNo",length=18)
	// private String compteNo;
	
	@Column(name = "yCompteRib",length=18)
	private String compteRib;

	@NotNull
	@Column(name = "zTransRef",length=30)
	private String transRef;

	@NotNull
	@Column(name = "zTransDate")
	private LocalDateTime transDate;

	@NotNull
	@Column(name = "xTypeOpCode",length=8)
	private String typeOpCode;

	@NotNull
	@Column(name = "zTransTypeOpLibCourt",length=32)//16
	private String transTypeOpLibCourt;

	@Column(name = "zTransDoClientLettrageInfo",length=64)
	private String transDoClientLettrageInfo;
	
	@Column(name = "xFacturierCode",length=16)
	private String facturierCode;

	@Column(name = "xCritereCode",length=16)
	private String critereCode;

	@Column(name = "xCritereValue",length=64)
	private String critereValue;

	@NotNull
	@Column(name = "zTransComptableDate",length=8)
	private String transComptableDate;

	@NotNull
	@Column(name = "zTransValeurDate",length=8)
	private String transValeurDate;

	@NotNull
    @Column(name = "zEcritureMont", precision = 19, scale = 0)
  	private BigDecimal ecritureMont;

	@NotNull
	@Column(name = "xDeviseCodeNum",length=6) //3
	private String deviseCodeNum;

	@NotNull
	@Column(name = "xDeviseCodeAlpha",length=6)//3
	private String deviseCodeAlpha;


	@NotNull
	@Column(name = "zEcritureSens",length=2)
	private String ecritureSens;
	@NotNull
	@Column(name = "zEcritureLib",length=64)
	private String ecritureLib;



	@GeneratedValue(generator = "SEC_ECRITURE", strategy = GenerationType.SEQUENCE)
	@SequenceGenerator(name = "SEC_ECRITURE", sequenceName = "SO.SEC_ECRITURE",allocationSize=1)
	//@NotNull
	@Column(name = "zEcritureNo",length=20)
	private String ecritureNo;


	//yCompteIdFk Foreign key
	//zTransIdFk Foreign key

	@ManyToOne(fetch = FetchType.LAZY)

	@JoinColumn(name = "yCompteIdFk", foreignKey = @ForeignKey(name = "FK_ECRITURE_COMPTE"), insertable = false, updatable = true)
	private CompteEntity compte;

	@ManyToOne(fetch = FetchType.LAZY)

	@JoinColumn(name = "zTransIdFk", foreignKey = @ForeignKey(name = "FK_ECRITURE_TRANSACTION"), insertable = false, updatable = true)
	private TransactionEntity transaction;

	@Column(name = "SysUser", length = 32)
    private String SysUser;
    @Column(name = "SysAction", length = 32)
	private String SysAction;
    @Column(name = "SysAdresseIp", length = 32)
    private String SysAdresseIp;
    @Column(name = "SysDate" )
	private LocalDateTime SysDate;
	
}


