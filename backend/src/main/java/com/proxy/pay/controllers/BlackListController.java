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

import com.proxy.pay.entities.BlackListEntity;

import com.proxy.pay.models.BlackListModel;

import com.proxy.pay.services.BlackListService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/blackList", produces = MediaType.APPLICATION_JSON_VALUE)
public class BlackListController extends BaseController<BlackListEntity, BlackListModel, Long>{
    @Autowired
    private BlackListService blackListService;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<BlackListEntity>> getOne(@PathVariable String name) {
        List<BlackListEntity> blackLists =  blackListService.getAll();
        // BlackListModel=new ArrayList<BlackListEntity>();
        //pp.add(PPEntity.builder().build()) ;
        return ResponseEntity.status(HttpStatus.OK).body(blackLists);
    }

    
    
}