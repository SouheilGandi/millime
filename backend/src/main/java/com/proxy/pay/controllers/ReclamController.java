package com.proxy.pay.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.proxy.pay.entities.ReclamEntity;
import com.proxy.pay.entities.TypeReclamEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.models.ReclamModel;
import com.proxy.pay.repositories.TypeReclamRepository;
import com.proxy.pay.services.ReclamService;

@RestController
@CrossOrigin

@RequestMapping(value = "/reclam", produces = MediaType.APPLICATION_JSON_VALUE)
public class ReclamController extends BaseController<ReclamEntity, ReclamModel, Long> {
    @Autowired
    private ReclamService reclamService;
    @Autowired
    private TypeReclamRepository typeReclamRepository;

    @GetMapping("/name/{name}")
    public ResponseEntity<List<ReclamEntity>> getOne(@PathVariable String name) {
        List<ReclamEntity> reclams = reclamService.getAll();
        // ReclamModel=new ArrayList<ReclamEntity>();
        // pp.add(PPEntity.builder().build()) ;
        return ResponseEntity.status(HttpStatus.OK).body(reclams);
    }

    @Override
    @PostMapping ({"", "/"})
    public ResponseEntity<Object> create(@RequestBody ReclamEntity reclam) throws Exception {
     //   try {
            ReclamEntity savedReclam = reclamService.create(reclam);
            return new ResponseEntity<>(savedReclam, HttpStatus.CREATED);

        // } catch (Exception e) {
        //     String msg = e.getMessage();
        //      msg = (msg != null && msg.length() <60) ?  e.getMessage() : "Erreur de création ";
        //     throw new BusinessException(msg, null);
        // }
    }

    @GetMapping("/byTel/{tel}")
    public ResponseEntity<List<ReclamEntity>> getReclamsByTel(@PathVariable String tel)throws Exception {

        List<ReclamEntity> reclams = reclamService.getReclamsByTel(tel);
 
        return ResponseEntity.status(HttpStatus.OK).body(reclams);
    }

    // xTypeReclamIdFk
    // xUniteGestionIdFk
    // yAgentPaiIdFk
    // yWalletIdFk
    // zTransIdFk

}