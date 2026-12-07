package com.proxy.pay.services;



import com.proxy.pay.entities.DelegationOperationEntity;
import com.proxy.pay.models.DelegationOperationModel;


public interface DelegationOperationService extends BaseService<DelegationOperationEntity, DelegationOperationModel,Long> {

    DelegationOperationEntity addFereignKDelegationOperation(Long categorieAgentPaiId, Long operationId,Long niveauCompteId,
            Long delegationOperationId) throws Exception;
	
}