package com.proxy.pay.services.impl;

import java.io.File;
import java.io.FileReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.sql.SQLException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.proxy.pay.config.Constantes;
import com.proxy.pay.exception.MimException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.apache.commons.io.FileUtils;
import org.apache.commons.text.CharacterPredicates;
import org.apache.commons.text.RandomStringGenerator;
import org.keycloak.admin.client.CreatedResponseUtil;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.json.JsonParseException;
import org.springframework.boot.json.JsonParser;
import org.springframework.boot.json.JsonParserFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.*;
import org.springframework.stereotype.Service;

import com.proxy.pay.entities.NationaliteEntity;
import com.proxy.pay.entities.NiveauCompteEntity;
import com.proxy.pay.entities.NotificationEntity;
import com.proxy.pay.entities.PMEntity;
import com.proxy.pay.entities.PPEntity;

import com.opencsv.CSVParser;
import com.opencsv.CSVParserBuilder;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.proxy.pay.entities.BlackListEntity;
import com.proxy.pay.entities.CompteEntity;
import com.proxy.pay.entities.DemNewCompteEntity;
import com.proxy.pay.entities.DemOuvCompteMandDocEntity;
import com.proxy.pay.entities.DeviseEntity;
import com.proxy.pay.entities.DocInEntity;
import com.proxy.pay.entities.DocInYEntity;
import com.proxy.pay.entities.ModeOuvCompteEntity;

import com.proxy.pay.entities.StatutDemandeEntity;

import com.proxy.pay.entities.UniteGestionEntity;
import com.proxy.pay.entities.WalletEntity;
import com.proxy.pay.helpers.Credentials;
import com.proxy.pay.helpers.GetDocument;
import com.proxy.pay.helpers.SendFileToFaceRecog;
import com.proxy.pay.helpers.Tools;
import com.proxy.pay.models.UserDTO;
import com.proxy.pay.repositories.NationaliteRepository;
import com.proxy.pay.repositories.NiveauCompteRepository;
import com.proxy.pay.repositories.PMRepository;
import com.proxy.pay.repositories.PPRepository;
import com.proxy.pay.repositories.BlackListRepository;
import com.proxy.pay.repositories.DemNewCompteNewMandRepository;
import com.proxy.pay.repositories.DeviseRepository;
import com.proxy.pay.repositories.DocInRepository;
import com.proxy.pay.repositories.DocInYRepository;
import com.proxy.pay.repositories.ModeOuvCompteRepository;
import com.proxy.pay.repositories.PieceIdentiteRepository;
import com.proxy.pay.repositories.ProfessionRepository;

import com.proxy.pay.repositories.StatutDemandeRepository;
import com.proxy.pay.repositories.UniteGestionRepository;
import com.proxy.pay.services.CompteService;
import com.proxy.pay.services.DemNewCompteNewMandService;
import com.proxy.pay.services.DocINYService;
import com.proxy.pay.services.KeyCloakService;
import com.proxy.pay.services.NotificationService;
import com.proxy.pay.services.PMService;
import com.proxy.pay.services.PPService;
import com.proxy.pay.services.WalletService;

import feign.Feign;
import feign.Response;
import feign.form.FormData;
import feign.form.FormEncoder;
import feign.form.spring.SpringFormEncoder;
import lombok.extern.slf4j.Slf4j;
import net.minidev.json.JSONObject;

@Slf4j
@Service
public class DemNewCompteNewMandServiceImpl implements DemNewCompteNewMandService {
    @Autowired
    private DemNewCompteNewMandRepository demOuvCompteMandRepository;

    @Autowired
    private PPRepository ppRepository;

    @Autowired
    private PMRepository pmRepository;

    @Autowired
    private ModeOuvCompteRepository modeOuvCompteRepository;
    @Autowired
    private BlackListRepository blackListRepository;

    @Autowired
    private UniteGestionRepository uniteGestionRepository;

    @Autowired
    private NiveauCompteRepository niveauCompteRepository;
    @Autowired
    private StatutDemandeRepository statutDemOuvCompteMandRepository;
    @Autowired
    private PPService ppService;
    @Autowired
    private PMService pmService;
    @Autowired
    private CompteService compteService;
    @Autowired
    private WalletService walletService;

    @Autowired
    private DocInRepository docInRepository;

    @Autowired
    StatutDemandeRepository repo;

    @Autowired
    private DocInYRepository docInYRepository;


    // @Value("${entity.name.partenaire}")
    private String entityName = "DemOuvCompteMand";
    private static final String DATE_FORMAt = "dd/MM/yyyy";

    private CSVReader csvReader;

    // Java code to illustrate reading a
    // all data at once
    public static List<String[]> readAllDataAtOnce(String file) {
        List<String[]> allData = null;
        try {

            CSVParser parser = new CSVParserBuilder().withSeparator(';').build();
            FileReader filereader = new FileReader(file);
            CSVReader csvReader = new CSVReaderBuilder(filereader)
                    .withSkipLines(1)
                    .withCSVParser(parser)
                    .build();
            allData = csvReader.readAll();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return allData;
    }

    @Autowired
    BlackListRepository blackRepo;

    @Autowired
    private DocINYService docInYService;

    @Transactional
    @Override
    public boolean isBlackListed(String codePiece, String numPiece) throws Exception {
        // Query the database for a blacklisted entry matching the identity document type and number
        List<BlackListEntity> blackListed = blackListRepository.findByPieceIdentite_PieceIdentiteCodeAndBlackListPieceIdentiteNo(codePiece, numPiece);

        if (!blackListed.isEmpty()) {
            System.out.println("Black listed Person !!!!");
            throw new Exception("blacklisté!!!!!!!!!!");

        }

        return false;
    }

    @Transactional
    @Override
    public DemNewCompteEntity create(DemNewCompteEntity entity) throws Exception {
        // if (!DemOuvCompteMandRepository.findBy(entity.getCode(),
        // entity.getTypePartenaire()).isEmpty())
        // throw new Exception("The Code " +entity.getCode()+" is already used for "+
        // entityName);

        // DateFormat dateFormat = new SimpleDateFormat(DATE_FORMAt);
        // entity.setDocInDateDelivrance(dateFormat.parse(entity.getDocInDateDelivrance().toString()));
        // System.out.println("DemOuvCompteMand service create called");
        // StatutDemandeEntity st ;
        // st =
        // statutDemOuvCompteMandRepository.findById(entity.getStatutDemande().getStatutDemandeId()).get();
        // st.getDemOuvCompteMands().add(entity);
        // entity.setStatutDemande(st);

        // NiveauCompteEntity niv=
        // entityManager.merge(niveauCompteRepository.getById(entity.getNiveauCompte().getNiveauCompteId()));
        // entity.setNiveauCompte( niv) ;
        log.info("Creating new compte");

        return demOuvCompteMandRepository.save(entity);
    }
    // @PersistenceContext
    // private EntityManager entityManager;

    @Override
    public DemNewCompteEntity update(Long id, DemNewCompteEntity entity) throws Exception {
        if (!demOuvCompteMandRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        // if
        // ((!DemOuvCompteMandRepository.findById(id).get().getIdDemOuvCompteMand().equals(entity.getCode()))
        // &&
        // !DemOuvCompteMandRepository.findById(entity.getIdDemOuvCompteMand(),
        // entity.getTypePartenaire()).isEmpty() )
        // throw new Exception("The Code " +entity.getIdDemOuvCompteMand()+" is already
        // used for "+ entityName);

        entity.setDemOuvCompteMandId(id);
        return demOuvCompteMandRepository.save(entity);
    }

    @Override
    public boolean delete(Long id) throws Exception {
        try {
        if (!demOuvCompteMandRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        demOuvCompteMandRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public DemNewCompteEntity getOne(Long id) throws Exception {
        if (!demOuvCompteMandRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return demOuvCompteMandRepository.findById(id).get();
    }

    @Override
    public List<DemNewCompteEntity> getAll() {

        List<DemNewCompteEntity> listDemOuvCompteMand = new ArrayList<DemNewCompteEntity>();
        demOuvCompteMandRepository.findAll().forEach(listDemOuvCompteMand::add);
        return listDemOuvCompteMand;
    }

    // @Override
    // public List<DemOuvCompteMandEntity> findByNomDemOuvCompteMand(String nom) {
    // return DemOuvCompteMandRepository.findByNom(nom);
    // }

    @Override
    public Page<DemNewCompteEntity> getAll(Pageable pageable) {
        Page<DemNewCompteEntity> DemOuvCompteMandpage = demOuvCompteMandRepository.findAll(pageable);
        return new PageImpl<>(DemOuvCompteMandpage.getContent(), pageable, DemOuvCompteMandpage.getTotalElements());

    }

    @Override
    public boolean deleteIDS(Long[] ids) throws Exception {

        // demOuvCompteMandRepository.deleteDemOuvCompteMandByIds(Arrays.asList(ids));
        return true;
    }

    // docp.modeOuvCompte
    // docp.niveauCompte
    // docp.personnep
    // docp.statutDemOuvCompteMand
    // docp.uniteGestion

    @Transactional(rollbackFor = SQLException.class)
    @Override
    public DemNewCompteEntity addFereignKDemOuvCompteMand(
            Long modeOuvCompteId,
            Long niveauCompteId,
            String typeP,
            Long statutDemOuvCompteMandId,
            Long uniteGestionId,
            Long demOuvCompteMandId) throws Exception {

        ModeOuvCompteEntity modeOuvCompte = null;
        UniteGestionEntity uniteGestion = null;
        PPEntity personnep = null;
        PMEntity personnem = null;
        NiveauCompteEntity nivCompte = null;
        StatutDemandeEntity statutDemOuvCompteMand = null;
        DemNewCompteEntity demOuvCompteMand = null;

        try {
            if (!modeOuvCompteRepository.findById(modeOuvCompteId).isPresent())
                throw new Exception("Unable to find  modeOuvCompte with id " + modeOuvCompteId);

            if (!uniteGestionRepository.findById(uniteGestionId).isPresent())
                throw new Exception("Unable to find  uniteGestion with id " + uniteGestionId);

            if (!niveauCompteRepository.findById(niveauCompteId).isPresent())
                throw new Exception("Unable to find  niveauCompte with id " + niveauCompteId);

            if (!statutDemOuvCompteMandRepository.findById(statutDemOuvCompteMandId).isPresent())
                throw new Exception("Unable to find statutDemOuvCompteMand with id " + statutDemOuvCompteMandId);

            modeOuvCompte = modeOuvCompteRepository.getById(modeOuvCompteId);
            uniteGestion = uniteGestionRepository.getById(uniteGestionId);
            nivCompte = niveauCompteRepository.getById(niveauCompteId);
            statutDemOuvCompteMand = statutDemOuvCompteMandRepository.getById(statutDemOuvCompteMandId);
            demOuvCompteMand = demOuvCompteMandRepository.getById(demOuvCompteMandId);

            // ← ADDED: check blacklist flags
            boolean isBlacklisted = demOuvCompteMand.isWDemNewComptePpBoolBlack()
                    || demOuvCompteMand.isWDemNewComptePmBoolBlack()
                    || demOuvCompteMand.isWDemNewComptePpMandBoolBlack();

            demOuvCompteMand.setModeOuvCompte(modeOuvCompte);
            demOuvCompteMand.setUniteGestion(uniteGestion);
            demOuvCompteMand.setNiveauCompte(nivCompte);

            // ← MODIFIED: only update status if NOT blacklisted
            if (!isBlacklisted) {
                demOuvCompteMand.setStatutDemandeOuvCompte(statutDemOuvCompteMand);
            }

        } catch (SQLException sqlException) {
            // logging
        }

        return demOuvCompteMand;
    }


  
    @Transactional(rollbackFor = SQLException.class)
    @Override
    public DemNewCompteEntity updateStatutDemOuvCompteMand(

            Long statutDemOuvCompteMandId,
            Long demOuvCompteMandId) throws Exception {
        StatutDemandeEntity statutDemOuvCompteMand = null;

        DemNewCompteEntity demOuvCompteMand = null;

        try {

            if (!statutDemOuvCompteMandRepository.findById(statutDemOuvCompteMandId).isPresent())
                throw new Exception("Unable to find statutDemOuvCompteMand with id " + statutDemOuvCompteMandId);

            statutDemOuvCompteMand = statutDemOuvCompteMandRepository.getById(statutDemOuvCompteMandId);
            demOuvCompteMand = demOuvCompteMandRepository.getById(demOuvCompteMandId);

            demOuvCompteMand.setStatutDemandeOuvCompte(statutDemOuvCompteMand);

        } catch (SQLException sqlException) {
            System.out.println(sqlException.getMessage());
        }

        return demOuvCompteMand;

    }




    public void traiterDemNewCompteNewMand(DemNewCompteEntity demEntity){


        NotificationEntity notif = NotificationEntity.builder().subject("Compte Millime")
        .message("Votre Demande à été déposée")
        .methode("EMAIL")
        .destinataire(demEntity.getWalletEmailGestion()).build();
NotificationEntity notiftitu = null;

boolean succesCreationWallet = false;
byte[] fileByteSignature;
FormData formDataSignature = null;
PPEntity ppTitu = null;
PPEntity ppMand = null;
PMEntity pmTitu = null;
WalletEntity wallet = null;
CompteEntity compte = null;

String modeOuvCode =demEntity.getModeOuvCompte().getModeOuvCompteCode();

if (modeOuvCode !=null ) // && demEntity.getModeOuvCompte().getModeOuvCompteCode().equals("MOBILE"))
    try {
        SendFileToFaceRecog photoSender = Feign.builder()
                .encoder(new FormEncoder())
                .target(SendFileToFaceRecog.class, "http://localhost:3002");

        FormData formDataTitu1 = null;
        FormData formDataTitu2 = null;
        byte[] fileBytesTitu1;
        byte[] fileBytesTitu2;
        String tituPpPieceIdentiteNo = null, mandPpPieceIdentiteNo = null, tituPmPieceIdentiteNo = null;

        FormData formDataMand1 = null;
        FormData formDataMand2 = null;
        byte[] fileBytesMand1;
        byte[] fileBytesMand2;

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
            if (d.getDocInx().getDocInCode().equals("CINR") && mandPpPieceIdentiteNo != null) {
                Path f1 = Path.of(d.getDocInImageScanPath());
                if (Files.exists(f1, LinkOption.NOFOLLOW_LINKS)) {
                    fileBytesMand1 = Files.readAllBytes(f1);
                    formDataMand1 = new FormData("image/png", "cinr.jpg", fileBytesMand1);
                }
            }
            if (d.getDocInx().getDocInCode().equals("CINR") && tituPpPieceIdentiteNo != null) {

                Path f1 = Path.of(d.getDocInImageScanPath());
                if (Files.exists(f1, LinkOption.NOFOLLOW_LINKS)) {
                    fileBytesTitu1 = Files.readAllBytes(f1);
                    formDataTitu1 = new FormData("image/png", "cinr.jpg", fileBytesTitu1);
                }

            }

            if (d.getDocInx().getDocInCode().equals("SELFIE") && mandPpPieceIdentiteNo != null) {

                Path f2 = Path.of(d.getDocInImageScanPath());
                if (Files.exists(f2, LinkOption.NOFOLLOW_LINKS)) {
                    fileBytesMand2 = Files.readAllBytes(f2);
                    formDataMand2 = new FormData("image/png", "selfie.jpg", fileBytesMand2);
                }
            }

            if (d.getDocInx().getDocInCode().equals("SELFIE") && tituPpPieceIdentiteNo != null) {

                Path f2 = Path.of(d.getDocInImageScanPath());
                if (Files.exists(f2, LinkOption.NOFOLLOW_LINKS)) {
                    fileBytesTitu2 = Files.readAllBytes(f2);
                    formDataTitu2 = new FormData("image/png", "selfie.jpg", fileBytesTitu2);
                }

            }
            if (d.getDocInx().getDocInCode().equals("SIGN")) {// && tituPpPieceIdentiteNo != null) {
                // if (d.getDocInx().getDocInCode().equals("CINR") && tituPpPieceIdentiteNo !=
                // null) {
                Path sig = Path.of(d.getDocInImageScanPath());
                if (Files.exists(sig, LinkOption.NOFOLLOW_LINKS)) {
                    fileByteSignature = Files.readAllBytes(sig);
                    formDataSignature = new FormData("image/png", "signature.png", fileByteSignature);
                }

            }

            tituPpPieceIdentiteNo = null;
            mandPpPieceIdentiteNo = null;
            tituPmPieceIdentiteNo = null;
        }

        double distanceTitu = -1;
        double distanceMand = -1;
        if (formDataTitu1 != null && formDataTitu2 != null) {
            String str;
            str = photoSender.sendPhoto(formDataTitu1, formDataTitu2);

            // str = "{'distance':0.6}";
           // System.out.println(str);
            JsonParser parser = JsonParserFactory.getJsonParser();
            Map<String, Object> response = null;
            try {
                response = parser.parseMap(str);
            } catch (JsonParseException e) {

                response = null;
            }
            try {
                if (response != null) {
                    distanceTitu = Double.parseDouble(response.get("distance").toString());
                    // distanceTitu = 0.6;

                }
                if (distanceTitu < 0.5) {

                   // notif.setMessage("Erreur lors du traitement des documents du Titulaire ");
                    notif.setMessage("Demande à l’étude en back office, son sort vous sera notifié très prochainement");



                }
            } catch (NumberFormatException ex) {
                // notif.setMessage("Erreur lors du traitement des documents du Titulaire ");
                notif.setMessage("Demande à l’étude en back office, son sort vous sera notifié très prochainement");
            }

        } else if (formDataTitu2 == null) {
            distanceTitu = 1;
        }

        if (formDataMand1 != null && formDataMand2 != null) {
            String str;
            str = photoSender.sendPhoto(formDataMand1, formDataMand2);
            System.out.println(str);
            JsonParser parser = JsonParserFactory.getJsonParser();
            Map<String, Object> response = null;

            try {
                response = parser.parseMap(str);
            } catch (JsonParseException e) {

                response = null;
            }

            try {
                if (response != null) {
                    distanceMand = Double.parseDouble(response.get("distance").toString());

                }
                if (distanceMand < 0.5) {

                    notif.setMessage("Erreur lors du traitement des documents du Mandataire ");
                    // distanceMand=0.0;
                }

            } catch (NumberFormatException ex) {
                notif.setMessage("Erreur lors du traitement des documents du Mandataire ");
            }

        }

        /////////////// 1111111111111111111///////////
        if (distanceMand == -1 && distanceTitu >= 0.5) {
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
            compte = CompteEntity.builder()
                    .compteRib(compteService
                            .genererRib(
                                    demEntity.getNiveauCompte().getNiveauCompteCode().equals("N1") ? "1" : "2"))
                    .compteIntitule(demEntity.getTituPpNom() + " " + demEntity.getTituPpPrenom())
                    .compteOuvDate(LocalDate.now())
                   // .compteSolde(0F)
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



// Get the client number used for RIB (same as wallet client number)
            String numClientCommunWalletRib = compteService.getNumClientCommunWalletRib();

// Generate dynamic wallet number
            String walletNo = compteService.genererWalletNo(demEntity, numClientCommunWalletRib);

            wallet = WalletEntity.builder()
                    .walletCreationDate(LocalDate.now())
                    .walletNo(walletNo)
                    .walletNoTelGestion(demEntity.getWalletNoTelGestion())
                    .walletEmailGestion(demEntity.getWalletEmailGestion())
                    .walletGesNoTelSecours(demEntity.getDemNewCompteGesSecours())
                    .walletEmailSecours(demEntity.getDemNewCompteEmailSecours())
                    .build();

            walletService.create(wallet);
            wallet = walletService.addFereignKWallet(compte.getCompteId(), wallet.getWalletId());

            notif.setMessage("Votre wallet millime a été créé\n ");
            succesCreationWallet = true;

            ///////////////// 2222222222222222222///////////////////////////////////////
        } else if (distanceMand >= 0.5 && distanceTitu >= 0.5 /////////////////
                && demEntity.getTituPpPieceIdentiteNo() != null) {
            //begin commented 10 nov 2022--> mand delgation need human verif

            // ppTitu = PPEntity.builder().ppNoPieceIdentite(demEntity.getTituPpPieceIdentiteNo())
            //         .ppDateDelivPieceIdentite(LocalDate.now().minusYears(5L))
            //         .ppLieuDelivPieceIdentite("Tunis")
            //         .ppAutoritePieceIdentite("Tunis")
            //         .ppNom(demEntity.getTituPpNom())
            //         .ppPrenom(demEntity.getTituPpPrenom())
            //         .ppGenre('M')
            //         .ppDateNaissance(demEntity.getTituPpNaissanceDate()) // LocalDate.now().minusYears(20L))
            //         .ppLieuNaissance("Tunis")
            //         .ppAdresse("Tunis")
            //         .ppNoTelMobile(demEntity.getTituPpTelMobileNo())
            //         .ppEmail(demEntity.getTituPpEmail())

            //         .build();
            // var personnepTitu = ppService.create(ppTitu);

            // if (personnepTitu.getPieceIdentite() == null)
            //     ppTitu = ppService.addFereignKPP(54L, 1L, 1L, personnepTitu.getPpId());
            // else
            //     ppTitu = personnepTitu;

            // ppMand = PPEntity.builder().ppNoPieceIdentite(demEntity.getMandPpPieceIdentiteNo())
            //         .ppDateDelivPieceIdentite(LocalDate.now().minusYears(5L))
            //         .ppLieuDelivPieceIdentite("Tunis")
            //         .ppAutoritePieceIdentite("Tunis")
            //         .ppNom(demEntity.getMandPpNom())
            //         .ppPrenom(demEntity.getMandPpPrenom())
            //         .ppGenre('M')
            //         .ppDateNaissance(demEntity.getMandPpNaissanceDate()) // LocalDate.now().minusYears(20L))
            //         .ppLieuNaissance("Tunis")
            //         .ppAdresse("Tunis")
            //         .ppNoTelMobile(demEntity.getMandPpTelMobileNo())
            //         .build();

            // var personnepMand = ppService.create(ppMand);
            // if (personnepMand.getPieceIdentite() == null)
            //     ppMand = ppService.addFereignKPP(54L, 1L, 1L, personnepMand.getPpId());
            // else
            //     ppMand = personnepMand;

            // // creer compte
            // compte = CompteEntity.builder()
            //         .compteRib(compteService
            //                 .genererRib(
            //                         demEntity.getNiveauCompte().getNiveauCompteCode().equals("N1") ? "1" : "2"))
            //         .compteIntitule(demEntity.getTituPpNom() + " " + demEntity.getTituPpPrenom())
            //         .compteOuvDate(LocalDate.now())
            //         .compteSolde(0L)
            //         .build();

            // var cp = compteService.create(compte);
            // compteService.addFereignKCompte(1L, 1L, 1L,
            //         personnepTitu.getPpId(), "P", 3L,
            //         personnepMand.getPpId(), cp.getCompteId());

            // ////////////////////////////

            // wallet = WalletEntity.builder() // .compte(compte)
            //         .walletCreationDate(LocalDate.now())
            //         .walletNo(compteService.genererWalletNo())
            //         .walletNoTelGestion(demEntity.getWalletNoTelGestion())
            //         .walletEmailGestion(demEntity.getWalletEmailGestion())
            //         .walletGesNoTelSecours(demEntity.getDemNewCompteNewMandGesSecours())
            //         .walletEmailSecours(demEntity.getDemNewCompteNewMandEmailSecours())
            //         .build();

            // walletService.create(wallet);
            // walletService.addFereignKWallet(compte.getCompteId(), wallet.getWalletId());
            // notif.setMessage("Votre wallet millime a été créé\n ");

            // succesCreationWallet = true;
            // end commented 10 nov 2022--> mand delgation need human verif
            //////////////// 333333333333333333333333333333333333/////////////////////
        } else if (distanceMand >= 0.5 && demEntity.getTituPmPieceIdentiteNo() != null) {
            //begin commented 10 nov 2022--> mand delgation need human verif
            // pmTitu = PMEntity.builder().pmNoPieceIdentite(demEntity.getTituPmPieceIdentiteNo())
            //         .pmDateDelivPieceIdentite(LocalDate.now().minusYears(5L))
            //         .pmLieuDelivPieceIdentite("Tunis")
            //         .pmAutoritePieceIdentite("Tunis")
            //         .pmRaisonSociale(demEntity.getTituPmRaisonSociale())

            //         .pmDateCreation(demEntity.getTituPmCreationDate()) // LocalDate.now().minusYears(20L))
            //         .pmLieuCreation("Tunis")
            //         .pmAdresse("Tunis")
            //         .pmNoTel(demEntity.getTituPmTelNo())
            //         .pmEmail(demEntity.getTituPmEmail())
            //         .build();
            // var personnemTitu = pmService.create(pmTitu);
            // pmService.addFereignKPM(54L, 1L, 3L, 1L, 1L, pmTitu.getPmId());
            // ppMand = PPEntity.builder().ppNoPieceIdentite(demEntity.getMandPpPieceIdentiteNo())
            //         .ppDateDelivPieceIdentite(LocalDate.now().minusYears(5L))
            //         .ppLieuDelivPieceIdentite("Tunis")
            //         .ppAutoritePieceIdentite("Tunis")
            //         .ppNom(demEntity.getMandPpNom())
            //         .ppPrenom(demEntity.getMandPpPrenom())
            //         .ppGenre('M')
            //         .ppDateNaissance(demEntity.getMandPpNaissanceDate()) // LocalDate.now().minusYears(20L))
            //         .ppLieuNaissance("Tunis")
            //         .ppAdresse("Tunis")
            //         .ppNoTelMobile(demEntity.getMandPpTelMobileNo())
            //         .build();
            // var personnepMand = ppService.create(ppMand);
            // if (personnepMand.getPieceIdentite() == null)
            //     ppMand = ppService.addFereignKPP(54L, 1L, 1L, personnepMand.getPpId());
            // else
            //     ppMand = personnepMand;
            // // creer compte
            // compte = CompteEntity.builder()
            //         .compteRib(compteService
            //         .genererRib( demEntity.getNiveauCompte().getNiveauCompteCode().equals("N1") ? "1" : "2"))
            //         .compteIntitule(demEntity.getTituPmRaisonSociale())
            //         .compteOuvDate(LocalDate.now())
            //         .compteSolde(0L)
            //         .build();
            // var cp = compteService.create(compte);
            // compteService.addFereignKCompte(1L, 1L, 1L,
            //         personnemTitu.getPmId(), "M", 3L,
            //         personnepMand.getPpId(), cp.getCompteId());
            // ////////////////////////////
            // wallet = WalletEntity.builder() // .compte(compte)
            //         .walletCreationDate(LocalDate.now())
            //         .walletNo(compteService.genererWalletNo())
            //         .walletNoTelGestion(demEntity.getWalletNoTelGestion())
            //         .walletEmailGestion(demEntity.getWalletEmailGestion())
            //         .walletGesNoTelSecours(demEntity.getDemNewCompteNewMandGesSecours())
            //         .walletEmailSecours(demEntity.getDemNewCompteNewMandEmailSecours())
            //         .build();

            // walletService.create(wallet);
            // walletService.addFereignKWallet(compte.getCompteId(), wallet.getWalletId());
            // notif.setMessage("Votre wallet millime a été créé\n ");
            // succesCreationWallet = true;
    //end commented 10 nov 2022--> mand delgation need human verif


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

        int offset = 0;
        if (fileNames != null)
            fileNames.size();

        if(succesCreationWallet)
        for (int j = 0; j < docs.size(); j++) {
            try {
                demOuvCompteMandDoc = docs.get(j);
                filename = (demOuvCompteMandDoc.getDocInMandPpPieceIdentiteNo() == null) ? fileNames.get(j)
                        : fileNamesMandataire.get(j - offset);

                dociny = DocInYEntity.builder()
                        .docInImageScanPath(demOuvCompteMandDoc.getDocInImageScanPath())
                        .docInDateEffet(LocalDate.now().minusYears(5L))
                        .savedFileName(filename)
                        .build();

                docInYRepository.save(dociny);
                docInYService.addFereignKDocInY(demOuvCompteMandDoc.getDocInx().getDocInId(),
                        (demOuvCompteMandDoc.getDocInTituPpPieceIdentiteNo() != null
                                || demOuvCompteMandDoc.getDocInTituPmPieceIdentiteNo() != null) ? tituId : -1L,
                        (demOuvCompteMandDoc.getDocInTituPmPieceIdentiteNo() != null) ? "M" : "P", // typepersonne
                        (demOuvCompteMandDoc.getDocInMandPpPieceIdentiteNo() != null) ? ppMandId : -1L,
                        compte.getCompteId(),
                        dociny.getDocInId());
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

            statut = repo.findFirstByStatutDemandeCode("DEPOSEE");
            // saveDocs(demEntity);



        // else {

        //     statut = repo.findFirstByStatutDemandeCode("REFUSEE");

        // }

        // demEntity.setStatutDemande(statut);

        try {
            System.out.println("Updating demOuvCompte status  ");
            demEntity = this.updateStatutDemOuvCompteMand(
                    statut.getStatutDemandeId(),
                    demEntity.getDemOuvCompteMandId());

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    } catch (Exception e) {
        // System.out.println(e.getMessage());
        notif.setMessage("Erreur lors du traitement automatique de la demande " + e.getMessage());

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
                .target(GetDocument.class, "http://localhost:3003");

        Map<String, String> queryMap = new HashMap<>();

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
                    "contrat.pdf");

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

            // javax.ws.rs.core.Response response=addUser(userDTOmand);
            // CreatedResponseUtil.getCreatedId(response);
            // response.getEntity();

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

            String motDePasseMand = Tools.generatePassword();

            CredentialRepresentation credentialMand = Credentials
                    .createPasswordCredentials(motDePasseMand);


            UserRepresentation userMand = new UserRepresentation(), userTitu = new UserRepresentation();

            userMand.setUsername(userDTOmand.getUserName());
            userMand.setFirstName(userDTOmand.getFirstname());
            userMand.setLastName(userDTOmand.getLastName());
            userMand.setEmail(userDTOmand.getEmailId());
            userMand.setCredentials(Collections.singletonList(credentialMand));
            userMand.setEnabled(true);
            createUser(userMand, Optional.empty());

            notif.setMessage(notif.getMessage() + "\n" +
                    "Pour se connecter utiliser votre numéro de téléphone et le mot de passe: "
                    + motDePasseMand + "\n" + " http://localhost:8080/realms/millime/account");

        }

        this.fileNames = null;

        this.fileNamesMandataire = null;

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
    //notificationService.process(notif);
    notificationService.processTask(notif);

    // if (notiftitu        A           a   QA  Q   <       A   Q    != null)
    //     notificationService.process(notiftitu);

} catch (Exception e) {
    System.out.println("Erreur au cours de traitement de la demande");
    this.fileNames = null;

    this.fileNamesMandataire = null;

    //throw e;

}

 }




 public String createUser(UserRepresentation user, Optional<String> groupId) {

    // RealmResource realmResource = keycloakServiceClient.realm(realm);
    UsersResource usersRessource = keyCloakService.getInstance(); // realmResource.users();
    String userId = null;
    // usersRessource.search(@QueryParam("email")"noreply@example.com");
    // List<UserRepresentation> search(@QueryParam("username") String username,
    // @QueryParam("exact") Boolean exact);
    try (javax.ws.rs.core.Response response = usersRessource.create(user);) {
        

        // 409 => conflict user already exists / mail already exists ...
        if (response.getStatus() == 409) {
            // treatKeycloakError(response);
            log.info("Create keycloak user failure ");
            return null;
        } else if (response.getStatus() != 201) {
            throw new RuntimeException(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase() + ": keycloak status is "
                    + response.getStatus());

        }

        userId = CreatedResponseUtil.getCreatedId(response);

        UserResource userResource = usersRessource.get(userId);
        if (groupId.isPresent())
            userResource.joinGroup(groupId.get());
        log.info("Created userId {} and affected to group {} ", userId, groupId);
     //   userResource.executeActionsEmail(Arrays.asList("UPDATE_PASSWORD"), passwordResetLifeSpanSeconds);

        return userId;

    } catch (Exception e) {
        log.info("Create keycloak user failed: " + user != null ? user.getUsername() : "empty user");

        if (userId != null)
            return userId;
        else
            return "";

    }
}


@Value("${passwordResetLifeSpanSeconds}")
private int passwordResetLifeSpanSeconds;


 @Autowired
 private NotificationService notificationService;

 @Autowired
 KeyCloakService keyCloakService;


 private List<String> fileNames;
 private List<String> fileNamesMandataire;
}
