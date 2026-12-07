package com.proxy.pay.entities;

import java.io.Serializable;

import java.time.LocalDate;
import java.util.List;

import jakarta.persistence.*;

import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonIgnore;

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
@Table(name = "xCom",
uniqueConstraints={
@UniqueConstraint(name="UK_COMM",   
columnNames={   
                "xTypeWalletIdFk",
                "xTypeOpIdFk",
                "xTypeComIdFk",
				"xComNatureTrans",
				"xComCanal"
			})
})
public class ComEntity implements Serializable {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	/** The id. */
	@Column(name = "xComId")
	private Long comId;
		
	// @NotNull
	// @Column(name = "xComConstante")
	// private Float comConstante; 

	@Column(name = "xComNatureTrans",length=9)
	private String comNatureTrans;
	
	@Column(name = "xComBoolMethode",length=5)
	private String comBoolMethode="CUMUL";

	// @NotNull
	@Column(name = "xComMinorant")
	private Float comMinorant; 

	// @NotNull
	@Column(name = "xComMajorant")
	private Float comMajorant; 

	@NotNull
	@Column(name = "xComInsFinCollecte",length=10)
	private String comInsFinCollecte; 

	@NotNull
	@Column(name = "xComInsFinProfit",length=10)
	private String comInsFinProfit; 
	@NotNull
	@Column(name = "xComBoolInsFinProfitQuand",length=10)
	private String comBoolInsFinProfitQuand; 

	@Column(name = "xComCanal",length=8)
	private String comCanal; 
	
	@JsonIgnoreProperties(value = "coms", allowSetters = true, allowGetters = false)
	@ManyToOne(fetch = FetchType.LAZY)

	@JoinColumn(name = "xTypeWalletIdFk", foreignKey = @ForeignKey(name = "FK_COM_TYPEWALLET"), insertable = false, updatable = true)
	private TypeWalletEntity  typeWallet;

	@JsonIgnoreProperties(value = "coms", allowSetters = true, allowGetters = false)
	@ManyToOne(fetch = FetchType.LAZY)

	@JoinColumn(name = "xTypeOpIdFk", foreignKey = @ForeignKey(name = "FK_COM_TYPEOP"), insertable = false, updatable = true)
	private TypeOpEntity  typeOp;

	@JsonIgnoreProperties(value = "coms", allowSetters = true, allowGetters = false)
	@ManyToOne(fetch = FetchType.LAZY)

	@JoinColumn(name = "xTypeComIdFk", foreignKey = @ForeignKey(name = "FK_COM_TYPECOM"), insertable = false, updatable = true)
	private TypeComEntity  typeCom;

	@JsonIgnoreProperties(value = "coms", allowSetters = true, allowGetters = false)
	@ManyToOne(fetch = FetchType.LAZY)

	@JoinColumn(name = "xStatutComIdFk", foreignKey = @ForeignKey(name = "FK_COM_STATUTCOM"), updatable = true)
	private StatutComEntity  statutCom;

	
	@NotNull
	@Column(name = "xComEffetDate")
	private LocalDate comEffetDate;

	@Column(name = "xComExpireDate")
	private LocalDate comExpireDate;

	@JsonIgnoreProperties(value = {"com"}, allowSetters = true, allowGetters = false)
	@OneToMany(mappedBy = "com", fetch = FetchType.LAZY)
	@JsonIgnore

	private List<PalierEntity> paliers;



	@Column(name = "SysUser", length = 32)
      private String SysUser;
     @Column(name = "SysAction", length = 32)
      private String SysAction;
     @Column(name = "SysAdresseIp", length = 32)
      private String SysAdresseIp;
     @Column(name = "SysDate" )
      private LocalDate SysDate;
	

	// @JsonIgnoreProperties(value={"situationJudiciaire","nationalite","pieceIdentite","formeJuridique","com" }, allowSetters=true, allowGetters=false)
	// @OneToMany(mappedBy = "com",fetch = FetchType.LAZY)
	// @JsonIgnore
	// private List<PMEntity> personnesm;
}
