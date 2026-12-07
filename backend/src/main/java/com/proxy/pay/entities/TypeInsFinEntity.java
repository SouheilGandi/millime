package com.proxy.pay.entities;

import java.io.Serializable;

import java.time.LocalDate;
import java.util.List;

import jakarta.persistence.*;
import lombok.Data;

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
@Table(name = "xTypeInsFin")
public class TypeInsFinEntity implements Serializable {

	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	/** The id. */
	@Column(name = "xTypeInsFinId")
	private Long typeInsFinId;

	/** code*/
	@NotNull
	@Column(name = "xTypeInsFinCode",length=8,unique=true)
	private String typeInsFinCode;

	/** designation */
	@NotNull
	@Column(name = "xTypeInsFinDsg",length=64)
	private String typeInsFinDsg;

    @JsonIgnoreProperties(value={"typeInsFin"}, allowSetters=true, allowGetters=false)
    @OneToMany(mappedBy = "typeInsFin",fetch = FetchType.LAZY)
    private List<InsFinEntity> insFin;

	@Column(name = "SysUser", length = 32)
      private String SysUser;
     @Column(name = "SysAction", length = 32)
      private String SysAction;
     @Column(name = "SysAdresseIp", length = 32)
      private String SysAdresseIp;
     @Column(name = "SysDate" )
      private LocalDate SysDate;
	
}
