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

import com.proxy.pay.entities.PieceIdentiteEntity;

import com.proxy.pay.models.PieceIdentiteModel;

import com.proxy.pay.services.PieceIdentiteService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/pieceIdentite", produces = MediaType.APPLICATION_JSON_VALUE)
public class PieceIdentiteController extends BaseController<PieceIdentiteEntity, PieceIdentiteModel, Long>{
    @Autowired
    private PieceIdentiteService pieceIdentiteService;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<PieceIdentiteEntity>> getOne(@PathVariable String name) {
        List<PieceIdentiteEntity> pieces =  pieceIdentiteService.getAll();
        // PieceIdentiteModel=new ArrayList<PieceIdentiteEntity>();
        //pp.add(PPEntity.builder().build()) ;
        return ResponseEntity.status(HttpStatus.OK).body(pieces);
    }

    
    
    
}