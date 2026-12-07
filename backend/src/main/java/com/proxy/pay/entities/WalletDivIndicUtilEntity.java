package com.proxy.pay.entities;


import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;
import lombok.*;

// Table yWalletDivIndicUtil
// yWalletDivIndicUtilId int Primary Key

// yWalletDivIdFk int Foreign key Mandatory
// xIndicCompteIdFk int Foreign key Mandatory

// yWalletDivIndicUtilDate varchar2(8) Mandatory
// yWalletDivIndicUtilValeur decimal(19,0) Mandatory


@Data // setter & getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Table(name = "yWalletDivIndicUtil")
public class WalletDivIndicUtilEntity implements Serializable,IAuditable {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "yWalletDivIndicUtilId")
	private Long walletDivIndicAutoId;

	@NotNull
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "yWalletDivIdFk",foreignKey = @ForeignKey(name = "FK_WALLETDIVINDICUTIL_WALLET") , insertable = false, updatable = true)
    private WalletEntity wallet;

	@NotNull
	@ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xIndicCompteIdFk",foreignKey = @ForeignKey(name = "FK_WALLETDIVINDICUTIL_INDICCOMPTE") , insertable = false, updatable = true)
    private IndicCompteEntity indicCompte;


    @NotNull
	@Column(name = "yWalletDivIndicUtilValeur", precision = 19, scale = 0)
	private BigDecimal walletDivIndicUtilValeur;

    @NotNull
    @Column(name = "yWalletDivIndicUtilDate" )
	private LocalDate walletDivIndicUtilDate;


	@Column(name = "SysUser", length = 32)
	private String SysUser;
    @Column(name = "SysAction", length = 32)
	private String SysAction;
    @Column(name = "SysAdresseIp", length = 32)
	private String SysAdresseIp;
    @Column(name = "SysDate" )
	private LocalDateTime SysDate;
      
}