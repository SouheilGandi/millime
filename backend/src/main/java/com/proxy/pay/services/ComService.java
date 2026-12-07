package com.proxy.pay.services;



import com.proxy.pay.entities.ComEntity;
import com.proxy.pay.models.ComModel;


public interface ComService extends BaseService<ComEntity, ComModel,Long> {

    public ComEntity addFereignKCom(
        Long typeWalletId, 
        Long typeOpId, 
        Long typeComId, 
        Long comId) throws Exception;
	
}