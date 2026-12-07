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

import com.proxy.pay.config.ExceptionConstantes;
import com.proxy.pay.entities.TypeReclamEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.models.TypeReclamModel;

import com.proxy.pay.services.TypeReclamService;

import lombok.extern.slf4j.Slf4j;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@Slf4j
@RestController
@CrossOrigin

@RequestMapping(value = "/typeReclam", produces = MediaType.APPLICATION_JSON_VALUE)
public class TypeReclamController extends BaseController<TypeReclamEntity, TypeReclamModel, Long>{
    @Autowired
    private TypeReclamService typeReclamService;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<TypeReclamEntity>> getOne(@PathVariable String name) {
        List<TypeReclamEntity> typeReclams =  typeReclamService.getAll();
  
        return ResponseEntity.status(HttpStatus.OK).body(typeReclams);
    }

    @Override
    @PostMapping("/v2")
    public  ResponseEntity <TypeReclamModel> createFromModel(@RequestBody TypeReclamModel model) throws MimException {
        
        TypeReclamModel typeRequestModel;
        try{
             typeRequestModel = typeReclamService.createFromModel(model);
             return ResponseEntity.status(HttpStatus.OK).body(typeRequestModel);
        }
        catch ( Exception ex){
            log.info("Error in TypeReclmation controller ");
            throw new MimException("BUSINESS",ExceptionConstantes.BUSINESS.OP_ERR," ");
        }        
    }            
}