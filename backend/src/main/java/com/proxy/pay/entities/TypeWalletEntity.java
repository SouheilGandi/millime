package com.proxy.pay.entities;

import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.*;
import com.proxy.pay.models.TypeWalletModel;

import java.io.Serializable;

import jakarta.persistence.*;
import lombok.*;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * The Class PersonnePhysique.
 * 
 * @author brz
 */
@Data // setter & getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Table(name = "xTypeWallet")

public class TypeWalletEntity implements Serializable {

    //
    // 2 xTypeWalletCode
    // 3 xTypeWalletDsg

    @Id
    @Column(name = "xTypeWalletId")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long typeWalletId;

    // @JsonIgnoreProperties(value={"personneP","personneM","statutCompte","devise","niveauCompte","modeOuvCompte","modeCloCompte"},
    // allowSetters=true, allowGetters=false)
    // @OneToOne(fetch = FetchType.LAZY)
    // @JoinColumn(name = "yCompteIdFk",insertable = false, updatable=true)
    // private CompteEntity compte;

    @NotNull
    @Column(name = "xTypeWalletCode", length = 2, unique = true)
    @Size(min = 2, max = 2)
    private String typeWalletCode;

    @NotNull
    @Column(name = "xTypeWalletDsg", length = 64)
    private String typeWalletDsg;

    @NotNull
    @Column(name = "xTypeWalletBoolExemptCom")
    private boolean typeWalletBoolExemptCom;

    @JsonIgnoreProperties(value = { "typeWallet" }, allowSetters = true, allowGetters = false)
    @OneToMany(mappedBy = "typeWallet", fetch = FetchType.LAZY)
    @JsonIgnore

    private List<WalletEntity> wallet;

    @JsonIgnoreProperties(value = { "typeWallet" }, allowSetters = true, allowGetters = false)
    @OneToMany(mappedBy = "typeWallet", fetch = FetchType.LAZY)
    @JsonIgnore

    private List<ComEntity> coms;

    @Column(name = "SysUser", length = 32)
    private String SysUser;
    @Column(name = "SysAction", length = 32)
    private String SysAction;
    @Column(name = "SysAdresseIp", length = 32)
    private String SysAdresseIp;
    @Column(name = "SysDate")
    private LocalDate SysDate;

    public TypeWalletModel toModel() {
	TypeWalletModel model = new TypeWalletModel();
	model.setTypeWalletId(this.typeWalletId);
	model.setTypeWalletCode(this.typeWalletCode);
	model.setTypeWalletDsg(this.typeWalletDsg);
	model.setTypeWalletBoolExemptCom(this.typeWalletBoolExemptCom);
	return model;
}

}
