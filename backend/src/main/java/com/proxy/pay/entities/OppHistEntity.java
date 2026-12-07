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
@Table(name = "zOppHist")
public class OppHistEntity implements Serializable {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "zOppHistId")
	private Long oppHistId;

	@Column(name = "xMotifOppCode",length=8)
	private String motifOppCode;

	@Column(name = "zOppHistWalletNo",length=19)
	private String oppHistWalletNo;
	
	@NotNull
	@Column(name = "zOppHistNo",length=20)
	private String oppHistNo;

	@NotNull
	@Column(name = "zOppHistDeclarant",length=64)
	private String oppHistDeclarant;

	@NotNull
	@Column(name = "zOppHistDescription",length=255)
	private String oppHistDescription;

	@NotNull
	@Column(name = "zOppHistEffetDate")
	private String oppHistEffetDate;

	@NotNull
	@Column(name = "zOppHistLeveeTexte",length=255)
	private String oppHistLeveeTexte;
	
	@NotNull
	@Column(name = "zOppHistLeveeDate")
	private LocalDate oppHistLeveeDate;


	@Column(name = "zOppHistBoolCompte")
	private boolean oppHistBoolCompte;

	@Column(name = "zOppHistBoolWallet")
	private boolean oppHistBoolWallet;

	@NotNull
	@Column(name = "zOppHistLeveeRepondant",length=64)
	private String oppHistLeveeRepondant;

	@NotNull
	@Column(name = "zOppHistEmisDate")
	private LocalDate oppHistEmisDate;

	
	@Column(name = "zOppHistCompteRib",length=20)
	private String oppHistCompteRib;


	              

       



	@Column(name = "SysUser", length = 32)
	private String SysUser;
    @Column(name = "SysAction", length = 32)
	private String SysAction;
    @Column(name = "SysAdresseIp", length = 32)
	private String SysAdresseIp;
    @Column(name = "SysDate" )
	private LocalDate SysDate;

	// @ManyToOne(fetch = FetchType.LAZY)
    // @JoinColumn(name = "zOppIdFk",foreignKey = @ForeignKey(name = "FK_OPPHIST_OPP") , insertable = false, updatable = true)
    // private OppEntity opp; 

	
}