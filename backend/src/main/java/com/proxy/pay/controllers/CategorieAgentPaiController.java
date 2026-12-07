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

import com.proxy.pay.entities.CategorieAgentPaiEntity;

import com.proxy.pay.models.CategorieAgentPaiModel;

import com.proxy.pay.services.CategorieAgentPaiService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/categorieAgentPai", produces = MediaType.APPLICATION_JSON_VALUE)
public class CategorieAgentPaiController extends BaseController<CategorieAgentPaiEntity, CategorieAgentPaiModel, Long>{
    @Autowired
    private CategorieAgentPaiService categorieAgentPaiService;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<CategorieAgentPaiEntity>> getOne(@PathVariable String name) {
        List<CategorieAgentPaiEntity> categorieAgentPais =  categorieAgentPaiService.getAll();
        // CategorieAgentPaiModel=new ArrayList<CategorieAgentPaiEntity>();
        //pp.add(PPEntity.builder().build()) ;
        return ResponseEntity.status(HttpStatus.OK).body(categorieAgentPais);
    }

    
    
}