package com.proxy.pay.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.ArrayList;
import java.util.List;
import com.proxy.pay.entities.CaisseEntity;
import com.proxy.pay.models.CaisseModel;
import com.proxy.pay.services.CaisseService;
import org.springframework.http.*;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/caisse", produces = MediaType.APPLICATION_JSON_VALUE)
public class CaisseController extends BaseController<CaisseEntity, CaisseModel, Long> {
    @Autowired
    private CaisseService caisseService;

    @GetMapping("/name/{name}")
    public ResponseEntity<List<CaisseEntity>> getOne(@PathVariable String name) {
        List<CaisseEntity> c =  caisseService.getAll();
        c=new ArrayList<CaisseEntity>();
        //pp.add(PPEntity.builder().build()) ;
        return ResponseEntity.status(HttpStatus.OK).body(c);
    }


    @PutMapping("/{deviseId}/{uniteGestionId}/{statutId}/caisse/{caisseId}")
    public ResponseEntity<Object> addFereignKCaisse( @PathVariable Long deviseId,
                                                    @PathVariable Long uniteGestionId,
                                                    @PathVariable Long statutId,
                                                    @PathVariable Long caisseId         )
    {
        CaisseEntity entity;
        try {
            entity = caisseService.addFereignKCaisse(deviseId,uniteGestionId,statutId,caisseId);
        } catch (Exception e) {
            
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
        return ResponseEntity.status(HttpStatus.OK).body(entity);
    }


    
}
