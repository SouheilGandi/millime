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

import com.proxy.pay.entities.SituationJudiciaireEntity;

import com.proxy.pay.models.SituationJudiciaireModel;

import com.proxy.pay.services.SituationJudiciaireService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/situationJudiciaire", produces = MediaType.APPLICATION_JSON_VALUE)
public class SituationJudiciaireController extends BaseController<SituationJudiciaireEntity, SituationJudiciaireModel, Long>{
    @Autowired
    private SituationJudiciaireService situationJudiciaireService;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<SituationJudiciaireEntity>> getOne(@PathVariable String name) {
        List<SituationJudiciaireEntity> situationjudiciaires =  situationJudiciaireService.getAll();
        
        return ResponseEntity.status(HttpStatus.OK).body(situationjudiciaires);
    }

    
    
}