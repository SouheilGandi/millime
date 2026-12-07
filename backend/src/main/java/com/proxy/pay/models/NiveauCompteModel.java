package com.proxy.pay.models;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.validation.constraints.NotNull;

import com.proxy.pay.entities.NiveauCompteEntity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NiveauCompteModel {

    private Long niveauCompteId;

    private String niveauCompteCode;

    private String niveauCompteDsg;

    private Character niveauCompteBoolEnrolPp;
    private Character niveauCompteBoolEnrolPm;

    private Character niveauCompteBoolEnrolEkyc;
    private Character niveauCompteBoolEnrolKyc;
    private Character niveauCompteBoolEnrolAgentD;
    private Character niveauCompteBoolEnrolAgentP;
    private Character niveauCompteBoolEnrolAgence;

    public static NiveauCompteModel buildFromEntity(NiveauCompteEntity entity) {
        return NiveauCompteModel.builder()
                .niveauCompteId(entity.getNiveauCompteId())
                .niveauCompteCode(entity.getNiveauCompteCode())
                .niveauCompteDsg(entity.getNiveauCompteDsg())
                .niveauCompteBoolEnrolPp(entity.getNiveauCompteBoolEnrolPp())
                .niveauCompteBoolEnrolPm(entity.getNiveauCompteBoolEnrolPm())
                .niveauCompteBoolEnrolEkyc(entity.getNiveauCompteBoolEnrolEkyc())
                .niveauCompteBoolEnrolKyc(entity.getNiveauCompteBoolEnrolKyc())
                .niveauCompteBoolEnrolAgentD(entity.getNiveauCompteBoolEnrolAgentD())
                .niveauCompteBoolEnrolAgentP(entity.getNiveauCompteBoolEnrolAgentP())
                .niveauCompteBoolEnrolAgence(entity.getNiveauCompteBoolEnrolAgence())
                .build();
    }

    private String SysUser;
    private String SysAction;
    private LocalDate SysDate;
}
