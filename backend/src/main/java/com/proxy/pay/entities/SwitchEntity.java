package com.proxy.pay.entities;

import java.io.Serializable;

import java.time.LocalDate;
import java.util.List;

import jakarta.persistence.*;
import lombok.Data;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import com.proxy.pay.models.SwitchModel;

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
@Table(name = "xSwitchPai")
public class SwitchEntity implements Serializable {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "xSwitchPaiId")
	private Long switchPaiId;

	@NotNull
	@Column(name = "xSwitchPaiCode",length=8,unique=true)
	private String switchPaiCode;

	@NotNull
	@Column(name = "xSwitchPaiDsg",length=64)
	private String switchPaiDsg;

	@NotNull
	@Column(name = "xSwitchPaiBoolSibtel")
	private boolean switchPaiBoolSibtel;

	@NotNull
	@Column(name = "xSwitchPaiBoolMonetique")
	private boolean switchPaiBoolMonetique;

	@NotNull
	@Column(name = "xSwitchPaiBoolMobile")
	private boolean switchPaiBoolMobile;

	@Column(name = "xSwitchPaiInfoLibre",length=64)
	private String switchPaiInfoLibre;


	@OneToMany(mappedBy = "switchPai",fetch = FetchType.LAZY)
	@JsonIgnore

	private List<CommEntity> commissions;
	
	@JsonIgnoreProperties(value = {"switchPai"}, allowSetters = true, allowGetters = false)
	@OneToMany(mappedBy = "switchPai", fetch = FetchType.LAZY)
	@JsonIgnore

	private List<TransactionEntity> transactions;


	//@JsonIgnoreProperties(value = {"switchPai"}, allowSetters = true, allowGetters = false)
	@OneToMany(mappedBy = "switchPai", fetch = FetchType.LAZY)
	@JsonIgnore

	private List<TypeOpSwitchEntity> TypeOpSwitchs;


	@Column(name = "SysUser", length = 32)
      private String SysUser;
     @Column(name = "SysAction", length = 32)
      private String SysAction;
     @Column(name = "SysAdresseIp", length = 32)
      private String SysAdresseIp;
     @Column(name = "SysDate" )
     private LocalDate SysDate;

public SwitchModel toModel() {
 SwitchModel model = new SwitchModel();
 model.setSwitchPaiId(this.switchPaiId);
 model.setSwitchPaiCode(this.switchPaiCode);
 model.setSwitchPaiDsg(this.switchPaiDsg);
 model.setSwitchPaiBoolSibtel(this.switchPaiBoolSibtel);
 model.setSwitchPaiBoolMonetique(this.switchPaiBoolMonetique);
 model.setSwitchPaiBoolMobile(this.switchPaiBoolMobile);
 model.setSwitchPaiInfoLibre(this.switchPaiInfoLibre);
 return model;
}

}
