package com.proxy.pay.services;



import com.proxy.pay.entities.AgentEntity;
import com.proxy.pay.entities.PPEntity;
import com.proxy.pay.models.AgentModel;
import com.proxy.pay.models.PpModel;


public interface AgentService extends BaseService<AgentEntity, AgentModel,Long> {
    

    AgentEntity addFereignKAgent(Long personneId,Long categorieId, String type,Long agentId) throws Exception;
}
