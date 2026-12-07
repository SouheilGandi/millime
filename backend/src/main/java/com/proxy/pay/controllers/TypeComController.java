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

import com.proxy.pay.entities.TypeComEntity;

import com.proxy.pay.models.TypeComModel;

import com.proxy.pay.services.TypeComService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/typeCom", produces = MediaType.APPLICATION_JSON_VALUE)
public class TypeComController extends BaseController<TypeComEntity, TypeComModel, Long>{
    @Autowired
    private TypeComService typeComService;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<TypeComEntity>> getOne(@PathVariable String name) {
        List<TypeComEntity> typeComs =  typeComService.getAll();
        // TypeComModel=new ArrayList<TypeComEntity>();
        //pp.add(PPEntity.builder().build()) ;
        return ResponseEntity.status(HttpStatus.OK).body(typeComs);
    }

    
    
}