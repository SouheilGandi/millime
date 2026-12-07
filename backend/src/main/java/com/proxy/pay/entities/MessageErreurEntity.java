package com.proxy.pay.entities;

import java.io.Serializable;

import java.time.LocalDate;
import java.util.Map;

import jakarta.persistence.*;
import lombok.Data;

import com.fasterxml.jackson.annotation.JsonInclude;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.NotNull;
import lombok.*;

//   MessageErreurId int (Primary key)
// - xMessageErreurFamille varchar2(8) (Mandatory) (Ex. BUSINESS, KEYCLOAK, SQL, LOG, etc.)
// - xMessageErreurNoOrdre num(4) (Mandatory)
// - xMessageErreurLangue varchar2(2) (Mandatory)
// - xMessageErreurDsg varchar2(128) (Mandatory)
// - sysUser varchar2(32)
// - sysAction varchar2(32)
// - sysAdresseIp varchar2(32)
// - sysDate datetime

@Data // setter & getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Table(name = "xMessageErreur", uniqueConstraints={@UniqueConstraint(name="Uni_Code_L", columnNames ={  "xMessageErreurFamille", "xMessageErreurNoOrdre",   "xMessageErreurLangue"}) }
  
)
public class MessageErreurEntity  implements Serializable{

    @Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "xMessageErreurId")
    private Long messageErreurId;

    @NotNull
    @Column(name = "xMessageErreurFamille", length=8)
	private String messageErreurFamille;


    @NotNull
    @DecimalMax("9999")
    @Column(name = "xMessageErreurNoOrdre" )
	private Integer messageErreurNoOrdre;

    @NotNull
    @Column(name = "xMessageErreurLangue", length=2)
	private String messageErreurLangue;

    @NotNull
    @Column(name = "xMessageErreurDsg", length=128)
	private String messageErreurDsg;
    
    @Transient
    private Map<String, String> infos;

    @Column(name = "SysUser", length = 32)
    private String SysUser;
     
     @Column(name = "SysAction", length = 32)
     private String SysAction;
     
     @Column(name = "SysAdresseIp", length = 32)
     private String SysAdresseIp;
     
     @Column(name = "SysDate" )
     private LocalDate SysDate;
      
    
}