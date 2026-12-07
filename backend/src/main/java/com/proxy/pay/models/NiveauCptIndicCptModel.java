package com.proxy.pay.models;

import java.time.LocalDate;

import com.proxy.pay.entities.NiveauCompteEntity;
import com.proxy.pay.entities.NiveauCompteIndicCompteEntity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
public class NiveauCptIndicCptModel {
    
    private NiveauCompteModel niveauCompte;

    private IndicCompteModel indicCompte;
    private float niveauIndicAutoValeur;

    
    private String SysUser;
    private String SysAction;
	private LocalDate SysDate;

    NiveauCptIndicCptModel fromEntity(NiveauCompteIndicCompteEntity entity){


        return null;
    }

    public static NiveauCptIndicCptModel buildFromEntity(NiveauCompteIndicCompteEntity entity) {
        return NiveauCptIndicCptModel.builder()
                            .niveauCompte(NiveauCompteModel.buildFromEntity( entity.getNiveauCompte())   )
                            .indicCompte(IndicCompteModel.buildFromEntity( entity.getIndicCompte())   )
                            .niveauIndicAutoValeur(entity.getNiveauIndicAutoValeur().floatValue())

                .build();
    }
}
