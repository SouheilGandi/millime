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

import com.proxy.pay.entities.StatutCaisseEntity;

import com.proxy.pay.models.StatutCaisseModel;

import com.proxy.pay.services.StatutCaisseService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/statutCaisse", produces = MediaType.APPLICATION_JSON_VALUE)
public class StatutCaisseController extends BaseController<StatutCaisseEntity, StatutCaisseModel, Long>{
    @Autowired
    private StatutCaisseService statutCaisseService;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<StatutCaisseEntity>> getOne(@PathVariable String name) {
        List<StatutCaisseEntity> statutCaisses =  statutCaisseService.getAll();
        // StatutCaisseModel=new ArrayList<StatutCaisseEntity>();
        //pp.add(PPEntity.builder().build()) ;
        return ResponseEntity.status(HttpStatus.OK).body(statutCaisses);
    }

    
    
}