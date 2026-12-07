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

import com.proxy.pay.entities.AgregateurEntity;

import com.proxy.pay.models.AgregateurModel;

import com.proxy.pay.services.AgregateurService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/agregateur", produces = MediaType.APPLICATION_JSON_VALUE)
public class AgregateurController extends BaseController<AgregateurEntity, AgregateurModel, Long>{
    @Autowired
    private AgregateurService agregateurService;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<AgregateurEntity>> getOne(@PathVariable String name) {
        List<AgregateurEntity> agregateurs =  agregateurService.getAll();
        // AgregateurModel=new ArrayList<AgregateurEntity>();
        //pp.add(PPEntity.builder().build()) ;
        return ResponseEntity.status(HttpStatus.OK).body(agregateurs);
    }

    
    
}