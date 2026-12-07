package com.proxy.pay.services;



import java.util.List;
import com.proxy.pay.entities.ViremEntity;
import com.proxy.pay.models.ViremModel;
import com.proxy.pay.models.ViremPermModel;


public interface ViremService extends BaseService<ViremEntity, ViremModel,Long> {
    ViremEntity  create( ViremModel entity) throws Exception;

    List<ViremEntity> filterReadyVirems();

    void processReadyVirems () throws Exception ;
    public List<ViremEntity> generateViremEntities(ViremPermModel viremPermModel) throws Exception ;

    void schedledProcessReadyVirems () throws Exception ;

    


}