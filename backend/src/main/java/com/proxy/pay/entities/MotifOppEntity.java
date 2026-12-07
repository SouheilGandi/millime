package com.proxy.pay.entities;


import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.proxy.pay.models.MotifOppModel;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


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
@Table(name = "xMotifOpp")

public class MotifOppEntity  implements Serializable {
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "xMotifOppId")
    private Long motifOppId ;

    @NotNull
    @Column(name = "xMotifOppCode",unique=true,length = 8)
    private String motifOppCode;
   
   
    
    @NotNull
    @Column(name = "xMotifOppDsg",length=64)
    private String motifOppDsg;

   

    @JsonIgnoreProperties(value={"motifOpp"}, allowSetters=true, allowGetters=false)
    @OneToMany(mappedBy = "motifOpp",fetch = FetchType.LAZY)
    @JsonIgnore

    private List<WalletEntity> wallet;


    @OneToMany(mappedBy = "motifOpp",fetch = FetchType.LAZY)
    @JsonIgnore

    private List<OppEntity> opps;
     

    @Column(name = "SysUser", length = 32)
    private String SysUser;
    @Column(name = "SysAction", length = 32)
    private String SysAction;
    @Column(name = "SysAdresseIp", length = 32)
    private String SysAdresseIp;
    @Column(name = "SysDate" )
    private LocalDate SysDate;
    public MotifOppModel toModel() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'toModel'");
    }
      

     
   
}
