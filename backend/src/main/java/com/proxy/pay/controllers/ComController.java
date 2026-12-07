package com.proxy.pay.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.proxy.pay.entities.ComEntity;

import com.proxy.pay.models.ComModel;

import com.proxy.pay.services.ComService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/com", produces = MediaType.APPLICATION_JSON_VALUE)
public class ComController extends BaseController<ComEntity, ComModel, Long>{
    @Autowired
    private ComService comService;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<ComEntity>> getOne(@PathVariable String name) {
        List<ComEntity> coms =  comService.getAll();
        // ComModel=new ArrayList<ComEntity>();
        //pp.add(PPEntity.builder().build()) ;
        return ResponseEntity.status(HttpStatus.OK).body(coms);
    }

    @PutMapping("/{typeWalletId}/{typeOpId}/{typeComId}/com/{comId}")
    public ResponseEntity<Object> addFereignKPP(    @PathVariable Long typeWalletId,
                                                    @PathVariable Long typeOpId,
                                                    @PathVariable Long typeComId,
                                                    @PathVariable Long comId         )
    {
        ComEntity entity;
        try {


            entity = comService.addFereignKCom(typeWalletId, typeOpId, typeComId, comId)   ;
            
        } catch (Exception e) {
            
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
        return ResponseEntity.status(HttpStatus.OK).body(entity);
    }

    
    
}