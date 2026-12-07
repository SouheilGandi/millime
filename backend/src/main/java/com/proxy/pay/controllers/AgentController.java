package com.proxy.pay.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


import java.util.ArrayList;
import java.util.List;

import com.proxy.pay.entities.AgentEntity;
import com.proxy.pay.entities.PPEntity;
import com.proxy.pay.models.AgentModel;
import com.proxy.pay.models.PpModel;
import com.proxy.pay.services.AgentService;
import com.proxy.pay.services.PPService;

import org.springframework.http.*;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/agent", produces = MediaType.APPLICATION_JSON_VALUE)
public class AgentController extends BaseController<AgentEntity, AgentModel, Long> {
    @Autowired
    private AgentService agentService;

    @GetMapping("/name/{name}")
    public ResponseEntity<List<AgentEntity>> getOne(@PathVariable String name) {
        List<AgentEntity> pp =  agentService.getAll();
        pp=new ArrayList<AgentEntity>();
        //pp.add(PPEntity.builder().build()) ;
        return ResponseEntity.status(HttpStatus.OK).body(pp);
    }


    @PutMapping("/{personneId}/{categorieId}/agent/{agentId}/type/{type}")
    public ResponseEntity<Object> addFereignKAgent( @PathVariable Long personneId,
                                                     @PathVariable Long categorieId,
                                                    @PathVariable String type,

                                                    @PathVariable Long agentId       )
    {
        AgentEntity entity;
        try {
            entity = agentService.addFereignKAgent(personneId,categorieId,type,agentId);
        } catch (Exception e) {
            
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
        return ResponseEntity.status(HttpStatus.OK).body(entity);
    }

    
}
