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

import com.proxy.pay.entities.FormeJuridiqueEntity;

import com.proxy.pay.models.FormeJuridiqueModel;

import com.proxy.pay.services.FormeJuridiqueService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/formeJuridique", produces = MediaType.APPLICATION_JSON_VALUE)
public class FormeJuridiqueController extends BaseController<FormeJuridiqueEntity, FormeJuridiqueModel, Long>{
    @Autowired
    private FormeJuridiqueService formeJuridiqueService;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<FormeJuridiqueEntity>> getOne(@PathVariable String name) {
        List<FormeJuridiqueEntity> formeJuridiques =  formeJuridiqueService.getAll();
        // FormeJuridiqueModel=new ArrayList<FormeJuridiqueEntity>();
        //pp.add(PPEntity.builder().build()) ;
        return ResponseEntity.status(HttpStatus.OK).body(formeJuridiques);
    }

    
    
}