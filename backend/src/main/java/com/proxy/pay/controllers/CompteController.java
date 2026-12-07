package com.proxy.pay.controllers;

import com.proxy.pay.entities.*;
import org.apache.commons.io.FileUtils;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.UserRepresentation;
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

import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import jakarta.servlet.http.HttpServletRequest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.proxy.pay.config.Constantes;
import com.proxy.pay.config.ExceptionConstantes;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.helpers.AESEncryptionUtility;

import com.proxy.pay.helpers.Mim;
import com.proxy.pay.helpers.Tools;
import com.proxy.pay.models.CompteModel;
import com.proxy.pay.models.CompteExtendedModel;
import com.proxy.pay.models.Transaction2Model;
import com.proxy.pay.repositories.AgenceRepository;
import com.proxy.pay.repositories.CompteRepository;
import com.proxy.pay.repositories.DemCloCompteRepository;
import com.proxy.pay.repositories.DemNewMandRepository;
import com.proxy.pay.repositories.DocInYRepository;
import com.proxy.pay.repositories.InsFinRepository;
import com.proxy.pay.repositories.WalletRepository;
import com.proxy.pay.services.CompteService;
import com.proxy.pay.services.KeyCloakService;
import com.proxy.pay.services.PMService;
import com.proxy.pay.services.PPService;
import com.proxy.pay.services.TransactionService;
import com.proxy.pay.services.WalletService;

import lombok.extern.slf4j.Slf4j;
import net.minidev.json.JSONArray;

import org.springframework.http.*;
import org.springframework.http.MediaType;
import feign.Response;

@Slf4j
@RestController
@CrossOrigin
@RequestMapping(value = "/compte", produces = MediaType.APPLICATION_JSON_VALUE)
public class CompteController extends BaseController<CompteEntity, CompteModel, Long> {
    @Autowired
    private CompteService compteService;

    @Autowired
    private WalletService walletService;

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private PPService ppService;

    @Autowired
    private PMService pmService;

    @Autowired
    private InsFinRepository insFinRepository;

    @Autowired
    private AgenceRepository agenceRepository;

    @Autowired
    private WalletRepository walletRepository;

    @GetMapping("/name/{name}")
    public ResponseEntity<List<CompteEntity>> getOne(@PathVariable String name) {
        List<CompteEntity> pp = compteService.getAll();
        pp = new ArrayList<CompteEntity>();
        // pp.add(PPEntity.builder().build()) ;
        return ResponseEntity.status(HttpStatus.OK).body(pp);
    }

    // compte /1 /1 /1 /4 /P /4 /1 /cp/4
//    @PutMapping("/{statutCompteId}/{deviseId}/{niveauCompteId}/{personneId}/{typePersonne}/{modeOuvCompte}/{personneIdMand}/cp/{compteId}")
//    public ResponseEntity<Object> addFereignKCompte(@PathVariable Long statutCompteId,
//            @PathVariable Long deviseId,
//            @PathVariable Long niveauCompteId,
//            @PathVariable Long personneId,
//            @PathVariable String typePersonne,
//            @PathVariable Long modeOuvCompte,
//            // @PathVariable Long modeCloCompteId,
//            @PathVariable Long personneIdMand,
//            @PathVariable Long compteId) {
//        CompteEntity entity;
//        try {
//            entity = compteService.addFereignKCompte(statutCompteId, deviseId, niveauCompteId, personneId, typePersonne,
//                    modeOuvCompte, personneIdMand, compteId);
//        } catch (Exception e) {
//
//            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
//        }
//        return ResponseEntity.status(HttpStatus.OK).body(entity);
//    }
    @PutMapping("/{statutCompteId}/{deviseId}/{niveauCompteId}/{personneId}/{typePersonne}/{modeOuvCompte}/{personneIdMand}/cp/{compteId}/{walletNoTelGestion}/{walletEmailGestion}/{walletNoTelSecours}/{walletEmailSecours}")
    public ResponseEntity<Object> addFereignKCompte(
            @PathVariable Long statutCompteId,
            @PathVariable Long deviseId,
            @PathVariable Long niveauCompteId,
            @PathVariable Long personneId,
            @PathVariable String typePersonne,
            @PathVariable Long modeOuvCompte,
            @PathVariable Long personneIdMand,
            @PathVariable Long compteId,
            @PathVariable String walletNoTelGestion,
            @PathVariable String walletEmailGestion,
            @PathVariable String walletNoTelSecours,
            @PathVariable String walletEmailSecours,
        @RequestBody(required = false) DemNewCompteEntity demande){
        try {
            CompteEntity entity = compteService.addFereignKCompte(
                    statutCompteId, deviseId, niveauCompteId,
                    personneId, typePersonne, modeOuvCompte,
                    personneIdMand, compteId, demande, // no demande
                    walletNoTelGestion, walletEmailGestion,
                    walletNoTelSecours, walletEmailSecours
            );
            return ResponseEntity.status(HttpStatus.OK).body(entity);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping("/pm/{codePieceidentite}/{numPiece}")
    public ResponseEntity<CompteEntity> findFirstByPersonneM(@PathVariable String codePieceidentite,
            @PathVariable String numPiece) throws MimException {
        CompteEntity compte = compteService.findFirstByPersonneM(codePieceidentite, numPiece).getBody();
        // pp=new ArrayList<CompteEntity>();
        // pp.add(PPEntity.builder().build()) ;
        // return ResponseEntity.status(HttpStatus.OK).body(pp);

        return ResponseEntity.status(HttpStatus.OK).body(compte);
    }

    @GetMapping("/pmx/{codePieceidentite}/{numPiece}")
    public ResponseEntity<CompteExtended> findFirstByPersonneMEx(@PathVariable String codePieceidentite,
            @PathVariable String numPiece) throws MimException {
        CompteEntity cp = compteService.findFirstByPersonneM(codePieceidentite, numPiece).getBody();
        WalletEntity wallet = walletRepository.findFirstByCompte(cp);

        CompteExtended cpResponse = null;
        if (cp != null) {

            List<DocInYEntity> docs = docinyRepo.findByComptey(cp);
            Optional<DocInYEntity> opdociny = docs.stream()
                    .filter(d -> Objects.nonNull(d.getPersonnepMand())).findFirst();

            Optional<DocInYEntity> opdociny2 = docs.stream().filter(d -> Objects.nonNull(d.getPersonnepTitu()))
                    .findFirst();

            Optional<DocInYEntity> opdociny3 = docs.stream().filter(d -> Objects.nonNull(d.getPersonnemTitu()))
                    .findFirst();

            DocInYEntity dociny, dociny2, dociny3;
            PPEntity ppMand = null, ppTitu = null;
            PMEntity pmTitu = null;

            if (opdociny.isPresent()) {
                dociny = opdociny.get();
                ppMand = dociny.getPersonnepMand();
            }
            if (opdociny2.isPresent()) {
                dociny2 = opdociny2.get();
                ppTitu = dociny2.getPersonnepTitu();
            }
            if (opdociny3.isPresent()) {
                dociny3 = opdociny3.get();
                pmTitu = dociny3.getPersonnemTitu();
            }

            if (ppMand == null && ppTitu != null)
                ppMand = ppTitu;

            cpResponse = CompteExtended.builder()
                    .personnePTitu(ppTitu)
                    .personneMTitu(pmTitu)
                    .personnePMand(ppMand)
                    .niveauCompte(cp.getNiveauCompte())
                    .compteRib(cp.getCompteRib())
                    .modeOuvCompte(cp.getModeOuvCompte())
                    .compteOuvDate(cp.getCompteOuvDate())
                    .compteIntitule(cp.getCompteIntitule())
                    .compteOuvInfo(cp.getCompteOuvInfo())
                    .statutCompte(cp.getStatutCompte())
                    .devise(cp.getDevise())
                    .compteId(cp.getCompteId())
                    .wallet(wallet)
                    .compteSolde(compteService.getSoldeByIndicateur(cp).floatValue())
                    .build();
        }
        return ResponseEntity.status(HttpStatus.OK).body(cpResponse);
    }

    @GetMapping("/pp/{codePieceidentite}/{numPiece}")
    public ResponseEntity<CompteEntity> findFirstByPersonneP(@PathVariable String codePieceidentite,
            @PathVariable String numPiece) throws MimException {
        CompteEntity compte = compteService.findFirstByPersonneP(codePieceidentite, numPiece).getBody();

        return ResponseEntity.status(HttpStatus.OK).body(compte);
    }

    @GetMapping("/ppx/{codePieceidentite}/{numPiece}")
    public ResponseEntity<CompteExtended> findFirstByPersonnePEx(@PathVariable String codePieceidentite,
            @PathVariable String numPiece) throws MimException {

        CompteEntity cp = compteService.findFirstByPersonneP(codePieceidentite, numPiece).getBody();
        CompteExtended cpResponse = null;
        if (cp != null) {
            List<DocInYEntity> docs = docinyRepo.findByComptey(cp);
            WalletEntity wallet = walletRepository.findFirstByCompte(cp);

            Optional<DocInYEntity> opdociny = docs.stream()
                    .filter(d -> Objects.nonNull(d.getPersonnepMand())).findFirst();

            Optional<DocInYEntity> opdociny2 = docs.stream().filter(d -> Objects.nonNull(d.getPersonnepTitu()))
                    .findFirst();

            Optional<DocInYEntity> opdociny3 = docs.stream().filter(d -> Objects.nonNull(d.getPersonnemTitu()))
                    .findFirst();

            DocInYEntity dociny, dociny2, dociny3;
            PPEntity ppMand = null, ppTitu = null;
            PMEntity pmTitu = null;

            if (opdociny.isPresent()) {
                dociny = opdociny.get();
                ppMand = dociny.getPersonnepMand();
            }
            if (opdociny2.isPresent()) {
                dociny2 = opdociny2.get();
                ppTitu = dociny2.getPersonnepTitu();
            }
            if (opdociny3.isPresent()) {
                dociny3 = opdociny3.get();
                pmTitu = dociny3.getPersonnemTitu();
            }

            if (ppMand == null && ppTitu != null)
                ppMand = ppTitu;

            cpResponse = CompteExtended.builder()
                    .personnePTitu(ppTitu)
                    .personneMTitu(pmTitu)
                    .personnePMand(ppMand)
                    .niveauCompte(cp.getNiveauCompte())
                    .compteRib(cp.getCompteRib())
                    .modeOuvCompte(cp.getModeOuvCompte())
                    .compteOuvDate(cp.getCompteOuvDate())
                    .compteIntitule(cp.getCompteIntitule())
                    .compteOuvInfo(cp.getCompteOuvInfo())
                    .statutCompte(cp.getStatutCompte())
                    .devise(cp.getDevise())
                    .compteId(cp.getCompteId())
                    .wallet(wallet)
                    .compteSolde(compteService.getSoldeByIndicateur(cp).floatValue())
                    .build();
        }
        return ResponseEntity.status(HttpStatus.OK).body(cpResponse);

    }

    @Autowired
    DocInYRepository docinyRepo;

    @GetMapping("/telgestion/{telgestion}")
    public ResponseEntity<CompteExtendedModel> findFirstByNumTelGestion(@PathVariable String telgestion)
            throws MimException {

        WalletEntity wallet = walletService.getWalletByNoTelGestion(telgestion);

        CompteEntity cp = null;
        CompteExtendedModel cpResponse = null;
        if (wallet != null) {
            cp = wallet.getCompte();

            List<DocInYEntity> docs = docinyRepo.findByComptey(cp);
            Optional<DocInYEntity> opdociny = docs.stream()
                    .filter(d -> Objects.nonNull(d.getPersonnepMand())).findFirst();

            Optional<DocInYEntity> opdociny2 = docs.stream().filter(d -> Objects.nonNull(d.getPersonnepTitu()))
                    .findFirst();

            Optional<DocInYEntity> opdociny3 = docs.stream().filter(d -> Objects.nonNull(d.getPersonnemTitu()))
                    .findFirst();

            DocInYEntity dociny, dociny2, dociny3;
            PPEntity ppMand = null, ppTitu = null;
            PMEntity pmTitu = null;

            if (opdociny.isPresent()) {
                dociny = opdociny.get();
                ppMand = dociny.getPersonnepMand();
            }
            if (opdociny2.isPresent()) {
                dociny2 = opdociny2.get();
                ppTitu = dociny2.getPersonnepTitu();
            }
            if (opdociny3.isPresent()) {
                dociny3 = opdociny3.get();
                pmTitu = dociny3.getPersonnemTitu();
            }

            if (ppMand == null && ppTitu != null)
                ppMand = ppTitu;
            // docs.forEach(d->System.out.println(d.getDocinx().getDocInCode()));

            cpResponse = CompteExtendedModel.builder()
                    .personnePTitu(ppTitu)
                    .personneMTitu(pmTitu)
                    .personnePMand(ppMand)
                    .niveauCompte(cp.getNiveauCompte())

                    .compteRib(cp.getCompteRib())
                    .modeOuvCompte(cp.getModeOuvCompte())
                    .compteOuvDate(cp.getCompteOuvDate())
                    .compteIntitule(cp.getCompteIntitule())
                    .compteOuvInfo(cp.getCompteOuvInfo())
                    .statutCompte(cp.getStatutCompte())
                    .devise(cp.getDevise())

                    .compteId(cp.getCompteId())
                    .wallet(wallet.toModel())
                    .compteSolde(compteService.getSoldeByIndicateur(cp).floatValue())
                    .build();
        }
        return ResponseEntity.status(HttpStatus.OK).body(cpResponse);
    }

    public List<String> getRequiredActionsForUser(String username) {
        UsersResource usersResource = keyCloakService.getInstance();
        List<UserRepresentation> users = usersResource.search(username, 0, 1);

        if (users.isEmpty()) {
            throw new RuntimeException("User not found");
        }

        return users.get(0).getRequiredActions();
    }

    @GetMapping({"/telgestplus/{telgestion}","/telgestplus/{telgestion}/"})
    public ResponseEntity<Map<String, Object>> findFirstByNumTelGestPlusReqActions(@PathVariable String telgestion)
            throws MimException {

        WalletEntity wallet = walletService.getWalletByNoTelGestion(telgestion);

        if (wallet == null)
            return ResponseEntity.status(HttpStatus.OK).body(null);

        CompteEntity cp = null;
        CompteExtended cpResponse = null;

        cp = wallet.getCompte();

        List<DocInYEntity> docs = docinyRepo.findByComptey(cp);
        Optional<DocInYEntity> opdociny = docs.stream()
                .filter(d -> Objects.nonNull(d.getPersonnepMand())).findFirst();

        Optional<DocInYEntity> opdociny2 = docs.stream().filter(d -> Objects.nonNull(d.getPersonnepTitu())).findFirst();

        Optional<DocInYEntity> opdociny3 = docs.stream().filter(d -> Objects.nonNull(d.getPersonnemTitu())).findFirst();

        DocInYEntity dociny, dociny2, dociny3;
        PPEntity ppMand = null, ppTitu = null;
        PMEntity pmTitu = null;

        if (opdociny.isPresent()) {
            dociny = opdociny.get();
            ppMand = dociny.getPersonnepMand();
        }
        if (opdociny2.isPresent()) {
            dociny2 = opdociny2.get();
            ppTitu = dociny2.getPersonnepTitu();
        }
        if (opdociny3.isPresent()) {
            dociny3 = opdociny3.get();
            pmTitu = dociny3.getPersonnemTitu();
        }

        if (ppMand == null && ppTitu != null)
            ppMand = ppTitu;
        // docs.forEach(d->System.out.println(d.getDocinx().getDocInCode()));

        cpResponse = CompteExtended.builder()
                .personnePTitu(ppTitu)
                .personneMTitu(pmTitu)
                .personnePMand(ppMand)
                .niveauCompte(cp.getNiveauCompte())

                .compteRib(cp.getCompteRib())
                .modeOuvCompte(cp.getModeOuvCompte())
                .compteOuvDate(cp.getCompteOuvDate())
                .compteIntitule(cp.getCompteIntitule())
                .compteOuvInfo(cp.getCompteOuvInfo())
                .statutCompte(cp.getStatutCompte())
                .devise(cp.getDevise())

                .compteId(cp.getCompteId())
                .wallet(wallet)
                .compteSolde(compteService.getSoldeByIndicateur(cp).floatValue())
                .build();

        /////////////////////////

        String pin1 = keyCloakService.getUserAttribute(telgestion, "pin");
        String pin = null;
        if (pin1 != null) {
            try {
                pin = AESEncryptionUtility.decrypt(pin1);
            } catch (Exception e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
            if (pin == null || !pin.substring(0, 8).equals(telgestion)){
                log.info("pin error");
            throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.OP_ERR); 

            }
        }

        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        Map<String, Object> response = objectMapper.convertValue(cpResponse, Map.class);

        List<String> actions = getRequiredActionsForUser(telgestion);

        if (actions != null && !actions.isEmpty())
            response.put("actions", actions);

        if (pin != null) {
            response.put("pin", pin);
        }
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/telTitu/{tel}")
    public ResponseEntity<CompteEntity> findFirstByNumTelTitu(@PathVariable String tel) throws MimException {

        PPEntity pp = ppService.findByPpNoTelMobile(tel);

        CompteEntity cp = null;
        CompteEntity cpResponse = null;
        if (pp != null) {

            try {
                cp = compteService.findFirstByPersonneP(pp.getPieceIdentite().getPieceIdentiteCode(),
                        pp.getPpNoPieceIdentite()).getBody();
            } catch (MimException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }

            if (cp != null) {
                WalletEntity wallet = walletRepository.findFirstByCompte(cp);

                cpResponse = CompteEntity.builder()
                        // .personnePTitu(cp.getPersonnePTitu())
                        // .personnePMand(cp.getPersonnePMand())
                        .compteRib(cp.getCompteRib())

                        // .compteSolde(compteService.getSoldeByIndicateur(cp))
                        .build();
            }
        } else {

            PMEntity pm = null;
            try {
                pm = pmService.findByPmNoTel(tel);
            } catch (Exception e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
            if (pm != null) {

                cp = compteService.findFirstByPersonneM(pm.getPieceIdentite().getPieceIdentiteCode(),
                        pm.getPmNoPieceIdentite()).getBody();

                if (cp != null)
                    cpResponse = CompteEntity.builder()
                            // .personneMTitu(cp.getPersonneMTitu())
                            // .personnePMand(cp.getPersonnePMand())
                            .compteRib(cp.getCompteRib())
                            // .wallet(cp.getWallet())
                            // .compteSolde(compteService.getSoldeByIndicateur(cp))
                            .build();
            }

        }

        return ResponseEntity.status(HttpStatus.OK).body(cpResponse);
    }

    @Autowired
    CompteRepository compteRepo;

    @Autowired
    private DemCloCompteRepository demCloCompteRepository;

    @Autowired
    private DemNewMandRepository demNewMandRepository;

    @GetMapping("/rib/{rib}")
    public ResponseEntity<CompteExtendedModel> findFirstByRib(@PathVariable String rib,
            @RequestParam(value = "service", required = false, defaultValue = "0") Integer service)
            throws MimException {
        CompteEntity compte = compteRepo.findFirstByCompteRib(rib);
        CompteExtendedModel respcompteExtended = null;
        if (compte != null) {
            WalletEntity wallet = walletRepository.findFirstByCompte(compte);

            respcompteExtended = findFirstByNumTelGestion(wallet.getWalletNoTelGestion()).getBody();
            DemCloCompteEntity demCloCompte = demCloCompteRepository
                    .findFirstByComptey_CompteRib(compte.getCompteRib());
            DemNewMandEntity demNewMand = demNewMandRepository.findFirstByCompte_CompteRib(compte.getCompteRib());

            // refactor to custumizable HttpStatus, (custumizable enums .. )
            if (demCloCompte != null
                    && !demCloCompte.getStatutDemande().getStatutDemandeCode()
                            .equals(Constantes.MILLIMES_DEMANDE_DEPOSEE)
                    && Constantes.Services.DEM_CLO_COMPTE == service) {
                    log.info("Une demande de clôture est en cours");
                    throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.OP_ERR); 

            }
            else if (demNewMand != null
                    && !demNewMand.getStatutDemande().getStatutDemandeCode().equals(Constantes.MILLIMES_DEMANDE_DEPOSEE)
                    && Constantes.Services.DEM_NEW_MAND == service){
                // return ResponseEntity.status(HttpStatus.CONFLICT).body(respcompteExtended);
                log.info("Une demande de changement de mandataire est en cours");
                throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.OP_ERR); 
                    }

            else
                return ResponseEntity.status(HttpStatus.OK).body(respcompteExtended);
        }

        return null;

    }

    // @GetMapping(value = "/doc/releve/{telGestion}/{codeLang}", produces =
    // MediaType.APPLICATION_PDF_VALUE)
    // ResponseEntity<byte[]> getReleveSinglePageDocument(
    // @PathVariable("telGestion") String telGestion,
    // @PathVariable("codeLang") String codeLang
    // ) throws Exception {
    // ResponseEntity<CompteExtended> responsecp= findFirstByNumTelGestion(
    // telGestion) ;
    // CompteExtended cp= responsecp.getBody();
    // InsFinEntity inst=insFinRepository.findFirstByInsFinBoolMillimePayTrue();
    // List <Transaction2Model> transModels = getUserTransactions(telGestion);
    // float soldeAvant
    // =Mim.TransactionInfo.getSoldeBeforeFirstTransaction(transModels);
    // float soldeApres
    // =Mim.TransactionInfo.getSoldeAfterLastTransaction(transModels);
    // float credit =Mim.TransactionInfo.getSumOfNegativeMontant(transModels);
    // float debit =Mim.TransactionInfo.getSumOfPositiveMontant(transModels);
    // String devise;
    // String jsonTransModels= Tools.listToJsonString(transModels);
    // Map<String, String> queryMap = new HashMap<>();
    // // start_rib=1
    // // code_bq_rib=2
    // // code_agence_rib=5
    // // num_interne_rib=18
    // // cle_rib=19
    // // end_rib=20
    // if (cp==null || inst==null)
    // return null;
    // String rib=cp.getCompteRib();
    // String codeAgence=rib.substring(2, 5);
    // AgenceEntity
    // agence=agenceRepository.findFirstByAgenceCodeRegulateur(codeAgence);
    // String nomprenomRaisonsociale=(cp.getPersonnePTitu()!=null) ?
    // cp.getPersonnePTitu().getPpNom()+cp.getPersonnePTitu().getPpNom()
    // : cp.getPersonneMTitu().getPmRaisonSociale() ;
    // queryMap.put("code","TN 59");
    // queryMap.put("agence", codeAgence);
    // int[] indices = {3,7,11 };
    // queryMap.put("rib", rib);
    // queryMap.put("compte", Tools.insertSeparatorAtIndex(rib.substring(5,
    // 18),indices, " ") );
    // queryMap.put("cle", rib.substring(18, 20));
    // queryMap.put("instFin", rib.substring(0, 2));
    // queryMap.put("nomprenom", nomprenomRaisonsociale);
    // queryMap.put("lblinstFin", inst.getInsFinCodeAlpha() );
    // queryMap.put("adrinstFin", inst.getInsFinAdresse() );
    // //queryMap.put("lblagence", agence.getAgenceDsg());
    // queryMap.put("lblagence", (agence!=null)?agence.getAgenceDsg():"");
    // queryMap.put("transactions", jsonTransModels);
    // queryMap.put("soldeAvant", String.valueOf(soldeAvant));
    // queryMap.put("soldeApres", String.valueOf(soldeApres));
    // queryMap.put("credit", String.valueOf( credit));
    // queryMap.put("debit", String.valueOf(debit));
    // queryMap.put("codeLang", codeLang);
    // queryMap.put("devise", cp.getDevise().getDeviseCodeAlpha());
    // Response resp = compteService.getReleveDocument(queryMap);
    // if (resp == null) {
    // log.info("Receipt genration error");
    // throw new UnsupportedOperationException("Receipt genration error");
    // }
    // Path f2 = Path.of("ydocuments", "typePieceIdentite", "numeroPieceIdentite",
    // "releve");
    // try {
    // if (Files.exists(f2, LinkOption.NOFOLLOW_LINKS)) {
    // FileUtils.copyInputStreamToFile(resp.body().asInputStream(), f2.toFile());
    // } else {
    // Files.createDirectories(f2.getParent());
    // Files.createFile(f2);
    // FileUtils.copyInputStreamToFile(resp.body().asInputStream(), f2.toFile());
    // }
    // return
    // ResponseEntity.status(HttpStatus.CREATED).body(FileUtils.readFileToByteArray(f2.toFile()));
    // } catch (Exception e) {
    // e.printStackTrace();
    // return
    // ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body(e.getMessage().getBytes());
    // }
    // }

    int TRANSPARPAGE = 25;

    @GetMapping(value = "/doc/releve/{telGestion}/{codeLang}", produces = MediaType.APPLICATION_PDF_VALUE)
    ResponseEntity<byte[]> getReleveMultiPageDocument(
            @PathVariable("telGestion") String telGestion,
            @PathVariable("codeLang") String codeLang

    ) throws Exception {
        ResponseEntity<CompteExtendedModel> responsecp = findFirstByNumTelGestion(telGestion);

        CompteExtendedModel cp = responsecp.getBody();
        InsFinEntity inst = insFinRepository.findFirstByInsFinBoolMillimePayTrue();

        List<Transaction2Model> transModels = getUserTransactions(telGestion);

        float soldeAvant = Mim.TransactionInfo.getSoldeBeforeFirstTransaction(transModels);
        float soldeApres = Mim.TransactionInfo.getSoldeAfterLastTransaction(transModels);

        float credit = Mim.TransactionInfo.getSumOfNegativeMontant(transModels);
        float debit = Mim.TransactionInfo.getSumOfPositiveMontant(transModels);

        String devise;

        String jsonTransModels = Tools.listToJsonString(transModels);

        Map<String, String> queryMap = new HashMap<>();
        // start_rib=1
        // code_bq_rib=2
        // code_agence_rib=5
        // num_interne_rib=18
        // cle_rib=19
        // end_rib=20
        if (cp == null || inst == null)
            return null;

        String rib = cp.getCompteRib();

        String codeAgence = rib.substring(2, 5);
        AgenceEntity agence = agenceRepository.findFirstByAgenceCodeRegulateur(codeAgence);

        String nomprenomRaisonsociale = (cp.getPersonnePTitu() != null)
                ? cp.getPersonnePTitu().getPpNom() + cp.getPersonnePTitu().getPpNom()
                : cp.getPersonneMTitu().getPmRaisonSociale();
        queryMap.put("code", "TN 59");
        queryMap.put("agence", codeAgence);
        int[] indices = { 3, 7, 11 };

        queryMap.put("rib", rib);
        queryMap.put("compte", Tools.insertSeparatorAtIndex(rib.substring(5, 18), indices, "  "));
        queryMap.put("cle", rib.substring(18, 20));
        queryMap.put("instFin", rib.substring(0, 2));

        queryMap.put("nomprenom", nomprenomRaisonsociale);

        queryMap.put("lblinstFin", inst.getInsFinCodeAlpha());
        queryMap.put("adrinstFin", inst.getInsFinAdresse());
        // queryMap.put("lblagence", agence.getAgenceDsg());
        queryMap.put("lblagence", (agence != null) ? agence.getAgenceDsg() : "");

        queryMap.put("transactions", jsonTransModels);

        queryMap.put("soldeAvant", String.valueOf(soldeAvant));
        queryMap.put("soldeApres", String.valueOf(soldeApres));
        queryMap.put("credit", String.valueOf(credit));
        queryMap.put("debit", String.valueOf(debit));

        queryMap.put("codeLang", codeLang);
        queryMap.put("devise", cp.getDevise().getDeviseCodeAlpha());

        Response resp = compteService.getReleveDocument(queryMap);
        if (resp == null) {
            log.info("Receipt genration error");
            throw new UnsupportedOperationException("Receipt genration error");
        }

        Path f2 = Path.of("ydocuments", "typePieceIdentite", "numeroPieceIdentite", "releve");
        try {
            if (Files.exists(f2, LinkOption.NOFOLLOW_LINKS)) {
                FileUtils.copyInputStreamToFile(resp.body().asInputStream(), f2.toFile());
            } else {
                Files.createDirectories(f2.getParent());
                Files.createFile(f2);
                FileUtils.copyInputStreamToFile(resp.body().asInputStream(), f2.toFile());
            }
            return ResponseEntity.status(HttpStatus.CREATED).body(FileUtils.readFileToByteArray(f2.toFile()));

        } catch (Exception e) {

            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body(e.getMessage().getBytes());
        }

    }

    @GetMapping(value = "/doc/rib/{telGestion}/{codeLang}", produces = MediaType.APPLICATION_PDF_VALUE)
    ResponseEntity<byte[]> getRibDocument(
            HttpServletRequest req,
            @PathVariable("telGestion") String telGestion,
            @PathVariable("codeLang") String codeLang

    ) throws MimException {

        ResponseEntity<CompteExtendedModel> responsecp = findFirstByNumTelGestion(telGestion);

        CompteExtendedModel cp = responsecp.getBody();
        InsFinEntity inst = insFinRepository.findFirstByInsFinBoolMillimePayTrue();

        Map<String, String> queryMap = new HashMap<>();
        // start_rib=1
        // code_bq_rib=2
        // code_agence_rib=5
        // num_interne_rib=18
        // cle_rib=19
        // end_rib=20
        if (cp == null || inst == null)
            return null;

        String rib = cp.getCompteRib();

        String codeAgence = rib.substring(2, 5);
        AgenceEntity agence = agenceRepository.findFirstByAgenceCodeRegulateur(codeAgence);

        String nomprenomRaisonsociale = (cp.getPersonnePTitu() != null)
                ? cp.getPersonnePTitu().getPpNom() +" "+ cp.getPersonnePTitu().getPpPrenom()
                : cp.getPersonneMTitu().getPmRaisonSociale();

        String typePiece = (cp.getPersonnePTitu() != null)
                ? cp.getPersonnePTitu().getPieceIdentite().getPieceIdentiteCode()
                : cp.getPersonneMTitu().getPieceIdentite().getPieceIdentiteCode();
        String numPiece = (cp.getPersonnePTitu() != null) ? cp.getPersonnePTitu().getPpNoPieceIdentite()
                : cp.getPersonneMTitu().getPmNoPieceIdentite();
        queryMap.put("code", "TN 59");
        queryMap.put("agence", codeAgence);
        int[] indices = { 3, 7, 11 };

        queryMap.put("compte", Tools.insertSeparatorAtIndex(rib.substring(5, 18), indices, "  "));

        queryMap.put("cle", rib.substring(18, 20));
        queryMap.put("instFin", rib.substring(0, 2));

        queryMap.put("nomprenom", nomprenomRaisonsociale);

        queryMap.put("lblinstFin", inst.getInsFinCodeAlpha());
        queryMap.put("lblagence", (agence != null) ? agence.getAgenceDsg() : "");

        queryMap.put("codeLang", codeLang);

        Response resp = compteService.getRibDocument(queryMap);
        if (resp == null) {
            log.info("Receipt genration error");
            throw new UnsupportedOperationException("Receipt genration error");
        }

        Path f2 = Path.of("ydocuments", typePiece, numPiece, "rib");
        try {
            if (Files.exists(f2, LinkOption.NOFOLLOW_LINKS)) {
                FileUtils.copyInputStreamToFile(resp.body().asInputStream(), f2.toFile());
            } else {
                Files.createDirectories(f2.getParent());
                Files.createFile(f2);
                FileUtils.copyInputStreamToFile(resp.body().asInputStream(), f2.toFile());
            }
            return ResponseEntity.status(HttpStatus.CREATED).body(FileUtils.readFileToByteArray(f2.toFile()));

        } catch (Exception e) {

            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body(e.getMessage().getBytes());
        }

    }

    public List<Transaction2Model> getUserTransactions(@PathVariable String user) throws Exception {

        List<TransactionEntity> transactions = transactionService.getAllTransByUser(user, user);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

        List<Transaction2Model> transModels = transactions.stream().map(t -> {

            float montant = 0.0F;
            if (t.getTransDoClientTelMobileno() != null && t.getTransDoClientTelMobileno().equals(user)) {
                montant = t.getTransMontNominal().floatValue() * (-1);
            } else
                montant = t.getTransMontNominal().floatValue();

            return Transaction2Model.builder()
                    // .soldeApres(t.getTransDoClientSoldeApres()!=null ?
                    // t.getTransDoClientSoldeApres().floatValue():0)
                    // .soldeBeneficiaireApres(t.getTransBenClientSoldeApres()!=null ?
                    // t.getTransBenClientSoldeApres().floatValue() :0)
                    .soldeAvant(
                            t.getTransDoClientSoldeAvant() != null ? t.getTransDoClientSoldeAvant().floatValue() : 0)
                    .soldeApres(
                            t.getTransDoClientSoldeApres() != null ? t.getTransDoClientSoldeApres().floatValue() : 0)
                    .soldeBeneficiaireAvant(
                            t.getTransBenClientSoldeAvant() != null ? t.getTransBenClientSoldeAvant().floatValue() : 0)
                    .transReference(t.getTransRef())
                    .transInfoLibre(t.getTransInfoLibre())
                    .montant(montant)
                    // .canal(t.getTransProviderChannel())
                    .codeOperation(t.getTypeOperation() != null ? t.getTypeOperation().getOperationDsg() : "")
                    .paymentDatetime(t.getTransDate() != null ? t.getTransDate().format(formatter) : "")
                    // .institutionEmetteur
                    // ((t.getInsFinProvider()!=null)?t.getInsFinProvider().getInsFinCode():"")
                    // .institutionBenificiaire
                    // ((t.getInsFinReceiver()!=null)?t.getInsFinReceiver().getInsFinCode():"")
                    .build();

        }).collect(Collectors.toList());

        // return ResponseEntity.status(HttpStatus.OK).body(transModels);
        return transModels;

    }

    @Autowired
    KeyCloakService keyCloakService;

    @PostMapping(value = "/persoInfos")
    ResponseEntity<Map<String, String>> updatePersoInfos(@RequestBody Map<String, Object> requestData)
            throws Exception {

        String oldTelGestion = (String) requestData.get("oldTelGestion");
        String telGestion = (String) requestData.get("telGestion");
        String telSecours = (String) requestData.get("telSecours");
        String emailGestion = (String) requestData.get("emailGestion");
        String emailrecup = (String) requestData.get("emailrecup");
        String tituAdresse = (String) requestData.get("tituAdresse");

        WalletEntity wallet = walletService.getWalletByNoTelGestion(oldTelGestion);

        ResponseEntity<CompteExtendedModel> responsecp = findFirstByNumTelGestion(oldTelGestion);

        CompteExtendedModel cp = responsecp.getBody();
        if (cp == null)
            return null;

        UserRepresentation user = new UserRepresentation();
        user.setUsername(telGestion);
        // user.setFirstName("mar");
        // user.setLastName("bbbbssss");
        user.setEmail(emailGestion);
        // user.setCredentials(Collections.singletonList(credential));
        try {
            UsersResource usersResource = keyCloakService.getInstance();

            usersResource.get(keyCloakService.getUserIdFromLogin(oldTelGestion)).update(user);

            // keyCloakService.updateUser(tituAdresse, null);

            wallet.setWalletEmailGestion(emailGestion);
            wallet.setWalletNoTelGestion(telGestion);

            wallet.setWalletEmailSecours(emailrecup);
            wallet.setWalletGesNoTelSecours(telSecours);

            if (cp.getPersonnePTitu() != null) {
                cp.getPersonnePTitu().setPpAdresse(tituAdresse);
                ppService.update(cp.getPersonnePTitu().getPpId(), cp.getPersonnePTitu());
            } else {
                cp.getPersonneMTitu().setPmAdresse(tituAdresse);
                pmService.update(cp.getPersonneMTitu().getPmId(), cp.getPersonneMTitu());

            }
            walletService.update(wallet.getWalletId(), wallet);

            return ResponseEntity.status(HttpStatus.OK).body(Tools.convertToMapStringString(requestData));

        } catch (Exception e) {

            e.printStackTrace();
            // return
            // ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body(e.getMessage().getBytes());

            Map<String, String> persoInfos = new HashMap<>();

            persoInfos.put("telGestion", wallet.getWalletNoTelGestion());
            persoInfos.put("telSecours", wallet.getWalletGesNoTelSecours());
            persoInfos.put("emailGestion", wallet.getWalletEmailGestion());
            persoInfos.put("emailrecup", wallet.getWalletEmailSecours());
            persoInfos.put("tituAdresse",
                    cp.getPersonnePTitu() != null ? cp.getPersonnePTitu().getPpAdresse()
                            : cp.getPersonneMTitu().getPmAdresse());

            // return
            // ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body(e.getMessage().getBytes());
            return ResponseEntity.status(HttpStatus.OK).body(persoInfos);

        }

    }

}
