package com.proxy.pay.services;

import com.proxy.pay.entities.PalierEntity;
import com.proxy.pay.models.PalierModel;


public interface PalierService extends BaseService<PalierEntity, PalierModel,Long> {

    

    PalierEntity addFereignKPalier(Long comId, Long PalierId) throws Exception;

	
}