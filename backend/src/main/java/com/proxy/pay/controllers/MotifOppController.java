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

import com.proxy.pay.entities.MotifOppEntity;
import com.proxy.pay.models.MotifOppModel;
import com.proxy.pay.services.MotifOppService;


import org.springframework.http.*;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/motifOpp", produces = MediaType.APPLICATION_JSON_VALUE)
public class MotifOppController extends BaseController<MotifOppEntity, MotifOppModel, Long> {
    @Autowired
    private MotifOppService motifOppService;

    @GetMapping("/name/{name}")
    public ResponseEntity<List<MotifOppEntity>> getOne(@PathVariable String name) {
        List<MotifOppEntity> c =  motifOppService.getAll();
        c=new ArrayList<MotifOppEntity>();
        return ResponseEntity.status(HttpStatus.OK).body(c);
    }


    
}
