package com.proxy.pay.controllers;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.proxy.pay.entities.TransactionEntity;
import com.proxy.pay.entities.TypeOpEntity;
import com.proxy.pay.models.NotificationMPaymentModel;

import com.proxy.pay.config.Constantes;
import com.proxy.pay.config.ExceptionConstantes;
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
import com.proxy.pay.helpers.PaymentReferenceCalculator;
import com.proxy.pay.helpers.RefCalculator;
import com.proxy.pay.helpers.Tools;
import com.proxy.pay.models.GenericMPaymentResponseModel;
import com.proxy.pay.models.Transaction2Model;
import com.proxy.pay.repositories.AgenceRepository;
import com.proxy.pay.repositories.AgentRepository;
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
import com.proxy.pay.services.ClearingCompteService;
import com.proxy.pay.services.CompteService;
import com.proxy.pay.services.DeviseService;
import com.proxy.pay.services.DocINYService;
import com.proxy.pay.services.MBPaymentService;
import com.proxy.pay.services.NotificationService;
import com.proxy.pay.services.OtpService;
import com.proxy.pay.services.TransactionService;
import com.proxy.pay.services.WalletService;

import feign.RetryableException;
import lombok.extern.slf4j.Slf4j;

@RestController
@CrossOrigin

@RequestMapping(value = "/api", produces = MediaType.APPLICATION_JSON_VALUE)
@Slf4j

public class NotificationMPaymentController { // extends BaseController<TransactionEntity, NotificationMPaymentModel,
                                              // Long> {
    @Autowired
    PieceIdentiteRepository pieceIdentiteRepository;

    @Autowired
    TransactionRepository transactionRepository;

//     @Autowired
//     DeviseRepository deviseRepository;

    @Autowired
    DeviseService deviseService;

    @Autowired
    SwitchRepository switchRepository;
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
    TransactionService transactionService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private ClearingCompteService clearingCompteService;


    Transaction2Model populateTransactionFromNotification(NotificationMPaymentModel notification) {

        String codeOperation = null;
        switch (notification.getTransactionType()) {
            case Constantes.Transaction.TransactionType.Transfert:
                codeOperation = Constantes.Transaction.MIM_TYPE_CODE.TRANFOND;
                break;
            case Constantes.Transaction.TransactionType.CashIn:
                codeOperation = Constantes.Transaction.MIM_TYPE_CODE.CASHIN;
                break;
            case Constantes.Transaction.TransactionType.CashOutATM:
                codeOperation = Constantes.Transaction.MIM_TYPE_CODE.CASHOUT;
                break;

            case Constantes.Transaction.TransactionType.CashOut:
                codeOperation = Constantes.Transaction.MIM_TYPE_CODE.CASHOUT;
                break;
            case Constantes.Transaction.TransactionType.Paiement_commercant:
                codeOperation = Constantes.Transaction.MIM_TYPE_CODE.PAIECOMM;
                break;

            case Constantes.Transaction.TransactionType.Paiement_facture:
                codeOperation = Constantes.Transaction.MIM_TYPE_CODE.PAIEMENT;
                break;
        }
 
        String benPasstypeIdent=null,identityTypeProvider= notification.getIdentityTypeProvider();
        if (identityTypeProvider!=null)
                benPasstypeIdent=Constantes.Transaction.IdentityType.getIdentityType(identityTypeProvider);

        Transaction2Model transaction = Transaction2Model.builder()

                //.paymentReference(notification.getPaymentReference())
                .receiverReference(notification.getPaymentReference())

                .paymentDatetime(notification.getPaymentDatetime())
                .institutionEmetteur(notification.getServiceProvider())
                .institutionBenificiaire(notification.getServiceReceiver())
                .montant(Float.parseFloat(notification.getAmount()))
                .telDonneur(notification.getMsisdnProvider())
                .telBeneficiaire(notification.getMsisdnReceiver())
                .transOTP(notification.getOTP())
                .codeOperation(codeOperation)
                .transBenPassIdent( notification.getIdentityValueProvider())
                .transBenPassTypeIdent(benPasstypeIdent)

                .build();

        if (codeOperation != null && codeOperation.equals(Constantes.Transaction.MIM_TYPE_CODE.CASHOUT)) {
            String tel = transaction.getTelDonneur();
            transaction.setTelDonneur(transaction.getTelBeneficiaire());
            transaction.setTelBeneficiaire(tel);
        }

        return transaction;
    }
 
    @Autowired
    private OtpService otpService;
/**Cashout 5-6 et 8-9*/
//UseCase 05, 06, 08, 09   Channel = Switch-API-Notify
    @Transactional
    @PostMapping("/Notification-MPayment")  ///
    public ResponseEntity<Object> process(@RequestBody NotificationMPaymentModel notification) throws Exception {
        try {


            Transaction2Model transaction2 = populateTransactionFromNotification(notification);
            // (Transaction2Model) getCommissions(transaction2).getBody();

            transaction2.setCanal("SWITCH");
            Transaction2Model transaction = transactionService.getCommissions(transaction2);


            if (transaction != null) {
                LocalDateTime localDateTimeNow = LocalDateTime.now(ZoneId.of(Constantes.DEFAULT_TZ));

                log.info(transaction.toString());

                WalletEntity walletBeneficiaire = walletService
                        .getWalletByNoTelGestion(transaction.getTelBeneficiaire());
                CompteEntity compteBeneficiaire = null;
                PPEntity ppBf = null;
                //PPEntity ppDo = null;
                WalletEntity walletTelDonneur = walletService.getWalletByNoTelGestion(transaction.getTelDonneur());
                CompteEntity compteTelDonneur = null;
                CompteExtended cptexDON=null;
                OtpEntity otp = null;
                boolean bOtpNominatif=false;

                if (walletBeneficiaire != null) {
                    compteBeneficiaire = walletBeneficiaire.getCompte();
                    ppBf = ppRepository.findFirstByPpNoTelMobile(transaction.getTelBeneficiaire());
                }

                if (walletTelDonneur != null) {
                    compteTelDonneur = walletTelDonneur.getCompte();
                    cptexDON = docinyService.findFirstByNumTelGestion(transaction2.getTelDonneur());

                }

                if (walletBeneficiaire == null && walletTelDonneur == null) {
                    log.error("SWITCH 224: "+ Constantes.Transaction.CodeRetourSwitch.ERREUR_WALLET_INVALIDE );
                    throw new MimException ( "SWITCH",224, Constantes.Transaction.CodeRetourSwitch.ERREUR_WALLET_INVALIDE );

                    //return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body("Wallet non trouvé");
                }

                LocalDate transDate = localDateTimeNow.toLocalDate();
                int hour, minute;
                hour = localDateTimeNow.getHour();
                minute = localDateTimeNow.getMinute();
             
                String identDo = transaction.getTelDonneur() == null ? transaction.getTransDoPassIdent()
                        : transaction.getTelDonneur();
                String identBen = transaction.getTelBeneficiaire() == null ? transaction.getTransBenPassIdent()
                        : transaction.getTelBeneficiaire();

                String paymentRef = PaymentReferenceCalculator.calculatePaymentReference(
                        identDo,identBen,
                        transDate, hour, minute);
                transaction.setPaymentReference(paymentRef);
                boolean bDonPass = false, bBenPass = false;

                if (transaction.getTelBeneficiaire() == null && transaction.getTransBenPassIdent() !=null ) {
                        transaction.setPprBeneficiaire(Constantes.NUMS.NUM_CIN + identBen);
                        walletBeneficiaire = walletService.getWalletByCodeAndNumId(transaction.getTransBenPassTypeIdent(),identBen);

                } else{
                        transaction.setPprBeneficiaire(Constantes.NUMS.NUM_MOBILE + identBen);
                }

                if (transaction.getTelDonneur() == null && transaction.getTransDoPassIdent() !=null ) {
                        transaction.setPprDonneur(Constantes.NUMS.NUM_CIN + identDo);
                } 
                else{
                        transaction.setPprDonneur(Constantes.NUMS.NUM_MOBILE + identDo);
                }

                // ppr management M for mobile A for affiliation W for wallet and R for rib
                WalletEntity walletDonneur = walletService.getWalletByNoTelGestion(transaction.getTelDonneur());
                boolean bDoPass = false;
                if (walletDonneur != null) {
                    bDoPass = false;
                } else {
                    bDoPass = true;
                }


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


                if (walletTelDonneur != null && walletBeneficiaire != null) {
                    if (walletTelDonneur.getWalletNoTelGestion().equals(walletBeneficiaire.getWalletNoTelGestion()))
                        bDonPass = false;
                    else
                        bDonPass = true;
                }
                if (walletBeneficiaire == null ){
                        bBenPass = true;
                    }else if ( !walletBeneficiaire.getWalletNoTelGestion().equals (transaction.getTelDonneur() )) {
                        bBenPass = true;
                    }else{
                        bBenPass = false;
                        transaction.setTelBeneficiaire(walletBeneficiaire.getWalletNoTelGestion());
                        compteBeneficiaire = walletBeneficiaire.getCompte();
                    }
                    
                    bBenPass = true;
            if (compteBeneficiaire != null)/// !bClientPassager)
                transaction.setSoldeBeneficiaireAvant(
                        compteService.getSoldeByIndicateur(compteBeneficiaire).floatValue());

                switch (transaction.getCodeOperation()) {
                    case "CASHOUT":

                        if (compteTelDonneur == null) 
throw new MimException ( "SWITCH",224, Constantes.Transaction.CodeRetourSwitch.ERREUR_WALLET_INVALIDE );


                            // try{
        otp = otpService.check(transaction.getTelDonneur(), transaction.getTransOTP(), false,
                                    Double.valueOf(transaction.getMontant()),false);
        if ( transaction.getTransBenPassTypeIdent() ==null)
                throw new MimException("SWITCH", ExceptionConstantes.SWITCH.EREUR_INPUT_IDENTITY_TYPE); 

        if ( transaction.getTransBenPassIdent() ==null)
                throw new MimException("SWITCH", ExceptionConstantes.SWITCH.EREUR_INPUT_IDENTITY_NUM); 

                   
                                    
       // if ( transaction.getTransBenPassIdent() != null && transaction.getTransBenPassTypeIdent()!=null )
        //&& otp.getOtpBenPieceIdentNo()!=null && otp.getOtpBenTypePieceIdentCode()!=null) 
         if (  bBenPass && otp.getOtpBenPieceIdentNo()!=null && transaction.getTransBenPassTypeIdent().equals(otp.getOtpBenTypePieceIdentCode()) &&
                transaction.getTransBenPassIdent().equals(otp.getOtpBenPieceIdentNo() )  ){
                bOtpNominatif=true;
                if (otp.getOtpBenNom()==null || otp.getOtpBenPrenom()==null)
                        throw new MimException("SWITCH", ExceptionConstantes.SWITCH.ERREUR_OTP_ERRONE); 
                }
                //throw new MimException("SWITCH", ExceptionConstantes.SWITCH.ERREUR_OTP_ERRONE); 
         else if (bBenPass && otp.getOtpBenPieceIdentNo()!=null ) {
                if (!transaction.getTransBenPassIdent().equals(otp.getOtpBenPieceIdentNo() ) )
                        throw new MimException("SWITCH", ExceptionConstantes.SWITCH.EREUR_INPUT_IDENTITY_NUM); 
                if (!transaction.getTransBenPassTypeIdent().equals(otp.getOtpBenTypePieceIdentCode() ) )
                        throw new MimException("SWITCH", ExceptionConstantes.SWITCH.EREUR_INPUT_IDENTITY_TYPE); 
             
         }else{
                if ( otp.getOtpBenNom() != null || otp.getOtpBenPrenom()!=null 
         || otp.getOtpBenPieceIdentNo()!=null ||otp.getOtpBenTypePieceIdentCode()!=null )

                        throw new MimException("SWITCH", ExceptionConstantes.SWITCH.ERREUR_OTP_ERRONE); 
         }

         if (!bOtpNominatif && cptexDON!=null && !cptexDON.getPersonnePTitu().getPpNoPieceIdentite().equals(  transaction.getTransBenPassIdent())  )
                throw new MimException("SWITCH", ExceptionConstantes.SWITCH.EREUR_INPUT_IDENTITY_NUM); 

                            transaction
                                    .setSoldeAvant(compteService.getSoldeByIndicateur(compteTelDonneur).floatValue());
                            compteService.ajouterValeurAIndicateur(compteTelDonneur,
                                    Constantes.MILLIMES_INDICATEUR_SOLDE_CODE,
                                    BigDecimal.valueOf((transaction.getMontant() +
                                            transaction.getCommHT() +
                                            transaction.getTva()) * -1));

transaction.setTransClearingOutCompte(Constantes.ClearingComptes.SMT_CASHOUT_OUT);                                            
transaction.setTransClearingOutSoldeAvant(clearingCompteService.getClearingCompteSolde(Constantes.ClearingComptes.SMT_CASHOUT_OUT,"OUT",true));
clearingCompteService.updateClearingCompte(Constantes.ClearingComptes.SMT_CASHOUT_OUT,"OUT", BigDecimal.valueOf(transaction.getTransCommInterchangeIn()),true);
transaction.setTransClearingOutSoldeApres(clearingCompteService.getClearingCompteSolde(Constantes.ClearingComptes.SMT_CASHOUT_OUT,"OUT",true));



                                            
                                            
                            transaction
                                    .setSoldeApres(compteService.getSoldeByIndicateur(compteTelDonneur).floatValue());
                    if (compteBeneficiaire != null)/// !bClientPassager)
                            transaction.setSoldeBeneficiaireApres(
                                        compteService.getSoldeByIndicateur(compteBeneficiaire).floatValue());
    
                                        transaction.setTelPassBeneficiaire(transaction.getTelDonneur());
                            otpService.archive(otp);                        

                        break;
                    case "TRANFOND":
                        if (compteBeneficiaire != null) {
                            transaction.setSoldeBeneficiaireAvant(
                                    compteService.getSoldeByIndicateur(compteBeneficiaire).floatValue());

                            // Use validateTransaction like BalanceService does for CASHIN
                            // (incoming transfer = credit to receiver = same check as CASHIN)
                            compteService.validateTransaction(
                                    compteBeneficiaire,
                                    BigDecimal.valueOf(transaction.getMontant()),
                                    "CASHIN"  // ← checks SOLDE_MAX ceiling
                            );

                            // Credit balance
                            compteService.ajouterValeurAIndicateur(compteBeneficiaire,
                                    Constantes.MillimeIndicators.SOLDE_CLI,
                                    BigDecimal.valueOf(transaction.getMontant()));

                            transaction.setSoldeBeneficiaireApres(
                                    compteService.getSoldeByIndicateur(compteBeneficiaire).floatValue());

                            if (ppBf != null) {
                                transaction.setNomBeneficiaire(ppBf.getPpNom());
                                transaction.setPrenomBeneficiaire(ppBf.getPpPrenom());
                            }

                            bBenPass = false;
                        }
                        break;
                }

               //transaction.setRprBeneficiaire(Constantes.NUMS.NUM_MOBILE + transaction.getTelBeneficiaire());
              // transaction.setRprDonneur(Constantes.NUMS.NUM_MOBILE + transaction.getTelDonneur());

                InsFinEntity insFinProvider = insFinRepository
                        .findFirstByInsFinCode(transaction.getInstitutionEmetteur());

                String typeOpBoolQuiPaieCom = "NONE";
                if (insFinProvider != null)
                    typeOpBoolQuiPaieCom = "CLDO"; //"CR" + insFinProvider.getInsFinCode();

                TransactionEntity transactionEntity = TransactionEntity
                        .builder()
                        .transClearingOutCompte(transaction.getTransClearingOutCompte())
                        .transClearingOutSoldeAvant(transaction.getTransClearingOutSoldeAvant())
                        .transClearingOutSoldeApres( transaction.getTransClearingOutSoldeApres())
                        .transBenClientSoldeAvant(BigDecimal.valueOf(transaction.getSoldeBeneficiaireAvant()))
                        .transBenClientSoldeApres(BigDecimal.valueOf(transaction.getSoldeBeneficiaireApres()))
                        .transDoClientSoldeAvant(BigDecimal.valueOf(transaction.getSoldeAvant()))
                        .transDoClientSoldeApres(BigDecimal.valueOf(transaction.getSoldeApres()))
                        .transBenClientTelMobileNo(bBenPass?null:transaction.getTelBeneficiaire())

                        .transDoClientTelMobileno(transaction.getTelDonneur())
                        .transDoClientRib(
                                (compteTelDonneur != null ) ? compteTelDonneur.getCompteRib() : null)
                        .transDoClientWalletNo(
                                (walletTelDonneur != null) ? walletTelDonneur.getWalletNo() : null)

                        .transMontNominal(BigDecimal.valueOf(transaction.getMontant()))
                        .transCommHt(BigDecimal.valueOf(transaction.getCommHT()))
                        .transCommTva(BigDecimal.valueOf(transaction.getTva()))
                        .transCommAgentPai(BigDecimal.valueOf(transaction.getTransCommAgentPai()))
                        .transCommInterchangeIn(BigDecimal.valueOf(transaction.getTransCommInterchangeIn()))
                        .transCommSwitchPai(BigDecimal.valueOf(transaction.getTransCommSwitchPai()))
                        
                        .transCommTtc(BigDecimal.valueOf(transaction.getTva() + transaction.getCommHT()))

                        .transProviderPaymentReference(transaction.getPaymentReference())
                        .transReceiverPaymentReference(transaction.getReceiverReference())
                       // .transPprDonneur(transaction.getPprDonneur())
                       // .transPprBeneficiaire(transaction.getPprBeneficiaire())
 
                        // .insFinProvider(null)
                        // .insFinReceiver(null)
                        // .transDate(localDateTimeNow)
                        .transDate(Tools.DateTimeUtil.parseDateTime(transaction.getPaymentDatetime(),
                                Tools.DateTimeUtil.DEFAULT_PATTERN2))

                        .transRef(RefCalculator.generateRef())
                        .typeOpBoolQuiPaieCom(typeOpBoolQuiPaieCom)
                        .transJetonEmisNo(transaction.getTransOTP())
                        .transJetonEmisExpireDate(
                                otp != null ? otp.getOtpCreationDateTime().plusMinutes(otp.getOtpExpireDelaiCommun())
                                        : null)

                        .transProviderChannel(Constantes.Transaction.ProviderChannel.SWITCH)

                       // .transPprDonneur(transaction.getPprDonneur())
                        //.tansPprBeneficiaire(transaction.getPprBeneficiaire())
       
                        .transDate(localDateTimeNow)
                        .transValeurDate(localDateTimeNow.toLocalDate())
                        .transComptableDate(localDateTimeNow.toLocalDate())
                        .transBenClientWalletNo(
                                (walletBeneficiaire == null) ? null:(bBenPass ? null : walletBeneficiaire.getWalletNo())
                                        )

                        .transBenClientRib(
                                (compteBeneficiaire == null) ? null : (bBenPass ? null : compteBeneficiaire.getCompteRib()) )
                        
                        .transBenPassPieceIdentNo(bBenPass?transaction.getTransBenPassIdent():null)
                        .transBenPassTelMobileNo( bBenPass?transaction.getTelPassBeneficiaire():null )
                        // .transBenPassPrenom  ( (bBenPass && bOtpNominatif)?otp.getOtpBenPrenom():null )
                        // .transBenPassNom  ( (bBenPass && bOtpNominatif)?otp.getOtpBenNom():null )

.transBenPassNom(cptexDON!=null?cptexDON.getPersonnePTitu().getPpNom():null)
.transBenPassPrenom(cptexDON!=null?cptexDON.getPersonnePTitu().getPpPrenom():null)
.transCommDoTtc(BigDecimal.valueOf(transaction.getTransCommTtcDO()))
.transCommNet(BigDecimal.valueOf(transaction.getTransCommNet()))


                        // .transDate(Instant.now() )
                        // .devise(deviseTND)
                        .build();

                       // entity.setTransCommDoTtc(BigDecimal.valueOf(tx.getTransCommTtcDO()));

                log.info(Instant.now().toString());
                TransactionEntity savedTransaction = transactionRepository.save(transactionEntity);

                 PieceIdentiteEntity typePieceIdentBenPass =null;
                    if (bBenPass)
                        typePieceIdentBenPass = pieceIdentiteRepository
                            .findFirstByPieceIdentiteCode(transaction.getTransBenPassTypeIdent());

                DeviseEntity deviseTND = deviseService.getCurrentDevise();  // deviseRepository.findFirstByDeviseCodeAlpha("TND");

                SwitchEntity switchEntity = switchRepository
                        .findFirstBySwitchPaiCode(Constantes.Transaction.MillimeParams.CODE_SWITCH);
                savedTransaction.setDevise(deviseTND);
                savedTransaction.setSwitchPai(switchEntity);
                savedTransaction.setSwitchPaiCode(switchEntity != null ? switchEntity.getSwitchPaiCode() : null);
                savedTransaction.setTransSwitchPaiRetourCode(Constantes.Transaction.CodeRetourSwitch.OPERATION_REUSSIE);

                
                //savedTransaction.setTransSwitchPaiTransNo(notification.getPaymentReference());
                savedTransaction.setTransSwitchPaiTransNo(notification.getIdTransaction());

                savedTransaction.setTransSwitchPaiTransDate(Tools.DateTimeUtil
                        .parseDateTime(notification.getPaymentDatetime(), Tools.DateTimeUtil.DEFAULT_PATTERN2)
                        .toLocalDate());

                savedTransaction.setDeviseCodeNum(deviseTND.getDeviseCodeNum());
                savedTransaction.setDeviseCodeAlpha(deviseTND.getDeviseCodeAlpha());

                InsFinEntity insFinReceiver = insFinRepository
                        .findFirstByInsFinCode(transaction.getInstitutionBenificiaire());
                StatutTransEntity statutTransEntity = statutTransRepository
                        .findFirstByStatutTransCode(Constantes.Transaction.CodeRetourSwitch.OPERATION_REUSSIE);

                TypeOpEntity operationEntity = operationRepo.findFirstByOperationCode(transaction.getCodeOperation());
                savedTransaction.setStatutTrans(statutTransEntity);
                savedTransaction.setStatutTransCode(statutTransEntity.getStatutTransCode());

                savedTransaction.setTypeOpCode(operationEntity.getOperationCode());
                savedTransaction.setTypeOperation(operationEntity);
                savedTransaction.setTypeOpCode(operationEntity.getOperationCode());
                savedTransaction.setTransTypeOpLibCourt(operationEntity.getTypeOpLibCourt());
                savedTransaction.setTypeOpSwitchPaiSmtApiCode(operationEntity.getTypeOpSwitchCode());

                savedTransaction.setWalletDoClient(walletDonneur);
                savedTransaction.setCompteDoClient(compteTelDonneur);


                

                // SwitchEntity switchEntity=
                // switchRepository.findFirstBySwitchCode(Constantes.Transaction.MillimeParams.Code_Switch)
                // ;
                // // UniteGestionEntity unitegEntity insFinProvider x                   insFinReceiver y

                savedTransaction.setInsFinProvider(insFinReceiver);
                savedTransaction.setInsFinReceiver(insFinProvider);

                savedTransaction
                        .setInsFinReceiverCodeNum(insFinProvider != null ? insFinProvider.getInsFinCode() : null);
                savedTransaction.setInsFinReceiverCodeAlpha(
                        insFinProvider != null ? insFinProvider.getInsFinCodeAlpha() : null);
                savedTransaction
                        .setInsFinProviderCodeNum(insFinReceiver != null ? insFinReceiver.getInsFinCode() : null);
                savedTransaction.setInsFinProviderCodeAlpha(
                        insFinReceiver != null ? insFinReceiver.getInsFinCodeAlpha() : null);


savedTransaction.setTypePieceIdentBenPass(bBenPass ? typePieceIdentBenPass:null);                    
savedTransaction.setTypePieceIdentBenPassCode((typePieceIdentBenPass!=null)?typePieceIdentBenPass.getPieceIdentiteCode():null                );
                                                
              
                // savedTransaction.setSwitchPai( switchEntity);

                transactionRepository.save(transactionEntity);



                GenericMPaymentResponseModel genricMPpayRespModel = GenericMPaymentResponseModel.builder()
                        .resultCode(Constantes.Transaction.CodeRetourSwitch.OPERATION_REUSSIE)
                        .idTransaction("id")
                        .receiverReference  (transaction.getPaymentReference())
                        .paymentReference  (transaction.getReceiverReference())
                        // .paymentDatetime( Tools.DateTimeUtil.formatDateTime(localDateTimeNow))
                        .paymentDatetime(transaction.getPaymentDatetime())

                        .additionalData("additionalData")
                        .description("description")
                        .build();

                NotificationEntity notif = NotificationEntity.builder()
                        .subject(Constantes.MILLIMES_NOTIFICATION_SUBJECT)
                        .message("Vous avez reçu un transfert de " + transaction.getMontant())
                        .methode(Constantes.MILLIMES_NOTIFICATION_METHODE_USER)
                        .destinataire(transaction.getTelBeneficiaire())
                        .build();
                notificationService.processTask(notif, null);

                return ResponseEntity.status(HttpStatus.CREATED).body(genricMPpayRespModel);

            } // transaction is null
            else
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(transaction);

        } catch (RetryableException e) {
            return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body("Connexion refusé");
        } catch (MimException bex) {

            GenericMPaymentResponseModel genricMPpayRespModel = GenericMPaymentResponseModel.builder()
                    .description("")
                    .resultCode(Constantes.Transaction.CodeRetourSwitch.ERREUR_GENERALE)
                    .receiverReference(null)
                    .idTransaction(notification != null ? notification.getIdTransaction() : null)
                    .paymentReference(notification != null ? notification.getPaymentReference():null)
                    .paymentDatetime(notification != null ? notification.getPaymentDatetime() : null)
                    // .additionalData("additionalData" )
                    // .errorCode("0005")
                    .errorDesc("FAIL")

                    .resultId("ProceedWithSuccess")

                    .build();

            switch (bex.getNoOrdre()) {
                case  ExceptionConstantes.BUSINESS.SOLDE_INSUFFISANT : 
                case  ExceptionConstantes.SWITCH.ERREUR_SOLDE_INSUFFISANT : 
                    genricMPpayRespModel
                            .setResultCode(Constantes.Transaction.CodeRetourSwitch.ERREUR_SOLDE_INSUFFISANT); 
                    break;
                case  ExceptionConstantes.SWITCH.ERREUR_INPUT_AMOUNT : 
                    genricMPpayRespModel.setResultCode(Constantes.Transaction.CodeRetourSwitch.ERREUR_INPUT_AMOUNT); 
                    break;

                case  ExceptionConstantes.BUSINESS.OTP_NON_VALIDE : 
                case  ExceptionConstantes.SWITCH.ERREUR_OTP_ERRONE : 
                    genricMPpayRespModel.setResultCode(Constantes.Transaction.CodeRetourSwitch.ERREUR_OTP_ERRONE); 
                    break;
                case  ExceptionConstantes.SWITCH.ERREUR_OTP_EXPIRE : 
                    genricMPpayRespModel.setResultCode(Constantes.Transaction.CodeRetourSwitch.ERREUR_OTP_EXPIRE); 
                    break;     
                
                case  ExceptionConstantes.SWITCH.EREUR_INPUT_IDENTITY_NUM : 
                    genricMPpayRespModel.setResultCode(Constantes.Transaction.CodeRetourSwitch.EREUR_INPUT_IDENTITY_NUM); 
                    break;      
                
                case  ExceptionConstantes.SWITCH.EREUR_INPUT_IDENTITY_TYPE : 
                    genricMPpayRespModel.setResultCode(Constantes.Transaction.CodeRetourSwitch.EREUR_INPUT_IDENTITY_TYPE); 
                    break;  

                case  ExceptionConstantes.SWITCH.ERREUR_WALLET_INVALIDE : 
                    genricMPpayRespModel.setResultCode(Constantes.Transaction.CodeRetourSwitch.ERREUR_WALLET_INVALIDE); 
                break;                   
                                          

            }
            return ResponseEntity.status(HttpStatus.CREATED).body(genricMPpayRespModel);
        }

    }



}