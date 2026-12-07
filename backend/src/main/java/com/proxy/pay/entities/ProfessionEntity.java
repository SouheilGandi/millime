package com.proxy.pay.entities;

import java.io.Serializable;

import java.time.LocalDate;
import jakarta.persistence.*;
import lombok.Data;
import java.util.*;

import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.NotNull;
import lombok.*;
/**
 * The Class Profession.
 * 
 * @author brz
 */

@Data // setter & getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)

@Table(name = "xProfession")
public class ProfessionEntity implements Serializable {

	
   @Id
   @GeneratedValue(strategy = GenerationType.IDENTITY)
  
	/** The id. */
	@Column(name = "xProfessionId")
	private Long professionId;

	@NotNull
	@Column(name = "xProfessionCode",length=8,unique=true)
	/** Profession code*/
	private String professionCode;

	@NotNull
	@Column(name = "xProfessionDsg",length=64)
	/** Profession Description*/
	private String professionDsg;

	//private String designationProfessionAr;
	@Column(name = "SysUser", length = 32)
      private String SysUser;
     @Column(name = "SysAction", length = 32)
      private String SysAction;
     @Column(name = "SysAdresseIp", length = 32)
      private String SysAdresseIp;
     @Column(name = "SysDate" )
      private LocalDate SysDate;
	


	
	@JsonIgnoreProperties(value={"profession","nationalite","pieceIdentite","pouvoir","demandeOuvComptes","demandeCloComptes" }, allowSetters=true, allowGetters=false)
    @OneToMany(mappedBy = "profession",fetch = FetchType.LAZY)
	@JsonIgnore


    private List<PPEntity> personnesp;


	
}
