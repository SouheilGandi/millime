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
public interface GetDocument {



  @RequestLine("POST /mimdoc/rib")
  @Headers("Content-Type: multipart/form-data")
  Response rib(@Param("data") FormData data);

  @RequestLine("POST /mimdoc/releve")
  @Headers("Content-Type: multipart/form-data")
  Response releve(@Param("data") FormData data);

  
  // // 1
  // @RequestLine("GET /mimdoc/generateAccuse")
  // // @Headers("Content-Type: multipart/form-data")
  // ResponseEntity<FileModel> sendContractData(@Param("contractModel") ContractModel contractModel);

  // // 2
  // @RequestLine("GET /mimdoc/generateAccuse")
  // @Headers("Content-Type: multipart/form-data")
  // Response download(@QueryMap Map<String, Object> queryMap);

  // 3
  @RequestLine("POST /mimdoc/generateConvention")
  @Headers("Content-Type: multipart/form-data")
  Response download2(@Param("photo1") FormData photo1, @Param("data") FormData data);
  // 4
  @RequestLine("POST /mimdoc/gencashinrecu")
  @Headers("Content-Type: multipart/form-data")
  Response cashinReceipt(@Param("data") FormData data);

  @RequestLine("POST /mimdoc/gentransfondrecu")
  @Headers("Content-Type: multipart/form-data")
  Response transfondsReceipt(@Param("data") FormData data);

  @RequestLine("POST /mimdoc/genrecu2tiers")
  @Headers("Content-Type: multipart/form-data")
  Response receipt2t(@Param("data") FormData data,@Param(value="attributs") FormData attributs);

  
}
