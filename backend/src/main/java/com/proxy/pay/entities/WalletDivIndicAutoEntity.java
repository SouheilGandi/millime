package com.proxy.pay.entities;


import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import java.util.List;

import jakarta.persistence.*;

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
@Table(name = "yWalletDivIndicAuto")
public class WalletDivIndicAutoEntity implements Serializable,IAuditable {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "yWalletDivIndicAutoId")
	private Long walletDivIndicAutoId;

	@NotNull
	@Column(name = "yWalletDivIndicAutoValeur",precision = 19, scale = 0)
	private BigDecimal walletDivIndicAutoValeur;


	@NotNull
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "yWalletDivIdFk",foreignKey = @ForeignKey(name = "FK_WALLETDIVINDICAUTO_WALLET") , insertable = false, updatable = true)
    private WalletEntity wallet;

	@NotNull
	@ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xIndicCompteIdFk",foreignKey = @ForeignKey(name = "FK_WALLETDIVINDICAUTO_INDICCOMPTE") , insertable = false, updatable = true)
    private IndicCompteEntity indicCompte;

	@Column(name = "SysUser", length = 32)
	private String SysUser;
    @Column(name = "SysAction", length = 32)
	private String SysAction;
    @Column(name = "SysAdresseIp", length = 32)
	private String SysAdresseIp;
    @Column(name = "SysDate" )
	private LocalDateTime SysDate;
      
}