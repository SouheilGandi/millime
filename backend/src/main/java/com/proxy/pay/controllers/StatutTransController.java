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

import com.proxy.pay.entities.StatutTransEntity;

import com.proxy.pay.models.StatutTransModel;

import com.proxy.pay.services.StatutTransService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/statutTrans", produces = MediaType.APPLICATION_JSON_VALUE)
public class StatutTransController extends BaseController<StatutTransEntity, StatutTransModel, Long>{
    @Autowired
    private StatutTransService statutTransService;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<StatutTransEntity>> getOne(@PathVariable String name) {
        List<StatutTransEntity> statutTranss =  statutTransService.getAll();
        // StatutTransModel=new ArrayList<StatutTransEntity>();
        //pp.add(PPEntity.builder().build()) ;
        return ResponseEntity.status(HttpStatus.OK).body(statutTranss);
    }

    
    
}