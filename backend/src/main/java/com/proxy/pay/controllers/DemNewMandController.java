package com.proxy.pay.controllers;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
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

import com.proxy.pay.entities.DemNewMandEntity;
import com.proxy.pay.entities.DemOuvCompteMandDocEntity;
import com.proxy.pay.entities.DocInEntity;
import com.proxy.pay.models.DemNewMandModel;
import com.proxy.pay.repositories.DocInRepository;
import com.proxy.pay.repositories.DocInYRepository;
import com.proxy.pay.services.DemNewMandService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/demNewMand", produces = MediaType.APPLICATION_JSON_VALUE)
public class DemNewMandController extends BaseController<DemNewMandEntity, DemNewMandModel, Long>{
    @Autowired
    private DemNewMandService demNewMandService;

    @Autowired
    private DocInRepository docInRepository;


    private List<String> fileNames;
    private List<byte[]> filesBytes;
    private List<String> fileNamesMandataire;
    private List<byte[]> filesBytesMandataire;
    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<DemNewMandEntity>> getOne(@PathVariable String name) {
        List<DemNewMandEntity> demNewMands =  demNewMandService.getAll();
        // DemNewMandModel=new ArrayList<DemNewMandEntity>();
        //pp.add(PPEntity.builder().build()) ;
        return ResponseEntity.status(HttpStatus.OK).body(demNewMands);
    }

    @PostMapping("/upload")
    public ResponseEntity<String> uploadFiles(@RequestParam(name="files", required = false) MultipartFile[] files,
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
        // if (files != null)
        //     for (int i = 0; i < files.length; i++) {

        //         filesBytes.add(files[i].getBytes());
        //         fileNames.add(files[i].getOriginalFilename());
        //     }
        // else {

        //     System.out.println("files is empty ");

        // }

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



    @PutMapping("/{statutDemOuvCompteMand}/{uniteGestionId}/{compteId}/{typePersonne}/{idFkTitu}/{ppIdFkOldMand}/demNewMand/{demNewMandId}")
    public ResponseEntity<Object> addFereignKDemNewMand(

    @PathVariable Long      statutDemOuvCompteMand   , 
    @PathVariable Long      uniteGestionId   ,
    @PathVariable Long      compteId,
    @PathVariable String    typePersonne ,
    @PathVariable Long      idFkTitu   ,
 
    @PathVariable Long      ppIdFkOldMand,
    @PathVariable Long      demNewMandId  
    
    ) throws Exception {
                DemNewMandEntity demEntity;
        try {
            demEntity = demNewMandService.addFereignKDemNewMand(
                statutDemOuvCompteMand, uniteGestionId,compteId,
                typePersonne,
                idFkTitu, ppIdFkOldMand,demNewMandId);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());

        }

        return ResponseEntity.status(HttpStatus.OK).body( demEntity.getDemNewMandId() );


    }


    
       
    @Override
    @PostMapping
    public ResponseEntity<Object> create(@RequestBody DemNewMandEntity demEntity) throws Exception {
       
        DemNewMandEntity lentity = null;
        List<DemOuvCompteMandDocEntity> docs = new ArrayList<>();
        // try {



        if (this.fileNamesMandataire != null)
            for (int j = 0; j < this.fileNamesMandataire.size(); j++) {
                DemOuvCompteMandDocEntity doc = new DemOuvCompteMandDocEntity();
                DocInEntity docInx = docInRepository.findFirstByDocInCode(fileNamesMandataire.get(j));
                doc.setDocInx(docInx);
                /// doc.setDemOuvDocFileName(this.fileNames.get(j));

                // Files.createDirectories(Path.of(this.fileNames.get(j)+"/"+entity.getMandPpPieceIdentiteNo()));
                // Path f=Paths.get(path)                   newMandPpTypePieceIdentCode
                Path f = Path.of("wdocuments", demEntity.getNewMandPpTypePieceIdentCode(),
                        demEntity.getNewMandPpTypePieceIdentNo(), this.fileNamesMandataire.get(j));

                if (Files.exists(f, LinkOption.NOFOLLOW_LINKS))
                    Files.write(f, this.filesBytesMandataire.get(j));
                else {
                    Files.createDirectories(f.getParent());
                    Files.createFile(f);
                    Files.write(f, this.filesBytesMandataire.get(j));

                }

                doc.setDocInImageScanPath(f.toString());

                doc.setDocInMandPpPieceIdentiteCode(demEntity.getNewMandPpTypePieceIdentCode());
                doc.setDocInMandPpPieceIdentiteNo(demEntity.getNewMandPpTypePieceIdentNo());
                doc.setDemNewMand(demEntity);
                docs.add(doc);
                // System.out.println("docDemande"+doc);
            }

        demEntity.setDemOuvCompteMandDocs(docs);
        lentity = demNewMandService.create(demEntity);

        // this.fileNames = null;
        // this.filesBytes = null;
        // this.fileNamesMandataire = null;
        // this.filesBytesMandataire = null;
        // } catch (Exception e) {
        // return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body(e.getMessage());
        // }
        return ResponseEntity.status(HttpStatus.CREATED).body(lentity);
    }


    @Override
    @GetMapping
    public ResponseEntity<List<DemNewMandEntity>> findAll() {
        List<DemNewMandEntity> demandes = demNewMandService.getAll();
        for (int i = 0; i < demandes.size(); i++) {

            List<DemOuvCompteMandDocEntity> docs = demandes.get(i).getDemOuvCompteMandDocs();
            for (int j = 0; j < docs.size(); j++) {
                Path path = Paths.get(docs.get(j).getDocInImageScanPath());
                try {
                    byte[] bytes = Files.readAllBytes(path);
                    docs.get(j).setDocInImageScan(bytes);
                } catch (IOException ioe) {

                }

            }

        }
        return ResponseEntity.status(HttpStatus.OK).body(demandes);
    } 

   
    
    @PutMapping("/validate/{id}")
    public ResponseEntity<Object> validate( @PathVariable(required = false) Long id) throws Exception {
                DemNewMandEntity demEntity;
        try {
            demEntity = demNewMandService.validate(id);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());

        }

        return ResponseEntity.status(HttpStatus.OK).body( demEntity.getDemNewMandId() );


    }


    
}