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

import com.proxy.pay.entities.FacturierCritereEntity;

import com.proxy.pay.models.FacturierCritereModel;

import com.proxy.pay.services.FacturierCritereService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/facturierCritere", produces = MediaType.APPLICATION_JSON_VALUE)
public class FacturierCritereController extends BaseController<FacturierCritereEntity, FacturierCritereModel, Long>{
    @Autowired
    private FacturierCritereService facturierCritereService;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<FacturierCritereEntity>> getOne(@PathVariable String name) {
        List<FacturierCritereEntity> facturierCriteres =  facturierCritereService.getAll();
        // FacturierCritereModel=new ArrayList<FacturierCritereEntity>();
        //pp.add(PPEntity.builder().build()) ;
        return ResponseEntity.status(HttpStatus.OK).body(facturierCriteres);
    }

    
    
}