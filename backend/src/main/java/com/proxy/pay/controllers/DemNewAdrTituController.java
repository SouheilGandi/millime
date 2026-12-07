package com.proxy.pay.controllers;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.proxy.pay.entities.DemNewAdrTituEntity;
import com.proxy.pay.entities.DemOuvCompteMandDocEntity;
import com.proxy.pay.entities.DocInEntity;

import com.proxy.pay.models.DemNewAdrTituModel;
import com.proxy.pay.repositories.DocInRepository;
import com.proxy.pay.services.DemNewAdrTituService;
import com.proxy.pay.services.PMService;
import com.proxy.pay.services.PPService;
import com.proxy.pay.services.WalletService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/demNewAdrTitu", produces = MediaType.APPLICATION_JSON_VALUE)
public class DemNewAdrTituController
        extends BaseController<DemNewAdrTituEntity, DemNewAdrTituModel, Long> {

    @Autowired
    PPService ppService;

    @Autowired
    PMService pmService;

    @Autowired
    WalletService walletService;

    @Autowired
    DemNewAdrTituService demService;

    private List<String> fileNames;
    private List<byte[]> filesBytes;
    private List<String> fileNamesMandataire;
    private List<byte[]> filesBytesMandataire;

    @PostMapping("/upload")
    public ResponseEntity<String> uploadFiles(@RequestParam("files") MultipartFile[] files,
            @RequestParam(name = "filesMandataire", required = false) MultipartFile[] filesMandataire)
            throws IOException {
        String message = "";

        // try {
        fileNames = new ArrayList<>();
        filesBytes = new ArrayList<>();

        fileNamesMandataire = new ArrayList<>();
        filesBytesMandataire = new ArrayList<>();

        // Arrays.asList(files).stream().forEach(file -> {
        // storageService.save(file);
        if (files != null)
            for (int i = 0; i < files.length; i++) {

                filesBytes.add(files[i].getBytes());
                fileNames.add(files[i].getOriginalFilename());
            }
        else {

            System.out.println("files is empty ");

        }

        if (filesMandataire != null)
            for (int i = 0; i < filesMandataire.length; i++) {

                filesBytesMandataire.add(filesMandataire[i].getBytes());
                fileNamesMandataire.add(filesMandataire[i].getOriginalFilename());
            }
        // });
        message = "Uploaded the files successfully: " + fileNames;
        return ResponseEntity.status(HttpStatus.OK).body(message);
        // } catch (IOException e) {
        // message = "Fail to upload files!";
        // return ResponseEntity.status(HttpStatus.EXPECTATION_FAILED).body(message);
        // }
    }

    @Autowired
    private DocInRepository docInRepository;

    @PutMapping("/{niveau}/{typePersonne}/{tituId}/{mandId}/{statutDemId}/{uniteGestionId}/demNewAdrTitu/{demId}")
    public ResponseEntity<Object> addFereignKDemNewAdrTitu(
        @PathVariable Long niveau,
            @PathVariable String typePersonne,
            @PathVariable Long tituId,
            @PathVariable Long mandId,

            @PathVariable Long statutDemId,
            @PathVariable Long uniteGestionId,
            @PathVariable Long demId

    ) throws Exception {

        DemNewAdrTituEntity demEntity;

        List<DemOuvCompteMandDocEntity> docs = new ArrayList<>();
        // try {

        if (this.fileNames != null) {
            for (int j = 0; j < this.fileNames.size(); j++) {
                DemOuvCompteMandDocEntity doc = new DemOuvCompteMandDocEntity();
                DocInEntity docInx = docInRepository.findFirstByDocInCode(fileNames.get(j));
                doc.setDocInx(docInx);
                doc.setDocInImageScan(this.filesBytes.get(j));

               
                docs.add(doc);
             
            }
        } else {
            System.out.println("Empty fileNames !!! ");
        }

        try {
            demEntity = demService.addFereignKDemOuvCompteMand(
                niveau,
                    typePersonne,
                    tituId,
                    mandId,
                    statutDemId,
                    uniteGestionId,
                    docs,
                    demId
            // typePersonne,
            // statutDemOuvCompteMandId, uniteGestionId, demOuvCompteMandId

            );
        } catch (Exception e) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }

        return ResponseEntity.status(HttpStatus.OK).body(demEntity);
    }

}