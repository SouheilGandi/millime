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
import com.proxy.pay.entities.PMEntity;
import com.proxy.pay.models.PmModel;
import com.proxy.pay.services.PMService;
import org.springframework.http.*;


 
@RestController
@CrossOrigin

@RequestMapping(value = "/pm", produces = MediaType.APPLICATION_JSON_VALUE)
public class PmController extends BaseController<PMEntity, PmModel, Long> {
    @Autowired
    private PMService pmService;

    @GetMapping("/name/{name}")
    public ResponseEntity<List<PMEntity>> getOne(@PathVariable String name) {
        List<PMEntity> pp =  pmService.getAll();
        pp=new ArrayList<PMEntity>();

        return ResponseEntity.status(HttpStatus.OK).body(pp);
    }


    @PutMapping("/{nationaliteId}/{activiteId}/{pieceIdentiteId}/{situationJudiciaireId}/{formeJuridiquaId}/pm/{pmId}")
    public ResponseEntity<Object> addFereignKPP( @PathVariable Long nationaliteId,
                                                    @PathVariable Long activiteId,
                                                    @PathVariable Long pieceIdentiteId,
                                                    @PathVariable Long situationJudiciaireId,
                                                    @PathVariable Long formeJuridiquaId,
                                                    @PathVariable Long pmId         )
    {
        PMEntity entity;
        try {
            entity = pmService.addFereignKPM(nationaliteId,activiteId,pieceIdentiteId,situationJudiciaireId,formeJuridiquaId,pmId);
        } catch (Exception e) {
            
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
        return ResponseEntity.status(HttpStatus.OK).body(entity);
    }

    @GetMapping("/{pmNoPieceIdentite}/pm")
    public ResponseEntity<Object> findBypNoPieceIdentite( @PathVariable String pmNoPieceIdentite       )
    {
        PMEntity entity;
        try {
            entity = pmService.findByPmNoPieceIdentite(pmNoPieceIdentite);
        } catch (Exception e) {
            
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
        return ResponseEntity.status(HttpStatus.OK).body(entity);
    }


   


    
}
