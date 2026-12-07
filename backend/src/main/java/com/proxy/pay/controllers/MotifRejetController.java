package com.proxy.pay.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


import java.util.ArrayList;
import java.util.List;

import com.proxy.pay.entities.MotifRejetEntity;
import com.proxy.pay.models.MotifRejetModel;
import com.proxy.pay.services.MotifRejetService;


import org.springframework.http.*;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/motifRejet", produces = MediaType.APPLICATION_JSON_VALUE)
public class MotifRejetController extends BaseController<MotifRejetEntity, MotifRejetModel, Long> {
    @Autowired
    private MotifRejetService motifRejetService;

    @GetMapping("/name/{name}")
    public ResponseEntity<List<MotifRejetEntity>> getOne(@PathVariable String name) {
        List<MotifRejetEntity> c =  motifRejetService.getAll();
        c=new ArrayList<MotifRejetEntity>();
        return ResponseEntity.status(HttpStatus.OK).body(c);
    }


    
}
