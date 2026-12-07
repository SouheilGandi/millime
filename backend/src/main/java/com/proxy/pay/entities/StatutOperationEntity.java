package com.proxy.pay.entities;

import java.io.Serializable;

import java.time.LocalDate;
import jakarta.persistence.*;
import java.util.*;

import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;
import lombok.*;
/**
 * The Class Statut Opeation.
 * 
 * @author brz
 */
@Data // setter & getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Table(name = "xStatutTypeOp")
public class StatutOperationEntity implements Serializable {
	
	@Id
	@Column(name = "xStatutTypeOpId")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	/** The id. */
	private Long statutOperationId;

	/** code*/
	@NotNull
	@Column(name = "xStatutTypeOpCode",length=8,unique=true)
	private String statutOperationCode;

	/** designation */
	@NotNull
	@Column(name = "xStatutTypeOpDsg",length=64)
	private String statutOperationDsg;


	@Column(name = "xStatutTypeOpBoolVerrou")
    private Character statutTypeOpBoolVerrou;
	
    @JsonIgnoreProperties(value={"statutOperation" }, allowSetters=true, allowGetters=false)
    @OneToMany(mappedBy = "statutOperation",cascade = CascadeType.PERSIST,fetch = FetchType.LAZY)
    private List<TypeOpEntity> operation;

	@Column(name = "SysUser", length = 32)
      private String SysUser;
     @Column(name = "SysAction", length = 32)
      private String SysAction;
     @Column(name = "SysAdresseIp", length = 32)
      private String SysAdresseIp;
     @Column(name = "SysDate" )
      private LocalDate SysDate;
	
}
