package com.proxy.pay.services;



import com.proxy.pay.entities.DemNewMandEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.models.DemNewMandModel;


public interface DemNewMandService extends BaseService<DemNewMandEntity, DemNewMandModel,Long> {
 
    public DemNewMandEntity updateStatutDemNewMand(                                                                             
        Long statutDemNewMandId,
        Long demNewMandId
        )  throws Exception ;

    public boolean isBlackListed(String codePiece,String numPiece) throws Exception ;

    public DemNewMandEntity addFereignKDemNewMand( Long statutDemNewMandId,
     Long       uniteGestionId, 
     Long       compteId, 
     String     typePersonne,
     Long       idFkTitu, 
     Long       ppIdFkOldMand, 
     Long demNewMandId) throws Exception;

    public DemNewMandEntity validate(Long id)throws  MimException;



}
