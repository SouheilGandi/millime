package com.proxy.pay.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.proxy.pay.config.ExceptionConstantes;
import com.proxy.pay.entities.ReclamHistEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.models.ReclamHistModel;

import com.proxy.pay.services.ReclamHistService;

import lombok.extern.slf4j.Slf4j;

 
@RestController
@CrossOrigin
@Slf4j
@RequestMapping(value = "/reclamHist", produces = MediaType.APPLICATION_JSON_VALUE)
public class ReclamHistController extends BaseController<ReclamHistEntity, ReclamHistModel, Long>{
    @Autowired
    private ReclamHistService reclamHistService;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<ReclamHistEntity>> getOne(@PathVariable String name) {
        List<ReclamHistEntity> reclamHists =  reclamHistService.getAll();
        // ReclamHistModel=new ArrayList<ReclamHistEntity>();
        //pp.add(PPEntity.builder().build()) ;
        return ResponseEntity.status(HttpStatus.OK).body(reclamHists);
    }

    @Override
    @PostMapping
    public ResponseEntity<Object> create(@RequestBody ReclamHistEntity reclam) throws MimException {
        try {
            ReclamHistEntity savedReclam = reclamHistService.create(reclam);
            return new ResponseEntity<>(savedReclam, HttpStatus.CREATED);

        } catch (Exception e) {
   
                log.info("Réclamation: Erreur de création "+ e.getMessage());    
                throw new MimException("CRUD", ExceptionConstantes.CRUD.CREATION_ERR );
                                            
            
        }
    }

    
    
}