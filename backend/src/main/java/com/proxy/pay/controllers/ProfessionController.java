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

import com.proxy.pay.entities.ProfessionEntity;

import com.proxy.pay.models.ProfessionModel;

import com.proxy.pay.services.ProfessionService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/profession", produces = MediaType.APPLICATION_JSON_VALUE)
public class ProfessionController extends BaseController<ProfessionEntity, ProfessionModel, Long>{
    @Autowired
    private ProfessionService professionService;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<ProfessionEntity>> getOne(@PathVariable String name) {
        List<ProfessionEntity> professions =  professionService.getAll();
        
        return ResponseEntity.status(HttpStatus.OK).body(professions);
    }

    
    
}