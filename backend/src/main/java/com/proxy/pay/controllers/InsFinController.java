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

import com.proxy.pay.entities.InsFinEntity;
import com.proxy.pay.models.InsFinModel;
import com.proxy.pay.services.InsFinService;


 
@RestController
@CrossOrigin

@RequestMapping(value = "/insFin", produces = MediaType.APPLICATION_JSON_VALUE)
public class InsFinController extends BaseController<InsFinEntity, InsFinModel, Long>{
    @Autowired
    private InsFinService insFinService;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<InsFinEntity>> getOne(@PathVariable String name) {
        List<InsFinEntity> InsFin =  insFinService.getAll();
        // ActiviteModel=new ArrayList<ActiviteEntity>();
        //pp.add(PPEntity.builder().build()) ;
        return ResponseEntity.status(HttpStatus.OK).body(InsFin);
    }

    @PutMapping("/{typeId}/type/{insFinId}")
    public ResponseEntity<Object> addFereignType( @PathVariable Long typeId,
                                                   
                                                    @PathVariable Long insFinId         ) throws Exception
    {
        InsFinEntity entity;
        //try {
            entity = insFinService.addFereignType(typeId,insFinId);
        //} catch (Exception e) {
            
         //   return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        //}
        return ResponseEntity.status(HttpStatus.OK).body(entity);
    }
   
    
}