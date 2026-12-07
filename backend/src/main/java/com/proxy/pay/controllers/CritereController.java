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

import com.proxy.pay.entities.CritereEntity;

import com.proxy.pay.models.CritereModel;

import com.proxy.pay.services.CritereService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/critere", produces = MediaType.APPLICATION_JSON_VALUE)
public class CritereController extends BaseController<CritereEntity, CritereModel, Long>{
    @Autowired
    private CritereService critereService;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<CritereEntity>> getOne(@PathVariable String name) {
        List<CritereEntity> criteres =  critereService.getAll();
        // CritereModel=new ArrayList<CritereEntity>();
        //pp.add(PPEntity.builder().build()) ;
        return ResponseEntity.status(HttpStatus.OK).body(criteres);
    }

    
    
}