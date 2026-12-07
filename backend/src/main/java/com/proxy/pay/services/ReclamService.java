package com.proxy.pay.services;



import java.util.List;

import com.proxy.pay.entities.ReclamEntity;
import com.proxy.pay.models.ReclamModel;


public interface ReclamService extends BaseService<ReclamEntity, ReclamModel,Long> {
	

    public ReclamEntity create(ReclamEntity reclam) throws Exception ;
    public List<ReclamEntity> getReclamsByTel(String tel) throws Exception ;

    

}