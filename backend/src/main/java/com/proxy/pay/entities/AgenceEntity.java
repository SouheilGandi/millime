package com.proxy.pay.entities;


import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import java.io.Serializable;

import jakarta.validation.constraints.*;

@Data // setter & getter111
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Table(name = "xAgence")

public class AgenceEntity  implements Serializable {
    @Id
    @Column(name = "xAgenceId")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long agenceId ;

    @NotNull
    @Column(name = "xAgenceRegulateurCode",length=3,unique=true)    
    private String agenceCodeRegulateur;
 
    @Column(name = "xAgenceInsFinCode",length=3,unique=true)
    private String agenceCodeEtabPai;

    @NotNull
    @Column(name = "xAgenceDsg",length=64)
    private String agenceDsg;
    
    @NotNull
    @Column(name = "xAgenceAdresse",length=64)
    private String agenceAdresse;

    @NotNull
    @Column(name = "xAgenceTelNo",length = 13)
    private String agenceNoTel;
    
    @Column(name = "xAgenceAgrDate")
    private LocalDate agenceAgrDate;
        
    @Column(name = "xAgenceActDate")
    private LocalDate agenceActDate;
    
    @Column(name = "xAgenceCloDate")
    private LocalDate agenceCloDate;
 
    @OneToMany(mappedBy = "agence",fetch = FetchType.LAZY)
	@JsonIgnore

	private List<UniteGestionEntity> uniteGestions;


    @ManyToOne(fetch = FetchType.LAZY)
  
    @JoinColumn(name = "xInsFinIdFk",foreignKey=@ForeignKey(name="FK_AGENCE_INSTF"),insertable = false, updatable=true)
    private InsFinEntity insFin;


    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xStatutUniteOrgIdFk", foreignKey = @ForeignKey(name = "FK_AGENCE_STATUTUNITEORG"), insertable = false, updatable = true)
    private StatutUniteOrgEntity statut;



    @OneToMany(mappedBy = "agenceEmis",fetch = FetchType.LAZY)
	@JsonIgnore

	private List<MiseDispoEntity> MiseDispoEmiss;

    @OneToMany(mappedBy = "agenceRecu",fetch = FetchType.LAZY)
	@JsonIgnore

	private List<MiseDispoEntity> MiseDispoRecus;


    
    @Column(name = "SysUser", length = 32)
    private String SysUser;
    @Column(name = "SysAction", length = 32)
    private String SysAction;
    @Column(name = "SysAdresseIp", length = 32)
    private String SysAdresseIp;
    @Column(name = "SysDate" )
    private LocalDate SysDate;
      
}
