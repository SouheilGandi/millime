package com.proxy.pay.controllers;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Constants.ConstantException;
import org.springframework.http.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.CrossOrigin;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.proxy.pay.entities.TransactionEntity;
import com.proxy.pay.entities.TypeOpEntity;
import com.proxy.pay.models.NotificationMPaymentModel;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.proxy.pay.config.CaseInsensitiveFirstCharNamingStrategy;
import com.proxy.pay.config.Constantes;
import com.proxy.pay.config.ExceptionConstantes;
import com.proxy.pay.entities.CaisseEntity;
import com.proxy.pay.entities.CompteEntity;
import com.proxy.pay.entities.CompteExtended;
import com.proxy.pay.entities.DeviseEntity;
import com.proxy.pay.entities.InsFinEntity;
import com.proxy.pay.entities.NotificationEntity;
import com.proxy.pay.entities.OtpEntity;
import com.proxy.pay.entities.PPEntity;
import com.proxy.pay.entities.PieceIdentiteEntity;
import com.proxy.pay.entities.StatutTransEntity;
import com.proxy.pay.entities.SwitchEntity;
import com.proxy.pay.entities.WalletEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.helpers.IdSessionGenerator;
import com.proxy.pay.helpers.PaymentReferenceCalculator;
import com.proxy.pay.helpers.RefCalculator;
import com.proxy.pay.helpers.Tools;
import com.proxy.pay.models.GenericMPaymentRequestModel;
import com.proxy.pay.models.GenericMPaymentResponseModel;
import com.proxy.pay.models.Transaction2Model;
import com.proxy.pay.repositories.AgenceRepository;
import com.proxy.pay.repositories.AgentRepository;
import com.proxy.pay.repositories.CaisseRepository;
import com.proxy.pay.repositories.ComRepository;
import com.proxy.pay.repositories.DeviseRepository;
import com.proxy.pay.repositories.DocInYRepository;
import com.proxy.pay.repositories.InsFinRepository;
import com.proxy.pay.repositories.OperationRepository;
import com.proxy.pay.repositories.PPRepository;
import com.proxy.pay.repositories.PalierRepository;
import com.proxy.pay.repositories.PieceIdentiteRepository;
import com.proxy.pay.repositories.StatutTransRepository;
import com.proxy.pay.repositories.SwitchRepository;
import com.proxy.pay.repositories.TransactionRepository;
import com.proxy.pay.repositories.UniteGestionRepository;
import com.proxy.pay.services.CaisseService;
import com.proxy.pay.services.ClearingCompteService;
import com.proxy.pay.services.CompteService;
import com.proxy.pay.services.DocINYService;
import com.proxy.pay.services.MBPaymentService;
import com.proxy.pay.services.NotificationService;
import com.proxy.pay.services.OtpService;
import com.proxy.pay.services.TransactionService;
import com.proxy.pay.services.WalletService;

import feign.RetryableException;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

@RestController
@CrossOrigin
@RequestMapping(value = "/switch/api/Wallet/CashOutATM", produces = MediaType.APPLICATION_JSON_VALUE)
@Slf4j
public class CashOutATMController {

    @Autowired
    TransactionRepository transactionRepository;
    @Autowired
    DeviseRepository deviseRepository;
    @Autowired
    InsFinRepository insFinRepository;
    @Autowired
    UniteGestionRepository uniteGestionRepository;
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
    DocINYService docinyService;
    @Autowired
    MBPaymentService mbPaymentService;
    @Autowired
    PPRepository ppRepository;
    @Autowired
    private ClearingCompteService clearingCompteService;
    @Autowired
    PieceIdentiteRepository pieceIdentiteRepository;

    @Autowired
    TransactionService transactionService;

    @Autowired
    private CaisseService caisseService;

    private static final String DEFAULT_PATTERN = "yyyyMMddHHmmssSSS";

    Transaction2Model populateTransaction(GenericMPaymentRequestModel request) {

        String codeOp = Constantes.Transaction.MIM_TYPE_CODE.CASHOUTATM;
        String benPasstypeIdent = null, identityTypeProvider = request.getIdentityTypeReceiver();
        String doPasstypeIdent = null, identityTypeReceiver = request.getIdentityTypeProvider();

        if (identityTypeProvider != null)
            benPasstypeIdent = Constantes.Transaction.IdentityType.getIdentityType(identityTypeProvider);
        if (identityTypeReceiver != null)
            doPasstypeIdent = Constantes.Transaction.IdentityType.getIdentityType(identityTypeReceiver);

        try {
            Transaction2Model transaction = Transaction2Model.builder()
                    .paymentReference(request.getPaymentReference())
                    .paymentDatetime(request.getPaymentDatetime())
                    .institutionEmetteur(request.getServiceProvider())
                    .institutionBenificiaire(request.getServiceReceiver())
                    .montant(Float.parseFloat(request.getAmount()))
                    .telDonneur(request.getMsisdnReceiver())
                    .transProviderTerminalNo(request.getIdTerminal())
                    // .telBeneficiaire (request.())
                    .codeOperation(codeOp)
                    
                    //.transDoPassIdent(request.getIdentityValueProvider())
                    //.transDoPassTypeIdent(doPasstypeIdent)

                    .transBenPassIdent(request.getIdentityValueReceiver())  ///Le receiver est le titu du compte cashout
                    .transBenPassTypeIdent(benPasstypeIdent)                ///Le receiver est le titu du compte cashout
                    .build();

            return transaction;
        } catch (Exception e) {
            log.info(request.toString());
            return null;
        }

    }

    @Autowired
    private OtpService otpService;
    @Autowired
    private NotificationService notificationService;

    @Autowired
    SwitchRepository switchRepository;

    @Autowired
    CaisseRepository caisseRepository;

    @Transactional
    @PostMapping("")
    public ResponseEntity<Object> process(@RequestBody String jsonRequest) throws Exception {

        GenericMPaymentRequestModel request = objectMapper.readValue(jsonRequest, GenericMPaymentRequestModel.class);

        Transaction2Model transaction2 = populateTransaction(request); // (Transaction2Model)

        Transaction2Model transaction = null;

        try {
            if (transaction2 == null) {

                GenericMPaymentResponseModel genricMPpayRespModel = GenericMPaymentResponseModel.builder()
                        .description("")
                        .resultCode(Constantes.Transaction.CodeRetourSwitch.ERREUR_GENERALE)
                        .receiverReference(null)
                        .idTransaction(request.getIdTransaction())
                        .paymentReference(null)
                        .paymentDatetime(request.getPaymentDatetime())

                        // .additionalData("additionalData" )
                        // .errorCode("00")
                        .errorDesc("FAIL")

                        .resultId("ProceedWithSuccess")

                        .build();
                return ResponseEntity.status(HttpStatus.CREATED).body(genricMPpayRespModel);

            }
            transaction2.setCanal(request.getProviderChannel());
            transaction = transactionService.getCommissionsATM(transaction2);
            TypeOpEntity operationEntity = operationRepo.findFirstByOperationCode(transaction.getCodeOperation());
            LocalDateTime localDateTimeNow = LocalDateTime.now(ZoneId.of(Constantes.DEFAULT_TZ));

            ///
            if (!Tools.isMultipleAndBelowMax(
                    BigDecimal.valueOf(transaction.getMontant()),
                    Constantes.CASHOUT_MULTIPLE_DE_,
                    Constantes.CASHOUT_MAX_RETRAIT)) {
                throw new MimException("SWITCH", ExceptionConstantes.SWITCH.ERREUR_INPUT_AMOUNT); // 57 Erreur input
                                                                                                  // AMOUNT
            }
            ;
            ///
            InsFinEntity insFinProvider = insFinRepository.findFirstByInsFinCode(transaction.getInstitutionEmetteur());
            InsFinEntity insFinReceiver = insFinRepository
                    .findFirstByInsFinCode(transaction.getInstitutionBenificiaire());

            if (insFinReceiver == null || insFinProvider == null) {
                log.error("ExceptionConstantes.BUSINESS.INST_NON_CONFORME", insFinReceiver, insFinProvider);
                throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.INST_NON_CONFORME);
            }

            if ((!insFinProvider.isInsFinBoolMillimePay() && !insFinReceiver.isInsFinBoolMillimePay()) ) {
                log.error("ExceptionConstantes.BUSINESS.INST_NON_CONFORME",
                        insFinReceiver.isInsFinBoolMillimePay(),
                        insFinProvider.isInsFinBoolMillimePay());

                throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.INST_NON_CONFORME);
            }
            InsFinEntity insFinExploitant = insFinProvider.isInsFinBoolMillimePay() ? insFinProvider : insFinReceiver;

            Context ctx = buildContext(insFinProvider, insFinReceiver, insFinExploitant);

            WalletEntity walletTelDonneur = walletService.getWalletByNoTelGestion(transaction.getTelDonneur());
            CompteEntity compteTelDonneur = null;

            if (walletTelDonneur != null) {
                compteTelDonneur = walletTelDonneur.getCompte();
            } else if (ctx.getCashoutcase() != CASES.CAS17) {
                log.info("thrown on process Cash out ATM" + ExceptionConstantes.BUSINESS.DONNEUR_NON_TROUVE);

                throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.DONNEUR_NON_TROUVE);
            }

            OtpEntity otp = null;
            if (ctx.getCashoutcase() != CASES.CAS17)
               otp= otpService.check(transaction.getTelDonneur(), request.getOtp(), true,
                        Double.valueOf(transaction.getMontant()), false);

            int hour, minute;
            hour = localDateTimeNow.getHour();
            minute = localDateTimeNow.getMinute();

            LocalDate transDate = localDateTimeNow.toLocalDate();

            String identDo = transaction.getTelDonneur() == null ? transaction.getTransDoPassIdent()
                    : transaction.getTelDonneur();

            String identBen = transaction.getTelBeneficiaire() == null ? transaction.getTransBenPassIdent()
                    : transaction.getTelBeneficiaire();

            String paymentRef = null;
            paymentRef = PaymentReferenceCalculator.calculatePaymentReference(
                    identDo, identBen,
                    transDate, hour, minute);

            boolean bDonPass = false, bBenPass = false;
            WalletEntity walletBeneficiaire = null;
            CompteEntity compteBeneficiaire = null;

            if (transaction.getTelBeneficiaire() == null && transaction.getTransBenPassIdent() != null) {
                transaction.setPprBeneficiaire(Constantes.NUMS.NUM_CIN + identBen);
                walletBeneficiaire = walletService.getWalletByCodeAndNumId(transaction.getTransBenPassTypeIdent(),
                        identBen);
            } else {
                transaction.setPprBeneficiaire(Constantes.NUMS.NUM_MOBILE + identBen);
                walletBeneficiaire = walletService.getWalletByNoTelGestion(identBen);
            }

            if (transaction.getTelDonneur() == null && transaction.getTransDoPassIdent() != null) {
                transaction.setPprDonneur(Constantes.NUMS.NUM_CIN + identDo);
            } else {
                transaction.setPprDonneur(Constantes.NUMS.NUM_MOBILE + identDo);
            }

            bBenPass = true;
            if (walletBeneficiaire != null && ctx.getCashoutcase() != CASES.CAS15) {
                // transaction.setTelBeneficiaire(walletBeneficiaire.getWalletNoTelGestion());
                CompteExtended cptEx = walletService
                        .findFirstByNumTelGestion(walletBeneficiaire.getWalletNoTelGestion());

                transaction.setTransBenPassNomPrenom(
                        cptEx.getPersonnePTitu().getPpNom() + " " + cptEx.getPersonnePTitu().getPpPrenom());
                transaction.setTransBenPassTelMobileNo(walletBeneficiaire.getWalletNoTelGestion());
                transaction
                        .setTransBenPassTypeIdent(cptEx.getPersonnePTitu().getPieceIdentite().getPieceIdentiteCode());
                // compteBeneficiaire = walletBeneficiaire.getCompte();
            }

            //////////////////////////////////////////////////////////////////////////

            String typeOpBoolQuiPaieCom = "CLDO";// "DB"+instExploitant.getInsFinCode();

            /////
            transaction.setPaymentReference(paymentRef);
            if (ctx.getCashoutcase() == CASES.CAS7) {

                transaction.setSoldeAvant(compteService.getSoldeByIndicateur(compteTelDonneur).floatValue());
                if (compteBeneficiaire != null && !bBenPass)
                    transaction.setSoldeBeneficiaireAvant(
                            compteService.getSoldeByIndicateur(compteBeneficiaire).floatValue());

                compteService.ajouterValeurAIndicateur(compteTelDonneur,
                        Constantes.MILLIMES_INDICATEUR_SOLDE_CODE,
                        BigDecimal.valueOf((transaction.getMontant() +
                                transaction.getCommHT() +
                                transaction.getTva()) * -1));

                transaction.setSoldeApres(compteService.getSoldeByIndicateur(compteTelDonneur).floatValue());
                if (compteBeneficiaire != null && !bBenPass)/// !bClientPassager)
                    transaction.setSoldeBeneficiaireApres(
                            compteService.getSoldeByIndicateur(compteBeneficiaire).floatValue());

            } else if (ctx.getCashoutcase() == CASES.CAS15){

                transaction.setSoldeAvant(compteService.getSoldeByIndicateur(compteTelDonneur).floatValue());
                if (compteBeneficiaire != null && !bBenPass)
                    transaction.setSoldeBeneficiaireAvant(
                            compteService.getSoldeByIndicateur(compteBeneficiaire).floatValue());

                compteService.ajouterValeurAIndicateur(compteTelDonneur,
                        Constantes.MILLIMES_INDICATEUR_SOLDE_CODE,
                        BigDecimal.valueOf(transaction.getMontant()*-1) );// +
                             //   transaction.getCommHT() +
                             //   transaction.getTva()) * -1));

                transaction.setSoldeApres(compteService.getSoldeByIndicateur(compteTelDonneur).floatValue());

            }
            if (ctx.getCashoutcase() == CASES.CAS17 || ctx.getCashoutcase() == CASES.CAS15) {

                transaction.setTransCommTtcDO(0.0F);
                // transaction.setTransCommTtc(0.0);
                transaction.setTva(0.0F);
                transaction.setCommHT(0.0F);
                float f = transaction.getTransCommInterchangeIn() - transaction.getTransCommSwitchPai();
                transaction.setTransCommNet(f);

            }
            BigDecimal bigDeCommHT = BigDecimal.valueOf(transaction.getCommHT());
            BigDecimal bigDeTva = BigDecimal.valueOf(transaction.getTva());
            BigDecimal bigCommTTC = bigDeCommHT.add(bigDeTva);

            TransactionEntity transactionEntity = TransactionEntity
                    .builder()
                    .transClearingInCompte(transaction.getTransClearingInCompte())
                    .transClearingInSoldeAvant(transaction.getTransClearingInSoldeAvant())
                    .transClearingInSoldeApres(transaction.getTransClearingInSoldeApres())
                    .transCommNet(BigDecimal.valueOf(transaction.getTransCommNet()))
                    .transCommDoTtc(BigDecimal.valueOf(transaction.getTransCommTtcDO()))
                    .transCommBenTtc(BigDecimal.valueOf(transaction.getTransCommTtcBEN()))

                    .transProviderChannel(request.getProviderChannel())
                    .transDoClientSoldeAvant(BigDecimal.valueOf(transaction.getSoldeAvant()))
                    .transDoClientSoldeApres(BigDecimal.valueOf(transaction.getSoldeApres()))
                    // .transDoClientTelMobileno(transaction.getTelDonneur())

                    .transBenClientTelMobileNo(transaction.getTelBeneficiaire())
                    .transBenClientSoldeAvant(BigDecimal.valueOf(transaction.getSoldeBeneficiaireAvant()))
                    .transBenClientSoldeApres(BigDecimal.valueOf(transaction.getSoldeBeneficiaireApres()))
                    .transBenClientWalletNo(
                            (walletBeneficiaire != null) ? (bBenPass ? null : walletBeneficiaire.getWalletNo()) : null)
                    .transBenClientRib(
                            (compteBeneficiaire != null) ? (bBenPass ? null : compteBeneficiaire.getCompteRib()) : null)
                    // .transDoClientRib((compteTelDonneur != null && !bDonPass) ?
                    // compteTelDonneur.getCompteRib() : null)
                    // .transDoClientWalletNo((walletTelDonneur != null) ?
                    // walletTelDonneur.getWalletNo() : null)
                    .transCommTtc(bigCommTTC)
                    .transCommHt(BigDecimal.valueOf(transaction.getCommHT()))
                    .transCommTva(BigDecimal.valueOf(transaction.getTva()))
                    .transCommInterchangeOut(BigDecimal.valueOf(0.0))
                    .transCommInterchangeIn(BigDecimal.valueOf(0.0))
                    .transCommSwitchPai(BigDecimal.valueOf(0.0))
                    .transMontNominal(BigDecimal.valueOf(transaction.getMontant()))
                    .transInfoLibre("Cash Out ATM")
                    .transProviderPaymentReference(transaction.getPaymentReference())
                    // .transReceiverPaymentReference(paymentRef)
                    // .transPprDonneur(transaction.getPprDonneur())
                    // .transPprBeneficiaire(transaction.getPprBeneficiaire())
                    .transRef(RefCalculator.generateRef())
                    // .insFinProvider(null)
                    // .insFinReceiver(null)
                    // .transDate(Long.toString(new Date().getTime()))
                    // .transDate(new Date() )
                    .transDate(Tools.DateTimeUtil.parseDateTime(request.getPaymentDatetime(), DEFAULT_PATTERN))
                    // .transDate2V(LocalDateTime.now(ZoneId.of(Constantes.DEFAULT_TZ)))
                
                    .transProviderTerminalNo(transaction.getTransProviderTerminalNo())
                    .transValeurDate(localDateTimeNow.toLocalDate())
                    .transComptableDate(localDateTimeNow.toLocalDate())
                    .typeOpBoolQuiPaieCom(typeOpBoolQuiPaieCom)

                    // .transDate(Instant.now() )
                    // .devise(deviseTND)
                    .build();
            // log.info(Instant.now().toString() );
            applyTransactionDetails(transactionEntity, transaction, walletTelDonneur, ctx);
            PieceIdentiteEntity typePieceIdentBenPass = null;
            typePieceIdentBenPass = pieceIdentiteRepository
                    .findFirstByPieceIdentiteCode(transaction.getTransBenPassTypeIdent());

            TransactionEntity savedTransaction = transactionRepository.save(transactionEntity);

            DeviseEntity deviseTND = deviseRepository.findByDeviseCodeAlphaAndDeviseLangue("TND", "fr");
            savedTransaction.setDevise(deviseTND);
            savedTransaction.setDeviseCodeNum(deviseTND.getDeviseCodeNum());
            savedTransaction.setDeviseCodeAlpha(deviseTND.getDeviseCodeAlpha());
            savedTransaction.setTypePieceIdentBenPass(typePieceIdentBenPass);
            savedTransaction.setWalletDoClient(walletTelDonneur);
            savedTransaction.setCompteDoClient(compteTelDonneur);

            if (typePieceIdentBenPass != null)
                savedTransaction.setTypePieceIdentBenPassCode(typePieceIdentBenPass.getPieceIdentiteCode());

            StatutTransEntity statutTransEntity = statutTransRepository
                    .findFirstByStatutTransCode(Constantes.Transaction.CodeRetourSwitch.OPERATION_REUSSIE);

            SwitchEntity switchEntity = switchRepository
                    .findFirstBySwitchPaiCode(Constantes.Transaction.MillimeParams.CODE_SWITCH);
            // // UniteGestionEntity unitegEntity

            // 27 OTP (A) zTransJetonEmisNo 27 zTransJetonEmisNo 27 zTransJetonEmisNo
            // 28 OTP (A) zTransJetionEmisExpireDate 28 zTransJetionEmisExpireDate 28
            // zTransJetionEmisExpireDate
            // 29 zTransJetonRecuNo 29 OTP (A) zTransJetonRecuNo 29 OTP (B)
            // zTransJetonRecuNo
            CaisseEntity caisse = caisseRepository
                    .findFirstByCaisseCode(Constantes.Transaction.MillimeParams.CODE_CAISSE_ATM).orElseThrow(() -> {
                        log.info("Caisse ATM non trouvée");
                        return new MimException("BUSINESS", ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE);
                    });

            switch (ctx.getCashoutcase()) {

                case CAS7:

                    savedTransaction.setInsFinProvider(insFinReceiver);
                    savedTransaction.setInsFinReceiver(insFinProvider);
                    savedTransaction.setTransJetonEmisNo(otp.getOtpNo());
                    savedTransaction.setTransJetonEmisExpireDate(
                            otp != null ? otp.getOtpCreationDateTime().plusMinutes(otp.getOtpExpireDelaiCommun())
                                    : null);
                    savedTransaction
                            .setTransCommInterchangeOut(BigDecimal.valueOf(transaction.getTransCommInterchangeIn()));
                    ///
                    savedTransaction.setTransClearingOutCompte(Constantes.ClearingComptes.SMT_RETRAIT_ATM_OUT);
                    savedTransaction.setTransClearingOutSoldeAvant(clearingCompteService
                            .getClearingCompteSolde(Constantes.ClearingComptes.SMT_RETRAIT_ATM_OUT, "OUT", true));
                    clearingCompteService.updateClearingCompte(Constantes.ClearingComptes.SMT_RETRAIT_ATM_OUT, "OUT",
                            BigDecimal.valueOf(transaction.getTransCommInterchangeIn()), true);
                    savedTransaction.setTransClearingOutSoldeApres(clearingCompteService
                            .getClearingCompteSolde(Constantes.ClearingComptes.SMT_RETRAIT_ATM_OUT, "OUT", true));

                    break;

                case CAS15:
                    savedTransaction.setInsFinProvider(insFinProvider);
                    savedTransaction.setInsFinReceiver(insFinProvider);
                    savedTransaction.setTransJetonRecuNo(otp.getOtpNo());
                    savedTransaction.setTypeOpBoolQuiPaieCom("NONE");

                    savedTransaction.setCaisse(caisse);
                    savedTransaction.setTransCaisseNo(caisse.getCaisseCode());
                    savedTransaction.setTransCaisseSoldeAvant(caisse.getCaisseSolde());
                    
                    caisseService.ajouterValeurACaisseSolde(caisse, BigDecimal.valueOf(-transaction.getMontant()));
                
                    savedTransaction.setTransCaisseSoldeApres(caisse.getCaisseSolde());

                    savedTransaction.setUniteGestionProvider(caisse.getUniteGestion());
                    savedTransaction.setUniteGestionProviderCode(caisse.getUniteGestion().getUniteGestionCode());
                    savedTransaction.setTransProviderTerminalNo(null);
                    savedTransaction.setTransReceiverPaymentReference(paymentRef);

                    savedTransaction.setTransCommSwitchPai(BigDecimal.valueOf(transaction.getTransCommSwitchPai()));


                    break;

                case CAS17:
                    savedTransaction.setInsFinProvider(insFinProvider);
                    savedTransaction.setInsFinReceiver(insFinReceiver);
                    savedTransaction.setTransJetonRecuNo(request.getOtp());
                    savedTransaction.setTransCommSwitchPai(BigDecimal.valueOf(transaction.getTransCommSwitchPai()));
                    savedTransaction
                            .setTransCommInterchangeIn(BigDecimal.valueOf(transaction.getTransCommInterchangeIn()));
                    savedTransaction.setTypeOpBoolQuiPaieCom("INSFIN-" + insFinProvider.getInsFinCode());

                    ////
                    savedTransaction.setTransClearingInCompte(Constantes.ClearingComptes.SMT_RETRAIT_ATM_IN);

                    savedTransaction.setTransClearingInSoldeAvant(clearingCompteService
                            .getClearingCompteSolde(Constantes.ClearingComptes.SMT_RETRAIT_ATM_IN, "IN", true));
                    clearingCompteService.updateClearingCompte(Constantes.ClearingComptes.SMT_RETRAIT_ATM_IN, "IN",
                            BigDecimal.valueOf(transaction.getMontant()), true);
                    savedTransaction.setTransClearingInSoldeApres(clearingCompteService
                            .getClearingCompteSolde(Constantes.ClearingComptes.SMT_RETRAIT_ATM_IN, "IN", true));

                    savedTransaction.setCaisse(caisse);
                    savedTransaction.setTransCaisseNo(caisse.getCaisseCode());
                    savedTransaction.setTransCaisseSoldeAvant(caisse.getCaisseSolde());
                    
                    caisseService.ajouterValeurACaisseSolde(caisse, BigDecimal.valueOf(-transaction.getMontant()));
                
                    savedTransaction.setTransCaisseSoldeApres(caisse.getCaisseSolde());

                    savedTransaction.setUniteGestionProvider(caisse.getUniteGestion());
                    savedTransaction.setUniteGestionProviderCode(caisse.getUniteGestion().getUniteGestionCode());
                    
                    savedTransaction.setTypePieceIdentDoPass(typePieceIdentBenPass);
                    if (typePieceIdentBenPass!=null)
                        savedTransaction.setTypePieceIdentDoPassCode(typePieceIdentBenPass.getPieceIdentiteCode());


                    break;
            }

            savedTransaction
                    .setInsFinReceiverCodeNum(insFinProvider != null ? insFinProvider.getInsFinCode() : null);
            savedTransaction.setInsFinReceiverCodeAlpha(
                    insFinProvider != null ? insFinProvider.getInsFinCodeAlpha() : null);

            savedTransaction
                    .setInsFinProviderCodeNum(insFinReceiver != null ? insFinReceiver.getInsFinCode() : null);
            savedTransaction.setInsFinProviderCodeAlpha(
                    insFinReceiver != null ? insFinReceiver.getInsFinCodeAlpha() : null);

            savedTransaction.setStatutTrans(statutTransEntity);
            savedTransaction.setStatutTransCode(statutTransEntity.getStatutTransCode());

            savedTransaction.setTypeOperation(operationEntity);
            savedTransaction.setTypeOpCode(operationEntity.getOperationCode());
            savedTransaction.setTypeOpSwitchPaiSmtApiCode(operationEntity.getTypeOpSwitchCode());
            savedTransaction.setTransTypeOpLibCourt(operationEntity.getTypeOpLibCourt());

            savedTransaction.setTransDoClientLettrageInfo("ATM " + request.getIdTransaction()); // ajout champ 31
            if (ctx.getCashoutcase() != CASES.CAS17 && ctx.getCashoutcase() != CASES.CAS15) {
                // savedTransaction.setTransTypeOpRef((insFinReceiver != null)
                //         ? IdSessionGenerator.generateIdSession(insFinReceiver.getInsFinCode(), 1)
                //         : null);
               
savedTransaction.setTransTypeOpRef( "Session-"+ request.getIdSession());
                savedTransaction.setSwitchPai(switchEntity);
                savedTransaction.setSwitchPaiCode(switchEntity != null ? switchEntity.getSwitchPaiCode() : null);

                // savedTransaction.setTransSwitchPaiTransNo(request.getPaymentReference());

                savedTransaction.setTransSwitchPaiTransNo(request.getIdTransaction());
                savedTransaction.setTransSwitchPaiTransDate(Tools.DateTimeUtil
                        .parseDateTime(request.getPaymentDatetime(), Tools.DateTimeUtil.DEFAULT_PATTERN2)
                        .toLocalDate());
            }
            savedTransaction.setSysUser("ATM");

            transactionRepository.save(transactionEntity);

            GenericMPaymentResponseModel genricMPpayRespModel = GenericMPaymentResponseModel.builder()
                    .description("Confirmed")
                    .resultCode(Constantes.Transaction.CodeRetourSwitch.OPERATION_REUSSIE)
                    .receiverReference(paymentRef)
                    .idTransaction(request.getIdTransaction())
                    .paymentReference(null)
                    .paymentDatetime(request.getPaymentDatetime())
                    // .additionalData("additionalData" )
                    .errorCode("0000")
                    .errorDesc("SUCCESS")

                    .resultId("ProceedWithSuccess")

                    .build();

            NotificationEntity notif = NotificationEntity.builder()
                    .subject(Constantes.MILLIMES_NOTIFICATION_SUBJECT)
                    .message("Votre opération de retrait a été éffectuée ")
                    .methode(Constantes.MILLIMES_NOTIFICATION_METHODE_USER)
                    .destinataire(transaction.getTelDonneur())
                    .build();
            notificationService.processTask(notif, null);
            if (ctx.getCashoutcase() != CASES.CAS17)
                otpService.archive(otp);

            return ResponseEntity.status(HttpStatus.CREATED).body(genricMPpayRespModel);

        } catch (RetryableException e) {
            return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body("Connexion refusé");
        } catch (MimException bex) {

            GenericMPaymentResponseModel genricMPpayRespModel = GenericMPaymentResponseModel.builder()
                    .description("")
                    .resultCode(Constantes.Transaction.CodeRetourSwitch.ERREUR_GENERALE)
                    .receiverReference(null)
                    .idTransaction(request != null ? request.getIdTransaction() : null)
                    .paymentReference(null)
                    .paymentDatetime(request != null ? request.getPaymentDatetime() : null)
                    // .additionalData("additionalData" )
                    // .errorCode("0005")
                    .errorDesc("FAIL")

                    .resultId("ProceedWithSuccess")

                    .build();

            switch (bex.getNoOrdre()) {
                case ExceptionConstantes.BUSINESS.SOLDE_INSUFFISANT:
                case ExceptionConstantes.SWITCH.ERREUR_SOLDE_INSUFFISANT:
                    genricMPpayRespModel
                            .setResultCode(Constantes.Transaction.CodeRetourSwitch.ERREUR_SOLDE_INSUFFISANT);
                    break;
                case ExceptionConstantes.SWITCH.ERREUR_INPUT_AMOUNT:
                    genricMPpayRespModel.setResultCode(Constantes.Transaction.CodeRetourSwitch.ERREUR_INPUT_AMOUNT);
                    break;

                case ExceptionConstantes.SWITCH.ERREUR_OTP_ERRONE:
                    genricMPpayRespModel.setResultCode(Constantes.Transaction.CodeRetourSwitch.ERREUR_OTP_ERRONE);
                    break;
                case ExceptionConstantes.SWITCH.ERREUR_OTP_EXPIRE:
                    genricMPpayRespModel.setResultCode(Constantes.Transaction.CodeRetourSwitch.ERREUR_OTP_EXPIRE);
                    break;

            }

            return ResponseEntity.status(HttpStatus.CREATED).body(genricMPpayRespModel);
        } finally {

        }

    }

    private final ObjectMapper objectMapper;

    public CashOutATMController() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.setPropertyNamingStrategy(new CaseInsensitiveFirstCharNamingStrategy());

        objectMapper.registerModule(new JavaTimeModule());
        // Disable the default timestamps for date/time objects
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    }

    @Data
    public static class Context {
        private boolean bDoPass;
        private boolean bDoClient;
        private boolean bBenClient;
        private boolean bBenPass;
        private boolean interchangeOut;
        private boolean interchangeIn;
        private CASES cashoutcase;

    }

    private String extractFirstName(String fullName) {
        if (fullName == null)
            return null;
        String[] parts = fullName.split("\\s+");
        return parts.length > 0 ? parts[0] : null;
    }

    private String extractLastName(String fullName) {
        if (fullName == null)
            return null;
        String[] parts = fullName.split("\\s+");
        return parts.length > 1 ? String.join(" ", Arrays.copyOfRange(parts, 1, parts.length)) : null;
    }

    private void applyDoClientFields(TransactionEntity entity, Transaction2Model tx, WalletEntity wallet) {
        entity.setTransDoClientTelMobileno(wallet.getWalletNoTelGestion());
        entity.setTransDoClientSoldeAvant(BigDecimal.valueOf(tx.getSoldeAvant()));
        entity.setTransDoClientSoldeApres(BigDecimal.valueOf(tx.getSoldeApres()));
        entity.setTransDoClientWalletNo(wallet.getWalletNo());
        entity.setTransDoClientRib(wallet.getCompte().getCompteRib());
        // entity.setCompteBenClient(wallet.getCompte());
        // entity.setWalletBenClient(wallet);
    }

    private void applyBenClientFields(TransactionEntity entity, Transaction2Model tx, WalletEntity wallet) {
        entity.setTransBenClientTelMobileNo(tx.getTelBeneficiaire());
        entity.setTransBenClientSoldeAvant(BigDecimal.valueOf(tx.getSoldeBeneficiaireAvant()));
        entity.setTransBenClientSoldeApres(BigDecimal.valueOf(tx.getSoldeBeneficiaireApres()));
        entity.setTransBenClientWalletNo(wallet.getWalletNo());
        entity.setTransBenClientRib(wallet.getCompte().getCompteRib());
        entity.setCompteBenClient(wallet.getCompte());
        entity.setWalletBenClient(wallet);
    }

    private void applyBenPassFields(TransactionEntity entity, Transaction2Model tx) {

        entity.setTransBenPassPieceIdentNo(tx.getTransBenPassIdent());
        // entity.setTransBenPass(tx.getTransBenPassIdent());

        entity.setTransBenPassNom(extractFirstName(tx.getTransBenPassNomPrenom()));
        entity.setTransBenPassPrenom(extractLastName(tx.getTransBenPassNomPrenom()));
        entity.setTransBenPassTelMobileNo(tx.getTransBenPassTelMobileNo());

    }

    private void applyDoPassFields(TransactionEntity entity, Transaction2Model tx) {
        entity.setTransDoPassPieceIdentNo(tx.getTransBenPassIdent());
        entity.setTransDoPassNom(extractFirstName(tx.getTransBenPassNomPrenom()));
        entity.setTransDoPassPrenom(extractLastName(tx.getTransBenPassNomPrenom()));
        entity.setTransDoPassTelMobileNo(Tools.findFirstNonNullAndNotEmpty(tx.getTelPassDonneur(), tx.getTelDonneur()));
    }

    public enum CASES {
        CAS7,
        CAS15,
        CAS17;

        public static final List<String> getRoleNames() {
            return Stream.of(CASES.values()).map(Enum::name).collect(Collectors.toList());
        }
    }

    public static Context buildContext(InsFinEntity insfinprovider, InsFinEntity insfinreceiver,
            InsFinEntity insfinExploitant) {
        Context context = new Context();

        // Default values
        context.setBDoPass(false);
        context.setBDoClient(false);
        context.setBBenClient(false);
        context.setBBenPass(true);
        context.setInterchangeOut(false);
        context.setInterchangeIn(false);

        boolean providerEqExploitant = InsFinEntity.equalsByInsfinCode(insfinprovider, insfinExploitant);
        boolean receiverEqExploitant = InsFinEntity.equalsByInsfinCode(insfinreceiver, insfinExploitant);
        boolean providerEqReceiver = InsFinEntity.equalsByInsfinCode(insfinprovider, insfinreceiver);

        if (receiverEqExploitant && !providerEqReceiver) { // ✅ cas 7: Exploitant = Receiver ≠ Provider
            context.setBDoClient(true);
            // context.setBBenPass(true);
            context.setInterchangeIn(true);
            context.setInterchangeOut(false);
            context.setCashoutcase(CASES.CAS7);
        } else if (providerEqExploitant && !providerEqReceiver) { // ✅ cas 17: Exploitant = Provider ≠ Receiver
            // context.setBBenPass(true);
            context.setBDoPass(true);
            context.setInterchangeOut(true);
            context.setInterchangeIn(false);
            context.setCashoutcase(CASES.CAS17);
        } else if (providerEqExploitant && providerEqReceiver) { // ✅ cas 15: Exploitant = Provider = Receiver
            context.setBDoClient(true);
            // context.setBBenPass(true);
            context.setInterchangeOut(false);
            context.setInterchangeIn(false);
            context.setCashoutcase(CASES.CAS15);
        }

        return context;
    }

    public void applyTransactionDetails(TransactionEntity entity, Transaction2Model tx, WalletEntity wallet,
            Context flags) throws MimException {

        if (flags.isBDoClient()) {
            applyDoClientFields(entity, tx, wallet);
        }

        if (flags.isBBenClient()) {
            applyBenClientFields(entity, tx, wallet);
        }

        if (flags.isBDoPass()) {
            applyDoPassFields(entity, tx);
        }

        if (flags.isBBenPass()) {
            applyBenPassFields(entity, tx);
        }
        if (flags.isInterchangeIn()) {
            entity.setTransCommInterchangeIn(null);
        }

        if (flags.isInterchangeOut()) {
            entity.setTransCommInterchangeOut(null);

        }

    }

}