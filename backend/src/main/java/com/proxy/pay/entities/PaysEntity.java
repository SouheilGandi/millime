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
@Table(name = "xPays")
public class PaysEntity implements Serializable {

	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	/** The id. */
	@Column(name = "xPaysId")
	private Long paysId;

	/** code*/
	@NotNull
	@Column(name = "xPaysCode2",length=2,unique=true)
	private String paysCode2;

	@NotNull
	@Column(name = "xPaysCode3",length=3,unique=true)
	private String paysCode3;

	@NotNull
	@Column(name = "xPaysDsg",length=64)
	private String paysDsg;

	@Column(name = "SysUser", length = 32)
	private String SysUser;
    @Column(name = "SysAction", length = 32)
	private String SysAction;
    @Column(name = "SysAdresseIp", length = 32)
	private String SysAdresseIp;
    @Column(name = "SysDate" )
	private LocalDate SysDate;
      
	

	@OneToMany(mappedBy = "pays",fetch = FetchType.LAZY)
	@JsonIgnore

	private List<NationalitePaysEntity> nationalitePays;

}
