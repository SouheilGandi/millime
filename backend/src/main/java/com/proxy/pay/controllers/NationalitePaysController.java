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

import com.proxy.pay.entities.NationalitePaysEntity;

import com.proxy.pay.models.NationalitePaysModel;

import com.proxy.pay.services.NationalitePaysService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/nationalitePays", produces = MediaType.APPLICATION_JSON_VALUE)
public class NationalitePaysController extends BaseController<NationalitePaysEntity, NationalitePaysModel, Long>{
    @Autowired
    private NationalitePaysService nationalitePaysService;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<NationalitePaysEntity>> getOne(@PathVariable String name) {
        List<NationalitePaysEntity> nationalitePayss =  nationalitePaysService.getAll();
        // NationalitePaysModel=new ArrayList<NationalitePaysEntity>();
        //pp.add(PPEntity.builder().build()) ;
        return ResponseEntity.status(HttpStatus.OK).body(nationalitePayss);
    }

    
    
}