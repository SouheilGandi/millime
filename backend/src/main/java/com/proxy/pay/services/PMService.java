package com.proxy.pay.services;



import com.proxy.pay.entities.PMEntity;

import com.proxy.pay.models.PmModel;



public interface PMService extends BaseService<PMEntity, PmModel,Long> {

    PMEntity findByPmNoTel(String ppNoTel);

    
    PMEntity findByPmNoPieceIdentite( String ppNoPieceIdentite       );

    PMEntity addFereignKPM(Long nationaliteId,Long activiteId,Long pieceIdentiteId,Long situationJudiciaireId,Long formeJuridiqueId, Long pmId) throws Exception;
}
