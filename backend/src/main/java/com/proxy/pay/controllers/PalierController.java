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

import com.proxy.pay.entities.PalierEntity;
import com.proxy.pay.models.PalierModel;

import com.proxy.pay.services.PalierService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/comPalier", produces = MediaType.APPLICATION_JSON_VALUE)
public class PalierController extends BaseController<PalierEntity, PalierModel, Long>{
    @Autowired
    private PalierService palierService;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<PalierEntity>> getOne(@PathVariable String name) {
        List<PalierEntity> paliers =  palierService.getAll();
        // PalierModel=new ArrayList<PalierEntity>();
        //pp.add(PPEntity.builder().build()) ;
        return ResponseEntity.status(HttpStatus.OK).body(paliers);
    }


    @PutMapping("/{comId}/comPalier/{palier}")
    public ResponseEntity<Object> addFereignKPalier(       @PathVariable Long comId,
                                                                @PathVariable Long palier         )
    {
        PalierEntity entity;
        try {
            entity = palierService.addFereignKPalier(comId,palier);
        } catch (Exception e) {
            
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
        return ResponseEntity.status(HttpStatus.OK).body(entity);
    }

    
    
}