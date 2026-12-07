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

import com.proxy.pay.entities.TypeOpEntity;

import com.proxy.pay.models.TypeOpModel;
import org.springframework.web.bind.annotation.PutMapping;
import com.proxy.pay.services.OperationService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/operation", produces = MediaType.APPLICATION_JSON_VALUE)
public class OperationController extends BaseController<TypeOpEntity, TypeOpModel, Long>{
    @Autowired
    private OperationService operationService;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<TypeOpEntity>> getOne(@PathVariable String name) {
        List<TypeOpEntity> operations =  operationService.getAll();
      
        return ResponseEntity.status(HttpStatus.OK).body(operations);
    }

    @PutMapping("/{statutOperationId}/{typeOpSwitchId}/statut/{operationId}")
    public ResponseEntity<Object> addForeignKeys(  @PathVariable Long statutOperationId,
                                                @PathVariable Long typeOpSwitchId,                                               
                                                @PathVariable Long operationId         )
    {
        TypeOpEntity entity;
        try {


            entity = operationService.addForeignKeys(statutOperationId,typeOpSwitchId,operationId);
        } catch (Exception e) {
            
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
        return ResponseEntity.status(HttpStatus.OK).body(entity);
    }

    
    
}