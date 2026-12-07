package com.proxy.pay.services;



import com.proxy.pay.entities.PPEntity;
import com.proxy.pay.models.PpModel;


public interface PPService extends BaseService<PPEntity, PpModel,Long> {
    

    PPEntity findBypNoPieceIdentite( String ppNoPieceIdentite, String code );
    PPEntity findByPpNoTelMobile(String ppNoTelMobile);
    PPEntity addFereignKPP(Long nationaliteId,Long professionId,Long PieceIdentiteId, Long pPId) throws Exception;
}
