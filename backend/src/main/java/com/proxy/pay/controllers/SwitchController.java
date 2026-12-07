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

import com.proxy.pay.entities.SwitchEntity;

import com.proxy.pay.models.SwitchModel;

import com.proxy.pay.services.SwitchService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/switch", produces = MediaType.APPLICATION_JSON_VALUE)
public class SwitchController extends BaseController<SwitchEntity, SwitchModel, Long>{
    @Autowired
    private SwitchService switchService;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<SwitchEntity>> getOne(@PathVariable String name) {
        List<SwitchEntity> switchs =  switchService.getAll();
        // SwitchModel=new ArrayList<SwitchEntity>();
        //pp.add(PPEntity.builder().build()) ;
        return ResponseEntity.status(HttpStatus.OK).body(switchs);
    }

    
    
}