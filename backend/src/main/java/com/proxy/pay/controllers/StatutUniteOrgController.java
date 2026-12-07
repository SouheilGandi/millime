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

import com.proxy.pay.entities.StatutUniteOrgEntity;

import com.proxy.pay.models.StatutUniteOrgModel;

import com.proxy.pay.services.StatutUniteOrgService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/statutUniteOrg", produces = MediaType.APPLICATION_JSON_VALUE)
public class StatutUniteOrgController extends BaseController<StatutUniteOrgEntity, StatutUniteOrgModel, Long>{
    @Autowired
    private StatutUniteOrgService statutUniteOrgService;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<StatutUniteOrgEntity>> getOne(@PathVariable String name) {
        List<StatutUniteOrgEntity> statutUniteOrgs =  statutUniteOrgService.getAll();
        
        return ResponseEntity.status(HttpStatus.OK).body(statutUniteOrgs);
    }

    
    
}