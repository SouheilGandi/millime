package com.proxy.pay.entities;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.*;

import com.fasterxml.jackson.annotation.JsonIgnore;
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
@Table(name = "yCaisse")
public class CaisseEntity implements Serializable {

	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "yCaisseId")
	private Long caisseId;

	@NotNull
	@Column(name = "yCaisseCode",length=8,unique=true)
	private String caisseCode;

	@NotNull
	@Column(name = "yCaisseDsg",length=64)
	private String caisseDsg;

	@Column(name = "yCaisseBoolCentrale")
	private boolean caisseBoolCentrale;

	@Column(name = "yCaisseBoolPrincipale")
	private boolean caisseBoolPrincipale;

	@Column(name = "yCaisseBoolDivisionnaire")
	private boolean caisseBoolDivisionnaire;

	@Column(name = "yCaisseDate")
	private LocalDateTime caisseDate;

	@Column(name = "yCaisseSolde", precision = 19, scale = 0)
	private BigDecimal caisseSolde;

	// @Column(name = "yCaisseSoldeSens")
	// private String caisseSoldeSens;

    @NotNull
    @Column(name = "yCaisseFondsRoulementMax", precision = 19, scale = 0)
    private BigDecimal caisseFondsRoulementMax;  
  

	@NotNull
	@Column(name = "yCaisseFondsRoulementMin", precision = 19, scale = 0)
     private BigDecimal caisseFondsRoulementMin;  

	@JsonIgnoreProperties(value={"caisse"}, allowSetters=true, allowGetters=false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xDeviseIdFk",foreignKey=@ForeignKey(name="FK_CAISSE_DEVISE"),insertable = false, updatable=true)
    private DeviseEntity devise;

 
	@JsonIgnoreProperties(value={"caisses"}, allowSetters=true, allowGetters=false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xUniteGestionIdFk",foreignKey=@ForeignKey(name="FK_CAISSE_UNITEG"),insertable = false, updatable=true)
    private UniteGestionEntity uniteGestion;

//	@JsonIgnoreProperties(value = {"caisse"}, allowSetters = true, allowGetters = false)
	@OneToMany(mappedBy = "caisse",fetch = FetchType.LAZY)
	@JsonIgnore

	private List<RoleEntity > roles;


	@JsonIgnoreProperties(value={"caisse"}, allowSetters=true, allowGetters=false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xStatutCaisseIdFk",foreignKey=@ForeignKey(name="FK_CAISSE_STATUT"),insertable = false, updatable=true)
    private StatutCaisseEntity statutCaisse;


	@Column(name = "SysUser", length = 32)
      private String SysUser;
     @Column(name = "SysAction", length = 32)
      private String SysAction;
     @Column(name = "SysAdresseIp", length = 32)
      private String SysAdresseIp;
     @Column(name = "SysDate" )
      private LocalDate SysDate;
	

}
