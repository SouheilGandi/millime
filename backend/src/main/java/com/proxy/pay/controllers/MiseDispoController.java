package com.proxy.pay.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.proxy.pay.entities.MiseDispoEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.models.MiseDispoModel;

import com.proxy.pay.services.MiseDispoService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/miseDispo", produces = MediaType.APPLICATION_JSON_VALUE)
public class MiseDispoController extends BaseController<MiseDispoEntity, MiseDispoModel, Long>{
    @Autowired
    private MiseDispoService miseDispoService;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<MiseDispoEntity>> getOne(@PathVariable String name) {
        List<MiseDispoEntity> miseDispos =  miseDispoService.getAll();
        return ResponseEntity.status(HttpStatus.OK).body(miseDispos);
    }

    @GetMapping("/code")
    public ResponseEntity<MiseDispoEntity> getBycode(@RequestParam("otp") String otp) throws MimException {
        
                MiseDispoEntity miseDispos =  miseDispoService.getBycode(otp);
        return ResponseEntity.status(HttpStatus.OK).body(miseDispos);
    }


    
    
}