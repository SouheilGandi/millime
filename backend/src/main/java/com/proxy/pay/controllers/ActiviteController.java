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

import com.proxy.pay.entities.ActiviteEntity;

import com.proxy.pay.models.ActiviteModel;

import com.proxy.pay.services.ActiviteService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/activite", produces = MediaType.APPLICATION_JSON_VALUE)
public class ActiviteController extends BaseController<ActiviteEntity, ActiviteModel, Long>{
    @Autowired
    private ActiviteService activiteService;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<ActiviteEntity>> getOne(@PathVariable String name) {
        List<ActiviteEntity> activites =  activiteService.getAll();
        return ResponseEntity.status(HttpStatus.OK).body(activites);
    }

    
    
}