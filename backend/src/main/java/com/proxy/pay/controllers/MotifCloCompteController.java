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

import com.proxy.pay.entities.MotifCloCompteEntity;

import com.proxy.pay.models.MotifCloCompteModel;

import com.proxy.pay.services.MotifCloCompteService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/motifCloCompte", produces = MediaType.APPLICATION_JSON_VALUE)
public class MotifCloCompteController extends BaseController<   MotifCloCompteEntity, 
                                                            MotifCloCompteModel, 
                                                            Long>{
    @Autowired
    private MotifCloCompteService motifCloCompteService;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<MotifCloCompteEntity>> getOne(@PathVariable String name) {
        List<MotifCloCompteEntity> typeIns =  motifCloCompteService.getAll();
        // ActiviteModel=new ArrayList<ActiviteEntity>();
        //pp.add(PPEntity.builder().build()) ;
        return ResponseEntity.status(HttpStatus.OK).body(typeIns);
    }

    
    
}