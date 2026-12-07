package com.proxy.pay.entities;


import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.proxy.pay.repositories.enc.Encrypted;
import com.proxy.pay.repositories.enc.EncryptionEntityListener;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.io.Serializable;


import java.util.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;



@Data // setter & getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Table(name = "xNationalite")
public class NationaliteEntity  implements Serializable {
    @Id 
	  @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "xNationaliteId")
    private Long nationaliteId;

    @NotNull
    @Column(name = "xNationaliteCodeNum",unique=true)
    @Size(min=3,max=3)
    private String nationaliteCodeNum;
    
    @Size(min=3,max=3)
    @NotNull
    @Column(name = "xNationaliteCodeAlpha",unique= true)
    private String nationaliteCodeAlpha;
    
    
    @Encrypted(maxLength = 64)    
    @NotNull
    @Column(name = "xNationaliteDsg",length=64)
    private String nationaliteDsg;

    @Column(name = "SysUser", length = 32)
    private String SysUser;
    @Column(name = "SysAction", length = 32)
    private String SysAction;
    @Column(name = "SysAdresseIp", length = 32)
    private String SysAdresseIp;
    @Column(name = "SysDate" )
    private LocalDate SysDate;
      


    
   // @JsonIgnoreProperties(value={"profession","nationalite","pieceIdentite","dociny","docinyMand","comptePersonnePTitu","comptePersonnePMand", "comptePersonneMtitu"}, allowSetters=true, allowGetters=false)
    @OneToMany(mappedBy = "nationalite",fetch = FetchType.LAZY)
    @JsonIgnore


    private List<PPEntity> personnesp;     
    
  //  @JsonIgnoreProperties(value={"situationJudiciaire","nationalite","pieceIdentite","formeJuridique","activite" }, allowSetters=true, allowGetters=false)
    @OneToMany(mappedBy = "nationalite",fetch = FetchType.LAZY)
    @JsonIgnore


    private List<PMEntity> personnesm;


    //@JsonIgnoreProperties(value={"profession","nationalite","pieceIdentite","dociny","docinyMand","comptePersonnePTitu","comptePersonnePMand", "comptePersonneMtitu"}, allowSetters=true, allowGetters=false)
    @OneToMany(mappedBy = "nationalite",fetch = FetchType.LAZY)
    @JsonIgnore


    private List<BlackListEntity> blacklist;



    
    

    @OneToMany(mappedBy = "nationalite",fetch = FetchType.LAZY)
    @JsonIgnore

    private List<NationalitePaysEntity> nationalitePays;
}
