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


import com.proxy.pay.entities.TypeInsFinEntity;

import com.proxy.pay.models.TypeInsFinModel;

import com.proxy.pay.services.TypeInsFinService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/typeInsFin", produces = MediaType.APPLICATION_JSON_VALUE)
public class TypeInsFinController extends BaseController<TypeInsFinEntity, TypeInsFinModel, Long>{
    @Autowired
    private TypeInsFinService typeInsFinService;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<TypeInsFinEntity>> getOne(@PathVariable String name) {
        List<TypeInsFinEntity> typeIns =  typeInsFinService.getAll();
        // ActiviteModel=new ArrayList<ActiviteEntity>();
        //pp.add(PPEntity.builder().build()) ;
        return ResponseEntity.status(HttpStatus.OK).body(typeIns);
    }

    
    
}