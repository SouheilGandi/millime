package com.proxy.pay.entities;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.proxy.pay.repositories.enc.EncryptionEntityListener;

import jakarta.persistence.*;

import lombok.*;
import com.proxy.pay.models.WalletModel;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

/**
 * The Class PersonnePhysique.
 * 
 * @author brz
 */
@EntityListeners(EncryptionEntityListener.class)
@Data // setter & getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Table(name = "yWallet")
public class WalletEntity  implements Serializable {

    @Id
    @Column(name = "yWalletId")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long walletId;

    @JsonIgnoreProperties(value={"personneP","personneM","statutCompte","devise","niveauCompte","modeOuvCompte","modeCloCompte"}, allowSetters=true, allowGetters=false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "yCompteIdFk",insertable = false, updatable=true)
    @JsonIgnore

    private CompteEntity compte;

    @NotNull
    @Column(name = "yWalletNo", length = 38)//19
    private String walletNo;

    @NotNull
    @Column(name = "yWalletCreationDate")
    private LocalDate walletCreationDate;


    @NonNull
    @Column(name = "yWalletGesTelMobileNo" , length = 26)//13
    private String walletNoTelGestion;

    @NonNull
    @Column(name = "yWalletGesEmail" , length = 64)
    private String walletEmailGestion;

    // @NonNull
    @Column(name = "yWalletSecTelMobileNo" , length = 26)//13
    private String walletGesNoTelSecours;


    @Column(name = "yWalletSecEmail" , length = 64)
    private String walletEmailSecours;
    
    @Column(name = "yWalletEcheance")
    private LocalDate walletEcheance;
 
	@Column(name = "yWalletBoolDefaut")
    private boolean walletBoolDefaut;

    @Column(name = "yWalletDefautDate")
    private LocalDate walletDefautDate;

    // @Digits(integer = 18, fraction = 2)
    // commenté le 18 juillet 2023
    // @Column(name = "yWalletSolde")
    // private  double walletSolde;

    // @Digits(integer = 18, fraction = 0)
    // @Column(name = "yWalletCumulSortieJour")
    // private  Long walletCumulSortieJour;

    @Column(name = "yWalletOppDate")
    private LocalDate walletOppDate;
      
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xStatutWalletIdFk",insertable = false, updatable=true)
    private StatutWalletEntity statutWallet;

    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xTypeWalletIdFk",insertable = false, updatable=true)
    private TypeWalletEntity typeWallet;

    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xMotifOppIdFk",insertable = false, updatable=true)
    private MotifOppEntity motifOpp;

    // @JsonIgnoreProperties(value={"wallet"}, allowSetters=true, allowGetters=false)
    // @ManyToOne(fetch = FetchType.LAZY)

    // @JoinColumn(name = "yPmAffiliationIdFk", foreignKey = @ForeignKey(name = "FK_WALLET_PMAFFILIATION"), insertable = false, updatable=true)
    // private PmAffiliationEntity pmAffiliation;

        
    @JsonIgnoreProperties(value={"otps"}, allowSetters=true, allowGetters=false)
    @OneToMany(mappedBy = "wallet",fetch = FetchType.LAZY)
    @JsonIgnore
    @JsonManagedReference
    private List<OtpEntity> otps;
    
    @OneToMany(mappedBy = "wallet",fetch = FetchType.LAZY)
    @JsonIgnore
    private List<ReclamEntity> reclams;

    @OneToMany(mappedBy = "wallet",fetch = FetchType.LAZY)
    @JsonIgnore
    

    private List<OppEntity> opps;

    @OneToMany(mappedBy = "wallet",fetch = FetchType.LAZY)
    @JsonIgnore

    private List<DocInYEntity> dociny;

    @OneToMany(mappedBy = "wallet",fetch = FetchType.LAZY)
    @JsonIgnore

    private List<WalletDivIndicAutoEntity> walletDivIndicAutoEntities;


    @OneToMany(mappedBy = "wallet",fetch = FetchType.LAZY)
    @JsonIgnore

    private List<WalletDivIndicUtilEntity> walletDivIndicUtilEntities;

    
    @OneToMany(mappedBy = "wallet",fetch = FetchType.LAZY)
    @JsonIgnore

    private List<CompteIndicCompteYEntity> CompteIndicCompteYEntities;

    @Column(name = "SysUser", length = 32)
    private String SysUser;
    @Column(name = "SysAction", length = 32)
    private String SysAction;
    @Column(name = "SysAdresseIp", length = 32)
    private String SysAdresseIp;
    @Column(name = "SysDate" )
    private LocalDate SysDate;

public WalletModel toModel() {
WalletModel model = new WalletModel();
model.setWalletId(this.walletId);
model.setCompte(this.compte != null ? this.compte.toModel() : null);
model.setWalletNo(this.walletNo);
model.setWalletCreationDate(this.walletCreationDate);
model.setWalletNoTelGestion(this.walletNoTelGestion);
model.setWalletEmailGestion(this.walletEmailGestion);
model.setWalletGesNoTelSecours(this.walletGesNoTelSecours);
model.setWalletEmailSecours(this.walletEmailSecours);
model.setWalletEcheance(this.walletEcheance);
model.setWalletBoolDefaut(this.walletBoolDefaut);
model.setWalletDefautDate(this.walletDefautDate);
model.setWalletOppDate(this.walletOppDate);
model.setStatutWallet(this.statutWallet != null ? this.statutWallet.toModel() : null);
model.setTypeWallet(this.typeWallet != null ? this.typeWallet.toModel() : null); // this.typeWallet != null ? this.typeWallet.toModel() : null
model.setMotifOpp( this.motifOpp != null ? this.motifOpp.toModel() : null );
return model;
}

}
