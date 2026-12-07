package com.proxy.pay.entities;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;

import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.proxy.pay.helpers.Tools.JsonFloatSerializer;
import com.proxy.pay.repositories.enc.EncryptionEntityListener;

import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * The Class Activity.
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
@Table(name = "yCompteIndicUtil")
public class CompteIndicCompteYEntity implements Serializable {

	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "yCompteIndicCompteId")
	private Long compteIndicCompteYId;

	@Column(name = "yCompteIndicCompteInfoLibre",length=64)
	private String compteIndicCompteYInfoLibre;

      @NotNull
      @Column(name = "yCompteIndicCompteDate")
	private LocalDate compteIndicCompteDate;

// yCompteIdFk clé étrangère de la table yCompte mandatory
// xIndicCompteIdFk clé étrangère de la table xIndicCompte mandatory

@JsonIgnoreProperties(value = "indicCompteYs", allowSetters = true, allowGetters = false)
@ManyToOne(fetch = FetchType.LAZY)

@JoinColumn(name = "xIndicCompteIdFk",foreignKey = @ForeignKey(name = "FK_COMPTEINDICUTIL_XINDICCPT"), insertable = false, updatable = true)
private IndicCompteEntity indicCompte;

// @JsonIgnoreProperties(value = "indicCompteYs", allowSetters = true, allowGetters = false)
// @ManyToOne(fetch = FetchType.LAZY)
// @JoinColumn(name = "yCompteIdFk",foreignKey = @ForeignKey(name = "FK_YINDICCPT_COMPTE"), insertable = false, updatable = true)
// private CompteEntity compte;


@JsonIgnoreProperties(value={"dociny","demandeCloComptes","niveauCompte","modeOuvCompte","personnePTitu","personneMTitu","personnePMand"}, allowSetters=true, allowGetters=false)
@ManyToOne(fetch = FetchType.LAZY)

@JoinColumn(name = "yWalletIdFk",foreignKey = @ForeignKey(name = "FK_COMPTEINDICUTIL_WALLET"),insertable = false, updatable=true)
private WalletEntity wallet;

    @OneToMany(
            mappedBy = "compteIndicUtil",
            cascade = {CascadeType.PERSIST, CascadeType.MERGE},
            fetch = FetchType.LAZY
    )
    @JsonIgnoreProperties({"compteIndicUtil"})
    @Builder.Default
    private List<CompteIndicHistEntity> historiques = new ArrayList<>();


@NonNull
@Column(name = "yCompteIndicCompteValeur", precision = 19, scale = 0)
private BigDecimal compteIndicCompteValeur;   

@Column(name = "SysUser", length = 32)
      private String SysUser;
     @Column(name = "SysAction", length = 32)
      private String SysAction;
     @Column(name = "SysAdresseIp", length = 32)
      private String SysAdresseIp;
     @Column(name = "SysDate" )
      private LocalDate SysDate;

    // Helper method to get RIB from Wallet -> Compte
    public String getCompteRib() {
        if (wallet != null && wallet.getCompte() != null) {
            return wallet.getCompte().getCompteRib();
        }
        return null;
    }

    // Helper method to get Devise Code from Wallet -> Compte -> Devise
    public String getDeviseCodeNum() {
        if (wallet != null &&
                wallet.getCompte() != null &&
                wallet.getCompte().getDevise() != null) {
            return wallet.getCompte().getDevise().getDeviseCodeNum();
        }
        return "MAD"; // Default value
    }

    // Helper method to get Indic Code
    public String getIndicCompteCode() {
        return indicCompte != null ? indicCompte.getIndicCompteCode() : null;
    }

}
