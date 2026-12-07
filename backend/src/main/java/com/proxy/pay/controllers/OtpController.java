package com.proxy.pay.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;

import com.proxy.pay.entities.OtpEntity;
import com.proxy.pay.models.OtpModel;

import com.proxy.pay.services.OtpService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/otp", produces = MediaType.APPLICATION_JSON_VALUE)
public class OtpController extends BaseController<OtpEntity, OtpModel, Long>{
    @Autowired
    private OtpService otpService;
    
    @GetMapping("/name/{name}")
    public ResponseEntity<List<OtpEntity>> getOne(@PathVariable String name) {
        List<OtpEntity> otps =  otpService.getAll();
        // OtpModel=new ArrayList<OtpEntity>();
        //pp.add(PPEntity.builder().build()) ;
        return ResponseEntity.status(HttpStatus.OK).body(otps);
    }


    @GetMapping("/check")
    public ResponseEntity<Object> check(
            @RequestParam("noTelGest") String noTelGest,
            @RequestParam("otp") String otp,
            @RequestParam("onus") boolean onus,
            @RequestParam(value="montant", required=false) Double montant,
            @RequestParam(value="checkOnly", required=false) boolean checkOnly



    ) throws Exception {    
        OtpEntity otpEntite=null;
       // try {
            otpEntite = otpService.check(noTelGest,otp,onus,montant,checkOnly);
        // }  catch (BusinessException bex) {


        // }  catch (Exception e) {

        //     return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(e.getMessage());
        // }
        return ResponseEntity.status(HttpStatus.ACCEPTED).contentType(MediaType.APPLICATION_JSON).body(otpEntite);
    }

    @GetMapping("/generate")
    public ResponseEntity<Object> generate(
            @RequestParam("noTelGest") String noTelGest,
            @RequestParam(value="montant", required=false) Double montant

    ) throws Exception {    

            OtpEntity otpEntite=null;
        try {
            otpEntite = otpService.generate(noTelGest,montant);

        }  catch (Exception e) {

            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(e.getMessage());
        }
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(otpEntite);
    }

    @PostMapping("/generate")
    public ResponseEntity<Object> generateOtpNominatif(
            @RequestParam("noTelGest") String noTelGest,
            @RequestParam(value="montant", required=false) Double montant,
            @RequestParam("codeId") String codeId,
            @RequestParam("numId") String numId,
            @RequestParam("nom") String nom,
            @RequestParam("prenom") String prenom


    ) throws Exception {    

            OtpEntity otpEntite=null;
        try {
            otpEntite = otpService.generateOtpNominatif(noTelGest,montant,codeId,numId,nom,prenom);

        }  catch (Exception e) {

            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(e.getMessage());
        }
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(otpEntite);
    }


 


    
    
}