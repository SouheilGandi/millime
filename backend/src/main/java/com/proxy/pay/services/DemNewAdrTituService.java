package com.proxy.pay.services;



import java.util.List;

import com.proxy.pay.entities.DemNewAdrTituEntity;
import com.proxy.pay.entities.DemOuvCompteMandDocEntity;
import com.proxy.pay.models.DemNewAdrTituModel;


public interface DemNewAdrTituService extends BaseService<DemNewAdrTituEntity, DemNewAdrTituModel,Long> {
	public DemNewAdrTituEntity addFereignKDemOuvCompteMand(
        Long      niveau,
       String    typePersonne,
        Long      tituId, 
        Long      mandId, 

        Long      statutDemId, 
        Long      uniteGestionId,
        List<DemOuvCompteMandDocEntity>  docs,
        Long      demId
            
    
            
            ) throws Exception ;

}

