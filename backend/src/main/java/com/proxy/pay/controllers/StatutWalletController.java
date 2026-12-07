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

import com.proxy.pay.entities.StatutWalletEntity;

import com.proxy.pay.models.StatutWalletModel;

import com.proxy.pay.services.StatutWalletService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/statutWallet", produces = MediaType.APPLICATION_JSON_VALUE)
public class StatutWalletController extends BaseController<StatutWalletEntity, StatutWalletModel, Long>{
    @Autowired
    private StatutWalletService statutWalletService;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<StatutWalletEntity>> getOne(@PathVariable String name) {
        List<StatutWalletEntity> statutWallets =  statutWalletService.getAll();
        
        return ResponseEntity.status(HttpStatus.OK).body(statutWallets);
    }

    
    
}