package com.proxy.pay.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.proxy.pay.entities.StatutDemandeEntity;


import com.proxy.pay.models.StatutDemandeModel;

import com.proxy.pay.services.StatutDemandeService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/statutDemandeOuvCompte", produces = MediaType.APPLICATION_JSON_VALUE)
public class StatutDemandeController extends BaseController<   StatutDemandeEntity, 
                                                            StatutDemandeModel, 
                                                            Long>{
    @Autowired
    private StatutDemandeService statutDemandeOuvCompteService;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<StatutDemandeEntity>> getOne(@PathVariable String name) {
        List<StatutDemandeEntity> typeIns =  statutDemandeOuvCompteService.getAll();
        // ActiviteModel=new ArrayList<ActiviteEntity>();
        //pp.add(PPEntity.builder().build()) ;
        return ResponseEntity.status(HttpStatus.OK).body(typeIns);
    }

    
    
}