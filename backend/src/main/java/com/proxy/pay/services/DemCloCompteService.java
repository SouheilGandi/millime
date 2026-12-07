package com.proxy.pay.services;



import com.proxy.pay.entities.DemCloCompteEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.models.DemCloCompteModel;


public interface DemCloCompteService extends BaseService<DemCloCompteEntity, DemCloCompteModel,Long> {

    DemCloCompteEntity addForeignKDemCloCompte(Long statusDemandeId, Long uniteGestionId, Long compteId,
            Long motifCloCompteId, Long modeCloCompteId, Long demCloCompteId) throws Exception;

    DemCloCompteEntity validate(Long id) throws MimException;
	
}