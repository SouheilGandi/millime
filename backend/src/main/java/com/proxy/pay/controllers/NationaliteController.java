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

import com.proxy.pay.entities.NationaliteEntity;

import com.proxy.pay.models.NationaliteModel;

import com.proxy.pay.services.NationaliteService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/nationalite", produces = MediaType.APPLICATION_JSON_VALUE)
public class NationaliteController extends BaseController<NationaliteEntity, NationaliteModel, Long>{
    @Autowired
    private NationaliteService nationaliteService;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<NationaliteEntity>> getOne(@PathVariable String name) {
        List<NationaliteEntity> nationalites =  nationaliteService.getAll();
        // NationaliteModel=new ArrayList<NationaliteEntity>();
        //pp.add(PPEntity.builder().build()) ;
        return ResponseEntity.status(HttpStatus.OK).body(nationalites);
    }

    
    
}