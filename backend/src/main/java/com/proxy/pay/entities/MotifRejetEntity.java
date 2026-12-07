package com.proxy.pay.entities;


import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.List;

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
@Table(name = "xMotifRejet")

public class MotifRejetEntity  implements Serializable {
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "xMotifRejetId")
    private Long motifRejetId ;

    @NotNull
    @Column(name = "xMotifRejetCode",unique=true,length = 8)
    private String motifRejetCode;
     
    @NotNull
    @Column(name = "xMotifRejetDsg",length=64)
    private String motifRejetDsg;

    @Column(name = "xMotifRejetBoolVirem")
    private Character motifRejetBoolVirem;
    
    @Column(name = "xMotifRejetBoolPrelev")
    private Character motifRejetBoolPrelev;    


	@OneToMany(mappedBy = "motifRejet",fetch = FetchType.LAZY)
	@JsonIgnore

	private List<TransactionEntity> transactions;
     

      @Column(name = "SysUser", length = 32)
      private String SysUser;
      @Column(name = "SysAction", length = 32)
      private String SysAction;
      @Column(name = "SysAdresseIp", length = 32)
      private String SysAdresseIp;
      @Column(name = "SysDate" )
      private LocalDate SysDate;
      

     
   
}
