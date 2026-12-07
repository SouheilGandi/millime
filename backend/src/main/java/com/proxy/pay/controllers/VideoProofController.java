package com.proxy.pay.controllers;

import java.io.File;
import java.io.FileInputStream;

import org.springframework.http.*;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.lowagie.text.pdf.codec.Base64.InputStream;

import lombok.extern.log4j.Log4j2;

 
@RequestMapping(value = "/video", produces = MediaType.APPLICATION_JSON_VALUE)
@Log4j2
public class VideoProofController {
    @GetMapping(value = "/{codeid}/{numid}/{role}/proof.mp4")
    @ResponseBody
    public ResponseEntity<StreamingResponseBody> livestream(@PathVariable String  codeid,
                                                            @PathVariable String numid,
                                                            @PathVariable String role  ) throws Exception {

        String url = "wdocuments/"+ codeid + "/" + numid +"/"+role+ "/proof.mp4";
        File file = new File(url);
        if (!file.isFile()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);

        }

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(out -> {


                    try {
                        final FileInputStream inputStream = new FileInputStream(file);
        
                        byte[] bytes = new byte[1024];
                        int length;
                        while ((length = inputStream.read(bytes)) >= 0) {
                            out.write(bytes, 0, length);
                        }
                        inputStream.close();
                        out.flush();
        
                    } catch (final Exception e) {
                        log.error("Exception while reading and streaming data {} ", e);
                    }
       
                });

    }
}