package com.proxy.pay.services;



import com.proxy.pay.entities.BlackListEntity;
import com.proxy.pay.models.BlackListModel;


public interface BlackListService extends BaseService<BlackListEntity, BlackListModel,Long> {

    public boolean isBlackListed(String codePiece, String numPiece) throws Exception ;

	
}