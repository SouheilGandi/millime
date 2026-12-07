package com.proxy.pay.services;

import java.util.List;

import com.proxy.pay.entities.MessageErreurEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.models.MessageErreurModel;

public interface MessageErreurService extends BaseService<MessageErreurEntity, MessageErreurModel,Long> {
    public List<MessageErreurEntity> getByMimException(MimException ex) ;
    
}
