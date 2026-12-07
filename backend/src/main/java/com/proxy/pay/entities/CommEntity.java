package com.proxy.pay.entities;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import java.util.List;

import jakarta.persistence.*;
import lombok.Data;

import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonIgnore;

import com.fasterxml.jackson.annotation.JsonInclude;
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

@Table(name = "zComm")

public class CommEntity implements Serializable,IAuditable {

// zTransIdFk
// xSwitchPaiIdFk
// yAgentPaiIdFk	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "zCommId")
	private Long commId;

    @Column(name = "zCommInInterchangeMontant", precision = 19, scale = 0)
    private BigDecimal commInInterchangeMontant;  

	@Column(name = "zCommOutInterchangeMontant", precision = 19, scale = 0)
    private BigDecimal commOutInterchangeMontant;  
   
    @Column(name = "zCommToSwitchMontant", precision = 19, scale = 0)
    private BigDecimal commToSwitchMontant;  

	@Column(name = "zCommToAgentPaiMontant", precision = 19, scale = 0)
    private BigDecimal commToAgentPaiMontant;  



    @Column(name = "zCommSwitchPai", precision = 19, scale = 0)
    private BigDecimal zCommSwitchPai; 

    @Column(name = "zCommSwitchAgregateur", precision = 19, scale = 0)
    private BigDecimal zCommSwitchAgregateur; 

    @Column(name = "zCommInterchangeIn", precision = 19, scale = 0)
    private BigDecimal zCommInterchangeIn; 

    @Column(name = "zCommInterchangeOut", precision = 19, scale = 0)
    private BigDecimal zCommInterchangeOut; 


	@ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "zTransIdFk",foreignKey = @ForeignKey(name = "FK_COMM_TRANS") , insertable = false, updatable = true)
    private TransactionEntity  transaction; 

	@ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xSwitchPaiIdFk",foreignKey = @ForeignKey(name = "FK_COMM_SWITCH") , insertable = false, updatable = true)
    private SwitchEntity  switchPai; 

	@ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "yAgentPaiIdFk",foreignKey = @ForeignKey(name = "FK_COMM_AGENT") , insertable = false, updatable = true)
    private AgentEntity  agent; 


  
	@Column(name = "SysUser", length = 32)
	private String SysUser;
    @Column(name = "SysAction", length = 32)
	private String SysAction;
    @Column(name = "SysAdresseIp", length = 32)
	private String SysAdresseIp;
    @Column(name = "SysDate" )
	private LocalDateTime SysDate;
      
	
}
