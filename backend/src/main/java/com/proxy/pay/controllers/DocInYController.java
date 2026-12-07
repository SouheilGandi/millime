package com.proxy.pay.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import com.proxy.pay.entities.DocInYEntity;
import com.proxy.pay.exception.EncryptionException;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.models.DocInYModel;
import com.proxy.pay.repositories.enc.EncryptionService;
import com.proxy.pay.services.DocINYService;
import com.proxy.pay.services.impl.DocInYServiceImpl;

import lombok.extern.slf4j.Slf4j;

import org.springframework.http.*;

@Slf4j
 
@RestController
@CrossOrigin

@RequestMapping(value = "/docInY", produces = MediaType.APPLICATION_JSON_VALUE)
public class DocInYController extends BaseController<DocInYEntity, DocInYModel, Long> {
   
    @Autowired
    private DocINYService docInYService;
    
    @Autowired
    EncryptionService encryptionService;

    private byte[] bytes;
    private String savedFileName;

    @GetMapping("/name/{name}")
    public ResponseEntity<List<DocInYEntity>> getOne(@PathVariable String name) {
        List<DocInYEntity> pp = docInYService.getAll();
        pp = new ArrayList<DocInYEntity>();
        // pp.add(PPEntity.builder().build()) ;
        return ResponseEntity.status(HttpStatus.OK).body(pp);
    }

    @PostMapping("/upload")
    public void uploadImage(@RequestParam("imageFile") MultipartFile file) throws IOException {

        this.bytes = file.getBytes();
        this.savedFileName=file.getOriginalFilename();
       

    }

    @Override
    @PostMapping
    public ResponseEntity<Object> create(@RequestBody DocInYEntity entity) throws Exception {
        DocInYEntity lentity;
        try {

            // entity.setDocInImageScan(this.bytes);
            // entity.setDocInImageScanPath(docInImageScanPath);
            // entity.setSavedFileName(this.savedFileName);
            lentity = docInYService.create(entity);

          //  System.out.println(lentity);

            // this.bytes = null;
            // this.savedFileName=null;
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body(e.getMessage());

        }
        return ResponseEntity.status(HttpStatus.CREATED).body(lentity);
    }
    @PutMapping("/{docinxId}/{personneId}/{typeP}/{personneIdMand}/{compteId}/docIn/{docInYId}")
    public ResponseEntity<Object> addFereignKDocInY(@PathVariable Long docinxId, @PathVariable Long personneId,
            @PathVariable String typeP, @PathVariable Long personneIdMand,@PathVariable Long  compteId,@PathVariable Long docInYId) {

        DocInYEntity entity;
        try {
            
            entity = docInYService.addFereignKDocInY(docinxId, personneId, typeP,personneIdMand,compteId, docInYId);
        } catch (Exception e) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
        return ResponseEntity.status(HttpStatus.OK).body(entity);
    }

    @GetMapping("/byNoPieceIdentite/{numPiece}/{codePiece}/{typePersonne}/{codeDocinX}")
    public ResponseEntity<DocInYEntity> findFirstByNoPieceIdentite(
        @PathVariable String numPiece,
        @PathVariable String codePiece, 
        @PathVariable String typePersonne,
        @PathVariable String codeDocinX) {

        DocInYEntity dem = null;
       
        dem = docInYService.findFirstByCodeAndNumPiece(numPiece, codePiece,typePersonne ,codeDocinX);
      
        return ResponseEntity.status(HttpStatus.OK).body(dem);
    }
    


    // @Override
    // @GetMapping
    // //@PreAuthorize("hasRole('user')  ||  hasRole('admin')")
    // public ResponseEntity<List<DocInYEntity>> findAll() {
    //     List<DocInYEntity> docinsy = docInYService.getAll();   
    //     for (int j = 0; j < docinsy.size(); j++) {
    //         Path path = Paths.get(docinsy.get(j).getDocInImageScanPath());
    //         try {
    //             byte[] bytes = Files.readAllBytes(path);
    //             docinsy.get(j).setDocInYImageScan(bytes);
    //         } catch (IOException ioe) {
    //         }
    //     }
    //     return ResponseEntity.status(HttpStatus.OK).body(docinsy);
    // }


   @GetMapping("/compte/{rib}")
    //@PreAuthorize("hasRole('user')  ||  hasRole('admin')")
    public ResponseEntity<List<DocInYEntity>> findByRib( @PathVariable String rib) throws MimException, EncryptionException {

        List<DocInYEntity> docinsy = docInYService.findByRib(rib);
        String crypRib = encryptionService.encrypt(rib, 60);
        if (docinsy==null || docinsy.isEmpty()){
            docinsy = docInYService.findByRib(crypRib);
        }


        //docinsy.removeIf(dociny->!dociny.getComptey().getCompteRib().equals(rib));
        for (int j = 0; j < docinsy.size(); j++) {
            Path path = Paths.get(docinsy.get(j).getDocInImageScanPath());
            try {
                byte[] bytes = Files.readAllBytes(path);
                docinsy.get(j).setDocInYImageScan(bytes);
            } catch (IOException ioe) {
            }
        }
 

        return ResponseEntity.status(HttpStatus.OK).body(docinsy);
    }

    @GetMapping()
    //@PreAuthorize("hasRole('user')  ||  hasRole('admin')")
    public ResponseEntity<List<DocInYEntity>> findAll( ) {

        List<DocInYEntity> docinsy = docInYService.getAll();

       // docinsy.removeIf(dociny->!dociny.getComptey().getCompteRib().equals(rib));
        for (int j = 0; j < docinsy.size(); j++) {
            Path path = Paths.get(docinsy.get(j).getDocInImageScanPath());
            try {
                byte[] bytes = Files.readAllBytes(path);
                docinsy.get(j).setDocInYImageScan(bytes);
            } catch (IOException ioe) {
            }
        }
 

        return ResponseEntity.status(HttpStatus.OK).body(docinsy);
    }





    // List<DemNewCompteNewMandEntity> demandes = demOuvCompteMandService.getAll();
    // for (int i = 0; i < demandes.size(); i++) {

    //     List<DemOuvCompteMandDocEntity> docs = demandes.get(i).getDemOuvCompteMandDocs();
    //     for (int j = 0; j < docs.size(); j++) {
    //         Path path = Paths.get(docs.get(j).getDocInImageScanPath());
    //         try {
    //             byte[] bytes = Files.readAllBytes(path);
    //             docs.get(j).setDocInImageScan(bytes);
    //         } catch (IOException ioe) {
    //         }
    //     }
    // }






}
