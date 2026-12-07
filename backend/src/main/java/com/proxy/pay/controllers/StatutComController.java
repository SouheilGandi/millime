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

import com.proxy.pay.entities.StatutComEntity;

import com.proxy.pay.models.StatutComModel;

import com.proxy.pay.services.StatutComService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/statutCom", produces = MediaType.APPLICATION_JSON_VALUE)
public class StatutComController extends BaseController<StatutComEntity, StatutComModel, Long>{
    @Autowired
    private StatutComService statutComService;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<StatutComEntity>> getOne(@PathVariable String name) {
        List<StatutComEntity> statutComs =  statutComService.getAll();
        // StatutComModel=new ArrayList<StatutComEntity>();
        //pp.add(PPEntity.builder().build()) ;
        return ResponseEntity.status(HttpStatus.OK).body(statutComs);
    }

    
    
}