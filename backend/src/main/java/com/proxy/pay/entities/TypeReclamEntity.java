package com.proxy.pay.entities;

import java.io.Serializable;

import java.time.LocalDate;
import java.util.List;

import jakarta.persistence.*;

import com.fasterxml.jackson.annotation.*;
import com.fasterxml.jackson.annotation.JsonInclude;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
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
@Table(name = "xTypeReclam")
public class TypeReclamEntity implements Serializable {

	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	/** The id. */
	@Column(name = "xTypeReclamId")
	private Long typeReclamId;

	/** code*/
	@NotNull
	@Column(name = "xTypeReclamCode",length=8,unique=true)
	private String typeReclamCode;

	@NotNull
	@Column(name = "xTypeReclamDsg",length=64)
	private String typeReclamDsg;

	@NotNull
    @Min(value = 1, message = "Value must be at least 1")
    @Max(value = 9999, message = "Value must be at most 9999")
	@Column(name = "xTypeReclamDelaiReclamEnJour",length = 4)
	private int typeReclamDelaiReclamEnJour;

	@NotNull
    @Min(value = 1, message = "Value must be at least 1")
    @Max(value = 9999, message = "Value must be at most 9999")
	@Column(name = "xTypeReclamDelaiReponseEnJour")
	private int typeReclamDelaiReponseEnJour;	 	

    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xTypeOpIdFk",insertable = false, updatable=true)
    private TypeOpEntity typeOp;


	
	@OneToMany(mappedBy = "typeReclam",fetch = FetchType.LAZY)
    @JsonIgnore
	
    private List<ReclamEntity> reclams;





	@Column(name = "SysUser", length = 32)
	private String SysUser;
    @Column(name = "SysAction", length = 32)
	private String SysAction;
    @Column(name = "SysAdresseIp", length = 32)
	private String SysAdresseIp;
    @Column(name = "SysDate" )
	private LocalDate SysDate;
      

}
