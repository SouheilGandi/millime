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

import com.proxy.pay.entities.StatutCompteEntity;

import com.proxy.pay.models.StatutCompteModel;

import com.proxy.pay.services.StatutCompteService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/statutCompte", produces = MediaType.APPLICATION_JSON_VALUE)
public class StatutCompteController extends BaseController<StatutCompteEntity, StatutCompteModel, Long>{
    @Autowired
    private StatutCompteService statutCompteService;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<StatutCompteEntity>> getOne(@PathVariable String name) {
        List<StatutCompteEntity> statutComptes =  statutCompteService.getAll();
        
        return ResponseEntity.status(HttpStatus.OK).body(statutComptes);
    }

    
    
}