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

import com.proxy.pay.entities.DelegationOperationEntity;

import com.proxy.pay.models.DelegationOperationModel;

import com.proxy.pay.services.DelegationOperationService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/delegationOperation", produces = MediaType.APPLICATION_JSON_VALUE)
public class DelegationOperationController extends BaseController<DelegationOperationEntity, DelegationOperationModel, Long>{
    @Autowired
    private DelegationOperationService delegationOperationService;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<DelegationOperationEntity>> getOne(@PathVariable String name) {
        List<DelegationOperationEntity> delegationOperations =  delegationOperationService.getAll();
        // DelegationOperationModel=new ArrayList<DelegationOperationEntity>();
        //pp.add(PPEntity.builder().build()) ;
        return ResponseEntity.status(HttpStatus.OK).body(delegationOperations);
    }



    @PutMapping("{categorieAgentPaiId}/{operationId}/{niveauCompteId}/delegationOperation/{delegationOperationId}")
    public ResponseEntity<Object> addFereignKDocInNiveauCompte( @PathVariable Long categorieAgentPaiId,
                                                                @PathVariable Long operationId ,
                                                                @PathVariable Long niveauCompteId,
                                                                @PathVariable Long delegationOperationId      ) throws Exception
    {
        DelegationOperationEntity entity=null;
        //try {
            entity = delegationOperationService.addFereignKDelegationOperation(categorieAgentPaiId,
            operationId,niveauCompteId,delegationOperationId);

        // } catch (Exception e) {
            
        //     return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        // }
        return ResponseEntity.status(HttpStatus.OK).body(entity);
    }
    
    
}