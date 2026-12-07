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



import com.proxy.pay.entities.NiveauCompteIndicCompteEntity;
import com.proxy.pay.models.NiveauCptIndicCptModel;
import com.proxy.pay.services.NiveauCompteIndicCompteService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/niveauCompteIndicCompte", produces = MediaType.APPLICATION_JSON_VALUE)
public class NiveauCompteIndicCompteController extends BaseController<NiveauCompteIndicCompteEntity, NiveauCptIndicCptModel, Long>{
    @Autowired
    private NiveauCompteIndicCompteService niveauCompteIndicCompteService;
    
    @GetMapping("/name/{name}")
    public ResponseEntity<List<NiveauCompteIndicCompteEntity>> getOne(@PathVariable String name){
        List<NiveauCompteIndicCompteEntity> NiveauCompteIndicComptes = niveauCompteIndicCompteService.getAll();

        return ResponseEntity.status(HttpStatus.OK).body(NiveauCompteIndicComptes);
    }


    @PutMapping("{niveauCompteId}/{indicCompteId}/niveauCompteIndicCompte/{niveauCompteIndicCompteId}")
    public ResponseEntity<Object> addFereignKNiveauIndicCompte( @PathVariable Long niveauCompteId,
                                                                @PathVariable Long indicCompteId,
                                                                @PathVariable Long niveauCompteIndicCompteId      ) throws Exception
    {
        NiveauCompteIndicCompteEntity entity=null;
       // try {
            entity = niveauCompteIndicCompteService.addFereignKNiveauCompteIndicCompte(niveauCompteId,
            indicCompteId,niveauCompteIndicCompteId);

      //  } catch (Exception e) {
            
      //      return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
      //  }
        return ResponseEntity.status(HttpStatus.OK).body(entity);
    }
    
}