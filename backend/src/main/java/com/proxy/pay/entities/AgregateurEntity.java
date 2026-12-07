package com.proxy.pay.entities;

import java.io.Serializable;

import java.time.LocalDate;
import java.util.List;

import jakarta.persistence.*;

import com.fasterxml.jackson.annotation.*;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * The Class Agregateur.
 * 
 * @author brz
 */

@Data // setter & getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Table(name = "xAgregateur")

public class AgregateurEntity implements Serializable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	/** The id. */
	@Column(name = "xAgregateurId")
	private Long agregateurId;

	/** code*/
	@NotNull
	@Column(name = "xAgregateurCode",length=8,unique=true)
	private String agregateurCode;

	/** designation */
	@NotNull
	@Column(name = "xAgregateurDsg",length=64)
	private String agregateurDsg;


	@OneToMany(mappedBy = "agregateur")
	@JsonIgnore

	private List<FacturierEntity> facturiers;


	@Column(name = "SysUser", length = 32)
	private String SysUser;
    @Column(name = "SysAction", length = 32)
	private String SysAction;
    @Column(name = "SysAdresseIp", length = 32)
	private String SysAdresseIp;
    @Column(name = "SysDate" )
	private LocalDate SysDate;
      
	

}
