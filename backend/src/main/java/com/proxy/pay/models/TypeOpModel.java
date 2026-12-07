package com.proxy.pay.models;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
public class TypeOpModel {

    /** The id. */
    private Long operationId;

    /** code */
    private String operationCode;

    private BigDecimal typeOpMontMinAutorise;
    private BigDecimal typeOpMontMaxAutorise;

    private String typeOpSwitchCode;

    /** designation */
    private String operationDsg;

    private String typeOperationInfoLibre;

    private String typeOpLibCourt;
    private String typeOpBoolEnrollement;
    private boolean typeOpBoolExemptTva;
    private boolean typeOpBoolExemptCom;
    private String typeOpBoolQuiPaieCom;

    private BigDecimal typeOpMontMaxGratuit;

    private String typeOpRoleV1;
    private String typeOpRoleV2;

    private StatutOperationModel statutOperation;

    private String SysUser;
    private String SysAction;
    private String SysAdresseIp;
    private LocalDate SysDate;


}