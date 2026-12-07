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
import java.io.Serializable;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.*;

@Data // setter & getter111
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Table(name = "xDevise",


uniqueConstraints={
@UniqueConstraint(name="UK_DEVISE_", columnNames={ "xDeviseCodeAlpha","xDeviseLangue"} )
// @UniqueConstraint(name="UK_DEVISE_", columnNames={ "xDeviseCodeAlpha","xDeviseLangue"} )  

})

public class DeviseEntity  implements Serializable {
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "xDeviseId")
    private Long deviseId ;

    @NotNull
    @Column(name = "xDeviseCodeNum")
    @Size(min=3,max=3)
    private String deviseCodeNum;
    
    @Size(min=3,max=3)
    @NotNull
    @Column(name = "xDeviseCodeAlpha")
    private String deviseCodeAlpha;
    
    @NotNull
    @Column(name = "xDeviseLangue")
    private String deviseLangue;

    @NotNull
    @Column(name = "xDeviseDsg",length = 64)
    private String deviseDsg;
      

    @Column(name = "xDeviseNbrUnite")
    private int deviseNbrUnite;

  
    @NotNull
    @Min(0)
    @Max(99)
    @Column(name = "xDeviseNbrDec")
    private int deviseNbrDec;

    @Column(name = "xDeviseUniteX1",length=20)
    private String deviseUniteX1;
    @Column(name = "xDeviseUniteX2",length=20)
    private String deviseUniteX2;
    @Column(name = "xDeviseUniteX3",length=20)
    private String deviseUniteX3;

    @Column(name = "xDeviseFractionX1",length=20)
    private String deviseFractionX1;
    @Column(name = "xDeviseFractionX2",length=20)
    private String deviseFractionX2;
    @Column(name = "xDeviseFractionX3",length=20)
    private String deviseFractionX3;

    // xDeviseUniteX1,xDeviseUniteX2,xDeviseUniteXn, 
    // xDeviseFractionX1, xDeviseFractionX2 et xDeviseFractionXn 

    // @Column(name = "xDeviseBoolPai",columnDefinition = "ENUM('O', 'N')")
    // @Enumerated(EnumType.STRING)
    // @NotNull
    // private ONenumType deviseBoolPai;
    
    @NotNull
    @Column(name = "xDeviseBoolPai")
    private boolean deviseBoolPai;

    
    //@JsonIgnoreProperties(value={"devise","uniteGestion"}, allowSetters=true, allowGetters=false)
    @OneToMany(mappedBy = "devise",fetch = FetchType.LAZY)
    @JsonIgnore

    private List<CaisseEntity> caisse;
        
    @Column(name = "SysUser", length = 32)
    private String SysUser;
    @Column(name = "SysAction", length = 32)
    private String SysAction;
    @Column(name = "SysAdresseIp", length = 32)
    private String SysAdresseIp;
    @Column(name = "SysDate" )
    private LocalDate SysDate;
      

     
    @OneToMany(mappedBy = "devise",fetch = FetchType.LAZY)
    @JsonIgnore

    private List<CompteEntity> comptey;

	@OneToMany(mappedBy = "devise", fetch = FetchType.EAGER,cascade = CascadeType.PERSIST)
	@JsonIgnore

	private List<TransactionEntity> transactions;

}
