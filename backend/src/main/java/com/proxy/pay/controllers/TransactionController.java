package com.proxy.pay.controllers;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.servlet.http.HttpServletRequest;

import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.math3.util.Precision;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.json.JsonParser;
import org.springframework.boot.json.JsonParserFactory;
import org.springframework.http.*;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.proxy.pay.config.Constantes;
import com.proxy.pay.config.ExceptionConstantes;
import com.proxy.pay.config.Constantes.Transaction;
import com.proxy.pay.entities.AgentEntity;
import com.proxy.pay.entities.CaisseEntity;
import com.proxy.pay.entities.CategorieAgentPaiEntity;
import com.proxy.pay.entities.ComEntity;
import com.proxy.pay.entities.CommEntity;
import com.proxy.pay.entities.CompteEntity;
import com.proxy.pay.entities.CompteExtended;
import com.proxy.pay.entities.DelegationOperationEntity;
import com.proxy.pay.entities.DeviseEntity;
import com.proxy.pay.entities.InsFinEntity;
import com.proxy.pay.entities.MessageErreurEntity;
import com.proxy.pay.entities.MiseDispoEntity;
import com.proxy.pay.entities.NiveauCompteEntity;
import com.proxy.pay.entities.OtpEntity;
import com.proxy.pay.entities.OtpHistEntity;
import com.proxy.pay.entities.PPEntity;
import com.proxy.pay.entities.PalierEntity;
import com.proxy.pay.entities.PieceIdentiteEntity;
import com.proxy.pay.entities.RoleEntity;
import com.proxy.pay.entities.StatutTransEntity;
import com.proxy.pay.entities.TransactionEntity;
import com.proxy.pay.entities.TypeOpEntity;
import com.proxy.pay.entities.UniteGestionEntity;
import com.proxy.pay.entities.WalletEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.helpers.EMVCoFields;
import com.proxy.pay.helpers.KeycloakHelper;
import com.proxy.pay.helpers.Mim;
import com.proxy.pay.helpers.PaymentReferenceCalculator;
import com.proxy.pay.helpers.RefCalculator;
import com.proxy.pay.helpers.Tools;
import com.proxy.pay.helpers.Tools.WalletFieldExtractor.WalletField;
import com.proxy.pay.models.GenericMPaymentResponseModel;
import com.proxy.pay.models.ProviderModel;
import com.proxy.pay.models.Transaction2Model;
import com.proxy.pay.refacor.TransactionProcessingService;
import com.proxy.pay.repositories.AgenceRepository;
import com.proxy.pay.repositories.AgentRepository;
import com.proxy.pay.repositories.ComRepository;
import com.proxy.pay.repositories.CommRepository;
import com.proxy.pay.repositories.DelegationOperationRepository;
import com.proxy.pay.repositories.DeviseRepository;
import com.proxy.pay.repositories.DocInYRepository;
import com.proxy.pay.repositories.InsFinRepository;
import com.proxy.pay.repositories.MessageErreurRepository;
import com.proxy.pay.repositories.OperationRepository;
import com.proxy.pay.repositories.OtpHistRepository;
import com.proxy.pay.repositories.PPRepository;
import com.proxy.pay.repositories.PalierRepository;
import com.proxy.pay.repositories.PieceIdentiteRepository;
import com.proxy.pay.repositories.PprRepository;
import com.proxy.pay.repositories.RoleRepository;
import com.proxy.pay.repositories.StatutTransRepository;
import com.proxy.pay.repositories.SwitchRepository;
import com.proxy.pay.repositories.TransactionRepository;
import com.proxy.pay.repositories.UniteGestionRepository;
import com.proxy.pay.repositories.enc.EncryptionService;
import com.proxy.pay.services.CaisseService;
import com.proxy.pay.services.CompteService;
import com.proxy.pay.services.DocINYService;
import com.proxy.pay.services.KeyCloakService;
import com.proxy.pay.services.MBPaymentService;
import com.proxy.pay.services.MessageErreurService;
import com.proxy.pay.services.MiseDispoService;
import com.proxy.pay.services.OtpService;

import com.proxy.pay.services.TransactionService;
import com.proxy.pay.services.WalletService;

import feign.Response;
import feign.RetryableException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@CrossOrigin
@RequiredArgsConstructor

@RequestMapping(value = "/transfererFond", produces = MediaType.APPLICATION_JSON_VALUE)
@Slf4j
public class TransactionController extends BaseController<Transaction2Model, Transaction2Model, Long> {

    @Autowired
    PieceIdentiteRepository pieceIdentiteRepository;
    @Autowired
    TransactionRepository transactionRepository;
    @Autowired
    DeviseRepository deviseRepository;
    @Autowired
    InsFinRepository insFinRepository;
    @Autowired
    UniteGestionRepository uniteGestionRepository;

    private static final byte[] EMPTY_ARRAY = {};

    @Autowired
    AgenceRepository agenceRepository;
    @Autowired
    AgentRepository agentRepository;
    @Autowired
    StatutTransRepository statutTransRepository;
    @Autowired
    WalletService walletService;
    @Autowired
    DocInYRepository docinyRepo;
    @Autowired
    CompteService compteService;
    @Autowired
    OperationRepository operationRepo;
    @Autowired
    ComRepository comRepo;
    @Autowired
    PalierRepository comPalierRepo;
    @Autowired
    OtpHistRepository otpHistRepository;
    // @Autowired
    // SwitchRepository switchRepository;
    @Autowired
    DocINYService docinyService;
    @Autowired
    TransactionService transactionService;
    @Autowired
    MessageErreurService messageErreurService;

    @Autowired
    OtpService otpService;
    @Autowired
    MBPaymentService mbPaymentService;
    @Autowired
    MessageErreurRepository messageErreurRepository;

    @Autowired
    PPRepository ppRepository;
    @Autowired
    RoleRepository roleRepository;

    @Autowired
    CommRepository commRepository;
    
    @Autowired
    DelegationOperationRepository delegOpRepo;
    
    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    EncryptionService encryptionService;

    @Autowired
    KeyCloakService keyCloakService;
    @Autowired
    CaisseService caisseService;

    @Autowired
    MiseDispoService miseDispoService;

    @Autowired
    PprRepository pprRepo;

    @GetMapping("/serviceProviders")
    public ResponseEntity<List<ProviderModel>> getServiceProviders() {
        return ResponseEntity.status(HttpStatus.OK).body(mbPaymentService.getListServiceProviders());
    }

    @GetMapping("/checkBuissAuthorization")
    public ResponseEntity<Object> checkBuissAuthorization(@RequestParam String typeOpCode)
            throws MimException {
        // try {

        TypeOpEntity operationEntity = operationRepo.findFirstByOperationCode(typeOpCode);
        operateurIsAuthorized(operationEntity, null);

        RoleEntity operateur = Mim.getRole(entityManager);
        if (operateur ==null)
            throw new MimException("CONF",2," ");


        return ResponseEntity.status(HttpStatus.OK).body(operateur);

    }

    // @PreAuthorize("hasRole('guichetier')")
    @PostMapping("/evaluate")
    public ResponseEntity<Object> getCommissions(@RequestBody Transaction2Model transaction2) throws MimException {

        Transaction2Model transaction;
        try {

            transaction = transactionService.getCommissions(transaction2);

        } catch (MimException bex) {

            throw bex;
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(e.getMessage());
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
    }

    //zz @PreAuthorize("hasRole('caissier')")
    // @Transactional
    // @PostMapping("/process2")
    public ResponseEntity<Object> process2(@RequestBody Transaction2Model transaction2) throws Exception {

        try {

            Transaction2Model transaction = transactionService.getCommissions(transaction2);

            if (transaction != null) {


                LocalDateTime localDateTimeNow = LocalDateTime.now(ZoneId.of(Constantes.DEFAULT_TZ));

                String donneur = transaction.getTelDonneur();
                String transDoPassIdent = transaction.getTransDoPassIdent();

                InsFinEntity insFinProvider = insFinRepository
                        .findFirstByInsFinCode(transaction.getInstitutionEmetteur());

                InsFinEntity insFinReceiver = insFinRepository
                        .findFirstByInsFinCode(transaction.getInstitutionBenificiaire());

                if (transaction.getTransOTP() != null && insFinReceiver == null && insFinProvider != null) {
                    insFinReceiver = otpService.getInstFinFromOTP(transaction.getTransOTP());
                    if (insFinReceiver != null)
                        transaction.setInstitutionBenificiaire(insFinReceiver.getInsFinCode());
                }

                boolean bClientMobile = false;
                Map<String, List<String>> attributes = KeycloakHelper.getUserAttributes();
                RoleEntity operateur = null; // can be caissier or guichetier //or have Both roles

                StatutTransEntity statutTransEntity = null;

                if (attributes == null || attributes.size() == 0 || attributes.get("pin") != null)
                    bClientMobile = true;

                if (attributes != null && attributes.size() == 0)
                    throw new MimException("CONF",6);


                String matricule = null;
                if (!bClientMobile)
                    matricule = attributes.get("matricule") != null ? attributes.get("matricule").get(0) : null;

                if (!bClientMobile && matricule == null)
                    throw new MimException("CONF",6);
                else
                    operateur = roleRepository.findFirstByRoleMatricule(matricule);

                UniteGestionEntity unitegEntity = null;
                AgentEntity agent = null;
                WalletEntity walletAgent=null;

                if (!bClientMobile) {
                    unitegEntity = operateur.getUniteGestion();

                    agent = operateur.getAgentPai();

                    if (agent != null) {
                        if (insFinProvider == null ) {
                            transaction.setInstitutionEmetteur(agent.getAgentPaiCodeEtabPai().substring(0, 3));
                            insFinProvider = insFinRepository
                                    .findFirstByInsFinCode(transaction.getInstitutionEmetteur());
                        }

                        walletAgent = walletService.getWalletByCodeAndNumId(
                            agent.getPersonnep().getPieceIdentite().getPieceIdentiteCode(),
                            agent.getPersonnep().getPpNoPieceIdentite());


                    }
                }

                if (donneur == null && transDoPassIdent == null)
                    throw new MimException("BUSINESS",ExceptionConstantes.BUSINESS.DONNEUR_NON_TROUVE);

                if (donneur != null) {

                    if (donneur.length() == 9) {
                      //  transaction.setPprDonneur(donneur);
                        transaction.setTelDonneur(Tools.getLastNChars(donneur, 8));
                    } 
                   // else                         transaction.setPprDonneur(Constantes.NUMS.NUM_MOBILE + donneur);

                } else if (transDoPassIdent != null) {
                  //  transaction.setPprDonneur(Constantes.NUMS.NUM_CIN + transDoPassIdent);
                }

                // ppr management M for mobile A for affiliation W for wallet and R for rib
                WalletEntity walletDonneur = walletService.getWalletByNoTelGestion(transaction.getTelDonneur());
                boolean bDoPass = true;
                boolean bDoClient=true;
                boolean bBenClient=false;


                if (walletDonneur != null ) {
                    bDoPass = true;
                } else {
                    bDoPass = true;
                }

                CompteEntity compteDonneur = walletDonneur != null ? walletDonneur.getCompte() : null;
                // String transDoClientRib = (compteDonneur != null && walletAgent==null)  ? compteDonneur.getCompteRib() : (walletAgent!=null?walletAgent.getCompte().getCompteRib():null);
                String transDoClientRib = Optional.ofNullable(walletAgent) .map(w -> w.getCompte().getCompteRib()) .orElse( compteDonneur != null ? compteDonneur.getCompteRib() : null);

                TypeOpEntity operationEntity = operationRepo.findFirstByOperationCode(transaction.getCodeOperation());
                PPEntity ppBEN = null;
                PPEntity ppDO = null;
                Map<String, String> emvcoFields;
                String walletBenId = null;

                String benef = transaction.getTelBeneficiaire();
                String pprBenef = null;

                if (benef != null) {
                    if (benef.length() == 9) {
                        transaction.setPprBeneficiaire(benef);
                        transaction.setTelBeneficiaire(Tools.getLastNChars(benef, 8));
                    } else {
                        transaction.setPprBeneficiaire(Constantes.NUMS.NUM_MOBILE + benef);
                    }
                } else {
                    benef = Constantes.NUMS.NUM_CIN + transaction.getTransBenPassIdent();
                    transaction.setPprBeneficiaire(benef);
                }

                String typeBenef = Constantes.NUMS.NUM_MOBILE;
                if (benef != null && benef.length() == 9) {
                    typeBenef = benef.substring(0, 1);
                }
                WalletEntity walletBeneficiaire = null;
                if (benef != null && typeBenef.equals(Constantes.NUMS.NUM_MOBILE))
                    walletBeneficiaire = walletService
                            .getWalletByNoTelGestion(benef.length() == 9 ? benef.substring(1, benef.length()) : benef);
                else if (benef != null && typeBenef.equals(Constantes.NUMS.NUM_CIN)) {
                    walletBeneficiaire = walletService.getWalletByCodeAndNumId(transaction.getTransBenPassTypeIdent(),
                            benef.substring(1, benef.length()));

                }

                boolean bBenPass = false;
                CompteEntity compteBeneficiaire = null;
                boolean onus = false;

                String codeOperation = transaction.getCodeOperation();
                InsFinEntity instExploitant = insFinRepository.findFirstByInsFinBoolMillimePayTrue();

                if (walletBeneficiaire == null) {
                    bBenPass = true;
                } else if (!walletBeneficiaire.getWalletNoTelGestion().equals(transaction.getTelDonneur())) {
                    bBenPass = true;
                } else {
                    bBenPass = true;
                    transaction.setTelBeneficiaire(walletBeneficiaire.getWalletNoTelGestion());
                    compteBeneficiaire = walletBeneficiaire.getCompte();
                }
                String typeOpBoolQuiPaieCom = "NONE";

                if (codeOperation.equals("CASHIN")) {
                    transaction.setInstitutionBenificiaire(instExploitant.getInsFinCode());
                    if (insFinReceiver == null)
                        insFinReceiver = instExploitant;
                    if (agent != null)
                        typeOpBoolQuiPaieCom = "DO=agent";                        
                } else if (codeOperation.equals("CASHOUT")) {
                    // bBenPass = true;
                    transaction.setInstitutionEmetteur(instExploitant.getInsFinCode());
                    if (!bBenPass)
                        transaction.setInstitutionBenificiaire(instExploitant.getInsFinCode());
                    if (agent != null)
                        typeOpBoolQuiPaieCom = "CLDO";// "DB"+instExploitant.getInsFinCode();

                    if (bBenPass && bDoPass && instExploitant != null) // 11 et 13 // 12 et 14
                        typeOpBoolQuiPaieCom = "CRINSBEN";// "CR"+instExploitant.getInsFinCode();

                    if (agent != null)
                        typeOpBoolQuiPaieCom = "CLDO";// "DB"+instExploitant.getInsFinCode();
                }

                transaction.setTypeOpBoolQuiPaieCom(typeOpBoolQuiPaieCom);

                if (walletBeneficiaire != null
                        && (transaction.getInstitutionBenificiaire() == null ||
                                Objects.equals(transaction.getInstitutionBenificiaire(),
                                        transaction.getInstitutionEmetteur()))) {
                    if (transaction.getTransBenPassNomPrenom() == null)
                        compteBeneficiaire = walletBeneficiaire.getCompte();

                    ppBEN = ppRepository.findFirstByPpNoTelMobile(transaction.getTelBeneficiaire());
                    ppDO = ppRepository.findFirstByPpNoTelMobile(transaction.getTelDonneur());

                    onus = true;

                } else if (walletDonneur != null
                // && (transaction.getInstitutionBenificiaire() == null || //brz test to be
                // reviewed
                // Objects.equals(transaction.getInstitutionBenificiaire(),
                // transaction.getInstitutionEmetteur()))
                ) {
                    //bDoPass = false;
                    compteDonneur = walletDonneur.getCompte();
                    ppBEN = ppRepository.findFirstByPpNoTelMobile(transaction.getTelBeneficiaire());
                    ppDO = ppRepository.findFirstByPpNoTelMobile(transaction.getTelDonneur());

                    if (!codeOperation.equals("TRANFOND") &&
                            !codeOperation.equals("PAIEMENT") &&
                            !codeOperation.equals("PAIECOMM")) {

                        onus = true;
                    } else {
                        onus = false;
                        if (transaction.getCodeOperation().equals("PAIECOMM") && transaction.getQrCode() == null)
                            throw new MimException("BUSINESS",ExceptionConstantes.BUSINESS.QR_CODE_NULL);


                        if (transaction.getCodeOperation().equals("PAIECOMM")) {
                            emvcoFields = EMVCoFields.parseFields(transaction.getQrCode(), EMVCoFields.descriptors, 0);
                            walletBenId = emvcoFields.get("Wallet ID");

                            String institutMarchant = Tools.WalletFieldExtractor.getWalletField(walletBenId,
                                    WalletField.INSTITUTION_CODE);
                            transaction.setInstitutionBenificiaire(institutMarchant);
                            if (instExploitant.getInsFinCode().equals(institutMarchant))
                                onus = true;
                            else
                                onus = false;

                        }

                    }

                } else if (walletBeneficiaire == null && walletDonneur == null &&
                        (transaction.getTransDoPassNomPrenom() != null
                                || transaction.getTransBenPassNomPrenom() != null)
                        && (transaction.getInstitutionBenificiaire() == null ||
                                !Objects.equals(transaction.getInstitutionBenificiaire(),
                                        transaction.getInstitutionEmetteur()))) {
                    onus = false;

                } else if (walletBeneficiaire == null && walletDonneur == null
                        && (transaction.getInstitutionBenificiaire() == null ||
                                Objects.equals(transaction.getInstitutionBenificiaire(),
                                        transaction.getInstitutionEmetteur()))) {

                    if (!transaction.getCodeOperation().equals("MSADISPE")
                            && !transaction.getCodeOperation().equals("MSADISPR"))
                        return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body("Wallet non trouvé");
                    else
                        onus = true;
                }
                String transBenClientRib = Optional.ofNullable(walletAgent) .map(w -> w.getCompte().getCompteRib()) .orElse( compteBeneficiaire != null ? compteBeneficiaire.getCompteRib() : null);

                int hour, minute, year, month, day;
                hour = localDateTimeNow.getHour();
                minute = localDateTimeNow.getMinute();
                // year = localDateTimeNow.minusHours(1).getYear();
                // month = localDateTimeNow.minusHours(1).getMonthValue();
                // day = localDateTimeNow.minusHours(1).getDayOfMonth();
                // LocalDate transDate = LocalDate.of(year, month, day);
                LocalDate transDate = localDateTimeNow.toLocalDate();

                String identDo = transaction.getTelDonneur() == null ? transaction.getTransDoPassIdent()
                        : transaction.getTelDonneur();
                String identBen = transaction.getTelBeneficiaire() == null ? transaction.getTransBenPassIdent()
                        : transaction.getTelBeneficiaire();

                if (identBen == null && walletBenId != null) {
                    identBen = Tools.getLastNChars(walletBenId, 8);//
                    pprBenef = "W" + identBen;

                    transaction.setPprBeneficiaire(pprBenef);
                }

                String ref = null; // prov pay ref or for short pay ref
                String rpr = null; // receiver pay ref for short rec ref

                if (!transaction.getCodeOperation().equals("MSADISPE")
                        || transaction.getCodeOperation().equals("MSADISPR"))
                 try{
                        // ref = PaymentReferenceCalculator.calculatePaymentReference(identDo,
                        //         identBen, transDate, hour, minute);
                        // rpr = PaymentReferenceCalculator.calculatePaymentReference(
                        //     identBen, identDo, transDate, hour, minute);
                        ref= PaymentReferenceCalculator.generatePPR(pprRepo);                                            
                        rpr = PaymentReferenceCalculator.generatePPR(pprRepo);
                    } catch (Exception e) {
                        throw new MimException("BUSINESS",ExceptionConstantes.BUSINESS.PAYMENT_REF_ERR);
                    }

                transaction.setTransReference(RefCalculator.generateRef());

                transaction.setPaymentReference(ref);

                boolean haveTheRequiredRoleV1 = false, caissier = false, client = false, backOffice = false,
                        guichetier = false, haveTheRequiredRoleV2 = false;
                if (!bClientMobile && (operateur == null
                        || (operateur.getAgentPai() == null && operateur.getUniteGestion() == null)))
                    throw new MimException("CONF",6);


                if (!bClientMobile && !operateur.isRoleBoolStatut())
                    throw new MimException("CONF",7);


                else if (bClientMobile) {

                    haveTheRequiredRoleV2 = true;
                    haveTheRequiredRoleV1 = true;

                } else {
                    caissier = operateur.isRoleBoolCaissier();

                    guichetier = operateur.isRoleBoolGuichetier();

                    client = operateur.isRoleBoolClient();
                    backOffice = operateur.isRoleBoolBackOffice();

                    haveTheRequiredRoleV1 = checkBooleanWithString(client, backOffice, guichetier,
                            caissier, operationEntity.getTypeOpRoleV1());
                }

                String infosLibre = Tools.findFirstNonNullAndNotEmpty(transaction.getTransInfoLibre(),
                        operationEntity.getOperationDsg());
                transaction.setTransInfoLibre(infosLibre);
                DeviseEntity devise = null;

                if (devise == null)
                    devise = deviseRepository.findByDeviseCodeAlphaAndDeviseLangue("TND","fr");


                if (devise == null)
                    throw new MimException("CONF", 1);

                if (compteDonneur != null)
                    devise = deviseRepository
                            .findByDeviseCodeAlphaAndDeviseLangue("TND","fr");

                if (onus) {

                    insFinReceiver = instExploitant;

                    if (compteDonneur != null)/// !bClientPassager)
                        transaction.setSoldeAvant(compteService.getSoldeByIndicateur(compteDonneur).floatValue());

                    if (compteBeneficiaire != null)/// !bClientPassager)
                        transaction.setSoldeBeneficiaireAvant(
                                compteService.getSoldeByIndicateur(compteBeneficiaire).floatValue());

                    switch (transaction.getCodeOperation()) {
                        case "MSADISPR":
                            // walletDonneur=null;compteDonneur=null;walletBeneficiaire=null;compteBeneficiaire=null;
                            bBenPass = true;
                            bDoPass = true;
                            if (caissier && operateur.getCaisse() != null) {
                                transaction
                                        .setTransCaisseSoldeAvant(operateur.getCaisse().getCaisseSolde().floatValue());

                                caisseService.ajouterValeurACaisseSolde(operateur,
                                        BigDecimal.valueOf(transaction.getMontant() * -1));

                                transaction
                                        .setTransCaisseSoldeApres(operateur.getCaisse().getCaisseSolde().floatValue());

                            }

                            break;
                        case "MSADISPE":
                            // walletDonneur=null;compteDonneur=null;walletBeneficiaire=null;compteBeneficiaire=null;
                            bBenPass = true;
                            bDoPass = true;

                            if (caissier && operateur.getCaisse() != null) {
                                transaction
                                        .setTransCaisseSoldeAvant(operateur.getCaisse().getCaisseSolde().floatValue());
                                // compteService.ajouterValeurAIndicateur(compteBeneficiaire,
                                // Constantes.MILLIMES_INDICATEUR_SOLDE_CODE,
                                // BigDecimal.valueOf(transaction.getMontant()));

                                caisseService.ajouterValeurACaisseSolde(operateur,
                                        BigDecimal.valueOf(transaction.getMontant()));

                                transaction
                                        .setTransCaisseSoldeApres(operateur.getCaisse().getCaisseSolde().floatValue());

                            }

                            break;
                        // cashin pas de comm, l'agent est renumére
                        case "CASHIN":

                            if (!caissier)
                                throw new MimException("CONF", ExceptionConstantes.CONF.OPERATEUR_NON_CAISSIER);
                                
                                transBenClientRib = compteBeneficiaire.getCompteRib();

                                float montantTTC2 = (transaction.getMontant()
                                + transaction.getCommHT()
                                + transaction.getTva());
                            if (agent == null) {
                                bDoClient=false;
                                transaction
                                        .setTransCaisseSoldeAvant(operateur.getCaisse().getCaisseSolde().floatValue());
                                compteService.ajouterValeurAIndicateur(compteBeneficiaire,
                                        Constantes.MILLIMES_INDICATEUR_SOLDE_CODE,
                                        BigDecimal.valueOf(transaction.getMontant()));

                                caisseService.ajouterValeurACaisseSolde(operateur,
                                        BigDecimal.valueOf(transaction.getMontant()));

                                transaction
                                        .setTransCaisseSoldeApres(operateur.getCaisse().getCaisseSolde().floatValue());

                            } else {
if (walletAgent==null)
    throw new MimException("BUSINESS",ExceptionConstantes.BUSINESS.AGENT_NON_TROUVE);

      bDoClient=true;

                                transaction.setTelDonneur(walletAgent.getWalletNoTelGestion());

                                transaction.setSoldeAvant(compteService.getSoldeByIndicateur(walletAgent.getCompte()).floatValue());

                                compteService.ajouterValeurAIndicateur(walletAgent.getCompte(),
                                        Constantes.MILLIMES_INDICATEUR_SOLDE_CODE,
                                        BigDecimal.valueOf(
                                                // (transaction.getMontant() + transaction.getTransCommAgentPai()) * -1));
                                                montantTTC2 * -1));

                                transaction.setSoldeApres(compteService.getSoldeByIndicateur(walletAgent.getCompte()).floatValue());
                                
                                compteService.ajouterValeurAIndicateur(compteBeneficiaire,
                                        Constantes.MILLIMES_INDICATEUR_SOLDE_CODE,
                                        BigDecimal.valueOf(transaction.getMontant()));
                            }
                            transaction.setSoldeBeneficiaireApres(
                                compteService.getSoldeByIndicateur(compteBeneficiaire).floatValue());

                            break;
                        // cashout agent, agent rénuméré,
                        case "CASHOUT":
                            if (!caissier)
                                throw new MimException("CONF", ExceptionConstantes.CONF.OPERATEUR_NON_CAISSIER);
                                

                            float montantTTC = (transaction.getMontant()
                                    + transaction.getCommHT()
                                    + transaction.getTva())
                                    * -1;
                            bDoClient=true;
                            if (agent == null) {

                                transaction
                                        .setTransCaisseSoldeAvant(operateur.getCaisse().getCaisseSolde().floatValue());
                                caisseService.ajouterValeurACaisseSolde(operateur,
                                        BigDecimal.valueOf(transaction.getMontant() * -1));
                                transaction
                                        .setTransCaisseSoldeApres(operateur.getCaisse().getCaisseSolde().floatValue());
                                compteService.ajouterValeurAIndicateur(compteDonneur,
                                        Constantes.MILLIMES_INDICATEUR_SOLDE_CODE,
                                        BigDecimal.valueOf(montantTTC));

                            } else {
                                bBenClient=true;

                                if (walletAgent==null)
                                    throw new MimException("BUSINESS",ExceptionConstantes.BUSINESS.AGENT_NON_TROUVE);

                                transaction.setTelBeneficiaire(walletAgent.getWalletNoTelGestion());
                                transaction.setSoldeBeneficiaireAvant(compteService.getSoldeByIndicateur(walletAgent.getCompte()).floatValue());
                                
                                compteService.ajouterValeurAIndicateur(walletAgent.getCompte(),
                                        Constantes.MILLIMES_INDICATEUR_SOLDE_CODE,
                                        BigDecimal.valueOf(
                                                (transaction.getMontant())// + transaction.getTransCommAgentPai())
                                                ));
                                
                                transaction.setSoldeBeneficiaireApres(compteService.getSoldeByIndicateur(walletAgent.getCompte()).floatValue());

                                compteService.ajouterValeurAIndicateur(compteDonneur,
                                        Constantes.MILLIMES_INDICATEUR_SOLDE_CODE,
                                        BigDecimal.valueOf(montantTTC));
                                
                                transaction.setSoldeApres(compteService.getSoldeByIndicateur(compteDonneur).floatValue());
                                transaction.setTransBenPassTelMobileNo(walletBeneficiaire!=null?walletBeneficiaire.getWalletNoTelGestion():null);

                            }
                            transDoClientRib=compteDonneur.getCompteRib();
                            compteService.ajouterValeurAIndicateur(compteDonneur,
                                    Constantes.MILLIMES_INDICATEUR_PLAFOND_TRANSACTIONS_CODE,
                                    BigDecimal.valueOf(transaction.getMontant()));

                            compteService.ajouterValeurAIndicateur(compteDonneur,
                                    Constantes.MILLIMES_INDICATEUR_PLAFOND_CASHOUT_CODE,
                                    BigDecimal.valueOf(transaction.getMontant()));
                            break;




            case "TRANFOND":

            bBenClient=true;
            transaction.setTypeOpBoolQuiPaieCom("CLDO");


                compteService.ajouterValeurAIndicateur(compteDonneur,
                        Constantes.MILLIMES_INDICATEUR_PLAFOND_TRANSACTIONS_CODE,
                        BigDecimal.valueOf(transaction.getMontant()));

                compteService.ajouterValeurAIndicateur(compteBeneficiaire,
                        Constantes.MILLIMES_INDICATEUR_SOLDE_CODE,
                        BigDecimal.valueOf(transaction.getMontant()));

                compteService.ajouterValeurAIndicateur(compteDonneur,
                        Constantes.MILLIMES_INDICATEUR_SOLDE_CODE,
                        BigDecimal.valueOf((transaction.getMontant() +
                                transaction.getCommHT() +
                                transaction.getTva()) * -1));

                transaction.setSoldeBeneficiaireApres(
                                        compteService.getSoldeByIndicateur(compteBeneficiaire).floatValue());
                transaction.setSoldeApres(compteService.getSoldeByIndicateur(compteDonneur).floatValue());


                break;

            default:

                            compteService.ajouterValeurAIndicateur(compteDonneur,
                                    Constantes.MILLIMES_INDICATEUR_PLAFOND_TRANSACTIONS_CODE,
                                    BigDecimal.valueOf(transaction.getMontant()));

                            compteService.ajouterValeurAIndicateur(compteBeneficiaire,
                                    Constantes.MILLIMES_INDICATEUR_SOLDE_CODE,
                                    BigDecimal.valueOf(transaction.getMontant()));

                            compteService.ajouterValeurAIndicateur(compteDonneur,
                                    Constantes.MILLIMES_INDICATEUR_SOLDE_CODE,
                                    BigDecimal.valueOf((transaction.getMontant() +
                                            transaction.getCommHT() +
                                            transaction.getTva()) * -1));

                            break;
                    }

                
                    if (compteDonneur != null && agent==null) {
                        transaction.setSoldeApres(compteService.getSoldeByIndicateur(compteDonneur).floatValue());
                    }

                    // if (compteBeneficiaire != null)// && !bBenPass)/// !bClientPassager)
                    //     transaction.setSoldeBeneficiaireApres(
                    //             compteService.getSoldeByIndicateur(compteBeneficiaire).floatValue());

                    if (ppBEN != null) {
                        transaction.setNomBeneficiaire(ppBEN.getPpNom());
                        transaction.setPrenomBeneficiaire(ppBEN.getPpPrenom());
                    }

                    String[] nomPrenomRaison;
                    String[] nomPrenomBen;

                    String nomPass = null, prenomPass = null, identPass = null;
                    String nomPassBen = null, prenomPassBen = null, identPassBen = null;

                    if (transaction.getTransDoPassNomPrenom() != null) {
                        nomPrenomRaison = transaction.getTransDoPassNomPrenom().split("\\s+");
                        nomPass = nomPrenomRaison[0];
                        prenomPass = Tools.join(nomPrenomRaison, " ", 1, nomPrenomRaison.length);
                        identPass = transaction.getTransDoPassIdent();

                    }
                    OtpEntity otpEntity = null;
                    OtpHistEntity otp = null;
                    if (transaction.getTransBenPassNomPrenom() != null) {
                        nomPrenomBen = transaction.getTransBenPassNomPrenom().split("\\s+");
                        nomPassBen = nomPrenomBen[0];
                        prenomPassBen = Tools.join(nomPrenomBen, " ", 1, nomPrenomBen.length);
                        identPassBen = transaction.getTransBenPassIdent();

                        if (transaction.getTransOTP() != null && !transaction.getCodeOperation().equals("MSADISPR")) {
                            otpEntity = otpService.getOTPEntity(transaction.getTelDonneur(), transaction.getTransOTP(),
                                    onus);
                            otp = OtpHistEntity.builder()
                                    .otpNo(otpEntity.getOtpNo())
                                    .otpCreationDateTime(otpEntity.getOtpCreationDateTime())
                                    .otpExpireDelaiCommun(otpEntity.getOtpExpireDelaiCommun())
                                    .otpExpireDelaiSpecifique(otpEntity.getOtpExpireDelaiSpecifique())
                                    .otpMontAutorise(otpEntity.getOtpMontAutorise())
                                    .otpHistStatut(Constantes.Transaction.OTP_STATUT_CODE.CONSOMME)
                                    // .wallet(walletDonneur)
                                    .build();
                            otp = otpHistRepository.save(otp);
                            otp.setWallet(walletDonneur);
                            otpHistRepository.save(otp);
                            entityManager.remove(otpEntity);
                        }
                    }                    
                    BigDecimal bigDeCommHT = BigDecimal.valueOf(transaction.getCommHT());
                    BigDecimal bigDeTva = BigDecimal.valueOf(transaction.getTva());
                    BigDecimal bigCommTTC = bigDeCommHT.add(bigDeTva);

                    TransactionEntity transactionEntity = TransactionEntity
                            .builder()
                            .transCaisseSoldeAvant(BigDecimal.valueOf(transaction.getTransCaisseSoldeAvant()))
                            .transCaisseSoldeApres(BigDecimal.valueOf(transaction.getTransCaisseSoldeApres()))
                            .transDoClientSoldeAvant(bDoClient?BigDecimal.valueOf(transaction.getSoldeAvant()):null)
                            .transDoClientSoldeApres(bDoClient?BigDecimal.valueOf(transaction.getSoldeApres()):null)
    .transDoClientTelMobileno(bDoClient?transaction.getTelDonneur():null)
                            // .transDoPassPieceIdentNo(ppDO!=null?ppDO.getPpNoPieceIdentite():null)
                            .transDoPassPieceIdentNo(bDoPass ? identPass : null)
                            .transDoPassNom(bDoPass ? nomPass : null)
                            .transDoPassPrenom(bDoPass ? prenomPass : null)
                            .transDoPassTelMobileNo(walletDonneur!=null && !bDoClient? walletDonneur.getWalletNoTelGestion():null)

                            .transBenPassPieceIdentNo(bBenPass ? identPassBen : null)
                            .transBenPassNom(bBenPass ? nomPassBen : null)
                            .transBenPassPrenom(bBenPass ? prenomPassBen : null)
                            .transBenPassTelMobileNo(transaction.getTransBenPassTelMobileNo())

                            .transJetonEmisNo(otpEntity != null ? otpEntity.getOtpNo() : null)
                            .transJetonEmisExpireDate(
                                    otpEntity != null
                                            ? otpEntity.getOtpCreationDateTime()
                                                    .plusMinutes(otpEntity.getOtpExpireDelaiCommun())
                                            : null)
.transDoClientWalletNo( (walletDonneur != null &&  bDoClient ) ? (walletDonneur.getWalletNo() ): (walletAgent!=null?walletAgent.getWalletNo():null))
.transDoClientRib(bDoClient?transDoClientRib:null)

                            .transMontNominal(BigDecimal.valueOf(transaction.getMontant()))
                            .transBenClientTelMobileNo(transaction.getTelBeneficiaire())
                            .transBenClientSoldeAvant(BigDecimal.valueOf(transaction.getSoldeBeneficiaireAvant()))
                            .transBenClientSoldeApres(BigDecimal.valueOf(transaction.getSoldeBeneficiaireApres()))
    
.transBenClientWalletNo( (walletBeneficiaire != null && walletAgent==null ) ? (bBenClient?walletBeneficiaire.getWalletNo():null ): (walletAgent!=null?walletAgent.getWalletNo():null))

                            // .transBenClientWalletNo(
                            //         (walletBeneficiaire != null) ?  walletBeneficiaire.getWalletNo()
                            //                 : null)
.transBenClientRib(
    bBenClient?transBenClientRib:null)

                            .transCommHt(bigDeCommHT)
                            .transCommTva(bigDeTva)
                            // .transCommTtc(BigDecimal.valueOf(transaction.getTva() +
                            // transaction.getCommHT()))
                            .transCommTtc(bigCommTTC)
                            .transCommAgentPai(BigDecimal.valueOf(transaction.getTransCommAgentPai()))

                            .transProviderPaymentReference(ref)
                            .transReceiverPaymentReference(rpr)

                        //    .transPprDonneur(transaction.getPprDonneur())
                        //     .transPprBeneficiaire(transaction.getPprBeneficiaire())
                        //     .transRprDonneur(transaction.getPprBeneficiaire())
                        //     .transRprBeneficiaire(transaction.getPprDonneur())

                            // .transInfoLibre(transaction.getTransInfoLibre())
                            .transTypeOpLibLong(transaction.getTransInfoLibre())
                            .transRef(transaction.getTransReference())

                            .transDate(localDateTimeNow)
                            .transValeurDate(localDateTimeNow.toLocalDate())
                            .transComptableDate(localDateTimeNow.toLocalDate())
                            .transProviderChannel(transaction.getCanal())
                            .transQrcode(transaction.getQrCode())
                            // .transDoClientLettrageInfo(RefCalculator.generateRandomNumber(Constantes.Transaction.DOCLIENTLETTRAGEINFO_LENGTH))
                            .typeOpBoolQuiPaieCom(transaction.getTypeOpBoolQuiPaieCom())
                            .transDoClientLettrageInfo(transaction.getTransDoClientLettrageInfo())

                            .build();
                    log.info("transaction at: ", Instant.now().toString());

                    // throw new BusinessException("Operator is not authorized");
                    if (haveTheRequiredRoleV1) {

                        String strRequiredRoleV2 = operationEntity.getTypeOpRoleV2();
                        haveTheRequiredRoleV2 = true;
                        if (strRequiredRoleV2 != null) {
                            haveTheRequiredRoleV2 = checkBooleanWithString(client, backOffice, guichetier,
                                    caissier, strRequiredRoleV2);

                            if (haveTheRequiredRoleV2) {
                                statutTransEntity = statutTransRepository
                                        .findFirstByStatutTransCode(
                                                Constantes.Transaction.CodeStatut.Operation_terminee);

                                // transactionEntity
                                // // .setTransDate2V(LocalDateTime.now(ZoneId.of(Constantes.DEFAULT_TZ)));
                                // .setTransDate2V( localDateTimeNow) ;

                                transactionEntity.setTransGuichetierMatricule(matricule);
                                transactionEntity.setTransCaissierMatricule((agent == null) ? matricule : null);
                                transactionEntity.setTransCaisseNo(
                                        operateur.getCaisse() != null ? operateur.getCaisse().getCaisseCode() : null);
                                transactionEntity.setStatutTransCode(statutTransEntity.getStatutTransCode());
                                transaction.setStatusCode(Constantes.Transaction.CodeStatut.Operation_terminee);

                            } else {

                                statutTransEntity = statutTransRepository
                                        .findFirstByStatutTransCode(
                                                Constantes.Transaction.CodeStatut.Deuxieme_validation_necessaire);
                                transactionEntity.setTransGuichetierMatricule(matricule);
                                transactionEntity.setStatutTransCode(statutTransEntity.getStatutTransCode());

                                transaction.setStatusCode(
                                        Constantes.Transaction.CodeStatut.Deuxieme_validation_necessaire);

                            }
                        } // else de operationEntity.isTypeOpBoolDoubleValidation()
                        else {

                            statutTransEntity = statutTransRepository
                                    .findFirstByStatutTransCode(
                                            Constantes.Transaction.CodeStatut.Operation_terminee);

                            transactionEntity
                                    // .setTransDate2V(LocalDateTime.now(ZoneId.of(Constantes.DEFAULT_TZ)));
                                    .setTransDate2V(localDateTimeNow);

                            transactionEntity.setTransGuichetierMatricule(matricule);
                            transactionEntity.setTransCaissierMatricule((agent == null) ? matricule : null);
                            transactionEntity.setTransCaisseNo((operateur != null && operateur.getCaisse() != null)
                                    ? operateur.getCaisse().getCaisseCode()
                                    : null);

                            transactionEntity.setStatutTransCode(statutTransEntity.getStatutTransCode());

                            transaction.setStatusCode(Constantes.Transaction.CodeStatut.Operation_terminee);
                        }
                        // } //else de if (haveTheRequiredRoleV1) {

                    } else
                        throw new MimException("CONF",2," ");

                    transactionEntity.setDevise(devise);

                    TransactionEntity savedTransaction = transactionRepository.save(transactionEntity);

    savedTransaction.setWalletDoClient( (walletDonneur != null &&  bDoClient ) ? walletDonneur : (walletAgent!=null?walletAgent:null)) ;
    savedTransaction.setCompteDoClient( (compteDonneur != null &&  bDoClient ) ? compteDonneur : (walletAgent!=null?walletAgent.getCompte():null)) ;
    
    savedTransaction.setWalletBenClient( (walletBeneficiaire != null &&  bBenClient ) ? walletBeneficiaire : (walletAgent!=null?walletAgent:null)) ;
    savedTransaction.setCompteBenClient( (compteBeneficiaire != null &&  bBenClient ) ? compteBeneficiaire : (walletAgent!=null?walletAgent.getCompte():null)) ;




                    if (compteDonneur != null)
                        devise = deviseRepository
                        .findByDeviseCodeAlphaAndDeviseLangue("TND","fr");


                    savedTransaction.setDeviseCodeNum(devise.getDeviseCodeNum());
                    savedTransaction.setDeviseCodeAlpha(devise.getDeviseCodeAlpha());

                    PieceIdentiteEntity doPassTypePieceIdentDo = null;
                    if (bDoPass)
                        doPassTypePieceIdentDo = pieceIdentiteRepository
                                .findFirstByPieceIdentiteCode(transaction.getTransDoPassTypeIdent());

                    PieceIdentiteEntity typePieceIdentBenPass = null;
                    if (bBenPass)
                        typePieceIdentBenPass = pieceIdentiteRepository
                                .findFirstByPieceIdentiteCode(transaction.getTransBenPassTypeIdent());

                    // uniteGestionRepository
                    // .findFirstByUniteGestionCode(Constantes.Transaction.MillimeParams.CODE_UNITE_GESTION);

                    savedTransaction.setInsFinProvider(insFinProvider);
                    savedTransaction
                            .setInsFinProviderCodeNum(insFinProvider != null ? insFinProvider.getInsFinCode() : null);
                    savedTransaction.setInsFinProviderCodeAlpha(
                            insFinProvider != null ? insFinProvider.getInsFinCodeAlpha() : null);

                    savedTransaction.setInsFinReceiver(insFinReceiver);
                    savedTransaction
                            .setInsFinReceiverCodeNum(insFinReceiver != null ? insFinReceiver.getInsFinCode() : null);
                    savedTransaction.setInsFinReceiverCodeAlpha(
                            insFinReceiver != null ? insFinReceiver.getInsFinCodeAlpha() : null);

                    savedTransaction.setStatutTrans(statutTransEntity);
                    savedTransaction.setTypeOperation(operationEntity);
                    savedTransaction.setTypeOpCode(operationEntity.getOperationCode());
                    savedTransaction.setTransTypeOpLibCourt(operationEntity.getTypeOpLibCourt());

                    savedTransaction.setUniteGestionProvider(unitegEntity);
                    savedTransaction.setUniteGestionProviderCode(
                            unitegEntity != null ? unitegEntity.getUniteGestionCode() : null);

                    savedTransaction.setAgentPaiProvider(agent);
                    savedTransaction
                            .setAgentPaiProviderInsFinCode((agent != null) ? agent.getAgentPaiCodeEtabPai() : null);
                    savedTransaction.setAgentPaiProviderRegulateurCode(
                            (agent != null) ? agent.getAgentPaiCodeRegulateur() : null);

                    // savedTransaction.setTypePieceIdentBenPass(ppBEN.getPieceIdentite());
                    savedTransaction.setTypePieceIdentDoPass(bDoPass ? doPassTypePieceIdentDo : null);
                    savedTransaction.setTypePieceIdentDoPassCode(
                            (doPassTypePieceIdentDo != null) ? doPassTypePieceIdentDo.getPieceIdentiteCode() : null);

                    savedTransaction.setTypePieceIdentBenPass(typePieceIdentBenPass);
                    savedTransaction.setTypePieceIdentBenPassCode(
                            (typePieceIdentBenPass != null) ? typePieceIdentBenPass.getPieceIdentiteCode() : null);

                    transactionRepository.save(savedTransaction);
                    if (transaction.getCodeOperation().equals("MSADISPE")) {

                        MiseDispoEntity madsp = miseDispoService.createMiseDispoFromTrans(savedTransaction, operateur);
                        transaction.setTransOTP(madsp.getMiseDispoOtp());
                        savedTransaction.setTransJetonEmisNo(madsp.getMiseDispoOtp());
                    }
                    if (transaction.getCodeOperation().equals("MSADISPR")) {

                        savedTransaction.setTransJetonEmisNo(transaction.getTransOTP());

                        MiseDispoEntity madsp = miseDispoService.populateMiseDispoFromTrans(savedTransaction,
                                operateur);

                        miseDispoService.archiveMiseDispoFromTrans(madsp);
                        transaction.setTransOTP(madsp.getMiseDispoOtp());
                        savedTransaction.setTransJetonEmisNo(madsp.getMiseDispoOtp());
                    }

                    transactionService.notifierUtilisateur(transaction);
                    transaction.setTransId(savedTransaction.getTransId());
                    transaction.setTransDoClientLettrageInfo(savedTransaction.getTransDoClientLettrageInfo());
if (agent!=null){
    CommEntity comm=CommEntity.builder().commToAgentPaiMontant(savedTransaction.getTransCommAgentPai()).build();
    
    comm=commRepository.save(comm);    
    comm.setTransaction(savedTransaction);
    comm.setAgent(agent);

}

                    return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
                } else { // OFFUS cash out 11 et 13 si agence ///cash out 12 et 14 si agent

                    GenericMPaymentResponseModel genricMPpayRespModel = null;

                    // InsFinEntity insFinReceiver = insFinRepository
                    // .findFirstByInsFinCode(transaction.getInstitutionBenificiaire());
                    if (transaction.getCodeOperation().equals("CASHOUT")) {

                        genricMPpayRespModel = mbPaymentService.executeTrxWithOTP(transaction, operateur,
                                bClientMobile);

                        if (caissier && genricMPpayRespModel.getResultCode().equals("00")) {

                            float montantTTC = ((transaction.getMontant()
                                    // +transaction.getCommHT()
                                    // +transaction.getTva()
                                    * -1));
if (agent==null){
                            transaction.setTransCaisseSoldeAvant(operateur.getCaisse().getCaisseSolde().floatValue());
                            caisseService.ajouterValeurACaisseSolde(operateur, BigDecimal.valueOf(montantTTC));
                            transaction.setTransCaisseSoldeApres(operateur.getCaisse().getCaisseSolde().floatValue());
} else{
    if (walletAgent==null)
    throw new MimException("BUSINESS",ExceptionConstantes.BUSINESS.AGENT_NON_TROUVE);

transaction.setTelBeneficiaire(walletAgent.getWalletNoTelGestion());
transaction.setSoldeBeneficiaireAvant(compteService.getSoldeByIndicateur(walletAgent.getCompte()).floatValue());

compteService.ajouterValeurAIndicateur(walletAgent.getCompte(),
        Constantes.MILLIMES_INDICATEUR_SOLDE_CODE,
        BigDecimal.valueOf(
                (transaction.getMontant())// + transaction.getTransCommAgentPai())
                ));

transaction.setSoldeBeneficiaireApres(compteService.getSoldeByIndicateur(walletAgent.getCompte()).floatValue());

}
                        }

                        if (insFinReceiver == null && transaction.getTransOTP() != null)
                            insFinReceiver = otpService.getInstFinFromOTP(transaction.getTransOTP());

                        transaction.setPaymentReference(genricMPpayRespModel.getReceiverReference());
                        transaction.setReceiverReference(ref);
                        // transaction.setRprBeneficiaire(transaction.getPprBeneficiaire());
                        // transaction.setRprDonneur(transaction.getPprDonneur());

                        transaction.setTypeOpBoolQuiPaieCom("InsFin-"+insFinReceiver.getInsFinCode());// "CR"+instExploitant.getInsFinCode());

                    } else if (transaction.getCodeOperation().equals("TRANFOND")) {

                        genricMPpayRespModel = mbPaymentService.transferer(transaction,
                                compteDonneur, walletDonneur, operateur, bClientMobile);

                    } else if (transaction.getCodeOperation().equals("PAIEMENT")) {

                        genricMPpayRespModel = mbPaymentService.payerFacture(transaction,
                                compteDonneur, walletDonneur, operateur, bClientMobile);

                    } else if (transaction.getCodeOperation().equals("PAIECOMM")) {

                        genricMPpayRespModel = mbPaymentService.payerCommercant(transaction,
                                compteDonneur, walletDonneur, operateur, bClientMobile);

                    }

                    if (genricMPpayRespModel == null)
                        throw new MimException("BUSINESS",ExceptionConstantes.BUSINESS.REPONSE_SWITCH_ERR);


                    if (genricMPpayRespModel.getResultCode().equals("00")) {
                        String transRef = encryptionService.encrypt(transaction.getTransReference(), 60);

                        TransactionEntity tran = transactionRepository
                                .findFirstByTransRef(transRef);

                        if (tran != null)
                            transaction.setStatusCode(tran.getStatutTrans().getStatutTransCode());
                        else
                            throw new MimException("BUSINESS", 4, genricMPpayRespModel.getDescription(),
                                    transaction.getTransReference());

                        // add for cash out to be checked on transfert
                        fillTransaction(tran,
                                transaction,
                                devise,
                                compteDonneur, bBenPass, bDoPass,
                                insFinReceiver, // institution donneur
                                insFinProvider, // institution beneficiaire
                                statutTransEntity,
                                operationEntity,
                                unitegEntity,
                                agent,
                                walletAgent,
                                haveTheRequiredRoleV1, caissier, client, backOffice,
                                guichetier, haveTheRequiredRoleV2, matricule, operateur);
                        // transactionRepository.save(savedTransaction);

                        transactionService.notifierUtilisateur(transaction);
                        return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
                    } else { // result code is != 00
                        log.info(genricMPpayRespModel.getDescription());

                        // String exceptionCode= "S10"+genricMPpayRespModel.getResultCode();
                        throw new MimException("SWITCH", genricMPpayRespModel.getDescription());

                        // return
                        // ResponseEntity.status(HttpStatus.BAD_REQUEST).body(genricMPpayRespModel.getResultCode());
                    }

                }
            } // transaction is null
            else
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(transaction);

        } catch (RetryableException e) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();

            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body("Connexion refusée");
        } catch (MimException bex) {

            List<MessageErreurEntity> listOfmsgError = messageErreurService.getByMimException(bex);

            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(listOfmsgError);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body(e.getMessage());
        }
    }

    private TransactionEntity fillTransaction(TransactionEntity savedTransaction,
            Transaction2Model transaction,
            DeviseEntity devise,
            CompteEntity compteDonneur, boolean bBenPass, boolean bDoPass,
            InsFinEntity insFinProvider,
            InsFinEntity insFinReceiver,
            StatutTransEntity statutTransEntity,
            TypeOpEntity operationEntity,
            UniteGestionEntity unitegEntity,
            AgentEntity agent,
            WalletEntity walletAgent,


            boolean haveTheRequiredRoleV1, boolean caissier, boolean client, boolean backOffice,
            boolean guichetier, boolean haveTheRequiredRoleV2, String matricule, RoleEntity operateur

    ) throws Exception {

        if (haveTheRequiredRoleV1) {
            LocalDateTime localDateTimeNow = LocalDateTime.now(ZoneId.of(Constantes.DEFAULT_TZ));

            String strRequiredRoleV2 = operationEntity.getTypeOpRoleV2();
            haveTheRequiredRoleV2 = true;
            if (strRequiredRoleV2 != null) {
                haveTheRequiredRoleV2 = checkBooleanWithString(client, backOffice, guichetier,
                        caissier, strRequiredRoleV2);

                if (haveTheRequiredRoleV2) {
                    statutTransEntity = statutTransRepository
                            .findFirstByStatutTransCode(
                                    Constantes.Transaction.CodeStatut.Operation_terminee);

                    // transactionEntity
                    // // .setTransDate2V(LocalDateTime.now(ZoneId.of(Constantes.DEFAULT_TZ)));
                    // .setTransDate2V( localDateTimeNow) ;

                    savedTransaction.setTransGuichetierMatricule(matricule);
                    savedTransaction.setTransCaissierMatricule((agent == null) ? matricule : null);
                    savedTransaction.setTransCaisseNo(
                            operateur.getCaisse() != null ? operateur.getCaisse().getCaisseCode() : null);

                    savedTransaction.setStatutTransCode(statutTransEntity.getStatutTransCode());
                    transaction.setStatusCode(Constantes.Transaction.CodeStatut.Operation_terminee);

                } else {

                    statutTransEntity = statutTransRepository
                            .findFirstByStatutTransCode(
                                    Constantes.Transaction.CodeStatut.Deuxieme_validation_necessaire);
                    savedTransaction.setTransGuichetierMatricule(matricule);
                    savedTransaction.setStatutTransCode(statutTransEntity.getStatutTransCode());

                    transaction.setStatusCode(
                            Constantes.Transaction.CodeStatut.Deuxieme_validation_necessaire);

                }
            } // else de operationEntity.isTypeOpBoolDoubleValidation()
            else {

                statutTransEntity = statutTransRepository
                        .findFirstByStatutTransCode(
                                Constantes.Transaction.CodeStatut.Operation_terminee);

                savedTransaction
                        // .setTransDate2V(LocalDateTime.now(ZoneId.of(Constantes.DEFAULT_TZ)));
                        .setTransDate2V(localDateTimeNow);

                savedTransaction.setTransGuichetierMatricule(matricule);
                savedTransaction.setTransCaissierMatricule((agent == null) ? matricule : null);
                savedTransaction.setTransCaisseNo(
                        (operateur != null && operateur.getCaisse() != null) ? operateur.getCaisse().getCaisseCode()
                                : null);

                savedTransaction.setStatutTransCode(statutTransEntity.getStatutTransCode());

                transaction.setStatusCode(Constantes.Transaction.CodeStatut.Operation_terminee);

            }
            // } //else de if (haveTheRequiredRoleV1) {
            savedTransaction.setTransProviderChannel(transaction.getCanal());
            savedTransaction.setTransDoClientTelMobileno(bDoPass ? null : transaction.getTelDonneur());
            if ( caissier )
            if ( agent==null ) {
                savedTransaction.setTransCaisseSoldeAvant(BigDecimal.valueOf(transaction.getTransCaisseSoldeAvant()));
                savedTransaction.setTransCaisseSoldeApres(BigDecimal.valueOf(transaction.getTransCaisseSoldeApres()));

            }else{ //cas 

                if (transaction.getCodeOperation().equals("CASHOUT")) { ///cas 12-14
                    savedTransaction.setTransBenClientTelMobileNo(transaction.getTelBeneficiaire());
                    savedTransaction.setTransBenClientSoldeAvant(BigDecimal.valueOf(transaction.getSoldeBeneficiaireAvant()));
                    savedTransaction.setTransBenClientSoldeApres(BigDecimal.valueOf(transaction.getSoldeBeneficiaireApres()));

                    savedTransaction.setTransBenClientWalletNo( walletAgent.getWalletNo());
                    savedTransaction.setTransBenClientRib( walletAgent.getCompte().getCompteRib());


                    savedTransaction.setTransDoPassPieceIdentNo( savedTransaction.getTransBenPassPieceIdentNo());
                    savedTransaction.setTransDoPassNom(savedTransaction.getTransBenPassNom());
                    savedTransaction.setTransDoPassPrenom(savedTransaction.getTransBenPassPrenom());
                    //savedTransaction.setTransDoPassTelMobileNo(savedTransaction.getTransBenPassTelMobileNo());

                    //savedTransaction.setTypePieceIdentDoPass(savedTransaction.getTypePieceIdentBenPass());
                    transaction.setTransDoPassTypeIdent(transaction.getTransBenPassTypeIdent() );
                    savedTransaction.setTransBenPassTelMobileNo(savedTransaction.getTransDoPassTelMobileNo());
                }
            }
        } else
            throw new MimException("CONF", ExceptionConstantes.CONF.OPERATEUR_NON_AUTORISE );

        // uniteGestionRepository
        // .findFirstByUniteGestionCode(Constantes.Transaction.MillimeParams.CODE_UNITE_GESTION);

        if (compteDonneur != null)
            devise = deviseRepository
            .findByDeviseCodeAlphaAndDeviseLangue("TND","fr");

        savedTransaction.setDeviseCodeNum(devise.getDeviseCodeNum());
        savedTransaction.setDeviseCodeAlpha(devise.getDeviseCodeAlpha());

        // InsFinEntity insFinReceiver = insFinRepository
        // .findFirstByInsFinCode(transaction.getInstitutionBenificiaire());

        PieceIdentiteEntity doPassTypePieceIdentDo = null;
        if (bDoPass)
            doPassTypePieceIdentDo = pieceIdentiteRepository
                    .findFirstByPieceIdentiteCode(transaction.getTransDoPassTypeIdent());

        PieceIdentiteEntity typePieceIdentBenPass = null;
        if (bBenPass)
            typePieceIdentBenPass = pieceIdentiteRepository
                    .findFirstByPieceIdentiteCode(transaction.getTransBenPassTypeIdent());

        // uniteGestionRepository
        // .findFirstByUniteGestionCode(Constantes.Transaction.MillimeParams.CODE_UNITE_GESTION);

        savedTransaction.setInsFinProvider(insFinProvider);
        savedTransaction.setInsFinProviderCodeNum(insFinProvider != null ? insFinProvider.getInsFinCode() : null);
        savedTransaction
                .setInsFinProviderCodeAlpha(insFinProvider != null ? insFinProvider.getInsFinCodeAlpha() : null);

        savedTransaction.setInsFinReceiver(insFinReceiver);
        savedTransaction.setInsFinReceiverCodeNum(insFinReceiver != null ? insFinReceiver.getInsFinCode() : null);
        savedTransaction
                .setInsFinReceiverCodeAlpha(insFinReceiver != null ? insFinReceiver.getInsFinCodeAlpha() : null);

        savedTransaction.setStatutTrans(statutTransEntity);
        savedTransaction.setTypeOperation(operationEntity);
        savedTransaction.setTypeOpCode(operationEntity.getOperationCode());
        savedTransaction.setTransTypeOpLibCourt(operationEntity.getTypeOpLibCourt());

        savedTransaction.setUniteGestionProvider(unitegEntity);
        savedTransaction.setUniteGestionProviderCode(unitegEntity != null ? unitegEntity.getUniteGestionCode() : null);

        savedTransaction.setAgentPaiProvider(agent);
        savedTransaction.setAgentPaiProviderInsFinCode((agent != null) ? agent.getAgentPaiCodeEtabPai() : null);
        savedTransaction.setAgentPaiProviderRegulateurCode((agent != null) ? agent.getAgentPaiCodeRegulateur() : null);

        // savedTransaction.setTypePieceIdentBenPass(ppBEN.getPieceIdentite());
        savedTransaction.setTypePieceIdentDoPass(bDoPass ? doPassTypePieceIdentDo : null);
        savedTransaction.setTypePieceIdentDoPassCode(
                (doPassTypePieceIdentDo != null) ? doPassTypePieceIdentDo.getPieceIdentiteCode() : null);

        savedTransaction.setTypePieceIdentBenPass(typePieceIdentBenPass);
        savedTransaction.setTypePieceIdentBenPassCode(
                (typePieceIdentBenPass != null) ? typePieceIdentBenPass.getPieceIdentiteCode() : null);

        // transaction.setTransDoClientLettrageInfo(savedTransaction.getTransDoClientLettrageInfo());

        /////////////////////////////
        // transaction.setPaymentReference(genricMPpayRespModel.getReceiverReference());
        // transaction.setReceiverReference(ref);
        // transaction.setRprBeneficiaire(transaction.getPprDonneur());
        // transaction.setRprDonneur(transaction.getPprBeneficiaire());

        savedTransaction.setTransProviderPaymentReference(transaction.getPaymentReference());
        savedTransaction.setTransReceiverPaymentReference(transaction.getReceiverReference());
        //savedTransaction.setTransRprBeneficiaire(transaction.getRprBeneficiaire());
        //savedTransaction.setTransRprDonneur(transaction.getRprDonneur());
        savedTransaction.setTransTypeOpLibLong(transaction.getTransInfoLibre());
        savedTransaction.setTypeOpBoolQuiPaieCom(transaction.getTypeOpBoolQuiPaieCom());

        return savedTransaction;
    }

    public boolean checkBooleanWithString(boolean isClient, boolean isBackoffice, boolean isGuichetier,
            boolean isCaissier, String s1) {

        if ("client".equals(s1)) {
            return isClient;
        } else if ("backoffice".equals(s1)) {
            return isBackoffice;
        } else if ("guichetier".equals(s1)) {
            return isGuichetier;
        } else if ("caissier".equals(s1)) {
            return isCaissier;
        } else {
            return false;
        }
    }

    public static Map<String, String> convertMapValuesToString(Map<String, Object> inputMap) {
        Map<String, String> result = new HashMap<>();

        for (Map.Entry<String, Object> entry : inputMap.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            result.put(key, String.valueOf(value));
        }

        return result;
    }

    String getMontantEnLettres(Transaction2Model trans) {

        if (trans.getMontantEnLettres() == null)
            return "{}";
        JsonParser parser = JsonParserFactory.getJsonParser();
        Map<String, Object> queryMap2 = parser.parseMap(trans.getMontantEnLettres());

        float montantttc = (trans.getMontant() + trans.getCommHT() + trans.getTva());
        montantttc = Precision.round(montantttc, 0);

        Map<String, String> queryMap = convertMapValuesToString(queryMap2);
        String millimeCents = queryMap.get("millimeCents");
        String strFormat = millimeCents != null ? "%." + millimeCents + "f" : "%.3f";
        int nbreApresLaVirgule = Integer.parseInt(millimeCents);
        double result = Math.pow(10, nbreApresLaVirgule);
        int diviseur = Double.valueOf(result).intValue();
        trans.setMontantEnLettres(String.format(strFormat, montantttc / (diviseur)));

        queryMap.put("montantInput", trans.getMontantEnLettres());
        // queryMap.put("devise" , trans.getMontantEnLettres());

        // = new HashMap<>();
        // queryMap.put("montantInput" , trans.getMontantEnLettres());
        // queryMap.put("langueInput" , "fr");
        // queryMap.put("currencyInput" , "Dinar(s)");
        // queryMap.put("millimeCentimeInput" , "Millime(s)");
        // queryMap.put("millimeCents" , "3");

        String resp = transactionService.getMontantEnLettres(queryMap);

        ArrayList values = null;
        String words = null;
        Map<String, Object> response = null;
        try {
            response = parser.parseMap(resp);

            words = (String) response.get("words");

            return words;
        } catch (Exception e) {

            e.printStackTrace();
            return "";
        }

    }

    @GetMapping("/deuxvalid")
    public ResponseEntity<Object> update(
            @RequestParam("transReference") String transReference,
            @RequestParam("codeStatutTrans") String codeStatutTrans

    ) throws Exception {

        TransactionEntity trans = null;
        StatutTransEntity statutTransEntity;

        try {
            trans = transactionRepository.findFirstByTransRef(transReference);

            if (trans == null)
                throw new MimException("BUSINESS",ExceptionConstantes.BUSINESS.TRANSACTION_NON_TROUVEE);


            TypeOpEntity operationEntity = trans.getTypeOperation();
            if (operationEntity == null)
                throw new MimException("BUSINESS",ExceptionConstantes.BUSINESS.TYPE_OP_NONTROUVEE);


            if (trans.getStatutTrans().getStatutTransCode()
                    .equals(Transaction.CodeStatut.Deuxieme_validation_necessaire)) {
                statutTransEntity = statutTransRepository
                        .findFirstByStatutTransCode(codeStatutTrans);
                LocalDateTime localDateTimeNow = LocalDateTime.now(ZoneId.of(Constantes.DEFAULT_TZ));
                // ZonedDateTime zonedDateTimeNow =
                // localDateTimeNow.atZone(ZoneId.of("Africa/Tunis"));

                if (statutTransEntity != null) {
                    trans.setStatutTrans(statutTransEntity);
                    trans.setStatutTransCode(statutTransEntity.getStatutTransCode());
                }
                trans.setTransDate2V(localDateTimeNow);

                // .setTransDate2V(LocalDateTime.now(ZoneId.of(Constantes.DEFAULT_TZ)));

                RoleEntity operateur = null;
                Map<String, List<String>> attributes = KeycloakHelper.getUserAttributes();
                if (attributes != null && attributes.size() > 0) {
                    String matricule = attributes.get("matricule").get(0);
                    trans.setTransCaissierMatricule(matricule);

                    if (matricule != null) {
                        operateur = roleRepository.findFirstByRoleMatricule(matricule);

                        boolean caissier = operateur.isRoleBoolCaissier();
                        boolean guichetier = operateur.isRoleBoolGuichetier();
                        boolean actif = operateur.isRoleBoolStatut();
                        boolean client = operateur.isRoleBoolClient();
                        boolean backOffice = operateur.isRoleBoolBackOffice();

                        trans.setTransCaisseNo(
                                operateur.getCaisse() != null ? operateur.getCaisse().getCaisseCode() : null);

                        String strRequiredRoleV2 = operationEntity.getTypeOpRoleV2();
                        boolean haveTheRequiredRoleV2 = true;
                        if (strRequiredRoleV2 != null)
                            haveTheRequiredRoleV2 = checkBooleanWithString(client, backOffice, guichetier, caissier,
                                    operationEntity.getTypeOpRoleV2());

                        if (!actif || !haveTheRequiredRoleV2)
                            throw new MimException("CONF",2," ");
                    }
                    transactionService.update(trans.getTransId(), trans);
                } else
                    throw new MimException("CONF",6);


            } else
                throw new MimException("BUSINESS",ExceptionConstantes.BUSINESS.STATUT_TRANS_ERR);

        } catch (SQLException e) {
            log.info(e.getMessage());
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(e.getMessage());
        } catch (Exception e) {

            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(e.getMessage());
        }
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(trans);
    }

    DelegationOperationEntity operateurIsAuthorized(TypeOpEntity operationEntity, NiveauCompteEntity niveau)
            throws MimException {
        RoleEntity operateur = null;
        Map<String, List<String>> attributes = KeycloakHelper.getUserAttributes();
        if (attributes == null)
            return null;

        if (attributes.size() == 0)
            throw new MimException("CONF", 9);


        List<String> matricules = attributes.get("matricule");
        List<String> users = attributes.get("user");

        if (matricules == null && users == null)
            throw new MimException("CONF", 9);


        if (matricules != null) {
            operateur = roleRepository.findFirstByRoleMatricule(matricules.get(0));

            if (operateur == null)
                throw new MimException("CONF", 6);


            boolean actif = operateur.isRoleBoolStatut();
            if (!actif)
                throw new MimException("CONF", 2, matricules.get(0));

            CaisseEntity caisse = operateur.getCaisse();
            AgentEntity agentPai = operateur.getAgentPai();

            if (caisse == null && agentPai == null)
                throw new MimException("CONF", 6);


            if (caisse != null && agentPai == null)
                return null;

            if (operateur.getUniteGestion() == null && agentPai == null)
                throw new MimException("CONF", 2, matricules.get(0));


            CategorieAgentPaiEntity categorieAgent = operateur.getAgentPai().getCategorieAgentPai();
            DelegationOperationEntity deleg = null;
            if (niveau == null)
                deleg = delegOpRepo.findFirstByCategorieAgentPaiAndTypeOperation(categorieAgent, operationEntity);
            else
                deleg = delegOpRepo.findFirstByNiveauCompteAndCategorieAgentPaiAndTypeOperation(niveau, categorieAgent,
                        operationEntity);

            if (operationEntity == null)
                return null;

            if (deleg == null)
                throw new MimException("CONF", 2, matricules.get(0));

            boolean caissier = operateur.isRoleBoolCaissier();
            boolean guichetier = operateur.isRoleBoolGuichetier();
            boolean client = operateur.isRoleBoolClient();
            boolean backOffice = operateur.isRoleBoolBackOffice();

            String strRequiredRoleV2 = operationEntity.getTypeOpRoleV2();
            boolean haveTheRequiredRoleV2 = true;
            if (strRequiredRoleV2 != null)
                haveTheRequiredRoleV2 = checkBooleanWithString(client, backOffice, guichetier, caissier,
                        operationEntity.getTypeOpRoleV2());

            if (!actif || !haveTheRequiredRoleV2)
                throw new MimException("CONF",ExceptionConstantes.CONF.OPERATEUR_NON_AUTORISE);


            return deleg;
        }

        else {

            return null;
        }

    }

    String getMontantEnLettresFromRequest(String strJsonRequest) {
        // {montantInput: '5656', langueInput: 'fr', currencyInput: 'Dinars',
        // millimeCentimeInput: 'Millimes', millimeCents: '3'}

        if (strJsonRequest == null)
            return "{}";

        JsonParser parser = JsonParserFactory.getJsonParser();
        Map<String, Object> queryMap2 = null;
        try {
            queryMap2 = parser.parseMap(strJsonRequest);
        } catch (Exception ex) {
            return strJsonRequest;
        }

        Map<String, String> queryMap = convertMapValuesToString(queryMap2);
        queryMap.put("montantInput", queryMap.get("montantInput"));
        String resp = transactionService.getMontantEnLettres(queryMap);
        String words = null;
        Map<String, Object> response = null;
        try {
            response = parser.parseMap(resp);
            words = (String) response.get("words");

            return words;
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    @GetMapping(value = "/doc/genrecu2tiers", produces = MediaType.APPLICATION_PDF_VALUE)
    ResponseEntity<byte[]> getReceipt2tDocument(
            HttpServletRequest req,
            // @PathVariable Long transactionid
            @RequestParam(value = "duplicata", required = false) String duplicata,
            @RequestParam(value = "titre", required = false) String titre,

            @RequestParam(value = "codeLang", required = false) String codeLang,
            @RequestParam(value = "idPartie1", required = false) String idPartie1,
            @RequestParam(value = "idPartie2", required = false) String idPartie2,
            @RequestParam(value = "attributsP1", defaultValue = "[]") String attributsP1,
            @RequestParam(value = "attributsP2", defaultValue = "[]") String attributsP2,
            @RequestParam(value = "attributsHeader", defaultValue = "[]") String attributsHeader,
            @RequestParam(value = "attributsFooter", defaultValue = "[]") String attributsFooter,

            @RequestParam(value = "montantEnLettres", defaultValue = "undefined") String montantEnLettres,

            @RequestParam(value = "institution", defaultValue = "undefined") String institution,
            @RequestParam(value = "codeInstitution", defaultValue = "undefined") String codeInstitution,

            @RequestParam(value = "nomAgence", defaultValue = "undefined") String nomAgence,
            @RequestParam(value = "codeAgence", defaultValue = "undefined") String codeAgence,
            @RequestParam(value = "nomAgent", defaultValue = "undefined") String nomAgent,
            @RequestParam(value = "codeAgent", defaultValue = "undefined") String codeAgent,
            @RequestParam(value = "nomGuichetier", defaultValue = "undefined") String nomGuichetier,
            @RequestParam(value = "matriculeGuichetier", defaultValue = "undefined") String matriculeGuichetier,
            @RequestParam(value = "referenceTransaction", defaultValue = "undefined") String referenceTransaction,
            @RequestParam(value = "horodatage", defaultValue = "undefined") String horodatage,
            @RequestParam(value = "telephone", defaultValue = "undefined") String telephone,
            @RequestParam(value = "typePieceIdentite", defaultValue = "undefined") String typePieceIdentite,
            @RequestParam(value = "numeroPieceIdentite", defaultValue = "undefined") String numeroPieceIdentite,
            @RequestParam(value = "nomPrenomRaisonSociale", defaultValue = "undefined") String nomPrenomRaisonSociale,
            @RequestParam(value = "bfNomPrenomRaisonSociale", defaultValue = "undefined") String bfNomPrenomRaisonSociale,
            @RequestParam(value = "bfWalletNoTelGestion", defaultValue = "undefined") String bfWalletNoTelGestion,

            @RequestParam(value = "bfTypePersonne", defaultValue = "undefined") String bfTypePersonne,
            @RequestParam(value = "bfPieceIdentite", defaultValue = "undefined") String bfPieceIdentite,
            @RequestParam(value = "bfNumPiece", defaultValue = "undefined") String bfNumPiece,
            @RequestParam(value = "bfNiveauCompte", defaultValue = "undefined") String bfNiveauCompte,
            @RequestParam(value = "noWallet", defaultValue = "undefined") String noWallet,
            @RequestParam(value = "noWalletBen", defaultValue = "undefined") String noWalletBen,
            @RequestParam(value = "niveauCompte", defaultValue = "undefined") String niveauCompte,
            @RequestParam(value = "soldeAvantOperation", defaultValue = "undefined") String soldeAvantOperation,

            @RequestParam(value = "commissionsTTC", defaultValue = "undefined") String commissionsTTC,
            @RequestParam(value = "commissions", defaultValue = "undefined") String commissions,
            @RequestParam(value = "tva", defaultValue = "undefined") String tva,


            @RequestParam(value = "total", defaultValue = "undefined") String total,
            @RequestParam(value = "devise", defaultValue = "") String devise,
            @RequestParam(value = "montantNominal", defaultValue = "undefined") String montantNominal,
            @RequestParam(value = "description", defaultValue = "undefined") String description,
            @RequestParam(value = "soldeApresOperation", defaultValue = "undefined") String soldeApresOperation,
            @RequestParam(value = "dateSignature", defaultValue = "undefined") String dateSignature

    ) throws MimException {

        Map<String, String> queryMap = new HashMap<>();

        String montanEnTTeLettre = getMontantEnLettresFromRequest(montantEnLettres);
        queryMap.put("attributsP1", attributsP1);
        queryMap.put("attributsP2", attributsP2);
        queryMap.put("attributsHeader", attributsHeader);
        queryMap.put("attributsFooter", attributsFooter);

        queryMap.put("montantEnLettres", montanEnTTeLettre);

        queryMap.put("duplicata", duplicata);
        queryMap.put("codeLang", codeLang);
        queryMap.put("titre", titre);
        queryMap.put("idPartie1", idPartie1);
        queryMap.put("idPartie2", idPartie2);

        queryMap.put("institution", institution);
        queryMap.put("codeInstitution", codeInstitution);
        queryMap.put("nomAgence", nomAgence);
        queryMap.put("codeAgence", codeAgence);
        queryMap.put("nomAgent", nomAgent);
        queryMap.put("codeAgent", codeAgent);
        queryMap.put("nomGuichetier", nomGuichetier);
        queryMap.put("matriculeGuichetier", matriculeGuichetier);
        queryMap.put("referenceTransaction", referenceTransaction);
        queryMap.put("horodatage", horodatage);
        queryMap.put("telephone", telephone);
        queryMap.put("typePieceIdentite", typePieceIdentite);
        queryMap.put("numeroPieceIdentite", numeroPieceIdentite);
        queryMap.put("nomPrenomRaisonSociale", nomPrenomRaisonSociale);

        queryMap.put("bfNomPrenomRaisonSociale", bfNomPrenomRaisonSociale);
        queryMap.put("bfWalletNoTelGestion", bfWalletNoTelGestion);

        queryMap.put("bfTypePersonne", bfTypePersonne);
        queryMap.put("bfPieceIdentite", bfPieceIdentite);
        queryMap.put("bfNumPiece", bfNumPiece);
        queryMap.put("bfNiveauCompte", bfNiveauCompte);

        queryMap.put("commissionsTTC", commissionsTTC);
        queryMap.put("commissions", commissions);
        queryMap.put("tva", tva);


        queryMap.put("total", total);

        queryMap.put("noWalletBen", noWalletBen);
        queryMap.put("noWallet", noWallet);
        queryMap.put("niveauCompte", niveauCompte);
        queryMap.put("soldeAvantOperation", soldeAvantOperation);
        queryMap.put("devise", devise);
        queryMap.put("montantNominal", montantNominal);
        queryMap.put("description", description);
        queryMap.put("soldeApresOperation", soldeApresOperation);
        queryMap.put("dateSignature", dateSignature);

        Response resp = transactionService.getReceipt2t(queryMap);
        if (resp == null) {
            log.info("Receipt genration error");
            throw new MimException("BUSINESS",ExceptionConstantes.BUSINESS.GEN_RECU_ERR);

        }

        Path f2 = Path.of("ydocuments", typePieceIdentite, numeroPieceIdentite, "receipts");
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

    @GetMapping(value = "/doc/transfonds", produces = MediaType.APPLICATION_PDF_VALUE)
    ResponseEntity<byte[]> getTransFondsReceiptDocument(
            HttpServletRequest req,
            // @PathVariable Long transactionid
            @RequestParam("duplicata") String duplicata,

            @RequestParam("montantEnLettres") String montantEnLettres,

            @RequestParam("institution") String institution,
            @RequestParam("codeInstitution") String codeInstitution,

            @RequestParam("nomAgence") String nomAgence,
            @RequestParam("codeAgence") String codeAgence,
            @RequestParam("nomAgent") String nomAgent,
            @RequestParam("codeAgent") String codeAgent,
            @RequestParam("nomGuichetier") String nomGuichetier,
            @RequestParam("matriculeGuichetier") String matriculeGuichetier,
            @RequestParam("referenceTransaction") String referenceTransaction,
            @RequestParam("horodatage") String horodatage,
            @RequestParam("telephone") String telephone,
            @RequestParam("typePieceIdentite") String typePieceIdentite,
            @RequestParam("numeroPieceIdentite") String numeroPieceIdentite,
            @RequestParam("nomPrenomRaisonSociale") String nomPrenomRaisonSociale,
            @RequestParam("bfNomPrenomRaisonSociale") String bfNomPrenomRaisonSociale,
            @RequestParam("bfWalletNoTelGestion") String bfWalletNoTelGestion,

            @RequestParam("bfTypePersonne") String bfTypePersonne,
            @RequestParam("bfPieceIdentite") String bfPieceIdentite,
            @RequestParam("bfNumPiece") String bfNumPiece,
            @RequestParam("bfNiveauCompte") String bfNiveauCompte,
            @RequestParam("noWallet") String noWallet,
            @RequestParam("noWalletBen") String noWalletBen,
            @RequestParam("niveauCompte") String niveauCompte,
            @RequestParam("soldeAvantOperation") String soldeAvantOperation,

            @RequestParam("commissionsTTC") String commissionsTTC,
            @RequestParam("commissions") String commissions,
            @RequestParam("tva") String tva,


            @RequestParam("total") String total,
            @RequestParam("devise") String devise,
            @RequestParam("montantNominal") String montantNominal,
            @RequestParam("description") String description,
            @RequestParam("soldeApresOperation") String soldeApresOperation,
            @RequestParam("dateSignature") String dateSignature) throws MimException {
        Map<String, String> queryMap = new HashMap<>();

        String montanEnTTeLettre = getMontantEnLettresFromRequest(montantEnLettres);
        queryMap.put("montantEnLettres", montanEnTTeLettre);
        queryMap.put("duplicata", duplicata);

        queryMap.put("institution", institution);
        queryMap.put("codeInstitution", codeInstitution);
        queryMap.put("nomAgence", nomAgence);
        queryMap.put("codeAgence", codeAgence);
        queryMap.put("nomAgent", nomAgent);
        queryMap.put("codeAgent", codeAgent);
        queryMap.put("nomGuichetier", nomGuichetier);
        queryMap.put("matriculeGuichetier", matriculeGuichetier);
        queryMap.put("referenceTransaction", referenceTransaction);
        queryMap.put("horodatage", horodatage);
        queryMap.put("telephone", telephone);
        queryMap.put("typePieceIdentite", typePieceIdentite);
        queryMap.put("numeroPieceIdentite", numeroPieceIdentite);
        queryMap.put("nomPrenomRaisonSociale", nomPrenomRaisonSociale);

        queryMap.put("bfNomPrenomRaisonSociale", bfNomPrenomRaisonSociale);
        queryMap.put("bfWalletNoTelGestion", bfWalletNoTelGestion);

        queryMap.put("bfTypePersonne", bfTypePersonne);
        queryMap.put("bfPieceIdentite", bfPieceIdentite);
        queryMap.put("bfNumPiece", bfNumPiece);
        queryMap.put("bfNiveauCompte", bfNiveauCompte);

        queryMap.put("commissionsTTC", commissionsTTC);
        queryMap.put("commissions", commissions);
        queryMap.put("tva", tva);


        queryMap.put("total", total);

        queryMap.put("noWalletBen", noWalletBen);
        queryMap.put("noWallet", noWallet);
        queryMap.put("niveauCompte", niveauCompte);
        queryMap.put("soldeAvantOperation", soldeAvantOperation);
        queryMap.put("devise", devise);
        queryMap.put("montantNominal", montantNominal);
        queryMap.put("description", description);
        queryMap.put("soldeApresOperation", soldeApresOperation);
        queryMap.put("dateSignature", dateSignature);

        Response resp = transactionService.getTransFondsReceipt(queryMap);
        if (resp == null) {
            log.info("Receipt genration error");
            throw new MimException("BUSINESS",ExceptionConstantes.BUSINESS.GEN_RECU_ERR);

        }

        Path f2 = Path.of("ydocuments", typePieceIdentite, numeroPieceIdentite, "receipts");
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

    @GetMapping(value = "/doc/cashin", produces = MediaType.APPLICATION_PDF_VALUE)
    ResponseEntity<byte[]> getCashInReceiptDocument(
            HttpServletRequest req,
            // @PathVariable Long transactionid

            @RequestParam("montantEnLettres") String montantEnLettres,
            @RequestParam("duplicata") String duplicata,
            @RequestParam("institution") String institution,
            @RequestParam("codeInstitution") String codeInstitution,
            @RequestParam("nomAgence") String nomAgence,
            @RequestParam("codeAgence") String codeAgence,
            @RequestParam("nomAgent") String nomAgent,
            @RequestParam("codeAgent") String codeAgent,

            @RequestParam("nomGuichetier") String nomGuichetier,
            @RequestParam("matriculeGuichetier") String matriculeGuichetier,
            @RequestParam("referenceTransaction") String referenceTransaction,
            @RequestParam("horodatage") String horodatage,
            @RequestParam("telephone") String telephone,
            @RequestParam("typePieceIdentite") String typePieceIdentite,
            @RequestParam("numeroPieceIdentite") String numeroPieceIdentite,
            @RequestParam("nomPrenomRaisonSociale") String nomPrenomRaisonSociale,
            @RequestParam("noWallet") String noWallet,
            @RequestParam("niveauCompte") String niveauCompte,
            @RequestParam("soldeAvantOperation") String soldeAvantOperation,
            @RequestParam("devise") String devise,
            @RequestParam("montantNominal") String montantNominal,
            @RequestParam("description") String description,
            @RequestParam("soldeApresOperation") String soldeApresOperation,
            @RequestParam("dateSignature") String dateSignature

    ) throws MimException {

        Map<String, String> queryMap = new HashMap<>();

        String montanEnTTeLettre = getMontantEnLettresFromRequest(montantEnLettres);
        queryMap.put("montantEnLettres", montanEnTTeLettre);

        queryMap.put("duplicata", duplicata);
        queryMap.put("institution", institution);
        queryMap.put("codeInstitution", codeInstitution);

        queryMap.put("nomAgent", nomAgent);
        queryMap.put("codeAgent", codeAgent);
        queryMap.put("nomAgence", nomAgence);
        queryMap.put("codeAgence", codeAgence);

        queryMap.put("nomGuichetier", nomGuichetier);
        queryMap.put("matriculeGuichetier", matriculeGuichetier);
        queryMap.put("referenceTransaction", referenceTransaction);
        queryMap.put("horodatage", horodatage);
        queryMap.put("telephone", telephone);
        queryMap.put("typePieceIdentite", typePieceIdentite);
        queryMap.put("numeroPieceIdentite", numeroPieceIdentite);
        queryMap.put("nomPrenomRaisonSociale", nomPrenomRaisonSociale);
        queryMap.put("noWallet", noWallet);
        queryMap.put("niveauCompte", niveauCompte);
        queryMap.put("soldeAvantOperation", soldeAvantOperation);
        queryMap.put("devise", devise);
        queryMap.put("montantNominal", montantNominal);
        queryMap.put("description", description);
        queryMap.put("soldeApresOperation", soldeApresOperation);
        queryMap.put("dateSignature", dateSignature);

        Response resp = transactionService.getCashInReceipt(queryMap);
        if (resp == null) {
            log.info("Receipt genration error");
            throw new MimException("BUSINESS",ExceptionConstantes.BUSINESS.GEN_RECU_ERR);

        }

        Path f2 = Path.of("ydocuments", typePieceIdentite, numeroPieceIdentite, "receipts");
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

///////////////////////////////////////////////////////////

private final TransactionProcessingService transactionProcessingService;

//zz@PreAuthorize("hasRole('caissier')")
@Transactional
@PostMapping("/process")
public ResponseEntity<Object> process(@RequestBody Transaction2Model transaction) {
    return transactionProcessingService.handleTransaction(transaction);
}








}