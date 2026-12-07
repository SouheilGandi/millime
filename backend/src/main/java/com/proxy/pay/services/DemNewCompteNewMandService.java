package com.proxy.pay.services;



import com.proxy.pay.entities.ActiviteEntity;
import com.proxy.pay.entities.DemNewCompteEntity;

import com.proxy.pay.models.DemOuvCompteMandModel;


public interface DemNewCompteNewMandService extends BaseService<DemNewCompteEntity, DemOuvCompteMandModel,Long> {
    
    // public DemOuvCompteMandEntity addFereignKDemOuvCompteMand(  Long docinxId,
    //                                             Long personneId,
    //                                             String typeP,
    //                                             Long demOuvCompteMandId)  throws Exception ;



    public DemNewCompteEntity updateStatutDemOuvCompteMand(  
                                                                           
        Long statutDemOuvCompteMandId,

        Long demOuvCompteMandId
        )  throws Exception ;


    public DemNewCompteEntity addFereignKDemOuvCompteMand(  
                                                Long modeOuvCompteId,
                                                Long niveauCompteId,
                                                String typeP,
                                             
                                                Long statutDemOuvCompteMandId,
                                                Long uniteGestionId,
                                                Long demOuvCompteMandId
                                                )  throws Exception ;
                                                
    public boolean isBlackListed(String codePiece,String numPiece) throws Exception ;

    public void traiterDemNewCompteNewMand(DemNewCompteEntity demEntity);


}