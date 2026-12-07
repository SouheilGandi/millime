package com.proxy.pay.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.proxy.pay.entities.DeviseEntity;

import com.proxy.pay.models.DeviseModel;

import com.proxy.pay.services.DeviseService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/devise", produces = MediaType.APPLICATION_JSON_VALUE)
public class DeviseController extends BaseController<DeviseEntity, DeviseModel, Long>{
    @Autowired
    private DeviseService deviseService;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<DeviseEntity>> getOne(@PathVariable String name) {
        List<DeviseEntity> devises =  deviseService.getAll();
 
        return ResponseEntity.status(HttpStatus.OK).body(devises);
    }

    Throwable getCause(Throwable e) {
        Throwable cause = null; 
        Throwable result = e;
    
        while(null != (cause = result.getCause())  && (result != cause) ) {
            result = cause;
        }
        return result;
    }


    @Override
    @DeleteMapping("/{id}")
    public ResponseEntity<Object> delete(@PathVariable Long id) {
        try {
            deviseService.delete(id);
        } catch (Exception e) {
            //System.out.println (e.getCause().getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(getCause(e).getMessage());
        }
        return ResponseEntity.status(HttpStatus.OK).body("Deleted success");
    }
    
    
}