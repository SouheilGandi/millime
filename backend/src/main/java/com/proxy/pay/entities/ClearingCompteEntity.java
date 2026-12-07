package com.proxy.pay.entities;

import java.io.Serializable;
import java.math.BigDecimal;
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
 * The Class ClearingCompteEntity.
 * 
 * @author brz
 */



@Data // setter & getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)

@Table(name = "zClearingCompte", uniqueConstraints = @UniqueConstraint(name = "UK_CLEARINGCOMPTE_NO_UNIQUE", columnNames = "zClearingCompteNo"))

public class ClearingCompteEntity implements Serializable,IAuditable {

	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	/** The id. */
	@Column(name = "zClearingCompteId")
	private Long clearingCompteId;

	// 01 zClearingCompteId Pk int
	// 02 zClearingCompteNo varchar2(20)

	// 03 xTypeOpIdFk Fk int
	// 04 zClearingCompteBoolInOut varchar2(3) ‘In ‘ / ‘Out’

	// 05 zClearingCompteMontantAffecte dec(19,0)
	// 06 zClearingCompteMontantApure dec(19,0)


	@NotNull
	@Column(name = "zClearingCompteNo",length=20)
	private String clearingCompteNo;

	@NotNull
	@Column(name = "zClearingCompteBoolInOut",length=3)
	private String clearingCompteBoolInOut;

	@Column(name = "zClearingCompteMontantAffecte", precision = 19, scale = 0)
    private BigDecimal clearingCompteMontantAffecte; 

	@Column(name = "zClearingCompteMontantApure", precision = 19, scale = 0)
    private BigDecimal clearingCompteMontantApure; 
  	
	@ManyToOne(fetch = FetchType.LAZY)

	@JoinColumn(name = "xTypeOpIdFk", foreignKey = @ForeignKey(name = "FK_CLEARINGCOMPTE_TYPEOP"), insertable = false, updatable = true)
	private TypeOpEntity  typeOp;

	@Column(name = "SysUser", length = 32)
	private String SysUser;
    @Column(name = "SysAction", length = 32)
	private String SysAction;
    @Column(name = "SysAdresseIp", length = 32)
	private String SysAdresseIp;
    @Column(name = "SysDate" )
	private LocalDateTime SysDate;

}
