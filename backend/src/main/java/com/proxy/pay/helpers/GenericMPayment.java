package com.proxy.pay.helpers;

import java.util.Map;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;

import com.proxy.pay.models.GenericMPaymentRequestModel;
import com.proxy.pay.models.GenericMPaymentResponseModel;
import com.proxy.pay.models.SwitchWalletModel;

import feign.Headers;
import feign.Param;
import feign.QueryMap;
import feign.RequestLine;
//import feign.form.FormData;
import feign.Response;
import feign.form.FormData;



@FeignClient
public interface GenericMPayment {
 
  @RequestLine("POST /switchMobilePaymentT/api/GenericMPayment")
  @Headers("Content-Type: application/json")
  String transferer(GenericMPaymentRequestModel GenericMPaymentRequest);

  @RequestLine("GET /switch/api/ServiceProviders")
  @Headers("Content-Type: application/json")
  String getServiceProviders();

 
  @RequestLine("POST /switch/api/Wallet/CashOutATM")
  @Headers("Content-Type: application/json")
  String executeTrxWithOTP(GenericMPaymentRequestModel CashOutATMRequest);
// /-/ /-// ///



  @RequestLine("POST /switchMobilePaymentT/api/wallet/add")
  @Headers("Content-Type: application/json")
  String notifyTheSwitch(SwitchWalletModel SwitchWalletAddRequest);


  @RequestLine("POST /switchMobilePaymentT/api/wallet/InitSetDefault")
  @Headers("Content-Type: application/json")
  String initSetDefault(SwitchWalletModel switchWalletModel);
  
  @RequestLine("POST /switchMobilePaymentT/api/wallet/ConfirmSetDefault")
  @Headers("Content-Type: application/json")
  String confirmSetDefault(SwitchWalletModel switchWalletModel);

  @RequestLine("POST /switchMobilePaymentT/api/wallet/GetIsDefault")
  @Headers("Content-Type: application/json")
  String getIsDefault(SwitchWalletModel switchWalletModel);

  @RequestLine("POST /switchMobilePaymentT/api/walletManagement/GetStatus")
  @Headers("Content-Type: application/json")
  String getStatus(SwitchWalletModel switchWalletModel);

  
  
  

  // @RequestLine("GET /mimdoc/generateAccuse")
  // @Headers("Content-Type: multipart/form-data")
  // Response download(@QueryMap Map<String, Object> queryMap);

  // @RequestLine("POST /mimdoc/generateConvention")
  // @Headers("Content-Type: multipart/form-data")
  // Response download2(@Param("photo1") FormData photo1, @Param("data") FormData data);
}
