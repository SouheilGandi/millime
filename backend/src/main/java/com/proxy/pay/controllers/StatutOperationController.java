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

import com.proxy.pay.entities.StatutOperationEntity;

import com.proxy.pay.models.StatutOperationModel;

import com.proxy.pay.services.StatutOperationService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/statutOperation", produces = MediaType.APPLICATION_JSON_VALUE)
public class StatutOperationController extends BaseController<StatutOperationEntity, StatutOperationModel, Long>{
    @Autowired
    private StatutOperationService statutOperationService;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<StatutOperationEntity>> getOne(@PathVariable String name) {
        List<StatutOperationEntity> statutOperations =  statutOperationService.getAll();
        
        return ResponseEntity.status(HttpStatus.OK).body(statutOperations);
    }

    
    
}