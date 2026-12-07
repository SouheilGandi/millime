package com.proxy.pay.controllers;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.annotation.PostConstruct;

import org.apache.commons.io.FileUtils;
import org.keycloak.admin.client.CreatedResponseUtil;
import org.keycloak.admin.client.Keycloak;

import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.ClientRepresentation;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import org.springframework.boot.json.JsonParseException;
import org.springframework.boot.json.JsonParser;
import org.springframework.boot.json.JsonParserFactory;
import org.springframework.http.*;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.Nullable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.proxy.pay.config.Constantes;
import com.proxy.pay.config.ExceptionConstantes;
import com.proxy.pay.entities.*;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.helpers.Credentials;
import com.proxy.pay.helpers.GetDocument;
import com.proxy.pay.helpers.SendFileToFaceRecog;
import com.proxy.pay.helpers.Tools;
import com.proxy.pay.helpers.Tools.XuggleImages2Video;
import com.proxy.pay.models.DemOuvCompteMandModel;
import com.proxy.pay.models.UserDTO;
import com.proxy.pay.repositories.DemNewCompteNewMandRepository;
import com.proxy.pay.repositories.DocInRepository;
import com.proxy.pay.repositories.DocInYRepository;


import com.proxy.pay.repositories.StatutDemandeRepository;
import com.proxy.pay.services.CompteService;
import com.proxy.pay.services.DemNewCompteNewMandService;
import com.proxy.pay.services.KeyCloakService;
import com.proxy.pay.services.NotificationService;
import com.proxy.pay.services.PMService;
import com.proxy.pay.services.PPService;
import com.proxy.pay.services.WalletService;
import com.proxy.pay.services.impl.DocInYServiceImpl;

import feign.Feign;
import feign.Response;
import feign.form.FormData;
import feign.form.FormEncoder;
import feign.form.spring.SpringFormEncoder;
import lombok.extern.slf4j.Slf4j;
import net.minidev.json.JSONObject;


@Slf4j
@RestController
@CrossOrigin

@RequestMapping(value = "/demOuvCompte", produces = MediaType.APPLICATION_JSON_VALUE)
public class DemOuvCompteMandController extends BaseController<DemNewCompteEntity, DemOuvCompteMandModel, Long> {
    @Autowired
    private DemNewCompteNewMandService demOuvCompteMandService;

    // @Autowired
    // private StatutDemandeOuvCompteRepository statutDemandeOuvCompteRepository;
    @Autowired
    private DocInYServiceImpl docInYService;

    @Autowired
    private DocInRepository docInRepository;

    @Autowired
    private DocInYRepository docInYRepository;

    @Autowired
    private NotificationService notificationService;

    @Value("${url.facerecognisation}")
    String urlFaceRecognization;

    @Value("${url.proofOfLife}")
    String urlProofOfLife;

    @Value("${url.pdfGenerated}")
    String urlPdfGenerated;

    @Value("${url.connexion}")
    String urlConnexion;

    @Value("${url.backend}")
    String urlBackend;

    @GetMapping("/name/{name}")
    public ResponseEntity<List<DemNewCompteEntity>> getOne(@PathVariable String name) {
        List<DemNewCompteEntity> demOuvCompteMands = demOuvCompteMandService.getAll();
        // DemOuvCompteMandModel=new ArrayList<DemOuvCompteMandEntity>();
        // pp.add(PPEntity.builder().build()) ;
        return ResponseEntity.status(HttpStatus.OK).body(demOuvCompteMands);
    }

    // Long modeOuvCompteId,
    // Long niveauCompteId,
    // String typeP,
    // Long personneId,
    // Long statutDemOuvCompteMandId,
    // Long uniteGestionId,
    // Long demOuvCompteMandId

    @Value("${millime.traitementAuto}")
    boolean traitementAuto;

    @Autowired
    KeyCloakService keyCloakService;

    private boolean bcheckProofTitu = false;
    private boolean bcheckProofMand = false;

    //@PreAuthorize("hasRole('guichetier')")
    @PutMapping("/{modeOuvCompteId}/{niveauCompteId}/{typePersonne}/{statutDemOuvCompteMandId}/{uniteGestionId}/demOuvCompte/{demOuvCompteMandId}")
    public ResponseEntity<Object> addFereignKDemOuvCompteMand(@PathVariable Long modeOuvCompteId,
            @PathVariable Long niveauCompteId, @PathVariable String typePersonne,

            @PathVariable Long statutDemOuvCompteMandId, @PathVariable Long uniteGestionId,
            @PathVariable Long demOuvCompteMandId) throws Exception {
        DemNewCompteEntity demEntity;
        try {
            demEntity = demOuvCompteMandService.addFereignKDemOuvCompteMand(modeOuvCompteId, niveauCompteId,
                    typePersonne,
                    statutDemOuvCompteMandId, uniteGestionId, demOuvCompteMandId);
        } catch (Exception e) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }

        /////////////////////////// auto
        // verif infos demande : cinr vs selfie --> bkend request, numero cin vs cinr vs
        /////////////////////////// code a bar

        NotificationEntity notif = NotificationEntity.builder().subject(Constantes.MILLIMES_NOTIFICATION_SUBJECT)
                .message(Constantes.MILLIMES_NOTIFICATION_MESSAGE)
                .methode(Constantes.MILLIMES_NOTIFICATION_METHODE_EMAIL)
                .destinataire(demEntity.getWalletEmailGestion()).build();

        NotificationEntity notifForTheAdmin = new NotificationEntity();
        // NotificationEntity notiftitu = null;

        boolean succesCreationWallet = false;
        byte[] fileByteSignature;
        FormData formDataSignature = null;

        byte[] fileBytePreuveVieTitu;
        FormData[] formDataPreuveVieTitu = { null, null, null, null, null };
        FormData[] formDataPreuveVieMand = { null, null, null, null, null };


        byte[] fileBytePreuveVieMand;

        PPEntity ppTitu = null;
        PPEntity ppMand = null;
        PMEntity pmTitu = null;
        WalletEntity wallet = null;
        CompteEntity compte = null;
        JsonParser parser = JsonParserFactory.getJsonParser();


        String modeOuvCode = demEntity.getModeOuvCompte().getModeOuvCompteCode();

        log.info("urlBackend is " + urlBackend);

        if (traitementAuto && modeOuvCode != null && modeOuvCode.equals(Constantes.MILLIMES_MODE_OUV_COMPTE_MOBILE)) { // &&
            // demEntity.getModeOuvCompte().getModeOuvCompteCode().equals("MOBILE"))
            try {

               if (demEntity.isMandPpBoolFatca() || demEntity.isMandPpBoolExemptRs() || demEntity.isMandPpBoolPep() || demEntity.isMandPpBoolVip() || demEntity.isMandPpBoolExemptTva() ||
               demEntity.isTituPpBoolFatca() || demEntity.isTituPpBoolExemptRs() || demEntity.isTituPpBoolPep() || demEntity.isTituPpBoolVip() || demEntity.isTituPpBoolExemptTva()  ||
               demEntity.isTituPmBoolFatca() || demEntity.isTituPmBoolExemptRS() || demEntity.isTituPmBoolExemptTva()  )
               {

                    throw new MimException("BUSINESS",  ExceptionConstantes.BUSINESS.MILLIMES_MESSAGE_ETUDE_BACKOFFICE);
               }

            if (demEntity.getNiveauCompte().getNiveauCompteBoolEnrolEkyc().equals("N"))
               throw new MimException ("CRUD",
                ExceptionConstantes.CRUD.CONSTRAINTE_NON_RESPECTEE, "EKYC" );

            if (demEntity.getTituPmPieceIdentiteCode() != null && demEntity.getNiveauCompte().getNiveauCompteBoolEnrolPm().equals("N"))
                throw new MimException ("CRUD",
                 ExceptionConstantes.CRUD.CONSTRAINTE_NON_RESPECTEE, "PM" );

                log.info("urlFaceRecog is " + urlFaceRecognization);
                SendFileToFaceRecog photoSender = Feign.builder()
                        .encoder(new FormEncoder())
                        // .target(SendFileToFaceRecog.class, "http://localhost:3002");
                        .target(SendFileToFaceRecog.class, urlFaceRecognization);

                FormData formCinrTitu1 = null;
                FormData formDataTitu2 = null;

                byte[] fileBytesTitu1;
                byte[] fileBytesTitu2;
                String tituPpPieceIdentiteNo = null, mandPpPieceIdentiteNo = null, tituPmPieceIdentiteNo = null;
                String tituPpPieceIdentiteCode = null, mandPpPieceIdentiteCode = null, tituPmPieceIdentiteCode = null,selfyPathFromPreuve=null;

                FormData formCinrMand1 = null;
                FormData formDataMand2 = null;
                byte[] fileBytesMand1;
                byte[] fileBytesMand2;

                XuggleImages2Video task;
                XuggleImages2Video task2 ;
                ExecutorService executorService;
                ExecutorService executorServiceMand ;

                List<DemOuvCompteMandDocEntity> docs = demEntity.getDemOuvCompteMandDocs();
                List<DocInYEntity> docsiny = new ArrayList<>();

                for (DemOuvCompteMandDocEntity d : docs) {
                    if (mandPpPieceIdentiteNo == null)
                        mandPpPieceIdentiteNo = d.getDocInMandPpPieceIdentiteNo();
                    if (tituPpPieceIdentiteNo == null)
                        tituPpPieceIdentiteNo = d.getDocInTituPpPieceIdentiteNo();
                    if (tituPmPieceIdentiteNo == null)
                        tituPmPieceIdentiteNo = d.getDocInTituPmPieceIdentiteNo();
                    // 1
                    if (d.getDocInx().getDocInCode().equals(Constantes.MILLIMES_DOCINX_CODE_CINR)
                            && mandPpPieceIdentiteNo != null) {
                        Path f1 = Path.of(d.getDocInImageScanPath());
                        if (Files.exists(f1, LinkOption.NOFOLLOW_LINKS)) {
                            fileBytesMand1 = Files.readAllBytes(f1);
                            formCinrMand1 = new FormData(Constantes.MILLIMES_IMAGE_CONTENT_TYPE_PNG,
                                    Constantes.MILLIMES_IMAGE_FILE_NAME_CINR, fileBytesMand1);
                        }
                    }
                    if (d.getDocInx().getDocInCode().equals(Constantes.MILLIMES_DOCINX_CODE_CINR)
                            && tituPpPieceIdentiteNo != null) {

                        Path f1 = Path.of(d.getDocInImageScanPath());
                        if (Files.exists(f1, LinkOption.NOFOLLOW_LINKS)) {
                            fileBytesTitu1 = Files.readAllBytes(f1);
                            formCinrTitu1 = new FormData(Constantes.MILLIMES_IMAGE_CONTENT_TYPE_PNG,
                                    Constantes.MILLIMES_IMAGE_FILE_NAME_CINR, fileBytesTitu1);
                        }

                    }

                    if (d.getDocInx().getDocInCode().equals(Constantes.MILLIMES_DOCINX_CODE_SELFIE)
                            && mandPpPieceIdentiteNo != null) {

                        Path f2 = Path.of(d.getDocInImageScanPath());
                        if (Files.exists(f2, LinkOption.NOFOLLOW_LINKS)) {
                            fileBytesMand2 = Files.readAllBytes(f2);
                            formDataMand2 = new FormData(Constantes.MILLIMES_IMAGE_CONTENT_TYPE_PNG,
                                    Constantes.MILLIMES_IMAGE_FILE_NAME_SELFIE, fileBytesMand2);
                        }
                    }

                    if (d.getDocInx().getDocInCode().equals(Constantes.MILLIMES_DOCINX_CODE_SELFIE)
                            && tituPpPieceIdentiteNo != null) {

                        Path f2 = Path.of(d.getDocInImageScanPath());
                        if (Files.exists(f2, LinkOption.NOFOLLOW_LINKS)) {
                            fileBytesTitu2 = Files.readAllBytes(f2);
                            formDataTitu2 = new FormData(Constantes.MILLIMES_IMAGE_CONTENT_TYPE_PNG,
                                    Constantes.MILLIMES_IMAGE_FILE_NAME_SELFIE, fileBytesTitu2);
                        }

                    }

                    if (d.getDocInx().getDocInCode().equals(Constantes.MILLIMES_DOCINX_CODE_PREUVEIE)
                            && tituPpPieceIdentiteNo != null) {

                        tituPpPieceIdentiteCode = d.getDocInTituPpPieceIdentiteCode();
                        Path f2 = Path.of(d.getDocInImageScanPath());
                        Path f = Path.of("wdocuments", tituPpPieceIdentiteCode, tituPpPieceIdentiteNo, "preuveTitu");
                        List<Path> filepaths = new ArrayList<>();
                        Tools.unzipFolderZip4j(f2, f);


                        try (Stream<Path> filepath = Files.walk(f)) {
                            filepaths = filepath.filter(Files::isRegularFile).collect(Collectors.toList()); // filepath.toArray(Path[]::new);
                        } catch (IOException e) {
                            throw new IOException("Directory Not Present!");
                        }
                        List<Path> copyOffilepaths = new ArrayList<>(filepaths);
                        fileBytePreuveVieTitu = Files.readAllBytes(filepaths.get(0));

                        selfyPathFromPreuve=filepaths.get(0).getFileName().toString()   ;
                        formDataPreuveVieTitu[0] = new FormData(Constantes.MILLIMES_IMAGE_CONTENT_TYPE_PNG,
                                filepaths.get(0).getFileName().toString(), fileBytePreuveVieTitu);
                        int min = 1;
                        for (int k = 1; k < formDataPreuveVieTitu.length; k++) {

                            if (Files.exists(filepaths.get(k), LinkOption.NOFOLLOW_LINKS)) {
                                int r = Tools.getRandomNumber(min, copyOffilepaths.size());
                                fileBytePreuveVieTitu = Files.readAllBytes(filepaths.get(k));
                                formDataPreuveVieTitu[k] = new FormData(Constantes.MILLIMES_IMAGE_CONTENT_TYPE_PNG,
                                        copyOffilepaths.get(r).getFileName().toString(), fileBytePreuveVieTitu);
                                copyOffilepaths.remove(r);
                                min = min + 3;
                            }
                            bcheckProofTitu = true;
                        }

                        task = new XuggleImages2Video(tituPpPieceIdentiteCode, tituPpPieceIdentiteNo,"preuveTitu");

                        executorService = Executors.newSingleThreadExecutor();
                       // Future<String> result=
                        executorService.submit(task);

                    }

                    if (d.getDocInx().getDocInCode().equals(Constantes.MILLIMES_DOCINX_CODE_PREUVEIE)
                            && mandPpPieceIdentiteNo != null) {
                        mandPpPieceIdentiteCode = d.getDocInMandPpPieceIdentiteCode();
                        Path f2 = Path.of(d.getDocInImageScanPath());
                        Path f = Path.of("wdocuments", mandPpPieceIdentiteCode, mandPpPieceIdentiteNo, "preuveMand");
                        List<Path> filepaths = new ArrayList<>();
                        Tools.unzipFolderZip4j(f2, f);
                        try (Stream<Path> filepath = Files.walk(f)) {
                            filepaths = filepath.filter(Files::isRegularFile).collect(Collectors.toList()); // filepath.toArray(Path[]::new);
                        } catch (IOException e) {
                            throw new IOException("Directory Not Present!");
                        }
                         //  List<Path> copyOffilepaths = new ArrayList<>(filepaths);
                        fileBytePreuveVieMand= Files.readAllBytes(filepaths.get(0));
                        formDataPreuveVieMand[0] = new FormData(Constantes.MILLIMES_IMAGE_CONTENT_TYPE_PNG,
                                filepaths.get(0).getFileName().toString(), fileBytePreuveVieMand);

                        bcheckProofMand = true;
                        task2 = new XuggleImages2Video(mandPpPieceIdentiteCode, mandPpPieceIdentiteNo,"preuveMand");
                        executorServiceMand = Executors.newSingleThreadExecutor();
                               // Future<String> result=
                        executorServiceMand.submit(task2);
                        // int min = 1;
                        // for (int k = 1; k < formDataPreuveVieMand.length; k++) {
                        //     if (Files.exists(filepaths.get(k), LinkOption.NOFOLLOW_LINKS)) {
                        //         int r = Tools.getRandomNumber(min, copyOffilepaths.size());
                        //         fileBytePreuveVieMand = Files.readAllBytes(filepaths.get(k));
                        //         formDataPreuveVieMand[k] = new FormData(Constantes.MILLIMES_IMAGE_CONTENT_TYPE_PNG,
                        //                 copyOffilepaths.get(r).getFileName().toString(), fileBytePreuveVieMand);
                        //         copyOffilepaths.remove(r);
                        //         min = min + 3;
                        //     }
                        //     bcheckProofTitu = true;
                        // }

                    }
                    if (d.getDocInx().getDocInCode().equals(Constantes.MILLIMES_DOCINX_CODE_SIGN)) {
                        Path sig = Path.of(d.getDocInImageScanPath());
                        if (Files.exists(sig, LinkOption.NOFOLLOW_LINKS)) {
                            fileByteSignature = Files.readAllBytes(sig);
                            formDataSignature = new FormData(Constantes.MILLIMES_IMAGE_CONTENT_TYPE_PNG,
                                    Constantes.MILLIMES_IMAGE_FILE_NAME_SIGN,
                                    fileByteSignature);
                        }
                    }


                    tituPpPieceIdentiteNo = null;
                    mandPpPieceIdentiteNo = null;
                    tituPmPieceIdentiteNo = null;

                }


                double distanceMeanProofTitu = -1;
                double distanceCINRProofTitu = -1;
                boolean bProovedTitu = false;
                boolean bProovedMand= false;

                double distanceMeanProofMand = -1;
                double distanceCINRProofMand = -1;

                if (bcheckProofTitu && !bcheckProofMand ) {

                    String str;
                    str = photoSender.sendPhotosv2(

                            formDataPreuveVieTitu[0],
                            formCinrTitu1,
                            formDataPreuveVieTitu[1],
                            formDataPreuveVieTitu[2],
                            formDataPreuveVieTitu[3],
                            formDataPreuveVieTitu[4]

                    );
                    log.info(str);

                    ArrayList values = null;
                    Map<String, Object> response = null;
                    try {
                        response = parser.parseMap(str);

                        values = (ArrayList) response.get("similitudes");
                        distanceMeanProofTitu = Double.parseDouble(response.get("mean").toString());
                        distanceCINRProofTitu = Double.parseDouble(values.get(0).toString());

                        log.info(str);
                        // distanceTitu = Double.parseDouble(response.get("distance").toString());

                    } catch (JsonParseException e) {

                        response = null;
                        distanceMeanProofTitu = 0;
                        distanceCINRProofTitu = 0;
                    }
                    try {

                        if (distanceMeanProofTitu < 0.5 || distanceCINRProofTitu < Constantes.SEUIL) {

                            // notif.setMessage("Erreur lors du traitement des documents du Titulaire ");
                            notif.setMessage(
                                    Constantes.MILLIMES_MESSAGE_ETUDE_BACKOFFICE);

                        } else{
                                bProovedTitu = true;

                        //         if (selfyPathFromPreuve!=null){
                        //     DocInEntity docInx = docInRepository.findFirstByDocInCode(Constantes.MILLIMES_DOCINX_CODE_SELFIE);


                        //     DemOuvCompteMandDocEntity doc  = DemOuvCompteMandDocEntity.builder()
                        //     .docInImageScanPath( selfyPath)
                        //   //  .docInDateDelivrance(LocalDate.now())
                        //     .savedFileName(Constantes.MILLIMES_DOCINX_CODE_SELFIE)
                        //     .build();

                        //     demEntity.getDemOuvCompteMandDocs().add   (dociny)                     ;
                        //     }
                        }
                    } catch (NumberFormatException ex) {
                        // notif.setMessage("Erreur lors du traitement des documents du Titulaire ");
                        notif.setMessage(
                                Constantes.MILLIMES_MESSAGE_ETUDE_BACKOFFICE);
                        distanceMeanProofTitu = -1;
                    }

                }


                // if (bcheckProofMand) {
                //     String str;
                //     str = photoSender.sendPhotosv2(
                //             formDataPreuveVieMand[0],
                //             formCinrMand1,
                //             formDataPreuveVieMand[1],
                //             formDataPreuveVieMand[2],
                //             formDataPreuveVieMand[3],
                //             formDataPreuveVieMand[4]
                //     );
                //     log.info(str);
                //     JsonParser parser = JsonParserFactory.getJsonParser();
                //     ArrayList values = null;
                //     Map<String, Object> response = null;
                //     try {
                //         response = parser.parseMap(str);

                //         values = (ArrayList) response.get("similitudes");
                //         distanceMeanProofMand = Double.parseDouble(response.get("mean").toString());
                //         distanceCINRProofMand = Double.parseDouble(values.get(0).toString());

                //         log.info(str);
                //         // distanceTitu = Double.parseDouble(response.get("distance").toString());

                //     } catch (JsonParseException e) {

                //         response = null;
                //         distanceMeanProofMand = 0;
                //         distanceCINRProofMand = 0;
                //     }
                //     try {

                //         if (distanceMeanProofMand < 0.5 || distanceCINRProofMand < 0.4) {

                //             // notif.setMessage("Erreur lors du traitement des documents du Titulaire ");
                //             notif.setMessage(
                //                     Constantes.MILLIMES_MESSAGE_ETUDE_BACKOFFICE);

                //         } else
                //         bProovedMand = true;
                //     } catch (NumberFormatException ex) {
                //         // notif.setMessage("Erreur lors du traitement des documents du Titulaire ");
                //         notif.setMessage(
                //                 Constantes.MILLIMES_MESSAGE_ETUDE_BACKOFFICE);
                //                 distanceMeanProofMand = -1;
                //     }

                // }



                Integer howOldCINVis = 10;   // <-- ADDED: default value
                double distanceTitu = -1;
                double distanceMand = -1;

                if (formCinrTitu1 != null && formDataTitu2 != null) {
                    String str;
                    log.info("sendPhoto to facerecog ");   // <-- ADDED logging
                    str = photoSender.sendPhoto(formCinrTitu1, formDataTitu2);

                    Map<String, Object> response = null;
                    try {
                        response = parser.parseMap(str);
                    } catch (JsonParseException e) {
                        response = null;
                    }
                    try {
                        if (response != null) {
                            if (response.get("distance") != null) {   // <-- ADDED null check
                                distanceTitu = Double.parseDouble(response.get("distance").toString());
                            } else {
                                distanceTitu = 0.1;   // <-- ADDED fallback
                            }
                            log.info("received distanceTitu from facerecog {}", distanceTitu);   // <-- ADDED
                        }

                        String strparams = demEntity.getParams();
                        log.info("strparams=demEntity.getParams() is {}", strparams);   // <-- ADDED

                        if (strparams != null) {   // <-- ADDED null guard
                            Map<String, Object> mapParams = parser.parseMap(strparams);
                            howOldCINVis = Integer.parseInt(mapParams.get("howOldCINVis").toString());
                            log.info("age {} le seuil est : {}", howOldCINVis, Constantes.SEUIL/(howOldCINVis>10?2:1));
                        }

                        if (distanceTitu < Constantes.SEUIL/(howOldCINVis>10?2:1)) {
                            notif.setMessage(Constantes.MILLIMES_MESSAGE_ETUDE_BACKOFFICE);
                        }
                    } catch (NumberFormatException ex) {
                        notif.setMessage(Constantes.MILLIMES_MESSAGE_ETUDE_BACKOFFICE);
                    }
                } else if (formDataTitu2 == null && (formCinrTitu1 != null && formDataPreuveVieTitu[0] == null)
                        && formDataPreuveVieMand[0] != null
                        || (formCinrTitu1 != null && formDataPreuveVieTitu[0] != null)
                        && formDataPreuveVieMand[0] == null) {
                    distanceTitu = 1;
                }

                if (formCinrMand1 != null && formDataMand2 != null) {
                    String str;
                    str = photoSender.sendPhoto(formCinrMand1, formDataMand2);

                    Map<String, Object> response = null;
                    try {
                        response = parser.parseMap(str);
                    } catch (JsonParseException e) {
                        response = null;
                    }

                    try {
                        if (response != null && response.get("distance") != null) {   // <-- ADDED null check
                            distanceMand = Double.parseDouble(response.get("distance").toString());
                        }
                        if (distanceMand < 0.5) {
                            notif.setMessage("Erreur lors du traitement des documents du Mandataire ");
                        }
                    } catch (NumberFormatException ex) {
                        notif.setMessage(Constantes.MILLIMES_MESSAGE_ERREUR_TRT_DOCS_MANDATAIRE);
                    }
                }




                /////////////// 1111111111111111111///////////

                String strparams = demEntity.getParams();
                if (strparams != null) {   // <-- ADDED null guard
                    Map<String, Object> mapParams = parser.parseMap(strparams);
                    howOldCINVis = Integer.parseInt(mapParams.get("howOldCINVis").toString());
                }

                if ((distanceMand == -1 && distanceTitu >= Constantes.SEUIL/(howOldCINVis>10?2:1)) && (bProovedTitu || formDataTitu2 != null)) {
                    // creer personne

                    PPEntity pp = PPEntity.builder().ppNoPieceIdentite(demEntity.getTituPpPieceIdentiteNo())
                            .ppDateDelivPieceIdentite(LocalDate.now().minusYears(5L))
                            .ppLieuDelivPieceIdentite("Tunis")
                            .ppAutoritePieceIdentite("Tunis")
                            .ppNom(demEntity.getTituPpNom())
                            .ppPrenom(demEntity.getTituPpPrenom())
                            .ppGenre('M')
                            .ppDateNaissance(demEntity.getTituPpNaissanceDate()) // LocalDate.now().minusYears(20L))
                            .ppLieuNaissance("Tunis")
                            .ppAdresse(demEntity.getTituPpAdresse())
                            .ppNoTelMobile(demEntity.getTituPpTelMobileNo())
                            .build();

                    var personnep = ppService.create(pp);
                    if (personnep.getPieceIdentite() == null)
                        ppTitu = ppService.addFereignKPP(54L, 1L, 1L, personnep.getPpId());
                    else
                        ppTitu = personnep;

                    // creer compte
                    String rib=compteService
                    .genererRib( demEntity.getNiveauCompte().getNiveauCompteCode().equals(Constantes.MILLIMES_CODE_N1) ? "1" : "2");
                  //  String noCompte=rib.substring(0, 18);
                    compte = CompteEntity.builder()
                            .compteRib(rib)
                            //.compteNo(noCompte)
                            .compteIntitule(demEntity.getTituPpNom() + " " + demEntity.getTituPpPrenom())
                            .compteOuvDate(LocalDate.now())
                            //.compteSolde(0F)
                            .build();
                    var cp = compteService.create(compte);
                    compte = compteService.addFereignKCompte( 1L, 1L, 1L,
                            personnep.getPpId(),
                            Constantes.MILLIMES_PERSONNE_PHYSIQUE,
                            3L,
                            personnep.getPpId(),
                            cp.getCompteId(),
                            demEntity,                                    // the demande
                            demEntity.getWalletNoTelGestion(),
                            demEntity.getWalletEmailGestion(),
                            demEntity.getDemNewCompteGesSecours(),
                            demEntity.getDemNewCompteEmailSecours());
                    /////////////////////////////// dociny//////////////////////

                    // Long tituId, ppMandId,
                    // docinxId, compteId, docinyId;
                    // if (ppTitu!=null && ppMand==null ){
                    // tituId=ppTitu.getPpId();
                    // ppMandId=tituId;
                    // }else if(ppTitu!=null && ppMand!=null ){
                    // tituId=ppTitu.getPpId();
                    // ppMandId=ppMand.getPpId();
                    // }else if(pmTitu!=null && ppMand!=null){
                    // tituId=pmTitu.getPmId();
                    // ppMandId=ppMand.getPpId();
                    // }

                    // for (int j = 0; j < docs.size(); j++) {
                    // DemOuvCompteMandDocEntity demOuvCompteMandDoc = docs.get(j);

                    // DocInYEntity dociny = DocInYEntity.builder()
                    // .docInImageScanPath(demOuvCompteMandDoc.getDocInImageScanPath())
                    // // .docinx(demOuvCompteMandDoc.getDocInx())
                    // .docInDateEffet(LocalDate.now().minusYears(5L))

                    // // .personnepTitu(ppTitu)
                    // //.personnepMand(ppTitu)
                    // .savedFileName(fileNames.get(j))
                    // // .comptey(compte)
                    // .build();

                    // docInYRepository.save(dociny);

                    // docInYService.addFereignKDocInY(
                    // demOuvCompteMandDoc.getDocInx().getDocInId(),
                    // ppTitu.getPpId(),
                    // "P",
                    // ppTitu.getPpId(),
                    // compte.getCompteId(),
                    // dociny.getDocInId());

                    // // docsiny.add(dociny);
                    // // ppTitu.setDociny(docsiny);

                    // }
                    ////////////////////////////





                    notif.setMessage(Constantes.MILLIMES_NOTIFICATION_WALLET + Constantes.RETURN_TO_LINE);
                    succesCreationWallet = true;

                    ///////////////// 2222222222222222222///////////////////////////////////////
                } else if (distanceMand >= 0.5 && distanceTitu >= 0.5 /////////////////
                        && demEntity.getTituPpPieceIdentiteNo() != null) {

                    // begin commented 10 nov 2022--> mand delgation need human verif
                    // ppTitu =
                    // PPEntity.builder().ppNoPieceIdentite(demEntity.getTituPpPieceIdentiteNo())
                    // .ppDateDelivPieceIdentite(LocalDate.now().minusYears(5L))
                    // .ppLieuDelivPieceIdentite("Tunis")
                    // .ppAutoritePieceIdentite("Tunis")
                    // .ppNom(demEntity.getTituPpNom())
                    // .ppPrenom(demEntity.getTituPpPrenom())
                    // .ppGenre('M')
                    // .ppDateNaissance(demEntity.getTituPpNaissanceDate()) //
                    // LocalDate.now().minusYears(20L))
                    // .ppLieuNaissance("Tunis")
                    // .ppAdresse("Tunis")
                    // .ppNoTelMobile(demEntity.getTituPpTelMobileNo())
                    // .ppEmail(demEntity.getTituPpEmail())
                    // .build();
                    // var personnepTitu = ppService.create(ppTitu);

                    // if (personnepTitu.getPieceIdentite() == null)
                    // ppTitu = ppService.addFereignKPP(54L, 1L, 1L, personnepTitu.getPpId());
                    // else
                    // ppTitu = personnepTitu;

                    // ppMand =
                    // PPEntity.builder().ppNoPieceIdentite(demEntity.getMandPpPieceIdentiteNo())
                    // .ppDateDelivPieceIdentite(LocalDate.now().minusYears(5L))
                    // .ppLieuDelivPieceIdentite("Tunis")
                    // .ppAutoritePieceIdentite("Tunis")
                    // .ppNom(demEntity.getMandPpNom())
                    // .ppPrenom(demEntity.getMandPpPrenom())
                    // .ppGenre('M')
                    // .ppDateNaissance(demEntity.getMandPpNaissanceDate()) //
                    // LocalDate.now().minusYears(20L))
                    // .ppLieuNaissance("Tunis")
                    // .ppAdresse("Tunis")
                    // .ppNoTelMobile(demEntity.getMandPpTelMobileNo())
                    // .build();

                    // var personnepMand = ppService.create(ppMand);
                    // if (personnepMand.getPieceIdentite() == null)
                    // ppMand = ppService.addFereignKPP(54L, 1L, 1L, personnepMand.getPpId());
                    // else
                    // ppMand = personnepMand;

                    // // creer compte
                    // compte = CompteEntity.builder()
                    // .compteRib(compteService
                    // .genererRib(
                    // demEntity.getNiveauCompte().getNiveauCompteCode().equals("N1") ? "1" : "2"))
                    // .compteIntitule(demEntity.getTituPpNom() + " " + demEntity.getTituPpPrenom())
                    // .compteOuvDate(LocalDate.now())
                    // .compteSolde(0L)
                    // .build();

                    // var cp = compteService.create(compte);
                    // compteService.addFereignKCompte(1L, 1L, 1L,
                    // personnepTitu.getPpId(), "P", 3L,
                    // personnepMand.getPpId(), cp.getCompteId());

                    // ////////////////////////////

                    // wallet = WalletEntity.builder() // .compte(compte)
                    // .walletCreationDate(LocalDate.now())
                    // .walletNo(compteService.genererWalletNo())
                    // .walletNoTelGestion(demEntity.getWalletNoTelGestion())
                    // .walletEmailGestion(demEntity.getWalletEmailGestion())
                    // .walletGesNoTelSecours(demEntity.getDemNewCompteNewMandGesSecours())
                    // .walletEmailSecours(demEntity.getDemNewCompteNewMandEmailSecours())
                    // .build();

                    // walletService.create(wallet);
                    // walletService.addFereignKWallet(compte.getCompteId(), wallet.getWalletId());
                    // notif.setMessage("Votre wallet millime a été créé\n ");

                    // succesCreationWallet = true;
                    // end commented 10 nov 2022--> mand delgation need human verif
                    //////////////// 333333333333333333333333333333333333/////////////////////
                } else if (distanceMand >= 0.5 && demEntity.getTituPmPieceIdentiteNo() != null) {
                    // begin commented 10 nov 2022--> mand delgation need human verif
                    // pmTitu =
                    // PMEntity.builder().pmNoPieceIdentite(demEntity.getTituPmPieceIdentiteNo())
                    // .pmDateDelivPieceIdentite(LocalDate.now().minusYears(5L))
                    // .pmLieuDelivPieceIdentite("Tunis")
                    // .pmAutoritePieceIdentite("Tunis")
                    // .pmRaisonSociale(demEntity.getTituPmRaisonSociale())

                    // .pmDateCreation(demEntity.getTituPmCreationDate()) //
                    // LocalDate.now().minusYears(20L))
                    // .pmLieuCreation("Tunis")
                    // .pmAdresse("Tunis")
                    // .pmNoTel(demEntity.getTituPmTelNo())
                    // .pmEmail(demEntity.getTituPmEmail())
                    // .build();
                    // var personnemTitu = pmService.create(pmTitu);
                    // pmService.addFereignKPM(54L, 1L, 3L, 1L, 1L, pmTitu.getPmId());
                    // ppMand =
                    // PPEntity.builder().ppNoPieceIdentite(demEntity.getMandPpPieceIdentiteNo())
                    // .ppDateDelivPieceIdentite(LocalDate.now().minusYears(5L))
                    // .ppLieuDelivPieceIdentite("Tunis")
                    // .ppAutoritePieceIdentite("Tunis")
                    // .ppNom(demEntity.getMandPpNom())
                    // .ppPrenom(demEntity.getMandPpPrenom())
                    // .ppGenre('M')
                    // .ppDateNaissance(demEntity.getMandPpNaissanceDate()) //
                    // LocalDate.now().minusYears(20L))
                    // .ppLieuNaissance("Tunis")
                    // .ppAdresse("Tunis")
                    // .ppNoTelMobile(demEntity.getMandPpTelMobileNo())
                    // .build();
                    // var personnepMand = ppService.create(ppMand);
                    // if (personnepMand.getPieceIdentite() == null)
                    // ppMand = ppService.addFereignKPP(54L, 1L, 1L, personnepMand.getPpId());
                    // else
                    // ppMand = personnepMand;
                    // // creer compte
                    // compte = CompteEntity.builder()
                    // .compteRib(compteService
                    // .genererRib( demEntity.getNiveauCompte().getNiveauCompteCode().equals("N1") ?
                    // "1" : "2"))
                    // .compteIntitule(demEntity.getTituPmRaisonSociale())
                    // .compteOuvDate(LocalDate.now())
                    // .compteSolde(0L)
                    // .build();
                    // var cp = compteService.create(compte);
                    // compteService.addFereignKCompte(1L, 1L, 1L,
                    // personnemTitu.getPmId(), "M", 3L,
                    // personnepMand.getPpId(), cp.getCompteId());
                    // ////////////////////////////
                    // wallet = WalletEntity.builder() // .compte(compte)
                    // .walletCreationDate(LocalDate.now())
                    // .walletNo(compteService.genererWalletNo())
                    // .walletNoTelGestion(demEntity.getWalletNoTelGestion())
                    // .walletEmailGestion(demEntity.getWalletEmailGestion())
                    // .walletGesNoTelSecours(demEntity.getDemNewCompteNewMandGesSecours())
                    // .walletEmailSecours(demEntity.getDemNewCompteNewMandEmailSecours())
                    // .build();

                    // walletService.create(wallet);
                    // walletService.addFereignKWallet(compte.getCompteId(), wallet.getWalletId());
                    // notif.setMessage("Votre wallet millime a été créé\n ");
                    // succesCreationWallet = true;
                    // end commented 10 nov 2022--> mand delgation need human verif

                } else {

                    // this.fileNames = null;
                    // this.filesBytes = null;
                    // this.fileNamesMandataire = null;
                    // this.filesBytesMandataire = null;

                    // notif.setMessage("Erreur lors du traitement automatique de la demande ");
                }

                //////////////////////// dociny
                Long tituId = -1L, ppMandId = -1L;// , docinxId, compteId, docinyId;
                // String typePersonne;
                if (ppTitu != null && ppMand == null) {
                    tituId = ppTitu.getPpId();
                    ppMandId = tituId;
                    // typePersonne="P";
                } else if (ppTitu != null && ppMand != null) {
                    tituId = ppTitu.getPpId();
                    ppMandId = ppMand.getPpId();
                    // typePersonne="P";
                } else if (pmTitu != null && ppMand != null && ppTitu == null) {
                    tituId = pmTitu.getPmId();
                    ppMandId = ppMand.getPpId();
                    // typePersonne="M";
                }

                DocInYEntity dociny = null;
                DemOuvCompteMandDocEntity demOuvCompteMandDoc = null;
                String filename = "";
                int offset = fileNames.size();

                if (succesCreationWallet)
                    for (int j = 0; j < docs.size(); j++) {
                        try {
                            demOuvCompteMandDoc = docs.get(j);
                            filename = (demOuvCompteMandDoc.getDocInMandPpPieceIdentiteNo() == null)
                                    ? fileNames.get(j)
                                    : fileNamesMandataire.get(j - offset);

                            dociny = DocInYEntity.builder()
                                    .docInImageScanPath(demOuvCompteMandDoc.getDocInImageScanPath())
                                    .docInDateEffet(LocalDate.now())
                                    .docInDateDelivrance(LocalDate.now())
                                    .savedFileName(filename)
                                    .build();

                            docInYRepository.save(dociny);
docInYService.addFereignKDocInY(
     demOuvCompteMandDoc.getDocInx().getDocInId(),
    (demOuvCompteMandDoc.getDocInTituPpPieceIdentiteNo() != null || demOuvCompteMandDoc.getDocInTituPmPieceIdentiteNo() != null) ? tituId: -1L,
    (demOuvCompteMandDoc.getDocInTituPmPieceIdentiteNo() != null) ? Constantes.MILLIMES_PERSONNE_MORALE : Constantes.MILLIMES_PERSONNE_PHYSIQUE,
    (demOuvCompteMandDoc.getDocInMandPpPieceIdentiteNo() != null) ? ppMandId : -1L,
                                    compte.getCompteId(),
                                    dociny.getDocInId()
                                    );


                        } catch (Exception e) {
                            log.error("DocinY "
                                    + ((demOuvCompteMandDoc != null)
                                            ? demOuvCompteMandDoc.getDocInx().getDocInId().toString()
                                            : "")
                                    + " insertion error: " + e.getMessage());

                        }
                    }

                //////////////////////// dociny

                StatutDemandeEntity statut;
                if (succesCreationWallet) {
                    // Check if the demande is blacklisted
                    boolean isBlacklisted = demEntity.isWDemNewComptePpBoolBlack()
                            || demEntity.isWDemNewComptePmBoolBlack()
                            || demEntity.isWDemNewComptePpMandBoolBlack();

                    // Only update status to DEPOSEE for non‑blacklisted demandes
                    if (!isBlacklisted) {
                        statut = repo.findFirstByStatutDemandeCode(Constantes.MILLIMES_DEMANDE_DEPOSEE);
                        // saveDocs(demEntity);
                        // else {
                        // statut = repo.findFirstByStatutDemandeOuvCompteCode("REFUSEE");
                        // }
                        // demEntity.setStatutDemandeOuvCompte(statut);
                        try {
                            demEntity = demOuvCompteMandService.updateStatutDemOuvCompteMand(
                                    statut.getStatutDemandeId(),
                                    demEntity.getDemOuvCompteMandId());
                        } catch (Exception e) {
                            System.out.println(e.getMessage());
                        }
                    }
                    // If blacklisted, we skip the status update – the status remains BLACKL
                }

            } catch (Exception e) {

                notif.setMessage(Constantes.MILLIMES_MESSAGE_ETUDE_BACKOFFICE);
                notifForTheAdmin.setMessage(Constantes.MILLIMES_MESSAGE_ERREUR_TRT_AUTOMATIQUE_DMD);

            }

            try {

                // MyFeignClient callService = Feign.builder()
                // .encoder(new JacksonEncoder())
                // .decoder(new JacksonDecoder())
                // .requestInterceptor(new FeignConfig(props).getJwtRequestInterceptor())
                // .target(MyFeignClient.class, "http://localhost:8710");

                if (wallet != null && succesCreationWallet) {

                    GetDocument getContract = Feign.builder()
                            // .encoder(new FormEncoder())
                            .encoder(new SpringFormEncoder())
                            // .decoder(new JacksonDecoder())
                            // .target(GetContract.class,"http://localhost:3003" );

                            .target(GetDocument.class, urlPdfGenerated);

                    Map<String, String> queryMap = new HashMap<>();

                    String lang=demEntity.getDemNewCompteLang();

                    log.info("the language is set to : "+ lang);

                    if (lang==null)
                        lang="fr";

                    queryMap.put("codeLang", lang);

                    String datePattern="dd-MM-yyyy";


                queryMap.put("codeLang", lang);
                switch (lang)
                {
                    case "fr":
                        datePattern="dd-MM-yyyy";
                    break;
                    case "en":
                        datePattern="MM-dd-yyyy";
                    break;

                    case "ar":
                        datePattern="dd-MM-yyyy";
                    break;
                }


                    if (wallet != null) {
                        if (ppTitu != null) {
                            queryMap.put("tituPpNom", ppTitu.getPpNom());
                            queryMap.put("tituPpPrenom", ppTitu.getPpPrenom());
                            queryMap.put("tituPpPieceIdentiteNo", ppTitu.getPpNoPieceIdentite());
                            queryMap.put("tituPpPieceIdentiteCode", ppTitu.getPieceIdentite().getPieceIdentiteCode());
                            queryMap.put("tituPpGenre", ppTitu.getPpGenre() != null ? "Male" : "Femelle");
                            queryMap.put("tituPpProfessionCode", ppTitu.getProfession().getProfessionDsg());
                            queryMap.put("tituPpAdresse", ppTitu.getPpAdresse());
                            queryMap.put("tituPpTelMobileNo", ppTitu.getPpNoTelMobile());
                            queryMap.put("tituPpEmail", ppTitu.getPpEmail());
                        }

                        // if (pmTitu != null) {
                        // queryMap.put("tituPpNom", pmTitu.getPmRaisonSociale());
                        // //queryMap.put("tituPpPrenom", pmTitu.getPpPrenom());
                        // queryMap.put("tituPpPieceIdentiteNo", pmTitu.getPmNoPieceIdentite());
                        // queryMap.put("tituPpPieceIdentiteCode",
                        // pmTitu.getPieceIdentite().getPieceIdentiteCode());
                        // // queryMap.put("tituPpGenre", ppTitu.getPpGenre() != null ? "Male" :
                        // "Femelle");
                        // queryMap.put("tituPpProfessionCode", pmTitu.getActivite().getActiviteDsg());
                        // queryMap.put("tituPpAdresse", pmTitu.getPmAdresse());
                        // queryMap.put("tituPpTelMobileNo", pmTitu.getPmNoTel());
                        // queryMap.put("tituPpEmail", pmTitu.getPmEmail());
                        // }

                        if (ppMand == null) {
                            queryMap.put("tituPpTelMobileNo", wallet.getWalletNoTelGestion());
                            queryMap.put("tituPpEmail", wallet.getWalletEmailGestion());

                        } else {
                            queryMap.put("mandPpNom", ppMand.getPpNom());
                            queryMap.put("mandPpPrenom", ppMand.getPpPrenom());
                            queryMap.put("mandPpPieceIdentiteNo", ppMand.getPpNoPieceIdentite());
                            queryMap.put("mandPpPieceIdentiteCode", ppMand.getPieceIdentite().getPieceIdentiteCode());
                            queryMap.put("mandPpGenre", ppMand.getPpGenre() != null ? "Male" : "Femelle");
                            queryMap.put("mandPpProfessionCode", ppMand.getProfession().getProfessionDsg());
                            queryMap.put("mandPpAdresse", ppMand.getPpAdresse());
                            queryMap.put("mandPpTelMobileNo", wallet.getWalletNoTelGestion());
                            queryMap.put("mandPpEmail", wallet.getWalletEmailGestion());
                        }

                        if (pmTitu != null && ppMand != null) {
                            queryMap.put("tituPmRaisonSociale", pmTitu.getPmRaisonSociale());
                            queryMap.put("tituPmActiviteCode", pmTitu.getActivite().getActiviteDsg());
                            queryMap.put("tituPmPieceIdentiteNo", pmTitu.getPmNoPieceIdentite());
                            queryMap.put("tituPmPieceIdentiteCode", pmTitu.getPieceIdentite().getPieceIdentiteCode());

                            queryMap.put("tituPmNoTel", pmTitu.getPmNoTel());
                            queryMap.put("tituPmEmail", pmTitu.getPmEmail());

                        }

                        if (compte != null && wallet != null) {
                            queryMap.put("compteIntitule", compte.getCompteIntitule());
                            queryMap.put("niveauCompte", compte.getNiveauCompte().getNiveauCompteDsg());
                            queryMap.put("compteRib", compte.getCompteRib());
                            queryMap.put("walletNo", wallet.getWalletNo());
                            queryMap.put("walletCreationDate",
                                    wallet.getWalletCreationDate().format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
                            queryMap.put("dateSignature",
                                    LocalDate.now().format(DateTimeFormatter.ofPattern(datePattern)));

        log.info("date signature and format are set to " + datePattern +" and "+ LocalDate.now().format(DateTimeFormatter.ofPattern(datePattern) ) );

                        }

                        JSONObject queryMapserialized = new JSONObject(queryMap);

                        FormData data = new FormData();
                        data.setData(queryMapserialized.toString().getBytes(StandardCharsets.UTF_8));

                        Response resp = getContract.download2(formDataSignature, data);

                        List<File> attachments = new ArrayList<>();

                        // Path f = Path.of("ydocuments", "pieceIdentiteCode", "pieceIdentiteNo",
                        // "contrat.pdf");
                        Path f2 = Path.of("ydocuments",
                                demEntity.getTituPpPieceIdentiteCode() != null ? demEntity.getTituPpPieceIdentiteCode()
                                        : demEntity.getTituPmPieceIdentiteCode(),
                                demEntity.getTituPpPieceIdentiteNo() != null ? demEntity.getTituPpPieceIdentiteNo()
                                        : demEntity.getTituPmPieceIdentiteNo(),
                                // demEntity.getMandPpPieceIdentiteCode(),
                                // demEntity.getMandPpPieceIdentiteNo(),
                                // "rib",
                                compte.getCompteRib(),
                                Constantes.MILLIMES_PDF_NAME);

                        // File downloadFile = new File( "fileNamez");
                        // FileUtils.copyInputStreamToFile(resp.body().asInputStream(), f.toFile());

                        if (Files.exists(f2, LinkOption.NOFOLLOW_LINKS)) {
                            // Files.write(f, resp.getBody().getContent());
                            FileUtils.copyInputStreamToFile(resp.body().asInputStream(), f2.toFile());

                        } else {
                            Files.createDirectories(f2.getParent());
                            Files.createFile(f2);
                            // Files.write(f, resp.getBody().getContent());
                            FileUtils.copyInputStreamToFile(resp.body().asInputStream(), f2.toFile());
                        }

                        // attachments.add(f.toFile());
                        attachments.add(f2.toFile());
                        notif.setAttachments(attachments);
                        //////////////////////////////////////

                        UserDTO userDTOmand, userDTOtitu = null;

                        userDTOmand = UserDTO.builder().userName(wallet.getWalletNoTelGestion())
                                .firstname(ppMand == null ? ppTitu.getPpNom() : ppMand.getPpNom())
                                .lastName(ppMand == null ? ppTitu.getPpPrenom() : ppMand.getPpPrenom())
                                .emailId(wallet.getWalletEmailGestion())
                                .build();

                        if (ppTitu != null && ppMand != null)
                            userDTOtitu = UserDTO.builder().userName(ppTitu.getPpNoTelMobile())
                                    .firstname(ppTitu.getPpNom())
                                    .lastName(ppTitu.getPpPrenom())
                                    .emailId(ppTitu.getPpEmail())
                                    .build();
                        else if (pmTitu != null && ppMand != null)
                            userDTOtitu = UserDTO.builder().userName(pmTitu.getPmNoTel())
                                    .firstname(pmTitu.getPmRaisonSociale())
                                    .lastName(pmTitu.getPmSigle())
                                    .emailId(pmTitu.getPmEmail())
                                    .build();

                        // RandomStringGenerator generator = new RandomStringGenerator.Builder()
                        //         .withinRange('0', 'z')
                        //         .filteredBy(CharacterPredicates.DIGITS, CharacterPredicates.LETTERS)
                        //         .build();

                        String motDePasseMand =  Tools.generatePassword();
                        // generator.generate(10);
                        // motDePasseTitu = generator.generate(10);

                        CredentialRepresentation credentialMand = Credentials
                                .createPasswordCredentials(motDePasseMand);

                        // credentialTitu = Credentials
                        // .createPasswordCredentials(motDePasseTitu);

                        UserRepresentation userMand = new UserRepresentation(),
                        userTitu = new UserRepresentation();

                        userMand.setUsername(userDTOmand.getUserName());
                        userMand.setFirstName(userDTOmand.getFirstname());
                        userMand.setLastName(userDTOmand.getLastName());
                        userMand.setEmail(userDTOmand.getEmailId());
                        userMand.setCredentials(Collections.singletonList(credentialMand));
                        userMand.setEnabled(true);
                        String userID=createUser(userMand, Optional.empty());
                        if (userID ==null || userID.length()==0){

                            log.info("User creation failure");
                            throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.OP_ERR);
                        }

                        // if (userDTOtitu != null) {
                        // userTitu.setUsername(userDTOtitu.getUserName());
                        // userTitu.setFirstName(userDTOtitu.getFirstname());
                        // userTitu.setLastName(userDTOtitu.getLastName());
                        // userTitu.setEmail(userDTOtitu.getEmailId());
                        // userTitu.setCredentials(Collections.singletonList(credentialTitu));
                        // userTitu.setEnabled(true);
                        // createUser(userTitu, Optional.empty());
                        // notiftitu = NotificationEntity.builder().subject("Compte Millime")
                        // .message("Votre Demande à été déposée")
                        // .methode("EMAIL")
                        // .destinataire(userDTOtitu.getEmailId()).build();
                        // notiftitu.setMessage(notiftitu.getMessage() + "\n" +
                        // "Votre wallet millime a été créé. Pour se connecter utiliser votre numéro de
                        // téléphone et le mot de passe: "
                        // + motDePasseTitu + "\n" + "
                        // http://localhost:8180/auth/realms/millime/account");
                        // notiftitu.setAttachments(attachments);

                        // }

                        notif.setMessage(notif.getMessage() + "\n" +
                                Constantes.MILLIMES_NOTIFICATION_CONNEXION
                                + motDePasseMand + "\n" + urlConnexion);

                    }

                    this.fileNames = null;
                    this.filesBytes = null;
                    this.fileNamesMandataire = null;
                    this.filesBytesMandataire = null;
                    // end if wallet != null
                    /// GGED
                    // UploadContractToGed uploadContract = Feign.builder()
                    // // .encoder(new FormEncoder())
                    // .encoder(new SpringFormEncoder())
                    // // .decoder(new JacksonDecoder())
                    // .target(UploadContractToGed.class, "http://localhost:9012");

                    // FormData formdata = new FormData("application/pdf",
                    // "contrat.pdf",
                    // FileUtils.readFileToByteArray(f2.toFile()));

                    // String str;
                    // if(ppMand==null)
                    // str =
                    // uploadContract.uploadContract(ppTitu.getPieceIdentite().getPieceIdentiteCode(),
                    // ppTitu.getPpNoPieceIdentite(), compte.getCompteRib(), formdata);
                    // else
                    // str =
                    // uploadContract.uploadContract(ppMand.getPieceIdentite().getPieceIdentiteCode(),
                    // ppMand.getPpNoPieceIdentite(), compte.getCompteRib(), formdata);

                    // System.out.println(str);

                    // String[] strs = str.split(";");
                    // FileDetailModel fileDetailModel = new FileDetailModel(strs[0],
                    // "signature.pdf");
                    // uploadContract.saveContract(fileDetailModel);

                }


                notificationService.processTask(notif);
                notifForTheAdmin = NotificationEntity.builder().subject(Constantes.MILLIMES_NOTIFICATION_SUBJECT)
                        .message((succesCreationWallet
                                ? Constantes.MILLIMES_NOTIFICATION_WALLET_MSG + wallet.getWalletNoTelGestion()
                                : notifForTheAdmin.getMessage()))
                        .methode(Constantes.MILLIMES_NOTIFICATION_METHODE_EMAIL)
                        .destinataire(Constantes.MILLIMES_NOTIFICATION_DESTINATAIRE_ADMIN).build();

                notificationService.create(notifForTheAdmin);

                // if (notiftitu A a QA Q < A Q != null)
                // notificationService.process(notiftitu);

            } catch (Exception e) {

                this.fileNames = null;
                this.filesBytes = null;
                this.fileNamesMandataire = null;
                this.filesBytesMandataire = null;
                throw e;

            }
        }
        // else if (true){ }

        return ResponseEntity.status(HttpStatus.OK).body(demEntity);
    }

    Keycloak keycloakServiceClient;

    @Value("${keycloak.auth-server-url}")
    private String authServerUrl;

    @Value("${keycloak.resource}")
    private String clientId;

    // Get client secret from the Keycloak admin console (in the credential tab)
    @Value("${keycloakServiceClient.clientSecret}")
    private String clientSecret;

    @Value("${keycloak.realm}")
    private String realm;

    @Value("${passwordResetLifeSpanSeconds}")
    private int passwordResetLifeSpanSeconds;

    @Autowired
    ObjectMapper objectMapper;

    public ClientRepresentation getSignleClientByClientId(String clientId) {
        RealmResource realmResource = keycloakServiceClient.realm(realm);
        List<ClientRepresentation> clients = realmResource.clients().findByClientId(clientId);
        if (clients.size() != 1)
            throw new RuntimeException(
                    String.format("expected one client with clientId: %s, found %d", clientId, clients.size()));
        return clients.get(0);
    }

    public String createUser(UserRepresentation user, Optional<String> groupId) {

        UsersResource usersRessource = keyCloakService.getInstance(); // realmResource.users();
        String userId = null;

        try (javax.ws.rs.core.Response response = usersRessource.create(user);) {

            // 409 => conflict user already exists / mail already exists ...
            if (response.getStatus() == 409) {
                // treatKeycloakError(response);
                log.info("Mim user creation failure, existing keycloak user  ");
                return null;
            } else if (response.getStatus() != 201) {
                throw new RuntimeException(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase() + ": keycloak status is "
                        + response.getStatus());

            }

            userId = CreatedResponseUtil.getCreatedId(response);

            UserResource userResource = usersRessource.get(userId);
            if (groupId.isPresent())
                userResource.joinGroup(groupId.get());
          //  log.info("Created userId {} and affected to group {} ", userId, groupId);
           userResource.executeActionsEmail(Arrays.asList("UPDATE_PASSWORD"), passwordResetLifeSpanSeconds);

            return userId;

        } catch (Exception e) {
            log.info("Create keycloak user failed: " + user != null ? user.getUsername() : "empty user");

            if (userId != null)
                return userId;
            else
                return "";

        }
    }

    @Autowired
    StatutDemandeRepository repo;

    @Autowired
    private DemNewCompteNewMandRepository demandeOuvDocRepo;

    @GetMapping("/byTel/{tel}")
    public ResponseEntity<DemNewCompteEntity> getOneByMobileTel(@PathVariable String tel) {
        DemNewCompteEntity dem = demandeOuvDocRepo.findFirstByTituPpTelMobileNo(tel);
        // pp = new ArrayList<DemOuvCompteMandEntity>();
        return ResponseEntity.status(HttpStatus.OK).body(dem);
    }

    private List<String> fileNames;
    private List<byte[]> filesBytes;
    private List<String> fileNamesMandataire;
    private List<byte[]> filesBytesMandataire;

    //@PreAuthorize("hasRole('guichetier')")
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

    @PreAuthorize("hasRole('backoffice')")
    @GetMapping ({"", "/"})
    public ResponseEntity<List<DemNewCompteEntity>> findAll() {
        List<DemNewCompteEntity> demandes = demOuvCompteMandService.getAll();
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

    
    @Override
    //@PreAuthorize("hasRole('guichetier')")
    @PostMapping({"", "/"})
    public ResponseEntity<Object> create(@RequestBody DemNewCompteEntity demEntity) throws Exception {
        DemNewCompteEntity lentity = null;

        List<DemOuvCompteMandDocEntity> docs = new ArrayList<>();
        // try {

        if (this.fileNames != null) {
            for (int j = 0; j < this.fileNames.size(); j++) {
                DemOuvCompteMandDocEntity doc = new DemOuvCompteMandDocEntity();
                DocInEntity docInx = docInRepository.findFirstByDocInCode(fileNames.get(j));
                doc.setDocInx(docInx);

                String pieceIdentiteCode = demEntity.getTituPpPieceIdentiteCode() != null
                        ? demEntity.getTituPpPieceIdentiteCode()
                        : demEntity.getTituPmPieceIdentiteCode();
                String pieceIdentiteNo = demEntity.getTituPpPieceIdentiteNo() != null
                        ? demEntity.getTituPpPieceIdentiteNo()
                        : demEntity.getTituPmPieceIdentiteNo();
                Path f = Path.of("wdocuments", pieceIdentiteCode, pieceIdentiteNo, this.fileNames.get(j));

                if (Files.exists(f, LinkOption.NOFOLLOW_LINKS))
                    Files.write(f, this.filesBytes.get(j));
                else {
                    Files.createDirectories(f.getParent());
                    Files.createFile(f);
                    Files.write(f, this.filesBytes.get(j));
                }

                doc.setDocInImageScanPath(f.toString());

                doc.setDocInTituPpPieceIdentiteCode(demEntity.getTituPpPieceIdentiteCode());
                doc.setDocInTituPpPieceIdentiteNo(demEntity.getTituPpPieceIdentiteNo());

                doc.setDocInTituPmPieceIdentiteCode(demEntity.getTituPmPieceIdentiteCode());
                doc.setDocInTituPmPieceIdentiteNo(demEntity.getTituPmPieceIdentiteNo());

                // doc.setDemandeOuvDocImageScan(this.filesBytes.get(j));
                doc.setDemNewCompte(demEntity);
                docs.add(doc);
                // System.out.println("docDemande"+doc);
            }
        } else {
            System.out.println("Empty fileNames !!! ");
        }

        if (this.fileNamesMandataire != null)
            for (int j = 0; j < this.fileNamesMandataire.size(); j++) {
                DemOuvCompteMandDocEntity doc = new DemOuvCompteMandDocEntity();
                DocInEntity docInx = docInRepository.findFirstByDocInCode(fileNamesMandataire.get(j));
                doc.setDocInx(docInx);
                /// doc.setDemOuvDocFileName(this.fileNames.get(j));

                // Files.createDirectories(Path.of(this.fileNames.get(j)+"/"+entity.getMandPpPieceIdentiteNo()));
                // Path f=Paths.get(path)
                Path f = Path.of("wdocuments", demEntity.getMandPpPieceIdentiteCode(),
                        demEntity.getMandPpPieceIdentiteNo(), this.fileNamesMandataire.get(j));

                if (Files.exists(f, LinkOption.NOFOLLOW_LINKS))
                    Files.write(f, this.filesBytesMandataire.get(j));
                else {
                    Files.createDirectories(f.getParent());
                    Files.createFile(f);
                    Files.write(f, this.filesBytesMandataire.get(j));

                }

                doc.setDocInImageScanPath(f.toString());

                doc.setDocInMandPpPieceIdentiteCode(demEntity.getMandPpPieceIdentiteCode());
                doc.setDocInMandPpPieceIdentiteNo(demEntity.getMandPpPieceIdentiteNo());
                doc.setDemNewCompte(demEntity);
                docs.add(doc);
                // System.out.println("docDemande"+doc);
            }
        if (demEntity.getTituPpPieceIdentiteNo() != null) {
            try {
                demOuvCompteMandService.isBlackListed(demEntity.getTituPpPieceIdentiteCode(), demEntity.getTituPpPieceIdentiteNo());
                demEntity.setWDemNewComptePpBoolBlack(Boolean.FALSE);
            } catch (Exception e) {
                demEntity.setWDemNewComptePpBoolBlack(Boolean.TRUE);
            }
        } else {
            demEntity.setWDemNewComptePpBoolBlack(Boolean.FALSE);
        }

        // Titulaire morale
        if (demEntity.getTituPmPieceIdentiteNo() != null) {
            try {
                demOuvCompteMandService.isBlackListed(demEntity.getTituPmPieceIdentiteCode(), demEntity.getTituPmPieceIdentiteNo());
                demEntity.setWDemNewComptePmBoolBlack(Boolean.FALSE);
            } catch (Exception e) {
                demEntity.setWDemNewComptePmBoolBlack(Boolean.TRUE);
            }
        } else {
            demEntity.setWDemNewComptePmBoolBlack(Boolean.FALSE);
        }

        // Mandataire
        if (demEntity.getMandPpPieceIdentiteNo() != null) {
            try {
                demOuvCompteMandService.isBlackListed(demEntity.getMandPpPieceIdentiteCode(), demEntity.getMandPpPieceIdentiteNo());
                demEntity.setWDemNewComptePpMandBoolBlack(Boolean.FALSE);
            } catch (Exception e) {
                demEntity.setWDemNewComptePpMandBoolBlack(Boolean.TRUE);
            }
        } else {
            demEntity.setWDemNewComptePpMandBoolBlack(Boolean.FALSE);
        }
        boolean isBlacklisted = demEntity.isWDemNewComptePpBoolBlack()
                || demEntity.isWDemNewComptePmBoolBlack()
                || demEntity.isWDemNewComptePpMandBoolBlack();

        if (isBlacklisted) {
            StatutDemandeEntity statutBlacklist = repo.findFirstByStatutDemandeCode("BLACKL");
            if (statutBlacklist != null) {
                demEntity.setStatutDemandeOuvCompte(statutBlacklist);
            } else {
                log.error("Statut BLACKL non trouvé en base");
            }
        } else {
            // Optionnel : définir un statut par défaut si aucun n'est déjà positionné
            if (demEntity.getStatutDemandeOuvCompte() == null) {
                StatutDemandeEntity statutEnCours = repo.findFirstByStatutDemandeCode("EN COURS");
                demEntity.setStatutDemandeOuvCompte(statutEnCours);
            }
        }
        demEntity.setDemOuvCompteMandDocs(docs);
        lentity = demOuvCompteMandService.create(demEntity);

        // this.fileNames = null;
        // this.filesBytes = null;
        // this.fileNamesMandataire = null;
        // this.filesBytesMandataire = null;
        // } catch (Exception e) {
        // return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body(e.getMessage());
        // }
        return ResponseEntity.status(HttpStatus.CREATED).body(lentity);
    }
    
    @Autowired
    private PPService ppService;

    @Autowired
    private PMService pmService;

    @Autowired
    private CompteService compteService;

    @Autowired
    private WalletService walletService;

    @PreAuthorize("hasRole('backoffice')")
    @PutMapping("/{id}")
    public ResponseEntity<Object> update(@PathVariable Long id, @RequestBody DemNewCompteEntity entity)
            throws Exception {
        DemNewCompteEntity lentity;

        List<DemOuvCompteMandDocEntity> docs = entity.getDemOuvCompteMandDocs();
        try {

            if (this.fileNames != null && docs != null) {
                int docsSize = docs.size();

                for (int i = 0; i < docsSize; i++) {
                    DemOuvCompteMandDocEntity doc = docs.get(i);
                    if (this.fileNames != null) {
                        for (int j = 0; j < this.fileNames.size(); j++) {
                            // if (doc.getDemandeOuvDocFileName().equals(this.fileNames.get(j)))
                            // doc.setDemandeOuvDocImageScan(this.filesBytes.get(j));
                        }
                    }
                    doc.setDemNewCompte(entity);                   
                }
            }
            lentity = demOuvCompteMandService.update(id, entity);

            this.fileNames = null;
            this.filesBytes = null;
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body(e.getMessage());
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(lentity);
    }

    @GetMapping("/byNoPieceIdentite/{numPiece}/{codePiece}/{typePersonne}")
    public ResponseEntity<Object> findFirstByNoPieceIdentite(@PathVariable String numPiece,
            @PathVariable String codePiece, @PathVariable String typePersonne) {

        DemNewCompteEntity dem = null;

        try {


            if (typePersonne.endsWith("P")) {
                dem = demandeOuvDocRepo.findFirstByTituPpPieceIdentiteNo(numPiece);
            } else if (typePersonne.endsWith("M")) {
                dem = demandeOuvDocRepo.findFirstByTituPmPieceIdentiteNo(numPiece);
            }

        } catch (Exception e) {

            return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body(e.getMessage());
        }

        return ResponseEntity.status(HttpStatus.OK).body(dem);

    }

    @GetMapping(value = "/contract/{codePiece}/{numPiece}/{rib}", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> getContract(@PathVariable String numPiece,
            @PathVariable String codePiece, @PathVariable String rib) throws IOException, MimException {

        if (rib != null && rib.length() != 20) {
            CompteEntity compte = compteService.findFirstByPersonneP(codePiece, numPiece).getBody();
            // if (compte.getStatutCompte().)
            if (compte != null)
                rib = compte.getCompteRib();
        }

        Path f2 = Path.of("ydocuments", codePiece, numPiece, rib, Constantes.MILLIMES_PDF_NAME);
        // Path f2 = Path.of("ydocuments", "pieceIdentiteCode", "pieceIdentiteNo",
        // "contrat.pdf");

        //

        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(FileUtils.readFileToByteArray(f2.toFile()));
        } catch (IOException e) {
            // TODO Auto-generated catch block

            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body(e.getMessage().getBytes());
        }

    }

    private static final byte[] EMPTY_ARRAY = {};

    @GetMapping(value = "/convention/{tituid}/{typePersonne}/{ppMandid}/{compteid}/{walletid}", produces = MediaType.APPLICATION_PDF_VALUE)
    ResponseEntity<byte[]> genrateConventionDocument(
            @PathVariable Long tituid, @PathVariable String typePersonne, @PathVariable Long ppMandid,
            @PathVariable Long compteid, @PathVariable Long walletid,@RequestParam(required = false) String lang) {

        try {
            WalletEntity wallet = walletService.getOne(walletid);
            CompteEntity compte = compteService.getOne(compteid);
            PPEntity ppTitu = null;
            PPEntity ppMand = null;
            PMEntity pmTitu = null;

            if (typePersonne.endsWith(Constantes.MILLIMES_PERSONNE_PHYSIQUE)) {
                ppTitu = ppService.getOne(tituid);
                if (ppTitu != null && tituid == ppMandid)
                    ppMand = null;
                else
                    ppMand = ppService.getOne(ppMandid);
            } else if (typePersonne.endsWith(Constantes.MILLIMES_PERSONNE_MORALE)) {
                pmTitu = pmService.getOne(tituid);
                ppMand = ppService.getOne(ppMandid);

            }

            if (wallet != null && compte != null) {

                GetDocument getContract = Feign.builder()
                        // .encoder(new FormEncoder())
                        .encoder(new SpringFormEncoder())
                        // .decoder(new JacksonDecoder())
                        // .target(GetContract.class, "http://localhost:3003");
                        .target(GetDocument.class, urlPdfGenerated);

                Map<String, String> queryMap = new HashMap<>();
                String datePattern="dd-MM-yyyy";

                if (lang==null)
                    lang="fr";
                queryMap.put("codeLang", lang);
                switch (lang)
                {
                    case "fr":
                        datePattern="dd-MM-yyyy";
                    break;
                    case "en":
                        datePattern="MM-dd-yyyy";
                    break;

                    case "ar":
                        datePattern="dd-MM-yyyy";
                    break;
                }
                if (ppTitu != null) {
                    queryMap.put("tituPpNom", ppTitu.getPpNom());
                    queryMap.put("tituPpPrenom", ppTitu.getPpPrenom());
                    queryMap.put("tituPpPieceIdentiteNo", ppTitu.getPpNoPieceIdentite());

                    queryMap.put("tituPpPieceIdentiteCode", 
                                Constantes.mapCodePieceId.get(ppTitu.getPieceIdentite().getPieceIdentiteCode())                                
                    );


                    queryMap.put("tituPpGenre", ppTitu.getPpGenre() != null ? "Male" : "Femelle");
                    queryMap.put("tituPpProfessionCode", ppTitu.getProfession().getProfessionDsg());
                    queryMap.put("tituPpAdresse", ppTitu.getPpAdresse());
                    queryMap.put("tituPpTelMobileNo", ppTitu.getPpNoTelMobile());
                    queryMap.put("tituPpEmail", ppTitu.getPpEmail());
                }

                if (ppMand == null) {
                    queryMap.put("tituPpTelMobileNo", wallet.getWalletNoTelGestion());
                    queryMap.put("tituPpEmail", wallet.getWalletEmailGestion());

                } else {
                    queryMap.put("mandPpNom", ppMand.getPpNom());
                    queryMap.put("mandPpPrenom", ppMand.getPpPrenom());
                    queryMap.put("mandPpPieceIdentiteNo", ppMand.getPpNoPieceIdentite());
                    queryMap.put("mandPpPieceIdentiteCode", 
                                Constantes.mapCodePieceId.get(ppMand.getPieceIdentite().getPieceIdentiteCode())                                                                    
                    );

                    queryMap.put("mandPpGenre", ppMand.getPpGenre() != null ? "Male" : "Femelle");
                    queryMap.put("mandPpProfessionCode", ppMand.getProfession().getProfessionDsg());
                    queryMap.put("mandPpAdresse", ppMand.getPpAdresse());
                    queryMap.put("mandPpTelMobileNo", wallet.getWalletNoTelGestion());
                    queryMap.put("mandPpEmail", wallet.getWalletEmailGestion());
                }

                if (pmTitu != null && ppMand != null) {
                    queryMap.put("tituPmRaisonSociale", pmTitu.getPmRaisonSociale());
                    queryMap.put("tituPmActiviteCode", pmTitu.getActivite().getActiviteDsg());
                    queryMap.put("tituPmPieceIdentiteNo", pmTitu.getPmNoPieceIdentite());
                    queryMap.put("tituPmPieceIdentiteCode", 
                    Constantes.mapCodePieceId.get(
                        pmTitu.getPieceIdentite().getPieceIdentiteCode()
                    )                                                                                       
                    );

                    queryMap.put("tituPmNoTel", pmTitu.getPmNoTel());
                    queryMap.put("tituPmEmail", pmTitu.getPmEmail());

                }

                if (compte != null && wallet != null) {
                    queryMap.put("compteIntitule", compte.getCompteIntitule());
                    queryMap.put("niveauCompte", compte.getNiveauCompte().getNiveauCompteDsg());
                    queryMap.put("compteRib", compte.getCompteRib());
                    queryMap.put("walletNo", wallet.getWalletNo());
                    queryMap.put("walletCreationDate",
                            wallet.getWalletCreationDate().format(DateTimeFormatter.ofPattern(datePattern)));
                }
                queryMap.put("dateSignature",
                            LocalDate.now().format(DateTimeFormatter.ofPattern(datePattern)));

log.info("date signature and format are set to " + datePattern +" and "+ LocalDate.now().format(DateTimeFormatter.ofPattern(datePattern) ) );


                JSONObject queryMapserialized = new JSONObject(queryMap);

                FormData data = new FormData();
                data.setData(queryMapserialized.toString().getBytes(StandardCharsets.UTF_8));

                if (ppMand==null)
                    ppMand=ppTitu;
                Path fsignature = Path.of("ydocuments",
                ppMand.getPpNoPieceIdentite(),
                ppMand.getPieceIdentite().getPieceIdentiteCode(),"SIGN");
                FormData formDataSignature = null;


                if (Files.exists(fsignature, LinkOption.NOFOLLOW_LINKS)) {
                  
                    formDataSignature = new FormData(Constantes.MILLIMES_IMAGE_CONTENT_TYPE_PNG,
                            Constantes.MILLIMES_IMAGE_FILE_NAME_SIGN,
                            Files.readAllBytes(fsignature));
                }

                // Response resp = getContract.download2(formDataSignature, data);
                Response resp = getContract.download2(formDataSignature, data);

                // List<File> attachments = new ArrayList<>();

                // Path f = Path.of("ydocuments", "pieceIdentiteCode", "pieceIdentiteNo",
                // "contrat.pdf");
                String tituPieceIdentiteCode = ppTitu != null ? ppTitu.getPieceIdentite().getPieceIdentiteCode()
                        : pmTitu.getPieceIdentite().getPieceIdentiteCode();
                String tituPieceIdentiteNo = ppTitu != null ? ppTitu.getPpNoPieceIdentite()
                        : pmTitu.getPmNoPieceIdentite();

                Path f2 = Path.of("ydocuments",
                        tituPieceIdentiteCode,
                        tituPieceIdentiteNo,
                        // demEntity.getMandPpPieceIdentiteCode(),
                        // demEntity.getMandPpPieceIdentiteNo(),
                        // "rib",
                        compte.getCompteRib(),
                        Constantes.MILLIMES_PDF_NAME);

                // File downloadFile = new File( "fileNamez");
                // FileUtils.copyInputStreamToFile(resp.body().asInputStream(), f.toFile());

                if (Files.exists(f2, LinkOption.NOFOLLOW_LINKS)) {
                    // Files.write(f, resp.getBody().getContent());
                    FileUtils.copyInputStreamToFile(resp.body().asInputStream(), f2.toFile());

                } else {
                    Files.createDirectories(f2.getParent());
                    Files.createFile(f2);
                    // Files.write(f, resp.getBody().getContent());
                    FileUtils.copyInputStreamToFile(resp.body().asInputStream(), f2.toFile());
                }

                return ResponseEntity.status(HttpStatus.CREATED).body(
                        FileUtils.readFileToByteArray(f2.toFile())

                );
            } else {
                return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body(EMPTY_ARRAY);

            }

        } catch (Exception e) {
            // TODO Auto-generated catch block

            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body(e.getMessage().getBytes());
        }

    }

}
