package com.proxy.pay.services;


import com.proxy.pay.entities.DeviseEntity;
import com.proxy.pay.models.DeviseModel;


public interface DeviseService extends BaseService<DeviseEntity, DeviseModel,Long> {
    public DeviseEntity getCurrentDevise();

}