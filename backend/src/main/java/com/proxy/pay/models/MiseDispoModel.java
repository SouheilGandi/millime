package com.proxy.pay.models;


import java.time.LocalDate;
import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MiseDispoModel {

    private Long miseDispoId;
    private String miseDispoOtp;
    private String miseDispoEmisCanal;
    private String miseDispoEmisDate;
    private AgenceModel agenceEmis;
    private String agenceEmisInsFinCode;
    private AgentModel agentPaiEmis;
    private String agentPaiEmisInsFinCode;
    private Transaction2Model transEmis;
    private String transRefEmis;
    private String typePieceIdentDoCode;
    private String miseDispoDoPieceIdentNo;
    private String miseDispoDoNom;

    private String miseDispoDoNoMobile;
    private Double miseDispoMontant;

    private String deviseCodeNum;
    private String typePieceIdentBenCode;
    private String miseDispoBenPieceIdentNo;
    private String miseDispoBenNom;
    private String miseDispoBenNoMobile;
    private String miseDispoRecuCanal;
    private String miseDispoRecuDate;
    private AgenceModel agenceRecu;
    private String agenceRecuInsFinCode;
    private AgentModel agentPaiRecu;
    private String agentPaiRecuInsFinCode;
    private String miseDispoRecuBoolBen;
    private Transaction2Model transRecu;
    private String transRefRecu;
    private String sysUser;
    private String sysAction;
    private String sysAdresseIp;
    private LocalDate sysDate;

}