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
import org.springframework.web.bind.annotation.*;
import com.proxy.pay.entities.DemOuvCompteMandDocEntity;

import com.proxy.pay.models.DemOuvCompteMandDocModel;

import com.proxy.pay.services.DemOuvCompteMandDocService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/demOuvCompteMandDoc", produces = MediaType.APPLICATION_JSON_VALUE)
public class DemOuvCompteMandDocController extends BaseController<DemOuvCompteMandDocEntity, DemOuvCompteMandDocModel, Long>{
    @Autowired
    private DemOuvCompteMandDocService demOuvCompteMandDocService;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<DemOuvCompteMandDocEntity>> getOne(@PathVariable String name) {
        List<DemOuvCompteMandDocEntity> demOuvCompteMandDocs =  demOuvCompteMandDocService.getAll();
    
        return ResponseEntity.status(HttpStatus.OK).body(demOuvCompteMandDocs);
    }
    @PutMapping("/{id}")
       public ResponseEntity<Object> update(@PathVariable Long id, @RequestBody DemOuvCompteMandDocEntity entity) throws Exception {
        DemOuvCompteMandDocEntity lentity;
        // System.out.println("patch");
        // System.out.println(entity.getDemandeOuvCompteTmp());
        try {
            lentity = demOuvCompteMandDocService.update(id, entity);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(lentity);
    }
    
 

    
}
