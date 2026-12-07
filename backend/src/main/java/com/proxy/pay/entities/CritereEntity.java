package com.proxy.pay.entities;

import java.io.Serializable;

import java.time.LocalDate;
import java.util.List;

import jakarta.persistence.*;
import lombok.Data;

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
@Table(name = "xCritere")
public class CritereEntity implements Serializable {

	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "xCritereId")
	private Long critereId;

	@NotNull
	@Column(name = "xCritereCode",length=16,unique=true)
	private String critereCode;

	@NotNull
	@Column(name = "xCritereDsg",length=64)
	private String critereDsg;

	

	
	@Column(name = "xCritereInfoLibre",length=64)
	private String critereInfoLibre;

	@Column(name = "SysUser", length = 32)
    private String SysUser;
    
	@Column(name = "SysAction", length = 32)
    private String SysAction;
    
	@Column(name = "SysAdresseIp", length = 32)
    private String SysAdresseIp;
    
	@Column(name = "SysDate" )
      private LocalDate SysDate;
	
	// @OneToMany(mappedBy = "critere",fetch = FetchType.LAZY)
	// @JsonIgnore
	// private List<PMEntity> personnesm;	

	@OneToMany(mappedBy = "critere",fetch = FetchType.LAZY)
	@JsonIgnore
	private List<FacturierCritereEntity> criteres;
}
