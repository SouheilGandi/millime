package com.proxy.pay.helpers;

import feign.Headers;
import feign.Param;
import feign.RequestLine;
import feign.form.FormData;

public interface SendFileToFaceRecog {

  @RequestLine("POST /facerecog")
  @Headers("Content-Type: multipart/form-data")
  String sendPhoto(@Param("photo1") FormData photo1, @Param("photo2") FormData photo2);



  @RequestLine("POST /lifeness")
  @Headers("Content-Type: multipart/form-data")
  String sendPhotos(

    @Param("photo1") FormData photo1, 
    @Param("photo2") FormData photo2, 
    @Param("photo3") FormData photo3, 
    @Param("photo4") FormData photo4, 
    @Param("photo5") FormData photo5 
    
    );



  @RequestLine("POST /lifeness2")
  @Headers("Content-Type: multipart/form-data")
  String sendPhotosv2(

    @Param("photo1") FormData photo1, 
    @Param("photo2") FormData photo2, 
    @Param("photo3") FormData photo3, 
    @Param("photo4") FormData photo4, 
    @Param("photo5") FormData photo5,
    @Param("photo6") FormData photo6 
 
    
    );


}
