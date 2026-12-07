package com.proxy.pay.helpers;

import java.util.Optional;

import org.hibernate.mapping.Map;
import org.springframework.cloud.openfeign.FeignClient;
import feign.Headers;
import feign.Param;
import feign.RequestLine;
import feign.Response;

 
@FeignClient
public interface PaySmart {

  @RequestLine("GET /api/v3/extract/{type}?biller={biller}&objectReference={objectReference}&clientCode={clientCode}")
  @Headers("Content-Type: application/json") 
  String extract(    
      @Param("type"                     )   String type,
      @Param("biller"                   )   String biller, 
      @Param("objectReference"          )   String objectReference,
      @Param("clientCode"               )   String clientCode
    );


    // Helper method to handle Optional parameters
    default String extractWithOptionalParams(String type, String biller, Optional<String> objectReference, Optional<String> clientCode) {
          return extract(type, 
                         biller, 
                         objectReference.orElse(null), 
                         clientCode.orElse(null));
      }
/////////////////////////////////////////////////////////////////////////////////////////////////
/////////////////////ORDER///////////////////////////////////////////////////////////////////////
    @RequestLine("GET /api/v3/order/{type}/{id}?paymentMean={paymentMean}&addedAmount={addedAmount}")
    @Headers("Content-Type: application/json") 
    String order(    
      @Param("type"                 )   String type,
      @Param("id"                   )   String id, 
      @Param("paymentMean"          )   String paymentMean,
      @Param("addedAmount"          )   String addedAmount
    );
    


}
