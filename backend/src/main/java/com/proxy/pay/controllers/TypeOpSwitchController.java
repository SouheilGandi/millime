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

import com.proxy.pay.entities.TypeOpSwitchEntity;

import com.proxy.pay.models.TypeOpSwitchModel;

import com.proxy.pay.services.TypeOpSwitchService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/typeOpSwitch", produces = MediaType.APPLICATION_JSON_VALUE)
public class TypeOpSwitchController extends BaseController<TypeOpSwitchEntity, TypeOpSwitchModel, Long>{
    @Autowired
    private TypeOpSwitchService typeOpSwitchService;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<TypeOpSwitchEntity>> getOne(@PathVariable String name) {
        List<TypeOpSwitchEntity> typeOpSwitchs =  typeOpSwitchService.getAll();
        // TypeOpSwitchModel=new ArrayList<TypeOpSwitchEntity>();
        //pp.add(PPEntity.builder().build()) ;
        return ResponseEntity.status(HttpStatus.OK).body(typeOpSwitchs);
    }

    @PutMapping("{switchPaiId}/typeOpSwitch/{typeOpSwitchId}")
    public ResponseEntity<Object> addFereignKeys( @PathVariable Long switchPaiId,
                                                                @PathVariable Long typeOpSwitchId      )
    {
        TypeOpSwitchEntity entity=null;
        try {
            entity = typeOpSwitchService.addFereignKTypeOpSwitch(switchPaiId
            ,typeOpSwitchId);

        } catch (Exception e) {
            
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
        return ResponseEntity.status(HttpStatus.OK).body(entity);
    }

    
    
}