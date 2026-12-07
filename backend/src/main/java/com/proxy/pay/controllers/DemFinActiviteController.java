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

import com.proxy.pay.config.ExceptionConstantes;
import com.proxy.pay.entities.CompteEntity;
import com.proxy.pay.entities.DemFinActiviteEntity;
import com.proxy.pay.entities.DemOuvCompteMandDocEntity;
import com.proxy.pay.entities.DocInEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.models.DemFinActiviteModel;
import com.proxy.pay.repositories.DocInRepository;
import com.proxy.pay.repositories.DocInYRepository;
import com.proxy.pay.services.CompteService;
import com.proxy.pay.services.DemFinActiviteService;
import com.proxy.pay.services.PMService;
import com.proxy.pay.services.PPService;
import com.proxy.pay.services.impl.DocInYServiceImpl;

import lombok.extern.slf4j.Slf4j;

 @Slf4j
@RestController
@CrossOrigin
@RequestMapping(value = "/demFinActivite", produces = MediaType.APPLICATION_JSON_VALUE)
public class DemFinActiviteController extends BaseController<DemFinActiviteEntity, DemFinActiviteModel, Long>{
    @Autowired
    private DemFinActiviteService demFinActiviteService;

    @Autowired
    private DocInYServiceImpl docInYService;

    @Autowired
    private DocInRepository docInRepository;

    @Autowired
    private DocInYRepository docInYRepository;
    @Autowired
    private PPService ppService;

    @Autowired
    private PMService pmService;

    @Autowired
    private CompteService compteService;




    private List<String> fileNames;
    private List<byte[]> filesBytes;    

    @GetMapping("/name/{name}")
    public ResponseEntity<List<DemFinActiviteEntity>> getOne(@PathVariable String name) {
        List<DemFinActiviteEntity> demFinActivites =  demFinActiviteService.getAll();
        // DemFinActiviteModel=new ArrayList<DemFinActiviteEntity>();
        //pp.add(PPEntity.builder().build()) ;
        return ResponseEntity.status(HttpStatus.OK).body(demFinActivites);
    }

    @Override
    @PostMapping
    public ResponseEntity<Object> create(@RequestBody DemFinActiviteEntity dem) throws Exception {
        DemFinActiviteEntity lentity = null;

        // Path path = Paths.get(fileOutput);
        // Files.write(path, bytes);
        // byte[] bytes = Files.readAllBytes(Paths.get("/home/mkyong/test/file.txt"));

        List<DemOuvCompteMandDocEntity> docs = new ArrayList<>();
        // try {
        if ( dem != null && dem.getPersonnep() == null  && dem.getPersonnem() == null  ){

            log.info("PM et PP nulles");    
            throw new MimException("CONF", ExceptionConstantes.BUSINESS.PERSONNE_NON_TROUVEE );
                                        
        }
            

        if (this.fileNames != null && dem!=null) {
            for (int j = 0; j < this.fileNames.size(); j++) {
                DemOuvCompteMandDocEntity doc = new DemOuvCompteMandDocEntity();
                DocInEntity docInx = docInRepository.findFirstByDocInCode(fileNames.get(j));
                doc.setDocInx(docInx);
           
                boolean bPP= dem.getPersonnep() != null  && dem.getPersonnem() == null;

                String pieceIdentiteCode = bPP
                        ? dem.getPersonnep().getPieceIdentite().getPieceIdentiteCode()
                        : dem.getPersonnem().getPieceIdentite().getPieceIdentiteCode();

                String pieceIdentiteNo = bPP
                        ? dem.getPersonnep().getPpNoPieceIdentite()
                        : dem.getPersonnem().getPmNoPieceIdentite();

                Path f = Path.of("wdocuments", pieceIdentiteCode, pieceIdentiteNo, this.fileNames.get(j));

                if (Files.exists(f, LinkOption.NOFOLLOW_LINKS))
                    Files.write(f, this.filesBytes.get(j));
                else {
                    Files.createDirectories(f.getParent());
                    Files.createFile(f);
                    Files.write(f, this.filesBytes.get(j));
                }

                doc.setDocInImageScanPath(f.toString());

                CompteEntity compte=null;
                String rib=null;
                if (bPP)
                  compte = compteService.findFirstByPersonneP(pieceIdentiteCode, pieceIdentiteNo).getBody();
                 else
                  compte = compteService.findFirstByPersonneM(pieceIdentiteCode, pieceIdentiteNo).getBody();


                if (compte == null){
                    compte = compteService.findFirstByPersonnePMand(pieceIdentiteCode, pieceIdentiteNo).getBody();
                   // throw new BusinessException ("MX:ne peut clôturer un compte non existant",null);

                }
                if (compte != null){

                rib = compte.getCompteRib();
                doc.setDocInCompteRib(rib);
                }


                if (dem.isDemFinActiviteBoolAgentPai() ){
                   
                    if (bPP){
                         doc.setDocInTituPpPieceIdentiteCode(pieceIdentiteCode);
                         doc.setDocInTituPpPieceIdentiteNo(pieceIdentiteNo);
                    }
                    else {
                        doc.setDocInTituPmPieceIdentiteCode(pieceIdentiteCode);
                        doc.setDocInTituPmPieceIdentiteNo(pieceIdentiteNo);
                   }


                }
                if (dem.isDemFinActiviteBoolPpTitu() && bPP){
                    doc.setDocInTituPpPieceIdentiteCode(pieceIdentiteCode);
                    doc.setDocInTituPpPieceIdentiteNo(pieceIdentiteNo);
                }
                if (dem.isDemFinActiviteBoolPmTitu() || !bPP){
                    doc.setDocInTituPmPieceIdentiteCode(pieceIdentiteCode);
                    doc.setDocInTituPmPieceIdentiteNo(pieceIdentiteNo);
                }
                if (dem.isDemFinActiviteBoolPpMand() && bPP){
                    doc.setDocInMandPpPieceIdentiteCode(pieceIdentiteCode);
                    doc.setDocInMandPpPieceIdentiteNo(pieceIdentiteNo);
                }            
                doc.setDemFinActivite(dem);
                docs.add(doc);
                // System.out.println("docDemande"+doc);
            }
        } else {
            System.out.println("Empty fileNames !!! ");
        }
        // entity.setDocs(docs);
        // demEntity.getStatutDemandeOuvCompte().getDemOuvCompteMands().add(demEntity);


        dem.setDemFinActiviteDocs(docs);
        lentity = demFinActiviteService.create(dem);

        // this.fileNames = null;
        // this.filesBytes = null;
        // this.fileNamesMandataire = null;
        // this.filesBytesMandataire = null;
        // } catch (Exception e) {
        // return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body(e.getMessage());
        // }
        return ResponseEntity.status(HttpStatus.CREATED).body(lentity);
    }

    @PostMapping("/upload")
    public ResponseEntity<String> uploadFiles(@RequestParam(name="files", required = false) MultipartFile[] files)
            throws IOException {
        String message = "";

        // try {
        fileNames = new ArrayList<>();
        filesBytes = new ArrayList<>();

        if (files != null)
            for (int i = 0; i < files.length; i++) {

                filesBytes.add(files[i].getBytes());
                fileNames.add(files[i].getOriginalFilename());
            }
        else {

            System.out.println("files is empty ");

        }

        message = "Uploaded the files successfully: " + fileNames;
        return ResponseEntity.status(HttpStatus.OK).body(message);
        // } catch (IOException e) {
        // message = "Fail to upload files!";
        // return ResponseEntity.status(HttpStatus.EXPECTATION_FAILED).body(message);
        // }
    }

    @PutMapping("/{statutDemOuvCompteMand}/{uniteGestionId}/{typePersonne}/{idFkPmPp}/demFinActivite/{demFinActiviteId}")
    public ResponseEntity<Object> addFereignKDemFinActivite(

    @PathVariable Long      statutDemOuvCompteMand   , 
    @PathVariable Long      uniteGestionId   ,
    @PathVariable String    typePersonne ,
    @PathVariable Long      idFkPmPp   ,
    @PathVariable Long      demFinActiviteId  
    
    ) throws Exception {
                DemFinActiviteEntity demEntity;
        try {
            demEntity = demFinActiviteService.addFereignKDemFinActivite(
                statutDemOuvCompteMand, uniteGestionId,
                typePersonne,
                idFkPmPp,demFinActiviteId);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());

        }

        return ResponseEntity.status(HttpStatus.OK).body( demEntity.getDemFinActiviteId() );


    }


@GetMapping("/byPpPm/{typePersonne}/{codePiece}/{numPiece}")
public ResponseEntity<Object> findFirstByPpPm( @PathVariable String numPiece, @PathVariable String codePiece, @PathVariable String typePersonne )  {


DemFinActiviteEntity demFin =  demFinActiviteService.findFirstByPpPm(typePersonne,codePiece,numPiece);

if (demFin!=null){


    List<DemOuvCompteMandDocEntity> docs = demFin.getDemFinActiviteDocs();
        for (int j = 0; j < docs.size(); j++) {
            Path path = Paths.get(docs.get(j).getDocInImageScanPath());
            try {
                byte[] bytes = Files.readAllBytes(path);
                docs.get(j).setDocInImageScan(bytes);
            } catch (IOException ioe) {

            }

        }
}
    
    
    
    return ResponseEntity.status(HttpStatus.OK).body( demFin );

}

@GetMapping
public ResponseEntity<List<DemFinActiviteEntity>> findAll() {
    List<DemFinActiviteEntity> demandes = demFinActiviteService.getAll();
    for (int i = 0; i < demandes.size(); i++) {

        List<DemOuvCompteMandDocEntity> docs = demandes.get(i).getDemFinActiviteDocs();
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



   
    

    
    
}