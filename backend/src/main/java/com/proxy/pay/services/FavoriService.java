package com.proxy.pay.services;



import java.util.List;

import com.proxy.pay.entities.FavoriEntity;
import com.proxy.pay.models.FavoriModel;


public interface FavoriService extends BaseService<FavoriEntity, FavoriModel,Long> {


    public List<FavoriEntity> getByRibAndFacturier(String rib,String facturier);

	
}