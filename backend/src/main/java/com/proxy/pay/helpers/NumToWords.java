package com.proxy.pay.helpers;

import java.util.Map;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;

import com.proxy.pay.models.ContractModel;
import com.proxy.pay.models.FileModel;

import feign.Headers;
import feign.Param;
import feign.QueryMap;
import feign.RequestLine;
//import feign.form.FormData;
import feign.Response;
import feign.form.FormData;

@FeignClient
public interface NumToWords {

  @RequestLine("POST /ntow")
  @Headers("Content-Type: multipart/form-data") 
  // @Headers("Content-Type: application/json")
  String numToWords(
    @Param("montantInput"         )   String montantInput, 
    @Param("langueInput"          )   String langueInput, 
    @Param("currencyInput"        )   String currencyInput, 
    @Param("millimeCentimeInput"  )   String millimeCentimeInput, 
    @Param("millimeCents"         )   String millimeCents,
    @Param("devise"               )   String devise

    );
 //{montantInput: '5656', langueInput: 'fr', currencyInput: 'Dinars', 
 //millimeCentimeInput: 'Millimes', millimeCents: '3'}
}
