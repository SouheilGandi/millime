package com.proxy.pay.controllers;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.proxy.pay.config.ExceptionConstantes;
import com.proxy.pay.entities.FacturierEntity;
import com.proxy.pay.entities.ModeOuvCloCompteEntity;
import com.proxy.pay.enums.CritereTypeEnum;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.models.FacturierModel;
import com.proxy.pay.models.InvoiceModel;
import com.proxy.pay.services.FacturierService;

import feign.Param;
import lombok.extern.slf4j.Slf4j;

@RestController
@CrossOrigin
@Slf4j
@RequestMapping(value = "/facturier", produces = MediaType.APPLICATION_JSON_VALUE)
public class FacturierController extends BaseController<FacturierEntity, FacturierModel, Long> {
    @Autowired
    private FacturierService facturierService;

    @GetMapping("/name/{name}")
    public ResponseEntity<List<FacturierEntity>> getOne(@PathVariable String name) {
        List<FacturierEntity> facturiers = facturierService.getAll();
        // FacturierModel=new ArrayList<FacturierEntity>();
        // pp.add(PPEntity.builder().build()) ;
        return ResponseEntity.status(HttpStatus.OK).body(facturiers);
    }

    // extract/invoices?biller=701&objectReference=668645050
    @GetMapping("/extract")
    public ResponseEntity<List<InvoiceModel>> extract(@RequestParam(required = false) String biller,
            @RequestParam(required = false) String critereType,
            @RequestParam(required = false) String objectReference,
            @RequestParam(required = false) String clientCode,
            @RequestParam(required = false) String paramName //can be used to make choices between criteria
            
            ) throws MimException {
        List<InvoiceModel> factures = Collections.emptyList();

        CritereTypeEnum type = CritereTypeEnum.fromValue(critereType);
        switch (type) {
            case INVOICES:
                factures = facturierService.extractInvoices(biller, objectReference,clientCode,paramName);

                break;
            case RECHARGES:
                factures = facturierService.extractRecharges(biller,objectReference, clientCode,paramName);

                break;

            default:
                log.info("BUSINESS PARAM_OBG_NUL");
                throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.PARAM_OBG_NUL);

        }

        return ResponseEntity.status(HttpStatus.OK).body(factures);
    }

    @GetMapping("/order/{id}")
    public ResponseEntity<Map<String, String>> order(@PathVariable(required = false) String id,
            @RequestParam(required = false) String critereType,
            @RequestParam(required = false) String paymentMean,
            @RequestParam(required = false) String addedAmount

    ) throws MimException {

        Map<String, String> facture = Collections.emptyMap();

        CritereTypeEnum type = CritereTypeEnum.fromValue(critereType);
        switch (type) {
            case INVOICES:
                facture = facturierService.orderInvoice(id, paymentMean, addedAmount);

                break;
            case RECHARGES:
                facture = facturierService.orderRecharge(id, paymentMean, addedAmount);

                break;

            default:
                log.info("BUSINESS critère non trouvé");
                throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.PARAM_OBG_NUL);

        }


        return ResponseEntity.status(HttpStatus.OK).body(facture);
    }



     @PutMapping("/{agregateurId}/{facturierId}")
    public ResponseEntity<Object> addForeignKMOCC(    
                                                    @PathVariable Long agregateurId,
                                                    @PathVariable Long facturierId              
                                                ) throws Exception
    {
        FacturierEntity entity;
            entity = facturierService.addForeignKeys(agregateurId,facturierId);
  
        return ResponseEntity.status(HttpStatus.OK).body(entity);
    }
}