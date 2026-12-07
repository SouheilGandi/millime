package com.proxy.pay.entities;

import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonIgnore;


import jakarta.persistence.*;
import java.io.Serializable;


import lombok.*;
import jakarta.validation.constraints.NotNull;
import com.proxy.pay.models.StatutWalletModel;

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
@Table(name = "xStatutWallet")

public class StatutWalletEntity  implements Serializable {

    // 
// 2 xStatutWalletCode
// 3 xStatutWalletDsg

    @Id
    @Column(name = "xStatutWalletId")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long statutWalletId;

    // @JsonIgnoreProperties(value={"personneP","personneM","statutCompte","devise","niveauCompte","modeOuvCompte","modeCloCompte"}, allowSetters=true, allowGetters=false)
    // @OneToOne(fetch = FetchType.LAZY)
    // @JoinColumn(name = "yCompteIdFk",insertable = false, updatable=true)
    // private CompteEntity compte;

    @NotNull
    @Column(name = "xStatutWalletCode", length=8,unique= true)
    private String statutWalletCode;

    @NonNull
	@Column(name = "xStatutWalletDsg",length=64)
    private String statutWalletDsg;
  
	@Column(name = "xStatutWalletBoolVerrou")
    private Character statutWalletBoolVerrou;

    @JsonIgnoreProperties(value={"statutWallet","compte" }, allowSetters=true, allowGetters=false)
    @OneToMany(mappedBy = "statutWallet",fetch = FetchType.LAZY)
    @JsonIgnore

    private List<WalletEntity> wallet;
     
        @Column(name = "SysUser", length = 32)
      private String SysUser;
     @Column(name = "SysAction", length = 32)
      private String SysAction;
     @Column(name = "SysAdresseIp", length = 32)
      private String SysAdresseIp;
     @Column(name = "SysDate" )
     private LocalDate SysDate;

public StatutWalletModel toModel() {
	StatutWalletModel model = new StatutWalletModel();
	model.setStatutWalletId(this.statutWalletId);
	model.setStatutWalletCode(this.statutWalletCode);
	model.setStatutWalletDsg(this.statutWalletDsg);
	model.setStatutWalletBoolVerrou(this.statutWalletBoolVerrou);
	return model;
}


}
