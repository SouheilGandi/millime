package com.proxy.pay.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.proxy.pay.entities.AgenceEntity;
import com.proxy.pay.models.AgenceModel;
import com.proxy.pay.services.AgenceService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/agence", produces = MediaType.APPLICATION_JSON_VALUE)
public class AgenceController extends BaseController<AgenceEntity, AgenceModel, Long>{
    @Autowired
    private AgenceService agenceService;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<AgenceEntity>> getOne(@PathVariable String name) {
        List<AgenceEntity> agences =  agenceService.getAll();
        // ActiviteModel=new ArrayList<ActiviteEntity>();
        //pp.add(PPEntity.builder().build()) ;
        return ResponseEntity.status(HttpStatus.OK).body(agences);
    }
    @PutMapping("/{insFinId}/{statutId}/agence/{agenceId}")
    public ResponseEntity<Object> addFereignInsFin( @PathVariable Long insFinId,@PathVariable Long  statutId,                                                 
                                                    @PathVariable Long agenceId         )
    {
    AgenceEntity entity;
        try {
            entity = agenceService.addFereignInsFin(insFinId,statutId,agenceId);
        } catch (Exception e) {
            
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
        return ResponseEntity.status(HttpStatus.OK).body(entity);
    }
 
    
    
}