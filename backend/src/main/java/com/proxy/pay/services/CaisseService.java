package com.proxy.pay.services;



import java.math.BigDecimal;

import com.proxy.pay.entities.RoleEntity;
import com.proxy.pay.entities.CaisseEntity;
import com.proxy.pay.entities.PPEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.models.CaisseModel;
import com.proxy.pay.models.PpModel;


public interface CaisseService extends BaseService<CaisseEntity, CaisseModel,Long> {
    

     public void ajouterValeurACaisseSolde(RoleEntity role, BigDecimal amount) throws MimException ;
     public void ajouterValeurACaisseSolde(CaisseEntity caisse, BigDecimal amount) throws MimException ;


    CaisseEntity addFereignKCaisse(Long deviseId,Long uniteGestionId, Long statutId, Long caisseId) throws Exception;
}
