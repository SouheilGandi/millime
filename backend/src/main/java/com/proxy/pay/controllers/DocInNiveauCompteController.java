package com.proxy.pay.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.proxy.pay.entities.DocInNiveauCompteEntity;

import com.proxy.pay.models.DocInNiveauCompteModel;

import com.proxy.pay.services.DocInNiveauCompteService;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.RequestParam;


 
@RestController
@CrossOrigin

@RequestMapping(value = "/docInNiveauCompte", produces = MediaType.APPLICATION_JSON_VALUE)
public class DocInNiveauCompteController extends BaseController<DocInNiveauCompteEntity, DocInNiveauCompteModel, Long> {
    @Autowired
    private DocInNiveauCompteService docInNiveauCompteService;

    @GetMapping({"","/"})

    //@GetMapping
    //@PreAuthorize("hasRole('user')  ||  hasRole('admin')")
    public ResponseEntity<List<DocInNiveauCompteEntity>> findAll() {

        List<DocInNiveauCompteEntity> entitys = docInNiveauCompteService.getAll();
        return ResponseEntity.status(HttpStatus.OK).body(entitys);
    }

    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<DocInNiveauCompteEntity>> getOne(@PathVariable String name) {
        List<DocInNiveauCompteEntity> pp =  docInNiveauCompteService.getAll();
        pp=new ArrayList<DocInNiveauCompteEntity>();
        //pp.add(PPEntity.builder().build()) ;
        return ResponseEntity.status(HttpStatus.OK).body(pp);
    }


    @PutMapping("{docInId}/docInNiveauCompte/{niveauCompteId}/{docInNiveauCompteId}")
    public ResponseEntity<Object> addFereignKDocInNiveauCompte( @PathVariable Long docInId,
                                                                @PathVariable Long docInNiveauCompteId ,
                                                                @PathVariable Long niveauCompteId      )
    {
        DocInNiveauCompteEntity entity=null;
        try {
            entity = docInNiveauCompteService.addFereignKDocInNiveauCompte(docInId,niveauCompteId,docInNiveauCompteId);
        } catch (Exception e) {
            
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
        return ResponseEntity.status(HttpStatus.OK).body(entity);
    }

        //multiple',{docs:docinxCodes,nivs:niveauCodes,vals:boolValues});


    @PostMapping("/multiple" )
    public ResponseEntity<Object> create(@RequestBody MultipleDocinxNiv entity) throws Exception{
    	Object lentity=null;
		try {
			docInNiveauCompteService.savetMultipleDocInNiveauCompte(entity.docs,entity.nivs,
                                                                        entity.vals,entity.typeOpCode);
		} catch (Exception e) {
           return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body(e.getMessage());
		}
        return ResponseEntity.status(HttpStatus.CREATED).body(lentity);
    }

    
    
@Data // setter & getter
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_EMPTY)

    static class MultipleDocinxNiv implements Serializable {

        String[]    docs;
        String[]    nivs;
        Boolean[]   vals;
        String typeOpCode;

    }


    
}
