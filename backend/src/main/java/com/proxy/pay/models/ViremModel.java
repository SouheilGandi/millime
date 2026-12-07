package com.proxy.pay.models;


import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import jakarta.persistence.*;

import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonIgnore;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.proxy.pay.entities.IAuditable;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ViremModel implements IAuditable  {

    private Long zViremId;

   //private StatutViremEntity statutVirem;

    private String statutViremCode;
    //private ViremPermModel viremPerm;

    private String viremPermNo;
    private String zViremNo;
    private String switchPaiCode;
    private String typeOpCode;
    private String typeOpSwitchPaiCode;
    private String viremCreationDate;
    private String insFinDoCodeNum;
    private String viremDoRib;
    private String viremDoNom;
    private String insFinBenCodeNum;
    private String viremBenRib;
    private String viremBenNom;
    
    @JsonProperty("viremMont")
    private float  viremMontant;
    private String deviseCodeNum;
    private String viremLibelle;
    private String viremEcheance;
    private String viremClearingDate;
    private String viremRejetDate;
    private String motifRejetCode;


    @Builder.Default
    private String viremCanal="00";

    private String sysUser;
    private String sysAction;
    private String sysAdresseIp;
    private LocalDateTime sysDate;

}
