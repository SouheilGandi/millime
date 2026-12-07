package com.proxy.pay.entities;

import java.io.Serializable;

import java.time.LocalDate;

import jakarta.persistence.*;
import lombok.Data;

import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonInclude;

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
@Table(name = "xModeOuvCloCompte"
, uniqueConstraints={
	@UniqueConstraint(name="UK_NIVCPT_MOUV_MCLO", columnNames={	
																	"xNiveauCompteIdFk", 
																	"xModeOuvCompteIdFk",
																	"xModeCloCompteIdFk"
																}
					)}
					
					)
public class ModeOuvCloCompteEntity implements Serializable {

	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	/** The id. */
	@Column(name = "xModeOuvCloCompteId")
	private Long modeOuvCloCompteId;
	
	@Column(name = "xModeOuvCloCompteInfoLibre",length=64)
	private String modeOuvCloCompteInfoLibre;


    @JsonIgnoreProperties(value={"modeOuvCloCompte"}, allowSetters=true, allowGetters=false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xNiveauCompteIdFk", foreignKey = @ForeignKey(name = "FK_MODOUVCLOCPTE_NIVCOMPTE"),insertable = false, updatable=true)
	private NiveauCompteEntity niveauCompte;
	
	
	@JsonIgnoreProperties(value={"modeOuvCloCompte"}, allowSetters=true, allowGetters=false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xModeOuvCompteIdFk", foreignKey = @ForeignKey(name = "FK_MODOUVCLOCPTE_MODEOUVCPTE"),insertable = false, updatable=true)
	private ModeOuvCompteEntity modeOuvCompte;
	
	@JsonIgnoreProperties(value={"modeOuvCloCompte"}, allowSetters=true, allowGetters=false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xModeCloCompteIdFk", foreignKey = @ForeignKey(name = "FK_MODOUVCLOCPTE_MODECLOCPTE"),insertable = false, updatable=true)
	private ModeCloCompteEntity modeCloCompte;
	
	
	
	@Column(name = "SysUser", length = 32)
      private String SysUser;
     @Column(name = "SysAction", length = 32)
      private String SysAction;
     @Column(name = "SysAdresseIp", length = 32)
      private String SysAdresseIp;
     @Column(name = "SysDate" )
      private LocalDate SysDate;
	
}
