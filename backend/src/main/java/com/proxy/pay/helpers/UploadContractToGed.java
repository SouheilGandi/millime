package com.proxy.pay.helpers;

import com.proxy.pay.models.FileDetailModel;

import feign.Headers;
import feign.Param;
import feign.RequestLine;
import feign.Response;
import feign.form.FormData;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
class FileDetail {

    private String codeGedAlfresco;
    private String nomFichier;
  }

public interface UploadContractToGed {

    @RequestLine("POST /api/ged/cmis/{codePiece}/{numPiece}/{rib}/ydocin")
    @Headers("Content-Type: multipart/form-data")
    String uploadContract(@Param String codePiece,@Param String  numPiece,
    @Param String  rib, @Param("file") FormData contract);


    @RequestLine("POST /api/ged/saveFile")
    @Headers("Content-Type: multipart/form-data")
    Response saveContract(@Param("fileDetail") FileDetailModel fileDetailModel);
  
  }