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


// xFerieId (PK)
// xFerieDate
// xFerieDsg
// SysUser
// SysAction
// SysDate

@Data // setter & getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Table(name = "xFerie")
public class FerieEntity implements Serializable {

	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "xFerierId")
	private Long ferierId;

	/** code*/
	@NotNull
	@Column(name = "xFerieDate")
	private LocalDate ferieDate;

	/** designation */
	@NotNull
	@Column(name = "xFerierDsg",length=64)
	private String ferierDsg;

	@Column(name = "SysUser", length = 32)
      private String SysUser;
     @Column(name = "SysAction", length = 32)
      private String SysAction;
     @Column(name = "SysAdresseIp", length = 32)
      private String SysAdresseIp;
     @Column(name = "SysDate" )
      private LocalDate SysDate;
	

}


