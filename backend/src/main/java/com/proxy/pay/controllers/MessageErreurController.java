package com.proxy.pay.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.proxy.pay.entities.MessageErreurEntity;
import com.proxy.pay.models.MessageErreurModel;
import com.proxy.pay.services.MessageErreurService;

import java.util.ArrayList;
import java.util.List;




import org.springframework.http.*;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/messageErreur", produces = MediaType.APPLICATION_JSON_VALUE)
public class MessageErreurController extends BaseController<MessageErreurEntity, MessageErreurModel, Long> {
    @Autowired
    private MessageErreurService messageErreurService;

    @GetMapping("/name/{name}")
    public ResponseEntity<List<MessageErreurEntity>> getOne(@PathVariable String name) {
        List<MessageErreurEntity> c =  messageErreurService.getAll();
        c=new ArrayList<MessageErreurEntity>();
        return ResponseEntity.status(HttpStatus.OK).body(c);
    }

    @Override
    @PostMapping
    public ResponseEntity<Object> create(@RequestBody MessageErreurEntity entity) throws Exception {
        MessageErreurEntity lentity;
        // try {

            
            lentity = messageErreurService.create(entity);

         
        // } catch (Exception e) {
        // //     return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body(e.getMessage());

        // // }
        return ResponseEntity.status(HttpStatus.CREATED).body(lentity);
    }

    
}
