package com.proxy.pay.entities;

import java.io.Serializable;

import java.time.LocalDate;
import java.util.List;

import jakarta.persistence.*;

import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.proxy.pay.repositories.enc.EncryptionEntityListener;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.math.BigDecimal;

import jakarta.validation.constraints.NotNull;
import lombok.*;
import com.proxy.pay.models.TypeOpModel;

/**
 * The Class Operation .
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
@Table(name = "xTypeOp")
public class TypeOpEntity implements Serializable {

	@Id
	@Column(name = "xTypeOpId")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	/** The id. */
	private Long operationId;

	/** code */
	@NotNull
	@Column(name = "xTypeOpCode", length = 8, unique = true)
	private String operationCode;


	@Column(name = "xTypeOpMontMinAutorise", precision = 19, scale = 0)
	private BigDecimal typeOpMontMinAutorise;

	@Column(name = "xTypeOpMontMaxAutorise", precision = 19, scale = 0)
	private BigDecimal typeOpMontMaxAutorise;

	// 22 Mai 2023
	// @Column(name = "xTypeOpSwitchCode", length = 8)
	// private String typeOpSwitchCode;

	/** designation */
	@NotNull
	@Column(name = "xTypeOpDsg", length = 64)
	private String operationDsg;

	@Column(name = "xTypeOpInfoLibre", length = 64)
	private String typeOperationInfoLibre;



	@Column(name = "xTypeOpSwitchPaiCode", length = 8, unique = true)
	private String typeOpSwitchCode;

	


	@NotNull
	@Column(name = "xTypeOpLibCourt", length = 32)//16
	private String typeOpLibCourt;

	@NotNull
	@Column(name = "xTypeOpBoolExemptTva")
	@Builder.Default
	private boolean typeOpBoolExemptTva=false;

	@NotNull
	@Column(name = "xTypeOpBoolExemptCom")
	@Builder.Default
	private boolean typeOpBoolExemptCom=false;

	@NotNull
	@Column(name = "xTypeOpBoolQuiPaieCom", length = 3) //prend la valeur 'DON' ou 'BEN'
	private String typeOpBoolQuiPaieCom;

	// 22 Mai 2023
    // @Column(name = "xTypeOpMontMaxGratuit")
	// private  float typeOpMontMaxGratuit;

	@Column(name = "xTypeOpMontMaxGratuit", precision = 19, scale = 0)
	private BigDecimal typeOpMontMaxGratuit;

	// @NotNull
	// @Column(name = "xTypeOpBoolDoubleValidation")
	// @Builder.Default
	// private boolean typeOpBoolDoubleValidation=false;
	@NotNull
	@Column(name = "xTypeOpBoolEnrollement", length = 10)
	private String typeOpBoolEnrollement;
	@NotNull
	@Column(name = "xTypeOpRoleV1", length = 10)
	private String typeOpRoleV1;

	@Column(name = "xTypeOpRoleV2", length = 10)
	private String typeOpRoleV2;
					
	@JsonIgnoreProperties(value = "operation", allowSetters = true, allowGetters = false)
	@ManyToOne(fetch = FetchType.LAZY)

	@JoinColumn(name = "xStatutTypeOpIdFk", foreignKey = @ForeignKey(name = "FK_TYPEOP_STATUTOP"), insertable = false, updatable = true)
	private StatutOperationEntity statutOperation;
	// FK ::xStatutTypeOperationIdFk

	@JsonIgnoreProperties(value = {"typeOperation"}, allowSetters = true, allowGetters = false)
	@OneToMany(mappedBy = "typeOperation", fetch = FetchType.LAZY)
	@JsonIgnore

	private List<DelegationOperationEntity> delagationOperations;

	@JsonIgnoreProperties(value = {"typeOp"}, allowSetters = true, allowGetters = false)
	@OneToMany(mappedBy = "typeOp", fetch = FetchType.LAZY)
	@JsonIgnore

	private List<ComEntity> coms;

	@JsonIgnoreProperties(value = {"typeOperation"}, allowSetters = true, allowGetters = false)
	@OneToMany(mappedBy = "typeOperation", fetch = FetchType.LAZY)
	@JsonIgnore

	private List<TransactionEntity> transactions;


	@OneToMany(mappedBy = "typeOp", fetch = FetchType.LAZY)
	@JsonIgnore

	private List<TypeReclamEntity> typeReclam;

//	@ManyToOne(fetch = FetchType.LAZY)
//	@JoinColumn(name = "x_type_op_switch_id_fk", nullable = true)
//	private TypeOpSwitchEntity typeOpSwitch;
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "x_type_op_switch_pai_id_fk", nullable = true)
private TypeOpSwitchEntity typeOpSwitch;

	@OneToMany(mappedBy = "typeOp", fetch = FetchType.LAZY)
	@JsonIgnore

	private List<ClearingCompteEntity> clearingComptes;

	@Column(name = "SysUser", length = 32)
    private String SysUser;
    @Column(name = "SysAction", length = 32)
    private String SysAction;
    @Column(name = "SysAdresseIp", length = 32)
    private String SysAdresseIp;
    @Column(name = "SysDate" )
    private LocalDate SysDate;

 public TypeOpModel toModel() {
 	TypeOpModel model = new TypeOpModel();
 	model.setOperationId(this.operationId);
 	model.setOperationCode(this.operationCode);
 	model.setTypeOpMontMinAutorise(this.typeOpMontMinAutorise);
	 model.setTypeOpBoolEnrollement(this.typeOpBoolEnrollement);
 	model.setTypeOpMontMaxAutorise(this.typeOpMontMaxAutorise);
 	model.setTypeOpSwitchCode(this.typeOpSwitchCode);
 	model.setOperationDsg(this.operationDsg);
 	model.setTypeOperationInfoLibre(this.typeOperationInfoLibre);
 	model.setTypeOpLibCourt(this.typeOpLibCourt);
 	model.setTypeOpBoolExemptTva(this.typeOpBoolExemptTva);
 	model.setTypeOpBoolExemptCom(this.typeOpBoolExemptCom);
 	model.setTypeOpBoolQuiPaieCom(this.typeOpBoolQuiPaieCom);
 	model.setTypeOpMontMaxGratuit(this.typeOpMontMaxGratuit);
 	model.setTypeOpRoleV1(this.typeOpRoleV1);
 	model.setTypeOpRoleV2(this.typeOpRoleV2);
 	model.setStatutOperation(null); // this.statutOperation != null ? this.statutOperation.toModel() : null
 	model.setSysUser(this.SysUser);
 	model.setSysAction(this.SysAction);
 	model.setSysAdresseIp(this.SysAdresseIp);
 	model.setSysDate(this.SysDate);
 	return model;
 }

}
