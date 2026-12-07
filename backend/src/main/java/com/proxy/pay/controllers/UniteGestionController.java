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

import com.proxy.pay.entities.StatutUniteOrgEntity;
import com.proxy.pay.entities.UniteGestionEntity;


import com.proxy.pay.models.UniteGestionModel;

import com.proxy.pay.services.UniteGestionService;

import org.springframework.http.*;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/uniteGestion", produces = MediaType.APPLICATION_JSON_VALUE)
public class UniteGestionController extends BaseController<UniteGestionEntity, UniteGestionModel, Long> {
    @Autowired
    private UniteGestionService uniteGestionService;

    @GetMapping("/name/{name}")
    public ResponseEntity<List<UniteGestionEntity>> getOne(@PathVariable String name) {
        List<UniteGestionEntity> c =  uniteGestionService.getAll();
        c=new ArrayList<UniteGestionEntity>();
        //pp.add(PPEntity.builder().build()) ;
        return ResponseEntity.status(HttpStatus.OK).body(c);
    }


    @PutMapping("/{agenceId}/{statutId}/unitegestion/{uniteGestionId}")
    public ResponseEntity<Object> addFereignKUg( @PathVariable Long agenceId,@PathVariable Long statutId,
    
                                                    @PathVariable Long uniteGestionId         )
    {
        UniteGestionEntity entity;
        StatutUniteOrgEntity statut=null;

        try {
            entity = uniteGestionService.addFereignKUG(agenceId,statutId,uniteGestionId);
        } catch (Exception e) {
            
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
        return ResponseEntity.status(HttpStatus.OK).body(entity);
    }


    
}
