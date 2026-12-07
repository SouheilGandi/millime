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


import com.proxy.pay.entities.ModeCloCompteEntity;

import com.proxy.pay.models.ModeCloCompteModel;

import com.proxy.pay.services.ModeCloCompteService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/modeCloCompte", produces = MediaType.APPLICATION_JSON_VALUE)
public class ModeCloCompteController extends BaseController<ModeCloCompteEntity, ModeCloCompteModel, Long>{
    @Autowired
    private ModeCloCompteService modeCloCompteService;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<ModeCloCompteEntity>> getOne(@PathVariable String name) {
        List<ModeCloCompteEntity> modeCloComptes =  modeCloCompteService.getAll();
        // ActiviteModel=new ArrayList<ActiviteEntity>();
        //pp.add(PPEntity.builder().build()) ;
        return ResponseEntity.status(HttpStatus.OK).body(modeCloComptes);
    }

    // @PutMapping("/{modeOuvCompteId}/mdc/{modeCloCompteId}")
    // public ResponseEntity<Object> addFereignKMc( @PathVariable Long modeOuvCompteId,
                                                  
    //                                                 @PathVariable Long modeCloCompteId         )
    // {
    //     ModeCloCompteEntity entity;
    //     try {
    //         entity = modeCloCompteService.addFereignKMc(modeOuvCompteId,modeCloCompteId);
    //     } catch (Exception e) {
            
    //         return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
    //     }
    //     return ResponseEntity.status(HttpStatus.OK).body(entity);
    // }

    
}