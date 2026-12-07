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

import com.proxy.pay.entities.TypeWalletEntity;

import com.proxy.pay.models.TypeWalletModel;

import com.proxy.pay.services.TypeWalletService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/typeWallet", produces = MediaType.APPLICATION_JSON_VALUE)
public class TypeWalletController extends BaseController<TypeWalletEntity, TypeWalletModel, Long>{
    @Autowired
    private TypeWalletService typeWalletService;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<TypeWalletEntity>> getOne(@PathVariable String name) {
        List<TypeWalletEntity> typeWallets =  typeWalletService.getAll();
        
        return ResponseEntity.status(HttpStatus.OK).body(typeWallets);
    }

    
    
}