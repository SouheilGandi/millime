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

import com.proxy.pay.entities.PaysEntity;

import com.proxy.pay.models.PaysModel;

import com.proxy.pay.services.PaysService;

 
@RestController
@CrossOrigin
@RequestMapping(value = "/pays", produces = MediaType.APPLICATION_JSON_VALUE)
public class PaysController extends BaseController<PaysEntity, PaysModel, Long>{
    @Autowired
    private PaysService paysService;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<PaysEntity>> getOne(@PathVariable String name) {
        List<PaysEntity> payss =  paysService.getAll();

        return ResponseEntity.status(HttpStatus.OK).body(payss);
    }

    
    
}