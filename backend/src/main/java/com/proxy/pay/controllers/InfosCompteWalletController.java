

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

import com.proxy.pay.entities.PPEntity;
import com.proxy.pay.services.PPService;

import org.springframework.http.*;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/infoscomptewallet", produces = MediaType.APPLICATION_JSON_VALUE)
public class InfosCompteWalletController  {
    @Autowired
    private PPService ppService;

    @GetMapping("/telgestion/{telgestion}")
    public ResponseEntity<List<PPEntity>> getOne(@PathVariable String name) {
        List<PPEntity> pp =  ppService.getAll();
        pp=new ArrayList<PPEntity>();
        //pp.add(PPEntity.builder().build()) ;
        return ResponseEntity.status(HttpStatus.OK).body(pp);
    }


    @PutMapping("/{nationaliteId}/{professionId}/{PieceIdentiteId}/pp/{pPId}")
    public ResponseEntity<Object> addFereignKPP(    @PathVariable Long nationaliteId,
                                                    @PathVariable Long professionId,
                                                    @PathVariable Long PieceIdentiteId,
                                                    @PathVariable Long pPId         )
    {
        PPEntity entity;
        try {
            entity = ppService.addFereignKPP(nationaliteId,professionId,PieceIdentiteId,pPId);
        } catch (Exception e) {
            
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
        return ResponseEntity.status(HttpStatus.OK).body(entity);
    }


    @GetMapping("/{ppNoPieceIdentite}/pp")
    public ResponseEntity<Object> findBypNoPieceIdentite( @PathVariable String ppNoPieceIdentite       )
    {
        PPEntity entity;
        try {
            entity = ppService.findBypNoPieceIdentite(ppNoPieceIdentite,"CIN");
        } catch (Exception e) {
            
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
        return ResponseEntity.status(HttpStatus.OK).body(entity);
    }

    @GetMapping("/{ppNoTelMobile}/ppTel")
    public ResponseEntity<Object> findByPpNoTelMobile( @PathVariable String ppNoTelMobile       )
    {
        PPEntity entity;
        try {
            entity = ppService.findByPpNoTelMobile(ppNoTelMobile);
        } catch (Exception e) {
            
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
        return ResponseEntity.status(HttpStatus.OK).body(entity);
    }

    
}
