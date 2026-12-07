package com.proxy.pay.models;


import com.proxy.pay.entities.IndicCompteEntity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
public class IndicCompteModel {
	
	/** The id. */
	private Long indicCompteId;

	/** code */
	private String indicCompteCode;

	private String indicCompteDsg;

	private String indicCompteInfoLibre;

    private Character indicCompteBoolRegulateur;

    private Character indicCompteBoolInsFin;



	public static IndicCompteModel buildFromEntity(IndicCompteEntity entity) {
        return IndicCompteModel.builder()
                .indicCompteId(entity.getIndicCompteId())
                .indicCompteCode(entity.getIndicCompteCode())
				.indicCompteBoolRegulateur(entity.getIndicCompteBoolRegulateur())
				.indicCompteBoolInsFin(entity.getIndicCompteBoolInsFin())

                .indicCompteDsg(entity.getIndicCompteDsg())
                .indicCompteInfoLibre(entity.getIndicCompteInfoLibre())
                .build();
    }

}


