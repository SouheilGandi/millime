package com.proxy.pay.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.*;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.proxy.pay.entities.MessageErreurEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.services.MessageErreurService;

@ControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class MimExceptionHandler {

    @Autowired
    MessageErreurService messageErreurService;
    
    @ExceptionHandler(MimException.class)
    public ResponseEntity<List<MessageErreurEntity>> handleMimException(MimException bex) {

        List<MessageErreurEntity> listOfmsgError = messageErreurService.getByMimException(bex);

        listOfmsgError.get(0).setInfos(bex.getInfos());
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).contentType(MediaType.APPLICATION_JSON).body(listOfmsgError);   
    }

}
