package com.proxy.pay.helpers.tasks;

import java.util.List;
import java.util.concurrent.Callable;

import com.proxy.pay.entities.ViremEntity;
import com.proxy.pay.services.ViremService;

public class ViremsTask implements Callable<String> {
    private List<ViremEntity> virems;
    private ViremService viremService;


    public ViremsTask( List<ViremEntity> virems) {
        this.virems = virems;
    }
    public ViremsTask( ViremService viremService) {
        this.viremService = viremService;
        this.virems=viremService.filterReadyVirems();
    }

    public String call() throws Exception {
     
        try {            
            viremService.processReadyVirems();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return "Success";
    }
}