package com.proxy.pay.services;



import com.proxy.pay.entities.CaisseEntity;
import com.proxy.pay.entities.PPEntity;
import com.proxy.pay.entities.UniteGestionEntity;
import com.proxy.pay.models.CaisseModel;
import com.proxy.pay.models.PpModel;
import com.proxy.pay.models.UniteGestionModel;


public interface UniteGestionService extends BaseService<UniteGestionEntity, UniteGestionModel,Long> {
    

 
    UniteGestionEntity addFereignKUG(Long agenceId,Long statutId, Long uniteGestionId) throws Exception;
}
