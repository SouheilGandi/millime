package com.proxy.pay.services;



import com.proxy.pay.entities.TypeOpSwitchEntity;
import com.proxy.pay.models.TypeOpSwitchModel;


public interface TypeOpSwitchService extends BaseService<TypeOpSwitchEntity, TypeOpSwitchModel,Long> {

    TypeOpSwitchEntity addFereignKTypeOpSwitch(Long switchPaiId,  // Long operationId,
    Long typeOpSwitchId) throws Exception;
	
}