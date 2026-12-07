package com.proxy.pay.entities;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import jakarta.persistence.*;

import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonInclude;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import lombok.*;

@Data // setter & getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Table(name = "yOtpHist")
public class OtpHistEntity implements Serializable {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "yOtpHistId")
	private Long otpId;

	@Column(name = "yOtpHistNo",length=20)
	private String otpNo;

    @Column(name = "yOtpHistCreationDateTime")
    private LocalDateTime otpCreationDateTime;      
    
    @Min(0)
    @Max(9999)
    @Column(name = "yOtpHistExpireDelaiCommun")
    private int otpExpireDelaiCommun;

    @Min(0)
    @Max(9999)
    @Column(name = "yOtpHistExpireDelaiSpecifique")
    private int otpExpireDelaiSpecifique;

    @DecimalMin("0")
    @DecimalMax("999999999999")
    @Column(name = "yOtpHistMontAutorise")
    private BigDecimal otpMontAutorise;


    @NotNull
    @Column(name = "yOtpHistStatut",length=8)
	private String otpHistStatut;


    @JsonIgnoreProperties(value = { "otps" }, allowSetters = true, allowGetters = false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "yWalletIdFk",foreignKey = @ForeignKey(name = "FK_OTPHIST_WALLET"), insertable = false, updatable = true)
    private WalletEntity wallet;

    

// yOtpId                          Primary key
// yWalletIdFk                     Foreign key du wallet
// yOtpNo                          varchar2(20)    //   prévoir  taille prévu par Switch = 7 car. num. de type BBB = InsFin & nnnn
// yOtpCreationDateTime            datetime        // AAAAMMJJHHMN 
// yOtpExpireDelaiSwitch           num(4)          // Délai prévu en commun accord BCT, Switch & InsFin = 15 mn
// yOtpExpireDelaiInsFin           num(4)          // Délai intra InsFin peut être défini en mn à convenance de InsFin
// yOtpMontAutorise                num(12)         // Si = 0 alors Montant à retirer à concurrence (solde, cumul sortie fonds J)
//                                                 // Si != 0 alors Montant à retirer à concurence (montant autorisé)
@Column(name = "SysUser", length = 32)
      private String SysUser;
     @Column(name = "SysAction", length = 32)
      private String SysAction;
     @Column(name = "SysAdresseIp", length = 32)
      private String SysAdresseIp;
     @Column(name = "SysDate" )
      private LocalDate SysDate;


}
