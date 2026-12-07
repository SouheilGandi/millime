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

import com.proxy.pay.entities.DocInEntity;

import com.proxy.pay.models.DocInModel;

import com.proxy.pay.services.DocInService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/docIn", produces = MediaType.APPLICATION_JSON_VALUE)
public class DocInController extends BaseController<DocInEntity, DocInModel, Long>{
    @Autowired
    private DocInService docInService;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<DocInEntity>> getOne(@PathVariable String name) {
        List<DocInEntity> pieces =  docInService.getAll();
        // DocInModel=new ArrayList<DocInEntity>();
        //pp.add(PPEntity.builder().build()) ;
        return ResponseEntity.status(HttpStatus.OK).body(pieces);
    }

    
    
    
}