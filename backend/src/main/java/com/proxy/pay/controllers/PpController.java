package com.proxy.pay.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;

import com.proxy.pay.entities.MessageErreurEntity;
import com.proxy.pay.entities.PPEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.models.PpModel;
import com.proxy.pay.repositories.MessageErreurRepository;
import com.proxy.pay.services.BlackListService;
import com.proxy.pay.services.PPService;

import lombok.extern.slf4j.Slf4j;

import org.springframework.http.*;
@Slf4j
 
@RestController
@CrossOrigin

@RequestMapping(value = "/pp", produces = MediaType.APPLICATION_JSON_VALUE)
public class PpController extends BaseController<PPEntity, PpModel, Long> {
    @Autowired
    private PPService ppService;

    @Autowired
    private BlackListService blackListService;

    @GetMapping("/name/{name}")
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

    @Autowired
    MessageErreurRepository messageErreurRepository;

    @GetMapping("/{ppNoPieceIdentite}/pp")
    public ResponseEntity<Object> findBypNoPieceIdentite( @PathVariable String ppNoPieceIdentite       )
    {
        PPEntity entity;
        try {
                blackListService.isBlackListed("CIN", ppNoPieceIdentite) ;
         //  throw new BusinessException("MTR0006",ppNoPieceIdentite);

        // }catch (BusinessException ex) {


        //     List<MessageErreurEntity> listOfmsgError = messageErreurRepository.findByMessageErreurCode(ex.getMessage());

        //     for (int i = 0; i < listOfmsgError.size(); i++) {

        //         String description = listOfmsgError.get(i).getMessageErreurDsg();
        //         listOfmsgError.get(i).setMessageErreurDsg(MessageFormat.format(description, ex.getCustomParameter()));
        //     }

        //     return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(listOfmsgError);

        // } catch (Exception e) {
        //     // TODO Auto-generated catch block
        //     e.printStackTrace();
        // } 

        // try {
            entity = ppService.findBypNoPieceIdentite(ppNoPieceIdentite,"CIN");
            if (entity!=null)
            log.info("ppid == "+entity.getPpId().toString());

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
