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
@Table(name = "zOpp")
public class OppEntity implements Serializable {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "zOppId")
	private Long oppId;

	@NotNull
	@Column(name = "zOppNo",length=20)
	private String oppNo;

	@NotNull
	@Column(name = "zOppDeclarant",length=64)
	private String oppDeclarant;

	@NotNull
	@Column(name = "zOppDescription",length=255)
	private String oppDescription;

	@NotNull
	@Column(name = "zOppEffetDate")
	private String oppEffetDate;

	       
    @NotNull
	@Column(name = "zOppEmisDate")
	private LocalDate oppEmisDate;

             
	@Column(name = "zOppLeveeRepondant",length=64)
	private String oppLeveeRepondant;
		   

    @NotNull
	@Column(name = "zOppBoolCompte")
	private Character oppBoolCompte;

	@NotNull
	@Column(name = "zOppBoolWallet")
	private Character oppBoolWallet;
	
	@Column(name = "zOppLeveeTexte",length=255)
	private String oppLeveeTexte;
	
	
	@Column(name = "zOppLeveeDate")
	private LocalDate oppLeveeDate;

	@Column(name = "SysUser", length = 32)
	private String SysUser;
    @Column(name = "SysAction", length = 32)
	private String SysAction;
    @Column(name = "SysAdresseIp", length = 32)
	private String SysAdresseIp;
    @Column(name = "SysDate" )
	private LocalDate SysDate;

	@ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xMotifOppIdFk",foreignKey = @ForeignKey(name = "FK_OPP_MOTIFOPP") , insertable = false, updatable = true)
    private MotifOppEntity motifOpp; 

	@ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "yWalletIdFk",foreignKey = @ForeignKey(name = "FK_OPP_WALLET") , insertable = false, updatable = true)
    private WalletEntity wallet; 

	@ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "yCompteIdFk",foreignKey = @ForeignKey(name = "FK_OPP_COMPTE") , insertable = false, updatable = true)
    private CompteEntity compte; 
	
}