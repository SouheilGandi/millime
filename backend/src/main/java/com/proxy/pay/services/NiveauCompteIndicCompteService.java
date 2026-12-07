package com.proxy.pay.services;

import com.proxy.pay.entities.NiveauCompteIndicCompteEntity;
import com.proxy.pay.models.NiveauCptIndicCptModel;

public interface NiveauCompteIndicCompteService extends BaseService< NiveauCompteIndicCompteEntity,
                                                                    NiveauCptIndicCptModel,
                                                                    Long> {
    
    public NiveauCompteIndicCompteEntity addFereignKNiveauCompteIndicCompte(Long niveauCompteId,Long indicCompteId, Long niveauCompteIndicCompteId)
     
    throws Exception ;
}
