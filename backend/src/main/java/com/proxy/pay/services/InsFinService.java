package com.proxy.pay.services;



import com.proxy.pay.entities.ActiviteEntity;
import com.proxy.pay.entities.InsFinEntity;
import com.proxy.pay.entities.TypeInsFinEntity;
import com.proxy.pay.models.ActiviteModel;
import com.proxy.pay.models.InsFinModel;
import com.proxy.pay.models.TypeInsFinModel;


public interface InsFinService extends BaseService<InsFinEntity, InsFinModel,Long> {
    InsFinEntity addFereignType(Long typeInsId, Long insFinId) throws Exception;	
   
    
}