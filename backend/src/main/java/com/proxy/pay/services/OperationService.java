package com.proxy.pay.services;


import com.proxy.pay.entities.TypeOpEntity;
import com.proxy.pay.models.TypeOpModel;


public interface OperationService extends BaseService<TypeOpEntity, TypeOpModel,Long> {

    TypeOpEntity addForeignKeys (Long statutOperationId, Long typeOpSwitchId, Long operationId)  throws Exception ;

}