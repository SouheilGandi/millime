package com.proxy.pay.services;


import com.proxy.pay.entities.DocInNiveauCompteEntity;
import com.proxy.pay.models.DocInNiveauCompteModel;




public interface DocInNiveauCompteService extends BaseService<DocInNiveauCompteEntity, DocInNiveauCompteModel,Long> {
    

public    DocInNiveauCompteEntity addFereignKDocInNiveauCompte(Long docinId,Long niveauCompteId, Long docInNiveauCompteId) throws Exception;

public     void savetMultipleDocInNiveauCompte(String[] docs, String[] nivs, Boolean[] vals, String typeOpcode) throws Exception;

    
} 
