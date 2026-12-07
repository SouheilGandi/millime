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

import com.proxy.pay.entities.DemCloCompteEntity;
import com.proxy.pay.entities.DemNewMandEntity;
import com.proxy.pay.models.DemCloCompteModel;
import com.proxy.pay.services.DemCloCompteService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/demCloCompte", produces = MediaType.APPLICATION_JSON_VALUE)
public class DemCloCompteController extends BaseController<DemCloCompteEntity, DemCloCompteModel, Long>{
    @Autowired
    private DemCloCompteService demCloCompteService;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<DemCloCompteEntity>> getOne(@PathVariable String name) {
        List<DemCloCompteEntity> demCloComptes =  demCloCompteService.getAll();
        // ActiviteModel=new ArrayList<ActiviteEntity>();
        //pp.add(PPEntity.builder().build()) ;
        return ResponseEntity.status(HttpStatus.OK).body(demCloComptes);
    }

    


    @PutMapping("/{statusDemandeId}/{uniteGestionId}/{compteId}/{motifCloCompteId}/{modeCloCompteId}/demCloCompte/{demCloCompteId}")
    public ResponseEntity<Object> addForeignKDemCloCompte(
            @PathVariable Long      statusDemandeId,
            @PathVariable Long      uniteGestionId,
            @PathVariable Long      compteId,
            @PathVariable Long      motifCloCompteId,

            @PathVariable Long      modeCloCompteId,
            @PathVariable Long      demCloCompteId
          

    ) throws Exception {

        DemCloCompteEntity demcloCompteEntity;


 

        try {
            demcloCompteEntity = demCloCompteService.addForeignKDemCloCompte(
                statusDemandeId,
                uniteGestionId,
                compteId,
                motifCloCompteId,
                modeCloCompteId,
                demCloCompteId

            );
        } catch (Exception e) {  //nprocessable Entity

            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(e.getMessage());
        }

        return ResponseEntity.status(HttpStatus.OK).body(demcloCompteEntity);
    }

    

    @PutMapping("/validate/{id}")
    public ResponseEntity<Object> validate( @PathVariable(required = false) Long id) throws Exception {
                DemCloCompteEntity  demEntity;
        try {
            demEntity = demCloCompteService.validate(id);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());

        }

        return ResponseEntity.status(HttpStatus.OK).body( demEntity);


    }
}