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

import com.proxy.pay.entities.ModeOuvCompteEntity;

import com.proxy.pay.models.ModeOuvCompteModel;

import com.proxy.pay.services.ModeOuvCompteService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/modeOuvCompte", produces = MediaType.APPLICATION_JSON_VALUE)
public class ModeOuvCompteController extends BaseController<ModeOuvCompteEntity, ModeOuvCompteModel, Long>{
    @Autowired
    private ModeOuvCompteService modOuvCompteService;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<ModeOuvCompteEntity>> getOne(@PathVariable String name) {
        List<ModeOuvCompteEntity> modOuvComptes =  modOuvCompteService.getAll();
        // ActiviteModel=new ArrayList<ActiviteEntity>();
        //pp.add(PPEntity.builder().build()) ;
        return ResponseEntity.status(HttpStatus.OK).body(modOuvComptes);
    }

    
    
}