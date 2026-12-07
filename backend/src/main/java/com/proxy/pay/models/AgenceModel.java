package com.proxy.pay.models;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
public class AgenceModel {

    private Long agenceId;

    private String agenceCodeRegulateur;

    private String agenceCodeEtabPai;

    private String agenceDsg;

    private String agenceAdresse;

    private String agenceNoTel;

    private LocalDate agenceAgrDate;

    private LocalDate agenceActDate;

    private LocalDate agenceCloDate;

    private String SysUser;
    private String SysAction;
    private String SysAdresseIp;
    private LocalDate SysDate;

}
