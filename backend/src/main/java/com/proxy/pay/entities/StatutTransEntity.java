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
@Table(name = "xStatutTrans")

public class StatutTransEntity  implements Serializable {
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "xStatutTransId")
    private Long statutTransId ;

    @NotNull
    @Column(name = "xStatutTransCode",unique=true,length = 8)
    private String statutTransCode;
   
   
    
    @NotNull
    @Column(name = "xStatutTransDsg",length=64)
    private String statutTransDsg;

   
    @JsonIgnoreProperties(value={"statutTrans" }, allowSetters=true, allowGetters=false)
    @JsonIgnore

    @OneToMany(mappedBy = "statutTrans",fetch = FetchType.LAZY)
    private List<TransactionEntity> statutTransactions;

     

        @Column(name = "SysUser", length = 32)
      private String SysUser;
     @Column(name = "SysAction", length = 32)
      private String SysAction;
     @Column(name = "SysAdresseIp", length = 32)
      private String SysAdresseIp;
     @Column(name = "SysDate" )
      private LocalDate SysDate;
      

     
   
}
