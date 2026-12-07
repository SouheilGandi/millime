package com.proxy.pay.controllers;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.proxy.pay.entities.ViremEntity;

import com.proxy.pay.models.ViremModel;
import com.proxy.pay.models.ViremPermModel;
import com.proxy.pay.services.ViremService;
import com.proxy.pay.config.BatchConfig;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/virem", produces = MediaType.APPLICATION_JSON_VALUE)
public class ViremController extends BaseController<ViremEntity, ViremModel, Long>{
    @Autowired
    private ViremService viremService;

    @Autowired
    private BatchConfig batchConfig;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<ViremEntity>> getOne(@PathVariable String name) {
        List<ViremEntity> virems =  viremService.getAll();
        return ResponseEntity.status(HttpStatus.OK).body(virems);
    }

    @PostMapping("/create")
    public ResponseEntity<Object> create(@RequestBody ViremModel viremModel) throws Exception{
    	Object lentity;		
		lentity = viremService.create(viremModel);      
        return ResponseEntity.status(HttpStatus.CREATED).body(lentity);
    }


    @PostMapping("/perm/create")
    public ResponseEntity<Object> create(@RequestBody ViremPermModel viremPermModel) throws Exception{
    	Object lentity=null;		
		//lentity = viremService.create(viremModel);  
        //ViremPermModel viremPermModel=    viremPermModel;
        viremService.generateViremEntities(viremPermModel);
        return ResponseEntity.status(HttpStatus.CREATED).body(lentity);
    }
@PostMapping("/process")
public ResponseEntity<Object> process() throws Exception{
 	Object lentity=null;

    viremService.schedledProcessReadyVirems();
    return ResponseEntity.status(HttpStatus.CREATED).body(lentity);
}
@PostMapping("/reload-config")
public ResponseEntity<Object> reloadConfig() {
    try {
        batchConfig.reloadConfig();
        return ResponseEntity.ok().body(Map.of("message", "Batch configuration reloaded successfully", "disabled", batchConfig.isDisabled()));
    } catch (Exception e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Failed to reload batch configuration", "details", e.getMessage()));
    }
}

@GetMapping("/batch-status")
public ResponseEntity<Map<String, Object>> getBatchStatus() {
    boolean disabled = batchConfig.isDisabled();
    return ResponseEntity.ok(Map.of("enabled", !disabled, "disabled", disabled));
}





    
    
}