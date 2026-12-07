package com.proxy.pay.entities;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import jakarta.persistence.*;

import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.proxy.pay.repositories.enc.EncryptionEntityListener;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@EntityListeners(EncryptionEntityListener.class)
@Data // setter & getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Table(name = "yOtp",
uniqueConstraints={
@UniqueConstraint(name="UK_OTP_WALLET_OTPNO",   
columnNames={   
                "yOtpNo",
                "yWalletIdFk"             
			})
})
public class OtpEntity implements Serializable {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "yOtpId")
	private Long otpId;

	@Column(name = "yOtpNo",length=20)
	private String otpNo;

    @Column(name = "yOtpCreationDateTime")
    private LocalDateTime otpCreationDateTime; 

    @Min(0)
    @Max(9999)
    @Column(name = "yOtpExpireDelaiCommun")
    private int otpExpireDelaiCommun;

    @Min(0)
    @Max(9999)
    @Column(name = "yOtpExpireDelaiSpecifique")
    private int otpExpireDelaiSpecifique;

    @DecimalMin("0")
    @DecimalMax("999999999999")
    @Column(name = "yOtpMontAutorise", precision = 19, scale = 0)
    private BigDecimal otpMontAutorise;


    // @Column(name = "yOtpStatut")
    // private String otpStatut;



    @JsonIgnoreProperties(value = { "otps" }, allowSetters = true, allowGetters = false)

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonBackReference
    @JoinColumn(name = "yWalletIdFk",foreignKey = @ForeignKey(name = "FK_OTP_WALLET"), insertable = false, updatable = true)
    private WalletEntity wallet;

    

// yOtpId                          Primary key
// yWalletIdFk                     Foreign key du wallet
// yOtpNo                          varchar2(20)    //   prévoir  taille prévu par Switch = 7 car. num. de type BBB = InsFin & nnnn
// yOtpCreationDateTime            datetime        // AAAAMMJJHHMN 
// yOtpExpireDelaiSwitch           num(4)          // Délai prévu en commun accord BCT, Switch & InsFin = 15 mn
// yOtpExpireDelaiInsFin           num(4)          // Délai intra InsFin peut être défini en mn à convenance de InsFin
// yOtpMontAutorise                num(12)         // Si = 0 alors Montant à retirer à concurrence (solde, cumul sortie fonds J)
//                                                 // Si != 0 alors Montant à retirer à concurence (montant autorisé)
    
//see document To-Zied-2024-10-02-Complement-Conception-OTP  


@Column(name = "yOtpBenTypePieceIdentCode",length=8)
private String otpBenTypePieceIdentCode;

@Column(name = "yOtpBenPieceIdentNo",length=20)
private String otpBenPieceIdentNo;

@Column(name = "yOtpBenNom",length=64)
private String otpBenNom;

@Column(name = "yOtpBenPrenom",length=64)
private String otpBenPrenom;



    @Column(name = "SysUser", length = 32)
      private String SysUser;
     @Column(name = "SysAction", length = 32)
      private String SysAction;
     @Column(name = "SysAdresseIp", length = 32)
      private String SysAdresseIp;
     @Column(name = "SysDate" )
      private LocalDate SysDate;

}
