package com.proxy.pay.entities;

import java.io.Serializable;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

import jakarta.persistence.*;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.proxy.pay.repositories.enc.EncryptionEntityListener;

import jakarta.validation.constraints.Digits;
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
@Table(name = "xInsFin")
@EntityListeners(EncryptionEntityListener.class)

public class InsFinEntity implements Serializable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	/** The id. */
	@Column(name = "xInsFinId")
	private Long insFinId;

	/** code */
	@NotNull
	@Column(name = "xInsFinCodeNum", length = 8, unique = true)
	private String insFinCode;

	/** code */
	@NotNull
	@Column(name = "xInsFinCodeAlpha", length = 8, unique = true)
	private String insFinCodeAlpha;

	/** designation */
	@NotNull
	@Column(name = "xInsFinDsg", length = 64)
	private String insFinDsg;

	@NotNull
	@Column(name = "xInsFinAdresse", length = 64)
	private String insFinAdresse;

	@NotNull
	
	@Column(name = "xInsFinNoTel",length = 13)
	private String insFinTelNo;

	@Column(name = "xInsFinBoolCompSibtel")
	private boolean insFinBoolCompSibtel;

	@Column(name = "xInsFinBoolCompMonetique")
	private boolean insFinBoolCompMonetique;

	@Column(name = "xInsFinBoolCompMobile")
	private boolean insFinBoolCompMobile;


	@Column(name = "xInsFinBoolMillimePay")
	private boolean insFinBoolMillimePay;

	@ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xStatutUniteOrgIdFk", foreignKey = @ForeignKey(name = "FK_INSTFIN_STATUTUNITEORG"), insertable = false, updatable = true)
    private StatutUniteOrgEntity statut;

	@JsonIgnoreProperties(value = { "insFin" }, allowSetters = true, allowGetters = false)
	@ManyToOne(fetch = FetchType.LAZY)

	@JoinColumn(name = "xTypeInsFinIdFk", foreignKey = @ForeignKey(name = "FK_INSFIN_TYPEINSFIN"), insertable = false, updatable = true)
	private TypeInsFinEntity typeInsFin;

	//@JsonIgnoreProperties(value = { "insFin" }, allowSetters = true, allowGetters = false)
	@JsonIgnore

	@OneToMany(mappedBy = "insFin", fetch = FetchType.LAZY)
	private List<AgenceEntity> agence;

	@JsonIgnoreProperties(value = { "insFinProvider" }, allowSetters = true, allowGetters = false)
	@JsonIgnore

	@OneToMany(mappedBy = "insFinProvider", fetch = FetchType.LAZY)
	private List<TransactionEntity> transactionProviders;

	@JsonIgnoreProperties(value = { "insFinReceiver" }, allowSetters = true, allowGetters = false)
	@JsonIgnore

	@OneToMany(mappedBy = "insFinReceiver", fetch = FetchType.LAZY)
	private List<TransactionEntity> transactionReceivers;

	@Column(name = "SysUser", length = 32)
      private String SysUser;
     @Column(name = "SysAction", length = 32)
      private String SysAction;
     @Column(name = "SysAdresseIp", length = 32)
      private String SysAdresseIp;
     @Column(name = "SysDate" )
      private LocalDate SysDate;

	  public static boolean equalsByInsfinCode(InsFinEntity a, InsFinEntity b) {
        if (a == null && b == null) return true;
        if (a == null || b == null) return false;
        return Objects.equals(a.getInsFinCode(), b.getInsFinCode());
    }
	

}
