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

import com.proxy.pay.entities.OppEntity;

import com.proxy.pay.models.OppModel;

import com.proxy.pay.services.OppService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/opp", produces = MediaType.APPLICATION_JSON_VALUE)
public class OppController extends BaseController<OppEntity, OppModel, Long>{
    @Autowired
    private OppService oppService;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<OppEntity>> getOne(@PathVariable String name) {
        List<OppEntity> opps =  oppService.getAll();
        // OppModel=new ArrayList<OppEntity>();
        //pp.add(PPEntity.builder().build()) ;
        return ResponseEntity.status(HttpStatus.OK).body(opps);
    }

    
    
}