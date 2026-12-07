package com.proxy.pay.services;



import com.proxy.pay.entities.DemFinActiviteEntity;
import com.proxy.pay.models.DemFinActiviteModel;


public interface DemFinActiviteService extends BaseService<DemFinActiviteEntity, DemFinActiviteModel,Long> {
 
    public DemFinActiviteEntity updateStatutDemOuvCompteMand(  
                                                                           
        Long statutDemOuvCompteMandId,

        Long demOuvCompteMandId
        )  throws Exception ;
                                                
    public boolean isBlackListed(String codePiece,String numPiece) throws Exception ;



    public DemFinActiviteEntity addFereignKDemFinActivite( Long statutDemOuvCompteMandId,
     Long       uniteGestionId, 
     String     typePersonne,
     Long       idFkPmPp, 
     Long demFinActiviteId) throws Exception;

    //public void traiterDemFinActivite(DemFinActiviteEntity demEntity);

    public DemFinActiviteEntity findFirstByPpPm(String typePersonne  ,  String codePiece,  String numPiece  )  ;
}
