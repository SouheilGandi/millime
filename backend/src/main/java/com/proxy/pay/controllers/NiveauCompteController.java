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

import com.proxy.pay.entities.NiveauCompteEntity;

import com.proxy.pay.models.NiveauCompteModel;

import com.proxy.pay.services.NiveauCompteService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/niveauCompte", produces = MediaType.APPLICATION_JSON_VALUE)
public class NiveauCompteController extends BaseController<NiveauCompteEntity, NiveauCompteModel, Long>{
    @Autowired
    private NiveauCompteService niveauCompteService;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<NiveauCompteEntity>> getOne(@PathVariable String name) {
        List<NiveauCompteEntity> NiveauComptes =  niveauCompteService.getAll();
        
        return ResponseEntity.status(HttpStatus.OK).body(NiveauComptes);
    }

    
    
}