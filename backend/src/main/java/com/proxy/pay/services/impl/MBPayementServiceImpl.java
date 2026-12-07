package com.proxy.pay.services.impl;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.proxy.pay.config.Constantes;
import com.proxy.pay.config.ExceptionConstantes;
import com.proxy.pay.entities.ActiviteEntity;
import com.proxy.pay.entities.AgregateurEntity;
import com.proxy.pay.entities.CompteEntity;
import com.proxy.pay.entities.DeviseEntity;
import com.proxy.pay.entities.FacturierCritereEntity;
import com.proxy.pay.entities.InsFinEntity;
import com.proxy.pay.entities.PPEntity;
import com.proxy.pay.entities.PieceIdentiteEntity;
import com.proxy.pay.entities.RoleEntity;
import com.proxy.pay.entities.StatutTransEntity;
import com.proxy.pay.entities.SwitchEntity;
import com.proxy.pay.entities.TransactionEntity;
import com.proxy.pay.entities.TypeOpEntity;
import com.proxy.pay.entities.UniteGestionEntity;
import com.proxy.pay.entities.WalletEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.helpers.GenericMPayment;
import com.proxy.pay.helpers.IdSessionGenerator;
import com.proxy.pay.helpers.KeycloakHelper;
import com.proxy.pay.helpers.Tools;
import com.proxy.pay.models.GenericMPaymentRequestModel;
import com.proxy.pay.models.GenericMPaymentResponseModel;
import com.proxy.pay.models.ProviderModel;
import com.proxy.pay.models.SwitchWalletModel;
import com.proxy.pay.models.Transaction2Model;
import com.proxy.pay.models.UniteGestionModel;
import com.proxy.pay.repositories.ActiviteRepository;
import com.proxy.pay.repositories.AgenceRepository;
import com.proxy.pay.repositories.AgentRepository;
import com.proxy.pay.repositories.AgregateurRepository;
import com.proxy.pay.repositories.DeviseRepository;
import com.proxy.pay.repositories.FacturierCritereRepository;
import com.proxy.pay.repositories.InsFinRepository;
import com.proxy.pay.repositories.OperationRepository;
import com.proxy.pay.repositories.PPRepository;
import com.proxy.pay.repositories.PieceIdentiteRepository;
import com.proxy.pay.repositories.RoleRepository;
import com.proxy.pay.repositories.StatutTransRepository;
import com.proxy.pay.repositories.SwitchRepository;
import com.proxy.pay.repositories.TransactionRepository;
import com.proxy.pay.repositories.UniteGestionRepository;
import com.proxy.pay.services.ActiviteService;
import com.proxy.pay.services.CompteService;
import com.proxy.pay.services.MBPaymentService;

import feign.Feign;
import feign.jackson.JacksonEncoder;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.json.JsonParseException;
import org.springframework.boot.json.JsonParser;
import org.springframework.boot.json.JsonParserFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class MBPayementServiceImpl implements MBPaymentService {

    @Autowired
    AgregateurRepository  agregateurRepository;

    @Autowired
    TransactionRepository transactionRepository;

    @Autowired
    PieceIdentiteRepository pieceIdentiteRepository;

    @Autowired
    FacturierCritereRepository  facturierCritereRepository;

    @Autowired
    DeviseRepository deviseRepository;

    @Autowired
    InsFinRepository insFinRepository;

    @Autowired
    CompteService compteService;

    @Autowired
    SwitchRepository switchRepository;

    @Autowired
    PPRepository ppRepository;

    @Autowired
    UniteGestionRepository uniteGestionRepository;

    @Autowired
    AgenceRepository agenceRepository;

    @Autowired
    AgentRepository agentRepository;
    @Autowired
    RoleRepository roleRepository;
    @Autowired
    OperationRepository operationRepo;
    @Autowired
    StatutTransRepository statutTransRepository;

    @Value("${url.switch}")
    String urlBackend;

//    @Override
//    @Transactional
//    public GenericMPaymentResponseModel transferer(Transaction2Model transaction,
//            CompteEntity compteDonneur,
//            WalletEntity walletDonneur,RoleEntity operateur,boolean bClientMobile) throws MimException {
//
//        GenericMPayment genericMPayment = Feign.builder()
//                .encoder(new JacksonEncoder())
//                // .encoder(new SpringFormEncoder())
//                .target(GenericMPayment.class, "http://localhost:3000");
//        // TransactionEntity transactionResult =
//        // transactionRepository.save(transactionEntity);
//
//        GenericMPaymentRequestModel req = GenericMPaymentRequestModel.builder()
//                .transactionType(Constantes.Transaction.TransactionType.Transfert)
//                .motif(null)
//                .transmissionNumber(1L)
//                .paymentReference(transaction.getPaymentReference())
//                .paymentDatetime(Long.toString(new Date().getTime()))
//                .idSessionProvider("1641479980323")
//                .serviceProvider(transaction.getInstitutionEmetteur())
//                .serviceReceiver(transaction.getInstitutionBenificiaire())
//                .qrCode(null)
//                .amount(Double.toString(transaction.getMontant()))
//                .additionalAmount(null)
//                .providerChannel(Constantes.Transaction.ProviderChannel.MOBILE)
//                .idWalletProvider(null)
//                .identityTypeProvider(null)
//                .msisdnProvider(transaction.getTelDonneur())
//                .idWalletReceiver(null)
//                .identityTypeReceiver(null)
//                .identityValueReceiver(null)
//                .msisdnReceiver(transaction.getTelBeneficiaire())
//                .build();
//
//        String resp = genericMPayment.transferer(req);
//        log.info(resp);
//
//        JsonParser parser = JsonParserFactory.getJsonParser();
//        Map<String, Object> response = null;
//        try {
//            response = parser.parseMap(resp);
//        } catch (JsonParseException e) {
//            response = null;
//            return null;
//        }
//        try {
//            if (response != null) {
//                GenericMPaymentResponseModel genMPaymentRespMod = GenericMPaymentResponseModel.builder()
//                        .resultCode(response.get("resultCode").toString())
//                        .idTransaction(response.get("idTransaction").toString())
//                        .paymentReference(response.get("paymentReference").toString())
//                        .paymentDatetime(response.get("paymentDatetime").toString())
//                        .receiverReference(response.get("receiverReference").toString())
//                        .additionalData(response.get("additionalData") == null ? null
//                                : response.get("additionalData").toString())
//                        .description(response.get("description").toString())
//                        .build();
//
//                // GenericMPaymentResponseModel genricMPpayRespModel =
//                // mbPaymentService.transferer(transaction,compteDonneur);
//
//                if (genMPaymentRespMod.getResultCode().equals("00")) {
//                    transaction.setSoldeAvant(compteService.getSoldeByIndicateur(compteDonneur).floatValue());
//                    compteService.ajouterValeurAIndicateur(compteDonneur,
//                            Constantes.MILLIMES_INDICATEUR_PLAFOND_TRANSACTIONS_CODE,
//                            BigDecimal.valueOf(transaction.getMontant()));
//                    compteService.ajouterValeurAIndicateur(compteDonneur, Constantes.MILLIMES_INDICATEUR_SOLDE_CODE,
//                            BigDecimal.valueOf((transaction.getMontant() +
//                                    transaction.getCommHT() +
//                                    transaction.getTva()) * -1));
//                    transaction.setSoldeApres(compteService.getSoldeByIndicateur(compteDonneur).floatValue());
//                }
//
//                PPEntity ppDO = null;
//
//                ppDO = ppRepository.findFirstByPpNoTelMobile(transaction.getTelDonneur());
//                TransactionEntity transactionEntity = TransactionEntity
//                        .builder()
//                        .transBenClientSoldeAvant(BigDecimal.valueOf(transaction.getSoldeBeneficiaireAvant()))
//                        .transBenClientSoldeApres(BigDecimal.valueOf(transaction.getSoldeBeneficiaireApres()))
//                        .transBenClientTelMobileNo(transaction.getTelBeneficiaire())
//
//                        .transDoClientTelMobileno(transaction.getTelDonneur())
//                        .transDoPassPieceIdentNo(ppDO.getPpNoPieceIdentite())
//                        .transDoPassNom(ppDO.getPpNom())
//                        .transDoPassPrenom(ppDO.getPpPrenom())
//                        .transDoClientSoldeAvant(BigDecimal.valueOf(transaction.getSoldeAvant()))
//                        .transDoClientSoldeApres(BigDecimal.valueOf(transaction.getSoldeApres()))
//
//                        .transDoClientWalletNo(
//                                (walletDonneur != null) ? walletDonneur.getWalletNo() : "")
//
//                        .transMontNominal(BigDecimal.valueOf(transaction.getMontant()))
//                        .transCommHt(BigDecimal.valueOf(transaction.getCommHT()))
//                        .transCommTva(BigDecimal.valueOf(transaction.getTva()))
//                        .transCommTtc(BigDecimal.valueOf(transaction.getTva() + transaction.getCommHT()))
//
//                        .transRef(transaction.getTransReference())
//                        .transProviderPaymentReference(transaction.getPaymentReference())
//                        .transReceiverPaymentReference(genMPaymentRespMod.getReceiverReference())
//                        //.transPprDonneur(transaction.getPprDonneur())
//                        //.transPprBeneficiaire(transaction.getPprBeneficiaire())
//
//
//                        .transInfoLibre(transaction.getTransInfoLibre())
//                        .transProviderChannel(transaction.getCanal())
//
//                        // .insFinProvider(null)
//                        // .insFinReceiver(null)
//                        // .transDate(Long.toString(new Date().getTime()))
//                        .transDate(LocalDateTime.now().minusHours(1))
//                        // .transDate(ZonedDateTime.now())
//                        // .devise(deviseTND)
//                        .build();
//
//                TransactionEntity savedTransaction = transactionRepository.save(transactionEntity);
//
//                DeviseEntity deviseTND = deviseRepository.findByDeviseCodeAlphaAndDeviseLangue("TND","fr");
//
//                savedTransaction.setDevise(deviseTND);
//
//                InsFinEntity insFinProvider = insFinRepository
//                        .findFirstByInsFinCode(transaction.getInstitutionEmetteur());
//
//                InsFinEntity insFinReceiver = insFinRepository
//                        .findFirstByInsFinCode(transaction.getInstitutionBenificiaire());
//                TypeOpEntity operationEntity = operationRepo.findFirstByOperationCode(transaction.getCodeOperation());
//
//                StatutTransEntity statutTransEntity = null;
//                Map<String, List<String>> attributes = KeycloakHelper.getUserAttributes();
//                if (attributes==null)
//                        transaction.setCaissierGuichetier(true);
//
//                if (bClientMobile || transaction.getCaissierGuichetier() || transaction.getCodeOperation().equals("TRANFOND")) {
//                    statutTransEntity = statutTransRepository
//                            .findFirstByStatutTransCode(Constantes.Transaction.CodeStatut.Operation_terminee);
//
//                } else {
//                    statutTransEntity = statutTransRepository
//                            .findFirstByStatutTransCode(
//                                    Constantes.Transaction.CodeStatut.Deuxieme_validation_necessaire);
//
//                }
//                if (operateur!=null && !bClientMobile)
//                savedTransaction.setAgentPaiProvider(operateur.getAgentPai());
//
//
//                SwitchEntity switchEntity = switchRepository
//                        .findFirstBySwitchPaiCode(Constantes.Transaction.MillimeParams.CODE_SWITCH);
//                UniteGestionEntity unitegEntity = uniteGestionRepository
//                        .findFirstByUniteGestionCode(Constantes.Transaction.MillimeParams.CODE_UNITE_GESTION);
//                if (operateur!=null)
//                        unitegEntity=operateur.getUniteGestion();
//
//                savedTransaction.setInsFinProvider(insFinProvider);
//                savedTransaction.setInsFinReceiver(insFinReceiver);
//                savedTransaction.setStatutTrans(statutTransEntity);
//                savedTransaction.setSwitchPai(switchEntity);
//                savedTransaction.setTypeOperation(operationEntity);
//                savedTransaction.setTypeOpCode(operationEntity.getOperationCode());
//
//                savedTransaction.setUniteGestionProvider(unitegEntity);
//                savedTransaction.setTypePieceIdentDoPass(ppDO.getPieceIdentite());
//
//                return genMPaymentRespMod;
//
//            } else
//                return null;
//        } catch (NumberFormatException ex) {
//            return null;
//        }
//    }
@Override
@Transactional
public GenericMPaymentResponseModel transferer(Transaction2Model transaction,
                                               CompteEntity compteDonneur,
                                               WalletEntity walletDonneur, RoleEntity operateur, boolean bClientMobile) throws MimException {

    GenericMPayment genericMPayment = Feign.builder()
            .encoder(new JacksonEncoder())
            .target(GenericMPayment.class, "http://localhost:3000");

    GenericMPaymentRequestModel req = GenericMPaymentRequestModel.builder()
            .transactionType(Constantes.Transaction.TransactionType.Transfert)
            .motif(null)
            .transmissionNumber(1L)
            .paymentReference(transaction.getPaymentReference())
            .paymentDatetime(Long.toString(new Date().getTime()))
            .idSessionProvider("1641479980323")
            .serviceProvider(transaction.getInstitutionEmetteur())
            .serviceReceiver(transaction.getInstitutionBenificiaire())
            .qrCode(null)
            .amount(Double.toString(transaction.getMontant()))
            .additionalAmount(null)
            .providerChannel(Constantes.Transaction.ProviderChannel.MOBILE)
            .idWalletProvider(null)
            .identityTypeProvider(null)
            .msisdnProvider(transaction.getTelDonneur())
            .idWalletReceiver(null)
            .identityTypeReceiver(null)
            .identityValueReceiver(null)
            .msisdnReceiver(transaction.getTelBeneficiaire())
            .build();

    String resp = genericMPayment.transferer(req);
    log.info(resp);

    JsonParser parser = JsonParserFactory.getJsonParser();
    Map<String, Object> response = null;
    try {
        response = parser.parseMap(resp);
    } catch (JsonParseException e) {
        response = null;
        return null;
    }
    try {
        if (response != null) {
            GenericMPaymentResponseModel genMPaymentRespMod = GenericMPaymentResponseModel.builder()
                    .resultCode(response.get("resultCode").toString())
                    .idTransaction(response.get("idTransaction").toString())
                    .paymentReference(response.get("paymentReference").toString())
                    .paymentDatetime(response.get("paymentDatetime").toString())
                    .receiverReference(response.get("receiverReference").toString())
                    .additionalData(response.get("additionalData") == null ? null
                            : response.get("additionalData").toString())
                    .description(response.get("description").toString())
                    .build();

            if (genMPaymentRespMod.getResultCode().equals("00")) {
                transaction.setSoldeAvant(compteService.getSoldeByIndicateur(compteDonneur).floatValue());

                // 1. First check outflow limit (SORTIE_TRANSFER must stay under SORTIE_MAX)
                compteService.checkAjouterValeurAIndicateur(compteDonneur,
                        Constantes.MillimeIndicators.SORTIE_TRANSFER,
                        BigDecimal.valueOf(transaction.getMontant()));

                // 2. Then check and update balance (SOLDE_CLI must stay under SOLDE_MAX)
                float totalAmount = transaction.getMontant() + transaction.getCommHT() + transaction.getTva();
                compteService.checkAjouterValeurAIndicateur(compteDonneur,
                        Constantes.MillimeIndicators.SOLDE_CLI,
                        BigDecimal.valueOf(totalAmount * -1));

                // 3. If checks pass, apply the updates
                compteService.ajouterValeurAIndicateur(compteDonneur,
                        Constantes.MillimeIndicators.SORTIE_TRANSFER,
                        BigDecimal.valueOf(transaction.getMontant()));

                compteService.ajouterValeurAIndicateur(compteDonneur,
                        Constantes.MillimeIndicators.SOLDE_CLI,
                        BigDecimal.valueOf(totalAmount * -1));

                transaction.setSoldeApres(compteService.getSoldeByIndicateur(compteDonneur).floatValue());
            }

            PPEntity ppDO = null;

            ppDO = ppRepository.findFirstByPpNoTelMobile(transaction.getTelDonneur());
            TransactionEntity transactionEntity = TransactionEntity
                    .builder()
                    .transBenClientSoldeAvant(BigDecimal.valueOf(transaction.getSoldeBeneficiaireAvant()))
                    .transBenClientSoldeApres(BigDecimal.valueOf(transaction.getSoldeBeneficiaireApres()))
                    .transBenClientTelMobileNo(transaction.getTelBeneficiaire())

                    .transDoClientTelMobileno(transaction.getTelDonneur())
                    .transDoPassPieceIdentNo(ppDO.getPpNoPieceIdentite())
                    .transDoPassNom(ppDO.getPpNom())
                    .transDoPassPrenom(ppDO.getPpPrenom())
                    .transDoClientSoldeAvant(BigDecimal.valueOf(transaction.getSoldeAvant()))
                    .transDoClientSoldeApres(BigDecimal.valueOf(transaction.getSoldeApres()))

                    .transDoClientWalletNo(
                            (walletDonneur != null) ? walletDonneur.getWalletNo() : "")

                    .transMontNominal(BigDecimal.valueOf(transaction.getMontant()))
                    .transCommHt(BigDecimal.valueOf(transaction.getCommHT()))
                    .transCommTva(BigDecimal.valueOf(transaction.getTva()))
                    .transCommTtc(BigDecimal.valueOf(transaction.getTva() + transaction.getCommHT()))

                    .transRef(transaction.getTransReference())
                    .transProviderPaymentReference(transaction.getPaymentReference())
                    .transReceiverPaymentReference(genMPaymentRespMod.getReceiverReference())

                    .transInfoLibre(transaction.getTransInfoLibre())
                    .transProviderChannel(transaction.getCanal())

                    .transDate(LocalDateTime.now().minusHours(1))
                    .build();

            TransactionEntity savedTransaction = transactionRepository.save(transactionEntity);

            DeviseEntity deviseTND = deviseRepository.findByDeviseCodeAlphaAndDeviseLangue("TND", "fr");

            savedTransaction.setDevise(deviseTND);

            InsFinEntity insFinProvider = insFinRepository
                    .findFirstByInsFinCode(transaction.getInstitutionEmetteur());

            InsFinEntity insFinReceiver = insFinRepository
                    .findFirstByInsFinCode(transaction.getInstitutionBenificiaire());
            TypeOpEntity operationEntity = operationRepo.findFirstByOperationCode(transaction.getCodeOperation());

            StatutTransEntity statutTransEntity = null;
            Map<String, List<String>> attributes = KeycloakHelper.getUserAttributes();
            if (attributes == null)
                transaction.setCaissierGuichetier(true);

            if (bClientMobile || transaction.getCaissierGuichetier() || transaction.getCodeOperation().equals("TRANFOND")) {
                statutTransEntity = statutTransRepository
                        .findFirstByStatutTransCode(Constantes.Transaction.CodeStatut.Operation_terminee);

            } else {
                statutTransEntity = statutTransRepository
                        .findFirstByStatutTransCode(
                                Constantes.Transaction.CodeStatut.Deuxieme_validation_necessaire);

            }
            if (operateur != null && !bClientMobile)
                savedTransaction.setAgentPaiProvider(operateur.getAgentPai());

            SwitchEntity switchEntity = switchRepository
                    .findFirstBySwitchPaiCode(Constantes.Transaction.MillimeParams.CODE_SWITCH);
            UniteGestionEntity unitegEntity = uniteGestionRepository
                    .findFirstByUniteGestionCode(Constantes.Transaction.MillimeParams.CODE_UNITE_GESTION);
            if (operateur != null)
                unitegEntity = operateur.getUniteGestion();

            savedTransaction.setInsFinProvider(insFinProvider);
            savedTransaction.setInsFinReceiver(insFinReceiver);
            savedTransaction.setStatutTrans(statutTransEntity);
            savedTransaction.setSwitchPai(switchEntity);
            savedTransaction.setTypeOperation(operationEntity);
            savedTransaction.setTypeOpCode(operationEntity.getOperationCode());

            savedTransaction.setUniteGestionProvider(unitegEntity);
            savedTransaction.setTypePieceIdentDoPass(ppDO.getPieceIdentite());

            return genMPaymentRespMod;

        } else
            return null;
    } catch (NumberFormatException ex) {
        return null;
    }
}

//    @Override
//    @Transactional
//    public GenericMPaymentResponseModel payerFacture(  Transaction2Model transaction,
//                                                CompteEntity compteDonneur, WalletEntity walletDonneur,
//                                                RoleEntity operateur,boolean bClientMobile)  throws MimException {
//
//        GenericMPayment genericMPayment = Feign.builder()
//                .encoder(new JacksonEncoder())
//                // .encoder(new SpringFormEncoder())
//                .target(GenericMPayment.class, "http://localhost:3000");
//
//        GenericMPaymentRequestModel req = GenericMPaymentRequestModel.builder()
//                .transactionType(Constantes.Transaction.TransactionType.Paiement_facture)
//                .motif(null)
//                .transmissionNumber(1L)
//                .paymentReference(transaction.getPaymentReference())
//                .paymentDatetime(Long.toString(new Date().getTime()))
//                .idSessionProvider("1641479980323")
//                .serviceProvider(transaction.getInstitutionEmetteur())
//                .serviceReceiver(transaction.getInstitutionBenificiaire())
//                .qrCode(transaction.getQrCode())
//                .amount(Double.toString(transaction.getMontant()))
//                .additionalAmount(null)
//                .providerChannel(Constantes.Transaction.ProviderChannel.MOBILE)
//                .idWalletProvider(null)
//                .identityTypeProvider(null)
//                .msisdnProvider(transaction.getTelDonneur())
//                .idWalletReceiver(null)
//                .identityTypeReceiver(null)
//                .identityValueReceiver(null)
//                .msisdnReceiver(transaction.getTelBeneficiaire())
//
//                .build();
//
//        String resp = genericMPayment.transferer(req);
//        log.info(resp);
//
//        JsonParser parser = JsonParserFactory.getJsonParser();
//        Map<String, Object> response = null;
//        try {
//            response = parser.parseMap(resp);
//        } catch (JsonParseException e) {
//            response = null;
//            return null;
//        }
//        try {
//            if (response != null) {
//                GenericMPaymentResponseModel genMPaymentRespMod = GenericMPaymentResponseModel.builder()
//                        .resultCode(response.get("resultCode").toString())
//                        .idTransaction(response.get("idTransaction").toString())
//                        .paymentReference(response.get("paymentReference").toString())
//                        .paymentDatetime(response.get("paymentDatetime").toString())
//                        .receiverReference(response.get("receiverReference").toString())
//                        .additionalData(response.get("additionalData") == null ? null
//                                : response.get("additionalData").toString())
//                        .description(response.get("description").toString())
//                        .build();
//
//                // GenericMPaymentResponseModel genricMPpayRespModel =
//                // mbPaymentService.transferer(transaction,compteDonneur);
//
//                if (genMPaymentRespMod.getResultCode().equals("00")) {
//                    transaction.setSoldeAvant(compteService.getSoldeByIndicateur(compteDonneur).floatValue());
//                    compteService.ajouterValeurAIndicateur(compteDonneur,
//                            Constantes.MILLIMES_INDICATEUR_PLAFOND_TRANSACTIONS_CODE,
//                            BigDecimal.valueOf(transaction.getMontant()));
//                    compteService.ajouterValeurAIndicateur(compteDonneur, Constantes.MILLIMES_INDICATEUR_SOLDE_CODE,
//                            BigDecimal.valueOf((transaction.getMontant()
//
//                                    ) * -1));
//                    transaction.setSoldeApres(compteService.getSoldeByIndicateur(compteDonneur).floatValue());
//                }
//
//                PPEntity ppDO = null;
//
//                LocalDateTime localDateTimeNow=LocalDateTime.now(ZoneId.of(Constantes.DEFAULT_TZ));
//
//
//                ppDO = ppRepository.findFirstByPpNoTelMobile(transaction.getTelDonneur());
//                log.info("payerFacture: transaction.getTelDonneur() = {}", transaction.getTelDonneur());
//                TransactionEntity transactionEntity = TransactionEntity
//                        .builder()
//                        .transFacturierCritereValue(transaction.getTransFacturierCritereValue())
//                        .critereCode(transaction.getCritereCode())
//                        .facturierCode(transaction.getFacturierCode())
//                        //.transAgregateurId(transaction.getTransAgregateurId())
//
//                        .transBenClientSoldeAvant(BigDecimal.valueOf(transaction.getSoldeBeneficiaireAvant()))
//                        .transBenClientSoldeApres(BigDecimal.valueOf(transaction.getSoldeBeneficiaireApres()))
//                        .transBenClientTelMobileNo(transaction.getTelBeneficiaire())
//
//                        .transDoClientTelMobileno(transaction.getTelDonneur())
//                        .transDoPassPieceIdentNo(ppDO.getPpNoPieceIdentite())
//                        .transDoPassNom(ppDO.getPpNom())
//                        .transDoPassPrenom(ppDO.getPpPrenom())
//                        .transDoClientSoldeAvant(BigDecimal.valueOf(transaction.getSoldeAvant()))
//                        .transDoClientSoldeApres(BigDecimal.valueOf(transaction.getSoldeApres()))
//
//                        .transDoClientWalletNo(
//                                (walletDonneur != null) ? walletDonneur.getWalletNo() : "")
//
//                        .transMontNominal(BigDecimal.valueOf(transaction.getMontant()))
//                        .transCommHt(BigDecimal.valueOf(transaction.getCommHT()))
//                        .transCommTva(BigDecimal.valueOf(transaction.getTva()))
//                        .transCommTtc(BigDecimal.valueOf(transaction.getTva() + transaction.getCommHT()))
//
//                        .transRef(transaction.getTransReference())
//                        .transProviderPaymentReference(transaction.getPaymentReference())
//
//                        .transReceiverPaymentReference(genMPaymentRespMod.getReceiverReference())
//                        //.transPprDonneur(transaction.getPprDonneur())
//                       // .transPprBeneficiaire(transaction.getPprBeneficiaire())
//
//
//                        .transInfoLibre(transaction.getTransInfoLibre())
//                        .transProviderChannel(transaction.getCanal())
//
//                        // .insFinProvider(null)
//                        // .insFinReceiver(null)
//                        // .transDate(Long.toString(new Date().getTime()))
//                       // .transDate(LocalDateTime.now().minusHours(1))
//                        .transDate(  localDateTimeNow)
//                        .transTypeOpRef(transaction.getTransTypeOpRef())
//
//
//
//                        // .transDate(ZonedDateTime.now())
//                        // .devise(deviseTND)
//                        .build();
//
//                log.info("payerFacture: transactionEntity.transDoClientTelMobileno before save = {}", transactionEntity.getTransDoClientTelMobileno());
//                TransactionEntity savedTransaction = transactionRepository.save(transactionEntity);
//                log.info("payerFacture: savedTransaction.transDoClientTelMobileno after save = {}", savedTransaction.getTransDoClientTelMobileno());
//
//                //AgregateurEntity agregateur= agregateurRepository.getById(transaction.getTransAgregateurId());
//                FacturierCritereEntity  facturierCritere=facturierCritereRepository.findFirstByFacturier_FacturierAgregateurCodeAndCritere_critereCode(transaction.getFacturierCode(), transaction.getCritereCode())
//                                                                                         .orElseThrow(()->{
//                                log.info("Erreur facturier critere");
//                                return new MimException("BUSINESS",ExceptionConstantes.BUSINESS.PARAM_OBG_NUL);
//                                                });
//
//
//                DeviseEntity deviseTND = deviseRepository.findByDeviseCodeAlphaAndDeviseLangue("TND","fr");
//
//                savedTransaction.setDevise(deviseTND);
//
//                InsFinEntity insFinProvider = insFinRepository
//                        .findFirstByInsFinCode(transaction.getInstitutionEmetteur());
//
//                InsFinEntity insFinReceiver = insFinRepository
//                        .findFirstByInsFinCode(transaction.getInstitutionBenificiaire());
//                TypeOpEntity operationEntity = operationRepo.findFirstByOperationCode(transaction.getCodeOperation());
//
//                StatutTransEntity statutTransEntity = null;
//                Map<String, List<String>> attributes = KeycloakHelper.getUserAttributes();
//                if (attributes==null)
//                        transaction.setCaissierGuichetier(true);
//
//                if (transaction.getCaissierGuichetier()==null || transaction.getCaissierGuichetier() || transaction.getCodeOperation().equals("PAIEMENT")) {
//                    statutTransEntity = statutTransRepository
//                            .findFirstByStatutTransCode(Constantes.Transaction.CodeStatut.Operation_terminee);
//
//                } else {
//                    statutTransEntity = statutTransRepository
//                            .findFirstByStatutTransCode(
//                                    Constantes.Transaction.CodeStatut.Deuxieme_validation_necessaire);
//
//                }
//                if (operateur!=null && !bClientMobile)
//                savedTransaction.setAgentPaiProvider(operateur.getAgentPai());
//
//
//                SwitchEntity switchEntity = switchRepository
//                        .findFirstBySwitchPaiCode(Constantes.Transaction.MillimeParams.CODE_SWITCH);
//                UniteGestionEntity unitegEntity = uniteGestionRepository
//                        .findFirstByUniteGestionCode(Constantes.Transaction.MillimeParams.CODE_UNITE_GESTION);
//                if (operateur!=null)
//                        unitegEntity=operateur.getUniteGestion();
//
//                savedTransaction.setInsFinProvider(insFinProvider);
//                savedTransaction.setInsFinReceiver(insFinReceiver);
//                savedTransaction.setStatutTrans(statutTransEntity);
//                savedTransaction.setSwitchPai(switchEntity);
//                savedTransaction.setTypeOperation(operationEntity);
//                savedTransaction.setTypeOpCode(operationEntity.getOperationCode());
//
//                savedTransaction.setUniteGestionProvider(unitegEntity);
//                savedTransaction.setTypePieceIdentDoPass(ppDO.getPieceIdentite());
//                savedTransaction.setFacturierCritere(facturierCritere);
//                log.info("payerFacture: savedTransaction.transDoClientTelMobileno after all setters = {}", savedTransaction.getTransDoClientTelMobileno());
//                // Force update to ensure field is persisted if overwritten by database trigger
//                transactionRepository.save(savedTransaction);
//                log.info("payerFacture: after force save, transDoClientTelMobileno = {}", savedTransaction.getTransDoClientTelMobileno());
//                return genMPaymentRespMod;
//
//            } else
//                return null;
//        } catch (NumberFormatException ex) {
//            return null;
//        }
//    }
@Override
@Transactional
public GenericMPaymentResponseModel payerFacture(Transaction2Model transaction,
                                                 CompteEntity compteDonneur, WalletEntity walletDonneur,
                                                 RoleEntity operateur, boolean bClientMobile) throws MimException {

    GenericMPayment genericMPayment = Feign.builder()
            .encoder(new JacksonEncoder())
            .target(GenericMPayment.class, "http://localhost:3000");

    GenericMPaymentRequestModel req = GenericMPaymentRequestModel.builder()
            .transactionType(Constantes.Transaction.TransactionType.Paiement_facture)
            .motif(null)
            .transmissionNumber(1L)
            .paymentReference(transaction.getPaymentReference())
            .paymentDatetime(Long.toString(new Date().getTime()))
            .idSessionProvider("1641479980323")
            .serviceProvider(transaction.getInstitutionEmetteur())
            .serviceReceiver(transaction.getInstitutionBenificiaire())
            .qrCode(transaction.getQrCode())
            .amount(Double.toString(transaction.getMontant()))
            .additionalAmount(null)
            .providerChannel(Constantes.Transaction.ProviderChannel.MOBILE)
            .idWalletProvider(null)
            .identityTypeProvider(null)
            .msisdnProvider(transaction.getTelDonneur())
            .idWalletReceiver(null)
            .identityTypeReceiver(null)
            .identityValueReceiver(null)
            .msisdnReceiver(transaction.getTelBeneficiaire())

            .build();
    log.info("=== DEBUG: Java Request to Switch ===");
    log.info("TransactionType: {}", Constantes.Transaction.TransactionType.Paiement_facture);
    log.info("QR Code from transaction: {}", transaction.getQrCode());
    log.info("QR Code in request: {}", req.getQrCode());
    log.info("ServiceProvider (InstitutionEmetteur): {}", transaction.getInstitutionEmetteur());
    log.info("ServiceReceiver (InstitutionBenificiaire): {}", transaction.getInstitutionBenificiaire());
    log.info("Amount: {}", transaction.getMontant());
    log.info("ProviderChannel: {}", Constantes.Transaction.ProviderChannel.MOBILE);
    log.info("MSISDN Provider: {}", transaction.getTelDonneur());
    log.info("Full Request Object: {}", req);
    log.info("=====================================");

    String resp = genericMPayment.transferer(req);
    log.info("Switch Response: {}", resp);



    JsonParser parser = JsonParserFactory.getJsonParser();
    Map<String, Object> response = null;
    try {
        response = parser.parseMap(resp);
    } catch (JsonParseException e) {
        response = null;
        return null;
    }
    try {
        if (response != null) {
            GenericMPaymentResponseModel genMPaymentRespMod = GenericMPaymentResponseModel.builder()
                    .resultCode(response.get("resultCode").toString())
                    .idTransaction(response.get("idTransaction").toString())
                    .paymentReference(response.get("paymentReference").toString())
                    .paymentDatetime(response.get("paymentDatetime").toString())
                    .receiverReference(response.get("receiverReference").toString())
                    .additionalData(response.get("additionalData") == null ? null
                            : response.get("additionalData").toString())
                    .description(response.get("description").toString())
                    .build();

            if (genMPaymentRespMod.getResultCode().equals("00")) {
                transaction.setSoldeAvant(compteService.getSoldeByIndicateur(compteDonneur).floatValue());

                // 1. First check outflow limit (SORTIE_TRANSFER must stay under SORTIE_MAX)
//                compteService.checkAjouterValeurAIndicateur(compteDonneur,
//                        Constantes.MillimeIndicators.SORTIE_TRANSFER,
//                        BigDecimal.valueOf(transaction.getMontant()));

                // 2. Then check and update balance (SOLDE_CLI must stay under SOLDE_MAX)
//                compteService.checkAjouterValeurAIndicateur(compteDonneur,
//                        Constantes.MillimeIndicators.SOLDE_CLI,
//                        BigDecimal.valueOf(transaction.getMontant() * -1));

                // 3. If checks pass, apply the updates
//                compteService.ajouterValeurAIndicateur(compteDonneur,
//                        Constantes.MillimeIndicators.SORTIE_TRANSFER,
//                        BigDecimal.valueOf(transaction.getMontant()));

//                compteService.ajouterValeurAIndicateur(compteDonneur,
//                        Constantes.MillimeIndicators.SOLDE_CLI,
//                        BigDecimal.valueOf(transaction.getMontant() * -1));
                BigDecimal transactionAmount = BigDecimal.valueOf(transaction.getMontant());

                // 1. First check if balance (SOLDE_CLI) is sufficient
                BigDecimal currentBalance = compteService.getSoldeByIndicateur(compteDonneur);
                if (currentBalance.compareTo(transactionAmount) < 0) {
                    log.error("Insufficient balance: current={}, required={}",
                            currentBalance, transactionAmount);
                    throw new MimException("BUSINESS", 3, "Insufficient balance");
                }

                // 2. Check if outflow limit (SORTIE_MAX) would be exceeded
                BigDecimal currentCashout = compteService.getValeurIndicateur(compteDonneur,
                        Constantes.MillimeIndicators.SORTIE_CASHOUT);
                BigDecimal currentTransfer = compteService.getValeurIndicateur(compteDonneur,
                        Constantes.MillimeIndicators.SORTIE_TRANSFER);
                BigDecimal currentSortieCli = currentCashout.add(currentTransfer);

                BigDecimal sortieMaxLimit = compteService.getLimitForIndicator(compteDonneur,
                        Constantes.MillimeIndicators.SORTIE_MAX);

                // For bill payment, we add to SORTIE_TRANSFER
                BigDecimal newTransfer = currentTransfer.add(transactionAmount);
                BigDecimal newSortieCli = currentCashout.add(newTransfer);

                log.info("Outflow check for bill payment:");
                log.info("  Current SORTIE_CASHOUT: {}", currentCashout);
                log.info("  Current SORTIE_TRANSFER: {}", currentTransfer);
                log.info("  Current SORTIE_CLI (total): {}", currentSortieCli);
                log.info("  Adding bill payment amount: {}", transactionAmount);
                log.info("  New SORTIE_TRANSFER would be: {}", newTransfer);
                log.info("  New SORTIE_CLI (total) would be: {}", newSortieCli);
                log.info("  SORTIE_MAX limit: {}", sortieMaxLimit);

                if (newSortieCli.compareTo(sortieMaxLimit) > 0) {
                    log.error("SORTIE_MAX_EXCEEDED: cashout={}, transfer={}+{}, total={}, limit={}",
                            currentCashout, currentTransfer, transactionAmount, newSortieCli, sortieMaxLimit);
                    throw new MimException("BUSINESS", 34,
                            String.format("Outflow limit exceeded: cashout=%s, transfer=%s+%s, total=%s, limit=%s",
                                    currentCashout, currentTransfer, transactionAmount, newSortieCli, sortieMaxLimit));
                }

                // 3. If checks pass, apply the updates
                // Update balance (subtract the amount)
                compteService.ajouterValeurAIndicateur(compteDonneur,
                        Constantes.MillimeIndicators.SOLDE_CLI,
                        transactionAmount.negate());

                // Update SORTIE_TRANSFER (which will auto-update SORTIE_CLI)
                compteService.ajouterValeurAIndicateur(compteDonneur,
                        Constantes.MillimeIndicators.SORTIE_TRANSFER,
                        transactionAmount);

                transaction.setSoldeApres(compteService.getSoldeByIndicateur(compteDonneur).floatValue());
            }

            PPEntity ppDO = null;

            LocalDateTime localDateTimeNow = LocalDateTime.now(ZoneId.of(Constantes.DEFAULT_TZ));

            ppDO = ppRepository.findFirstByPpNoTelMobile(transaction.getTelDonneur());
            log.info("payerFacture: transaction.getTelDonneur() = {}", transaction.getTelDonneur());
            TransactionEntity transactionEntity = TransactionEntity
                    .builder()
                    .transFacturierCritereValue(transaction.getTransFacturierCritereValue())
                    .critereCode(transaction.getCritereCode())
                    .facturierCode(transaction.getFacturierCode())

                    .transBenClientSoldeAvant(BigDecimal.valueOf(transaction.getSoldeBeneficiaireAvant()))
                    .transBenClientSoldeApres(BigDecimal.valueOf(transaction.getSoldeBeneficiaireApres()))
                    .transBenClientTelMobileNo(transaction.getTelBeneficiaire())

                    .transDoClientTelMobileno(transaction.getTelDonneur())
                    .transDoPassPieceIdentNo(ppDO.getPpNoPieceIdentite())
                    .transDoPassNom(ppDO.getPpNom())
                    .transDoPassPrenom(ppDO.getPpPrenom())
                    .transDoClientSoldeAvant(BigDecimal.valueOf(transaction.getSoldeAvant()))
                    .transDoClientSoldeApres(BigDecimal.valueOf(transaction.getSoldeApres()))

                    .transDoClientWalletNo(
                            (walletDonneur != null) ? walletDonneur.getWalletNo() : "")

                    .transMontNominal(BigDecimal.valueOf(transaction.getMontant()))
                    .transCommHt(BigDecimal.valueOf(transaction.getCommHT()))
                    .transCommTva(BigDecimal.valueOf(transaction.getTva()))
                    .transCommTtc(BigDecimal.valueOf(transaction.getTva() + transaction.getCommHT()))

                    .transRef(transaction.getTransReference())
                    .transProviderPaymentReference(transaction.getPaymentReference())

                    .transReceiverPaymentReference(genMPaymentRespMod.getReceiverReference())

                    .transInfoLibre(transaction.getTransInfoLibre())
                    .transProviderChannel(transaction.getCanal())

                    .transDate(localDateTimeNow)
                    .transTypeOpRef(transaction.getTransTypeOpRef())

                    .build();

            log.info("payerFacture: transactionEntity.transDoClientTelMobileno before save = {}",
                    transactionEntity.getTransDoClientTelMobileno());
            TransactionEntity savedTransaction = transactionRepository.save(transactionEntity);
            log.info("payerFacture: savedTransaction.transDoClientTelMobileno after save = {}",
                    savedTransaction.getTransDoClientTelMobileno());

            FacturierCritereEntity facturierCritere = facturierCritereRepository
                    .findFirstByFacturier_FacturierAgregateurCodeAndCritere_critereCode(
                            transaction.getFacturierCode(), transaction.getCritereCode())
                    .orElseThrow(() -> {
                        log.info("Erreur facturier critere");
                        return new MimException("BUSINESS", ExceptionConstantes.BUSINESS.PARAM_OBG_NUL);
                    });

            DeviseEntity deviseTND = deviseRepository.findByDeviseCodeAlphaAndDeviseLangue("TND", "fr");

            savedTransaction.setDevise(deviseTND);

            InsFinEntity insFinProvider = insFinRepository
                    .findFirstByInsFinCode(transaction.getInstitutionEmetteur());

            InsFinEntity insFinReceiver = insFinRepository
                    .findFirstByInsFinCode(transaction.getInstitutionBenificiaire());
            TypeOpEntity operationEntity = operationRepo.findFirstByOperationCode(transaction.getCodeOperation());

            StatutTransEntity statutTransEntity = null;
            Map<String, List<String>> attributes = KeycloakHelper.getUserAttributes();
            if (attributes == null)
                transaction.setCaissierGuichetier(true);

            if (transaction.getCaissierGuichetier() == null || transaction.getCaissierGuichetier()
                    || transaction.getCodeOperation().equals("PAIEMENT")) {
                statutTransEntity = statutTransRepository
                        .findFirstByStatutTransCode(Constantes.Transaction.CodeStatut.Operation_terminee);

            } else {
                statutTransEntity = statutTransRepository
                        .findFirstByStatutTransCode(
                                Constantes.Transaction.CodeStatut.Deuxieme_validation_necessaire);

            }
            if (operateur != null && !bClientMobile)
                savedTransaction.setAgentPaiProvider(operateur.getAgentPai());

            SwitchEntity switchEntity = switchRepository
                    .findFirstBySwitchPaiCode(Constantes.Transaction.MillimeParams.CODE_SWITCH);
            UniteGestionEntity unitegEntity = uniteGestionRepository
                    .findFirstByUniteGestionCode(Constantes.Transaction.MillimeParams.CODE_UNITE_GESTION);
            if (operateur != null)
                unitegEntity = operateur.getUniteGestion();

            savedTransaction.setInsFinProvider(insFinProvider);
            savedTransaction.setInsFinReceiver(insFinReceiver);
            savedTransaction.setStatutTrans(statutTransEntity);
            savedTransaction.setSwitchPai(switchEntity);
            savedTransaction.setTypeOperation(operationEntity);
            savedTransaction.setTypeOpCode(operationEntity.getOperationCode());

            savedTransaction.setUniteGestionProvider(unitegEntity);
            savedTransaction.setTypePieceIdentDoPass(ppDO.getPieceIdentite());
            savedTransaction.setFacturierCritere(facturierCritere);
            log.info("payerFacture: savedTransaction.transDoClientTelMobileno after all setters = {}",
                    savedTransaction.getTransDoClientTelMobileno());
            // Force update to ensure field is persisted if overwritten by database trigger
            transactionRepository.save(savedTransaction);
            log.info("payerFacture: after force save, transDoClientTelMobileno = {}",
                    savedTransaction.getTransDoClientTelMobileno());
            return genMPaymentRespMod;

        } else
            return null;
    } catch (NumberFormatException ex) {
        return null;
    }
}

//    @Override
//    @Transactional
//    public GenericMPaymentResponseModel payerCommercant(  Transaction2Model transaction,
//                                                CompteEntity compteDonneur, WalletEntity walletDonneur,
//                                                RoleEntity operateur,boolean bClientMobile) throws MimException {
//
//        GenericMPayment genericMPayment = Feign.builder()
//                .encoder(new JacksonEncoder())
//                // .encoder(new SpringFormEncoder())
//                .target(GenericMPayment.class, "http://localhost:3000");
//
//        GenericMPaymentRequestModel req = GenericMPaymentRequestModel.builder()
//                .transactionType(Constantes.Transaction.TransactionType.Paiement_commercant)
//                .motif(null)
//                .transmissionNumber(1L)
//                .paymentReference(transaction.getPaymentReference())
//                .paymentDatetime(Long.toString(new Date().getTime()))
//                .idSessionProvider("1641479980323")
//                .serviceProvider(transaction.getInstitutionEmetteur())
//                .serviceReceiver(transaction.getInstitutionBenificiaire())
//                .qrCode(transaction.getQrCode())
//                .amount(Double.toString(transaction.getMontant()))
//                .additionalAmount(null)
//                .providerChannel(Constantes.Transaction.ProviderChannel.MOBILE)
//                .idWalletProvider(null)
//                .identityTypeProvider(null)
//                .msisdnProvider(transaction.getTelDonneur())
//                .idWalletReceiver(null)
//                .identityTypeReceiver(null)
//                .identityValueReceiver(null)
//                .msisdnReceiver(transaction.getTelBeneficiaire())
//                .build();
//
//        String resp = genericMPayment.transferer(req);
//        log.info(resp);
//
//        JsonParser parser = JsonParserFactory.getJsonParser();
//        Map<String, Object> response = null;
//        try {
//            response = parser.parseMap(resp);
//        } catch (JsonParseException e) {
//            response = null;
//            return null;
//        }
//        try {
//            if (response != null) {
//                GenericMPaymentResponseModel genMPaymentRespMod = GenericMPaymentResponseModel.builder()
//                        .resultCode(response.get("resultCode").toString())
//                        .idTransaction(response.get("idTransaction").toString())
//                        .paymentReference(response.get("paymentReference").toString())
//                        .paymentDatetime(response.get("paymentDatetime").toString())
//                        .receiverReference(response.get("receiverReference").toString())
//                        .additionalData(response.get("additionalData") == null ? null
//                                : response.get("additionalData").toString())
//                        .description(response.get("description").toString())
//                        .build();
//
//                // GenericMPaymentResponseModel genricMPpayRespModel =
//                // mbPaymentService.transferer(transaction,compteDonneur);
//
//                if (genMPaymentRespMod.getResultCode().equals("00")) {
//                    transaction.setSoldeAvant(compteService.getSoldeByIndicateur(compteDonneur).floatValue());
//                    compteService.ajouterValeurAIndicateur(compteDonneur,
//                            Constantes.MILLIMES_INDICATEUR_PLAFOND_TRANSACTIONS_CODE,
//                            BigDecimal.valueOf(transaction.getMontant()));
//                    compteService.ajouterValeurAIndicateur(compteDonneur, Constantes.MILLIMES_INDICATEUR_SOLDE_CODE,
//                            BigDecimal.valueOf((transaction.getMontant() +
//                                    transaction.getCommHT() +
//                                    transaction.getTva()) * -1));
//                    transaction.setSoldeApres(compteService.getSoldeByIndicateur(compteDonneur).floatValue());
//                }
//
//                PPEntity ppDO = null;
//
//                LocalDateTime localDateTimeNow=LocalDateTime.now(ZoneId.of(Constantes.DEFAULT_TZ));
//
//
//                ppDO = ppRepository.findFirstByPpNoTelMobile(transaction.getTelDonneur());
//                TransactionEntity transactionEntity = TransactionEntity
//                        .builder()
//                        // .transFacturierCritereValue(transaction.getTransFacturierCritereValue())
//                        // .critereCode(transaction.getCritereCode())
//                        // .facturierCode(transaction.getFacturierCode())
//                        // .transAgregateurId(transaction.getTransAgregateurId())
//
//                        .transBenClientSoldeAvant(BigDecimal.valueOf(transaction.getSoldeBeneficiaireAvant()))
//                        .transBenClientSoldeApres(BigDecimal.valueOf(transaction.getSoldeBeneficiaireApres()))
//                        .transBenClientTelMobileNo(transaction.getTelBeneficiaire())
//
//                        .transDoClientTelMobileno(transaction.getTelDonneur())
//                        .transDoPassPieceIdentNo(ppDO.getPpNoPieceIdentite())
//                        .transDoPassNom(ppDO.getPpNom())
//                        .transDoPassPrenom(ppDO.getPpPrenom())
//                        .transDoClientSoldeAvant(BigDecimal.valueOf(transaction.getSoldeAvant()))
//                        .transDoClientSoldeApres(BigDecimal.valueOf(transaction.getSoldeApres()))
//
//                        .transDoClientWalletNo(
//                                (walletDonneur != null) ? walletDonneur.getWalletNo() : null)
//
//                        .transMontNominal(BigDecimal.valueOf(transaction.getMontant()))
//                        .transCommHt(BigDecimal.valueOf(transaction.getCommHT()))
//                        .transCommTva(BigDecimal.valueOf(transaction.getTva()))
//                        .transCommTtc(BigDecimal.valueOf(transaction.getTva() + transaction.getCommHT()))
//
//                        .transRef(transaction.getTransReference())
//                         .transProviderPaymentReference(transaction.getPaymentReference())
//                       // .transProviderPaymentReference("D88C30")
//                        .transReceiverPaymentReference(genMPaymentRespMod.getReceiverReference())
//
//                        //.transPprDonneur(transaction.getPprDonneur())
//                        //.transPprBeneficiaire(transaction.getPprBeneficiaire())
//
//                        .transInfoLibre(transaction.getTransInfoLibre())
//                        .transProviderChannel(transaction.getCanal())
//                        .transDate(  localDateTimeNow)
//
//                        .transQrcode(transaction.getQrCode())
//
//                        .build();
//
//                TransactionEntity savedTransaction = transactionRepository.save(transactionEntity);
//
//
//                DeviseEntity deviseTND = deviseRepository            .findByDeviseCodeAlphaAndDeviseLangue("TND","fr");
//                savedTransaction.setDevise(deviseTND);
//
//                InsFinEntity insFinProvider = insFinRepository
//                        .findFirstByInsFinCode(transaction.getInstitutionEmetteur());
//
//                InsFinEntity insFinReceiver = insFinRepository
//                        .findFirstByInsFinCode(transaction.getInstitutionBenificiaire());
//                TypeOpEntity operationEntity = operationRepo.findFirstByOperationCode(transaction.getCodeOperation());
//
//                StatutTransEntity statutTransEntity = null;
//                Map<String, List<String>> attributes = KeycloakHelper.getUserAttributes();
//                if (attributes==null)
//                        transaction.setCaissierGuichetier(true);
//
//                if ( (transaction.getCaissierGuichetier() != null && transaction.getCaissierGuichetier())
//                || transaction.getCodeOperation().equals("PAIECOMM")) {
//                    statutTransEntity = statutTransRepository
//                            .findFirstByStatutTransCode(Constantes.Transaction.CodeStatut.Operation_terminee);
//
//                } else {
//                    statutTransEntity = statutTransRepository
//                            .findFirstByStatutTransCode(
//                                    Constantes.Transaction.CodeStatut.Deuxieme_validation_necessaire);
//
//                }
//                if (operateur!=null && !bClientMobile)
//                savedTransaction.setAgentPaiProvider(operateur.getAgentPai());
//
//
//                SwitchEntity switchEntity = switchRepository
//                        .findFirstBySwitchPaiCode(Constantes.Transaction.MillimeParams.CODE_SWITCH);
//                UniteGestionEntity unitegEntity = uniteGestionRepository
//                        .findFirstByUniteGestionCode(Constantes.Transaction.MillimeParams.CODE_UNITE_GESTION);
//                if (operateur!=null)
//                        unitegEntity=operateur.getUniteGestion();
//
//                savedTransaction.setInsFinProvider(insFinProvider);
//                savedTransaction.setInsFinReceiver(insFinReceiver);
//                savedTransaction.setStatutTrans(statutTransEntity);
//                savedTransaction.setSwitchPai(switchEntity);
//                savedTransaction.setTypeOperation(operationEntity);
//                savedTransaction.setTypeOpCode(operationEntity.getOperationCode());
//
//                savedTransaction.setUniteGestionProvider(unitegEntity);
//                savedTransaction.setTypePieceIdentDoPass(ppDO.getPieceIdentite());
//               // savedTransaction.setFacturierCritere(facturierCritere);
//                return genMPaymentRespMod;
//
//            } else
//                return null;
//        } catch (NumberFormatException ex) {
//            return null;
//        }
//    }
@Override
@Transactional
public GenericMPaymentResponseModel payerCommercant(Transaction2Model transaction,
                                                    CompteEntity compteDonneur, WalletEntity walletDonneur,
                                                    RoleEntity operateur, boolean bClientMobile) throws MimException {

    GenericMPayment genericMPayment = Feign.builder()
            .encoder(new JacksonEncoder())
            .target(GenericMPayment.class, "http://localhost:3000");

    GenericMPaymentRequestModel req = GenericMPaymentRequestModel.builder()
            .transactionType(Constantes.Transaction.TransactionType.Paiement_commercant)
            .motif(null)
            .transmissionNumber(1L)
            .paymentReference(transaction.getPaymentReference())
            .paymentDatetime(Long.toString(new Date().getTime()))
            .idSessionProvider("1641479980323")
            .serviceProvider(transaction.getInstitutionEmetteur())
            .serviceReceiver(transaction.getInstitutionBenificiaire())
            .qrCode(transaction.getQrCode())
            .amount(Double.toString(transaction.getMontant()))
            .additionalAmount(null)
            .providerChannel(Constantes.Transaction.ProviderChannel.MOBILE)
            .idWalletProvider(null)
            .identityTypeProvider(null)
            .msisdnProvider(transaction.getTelDonneur())
            .idWalletReceiver(null)
            .identityTypeReceiver(null)
            .identityValueReceiver(null)
            .msisdnReceiver(transaction.getTelBeneficiaire())
            .build();

    String resp = genericMPayment.transferer(req);
    log.info(resp);

    JsonParser parser = JsonParserFactory.getJsonParser();
    Map<String, Object> response = null;
    try {
        response = parser.parseMap(resp);
    } catch (JsonParseException e) {
        response = null;
        return null;
    }
    try {
        if (response != null) {
            GenericMPaymentResponseModel genMPaymentRespMod = GenericMPaymentResponseModel.builder()
                    .resultCode(response.get("resultCode").toString())
                    .idTransaction(response.get("idTransaction").toString())
                    .paymentReference(response.get("paymentReference").toString())
                    .paymentDatetime(response.get("paymentDatetime").toString())
                    .receiverReference(response.get("receiverReference").toString())
                    .additionalData(response.get("additionalData") == null ? null
                            : response.get("additionalData").toString())
                    .description(response.get("description").toString())
                    .build();

            if (genMPaymentRespMod.getResultCode().equals("00")) {
                transaction.setSoldeAvant(compteService.getSoldeByIndicateur(compteDonneur).floatValue());

                // 1. First check outflow limit (SORTIE_TRANSFER must stay under SORTIE_MAX)
                compteService.checkAjouterValeurAIndicateur(compteDonneur,
                        Constantes.MillimeIndicators.SORTIE_TRANSFER,
                        BigDecimal.valueOf(transaction.getMontant()));

                // 2. Then check and update balance (SOLDE_CLI must stay under SOLDE_MAX)
                float totalAmount = transaction.getMontant() + transaction.getCommHT() + transaction.getTva();
                compteService.checkAjouterValeurAIndicateur(compteDonneur,
                        Constantes.MillimeIndicators.SOLDE_CLI,
                        BigDecimal.valueOf(totalAmount * -1));

                // 3. If checks pass, apply the updates
                compteService.ajouterValeurAIndicateur(compteDonneur,
                        Constantes.MillimeIndicators.SORTIE_TRANSFER,
                        BigDecimal.valueOf(transaction.getMontant()));

                compteService.ajouterValeurAIndicateur(compteDonneur,
                        Constantes.MillimeIndicators.SOLDE_CLI,
                        BigDecimal.valueOf(totalAmount * -1));

                transaction.setSoldeApres(compteService.getSoldeByIndicateur(compteDonneur).floatValue());
            }

            PPEntity ppDO = null;

            LocalDateTime localDateTimeNow = LocalDateTime.now(ZoneId.of(Constantes.DEFAULT_TZ));

            ppDO = ppRepository.findFirstByPpNoTelMobile(transaction.getTelDonneur());
            TransactionEntity transactionEntity = TransactionEntity
                    .builder()

                    .transBenClientSoldeAvant(BigDecimal.valueOf(transaction.getSoldeBeneficiaireAvant()))
                    .transBenClientSoldeApres(BigDecimal.valueOf(transaction.getSoldeBeneficiaireApres()))
                    .transBenClientTelMobileNo(transaction.getTelBeneficiaire())

                    .transDoClientTelMobileno(transaction.getTelDonneur())
                    .transDoPassPieceIdentNo(ppDO.getPpNoPieceIdentite())
                    .transDoPassNom(ppDO.getPpNom())
                    .transDoPassPrenom(ppDO.getPpPrenom())
                    .transDoClientSoldeAvant(BigDecimal.valueOf(transaction.getSoldeAvant()))
                    .transDoClientSoldeApres(BigDecimal.valueOf(transaction.getSoldeApres()))

                    .transDoClientWalletNo(
                            (walletDonneur != null) ? walletDonneur.getWalletNo() : null)

                    .transMontNominal(BigDecimal.valueOf(transaction.getMontant()))
                    .transCommHt(BigDecimal.valueOf(transaction.getCommHT()))
                    .transCommTva(BigDecimal.valueOf(transaction.getTva()))
                    .transCommTtc(BigDecimal.valueOf(transaction.getTva() + transaction.getCommHT()))

                    .transRef(transaction.getTransReference())
                    .transProviderPaymentReference(transaction.getPaymentReference())
                    .transReceiverPaymentReference(genMPaymentRespMod.getReceiverReference())

                    .transInfoLibre(transaction.getTransInfoLibre())
                    .transProviderChannel(transaction.getCanal())
                    .transDate(localDateTimeNow)

                    .transQrcode(transaction.getQrCode())

                    .build();

            TransactionEntity savedTransaction = transactionRepository.save(transactionEntity);

            DeviseEntity deviseTND = deviseRepository.findByDeviseCodeAlphaAndDeviseLangue("TND", "fr");
            savedTransaction.setDevise(deviseTND);

            InsFinEntity insFinProvider = insFinRepository
                    .findFirstByInsFinCode(transaction.getInstitutionEmetteur());

            InsFinEntity insFinReceiver = insFinRepository
                    .findFirstByInsFinCode(transaction.getInstitutionBenificiaire());
            TypeOpEntity operationEntity = operationRepo.findFirstByOperationCode(transaction.getCodeOperation());

            StatutTransEntity statutTransEntity = null;
            Map<String, List<String>> attributes = KeycloakHelper.getUserAttributes();
            if (attributes == null)
                transaction.setCaissierGuichetier(true);

            if ((transaction.getCaissierGuichetier() != null && transaction.getCaissierGuichetier())
                    || transaction.getCodeOperation().equals("PAIECOMM")) {
                statutTransEntity = statutTransRepository
                        .findFirstByStatutTransCode(Constantes.Transaction.CodeStatut.Operation_terminee);

            } else {
                statutTransEntity = statutTransRepository
                        .findFirstByStatutTransCode(
                                Constantes.Transaction.CodeStatut.Deuxieme_validation_necessaire);

            }
            if (operateur != null && !bClientMobile)
                savedTransaction.setAgentPaiProvider(operateur.getAgentPai());

            SwitchEntity switchEntity = switchRepository
                    .findFirstBySwitchPaiCode(Constantes.Transaction.MillimeParams.CODE_SWITCH);
            UniteGestionEntity unitegEntity = uniteGestionRepository
                    .findFirstByUniteGestionCode(Constantes.Transaction.MillimeParams.CODE_UNITE_GESTION);
            if (operateur != null)
                unitegEntity = operateur.getUniteGestion();

            savedTransaction.setInsFinProvider(insFinProvider);
            savedTransaction.setInsFinReceiver(insFinReceiver);
            savedTransaction.setStatutTrans(statutTransEntity);
            savedTransaction.setSwitchPai(switchEntity);
            savedTransaction.setTypeOperation(operationEntity);
            savedTransaction.setTypeOpCode(operationEntity.getOperationCode());

            savedTransaction.setUniteGestionProvider(unitegEntity);
            savedTransaction.setTypePieceIdentDoPass(ppDO.getPieceIdentite());
            return genMPaymentRespMod;

        } else
            return null;
    } catch (NumberFormatException ex) {
        return null;
    }
}



    @Override
    @Transactional
    public GenericMPaymentResponseModel executeTrxWithOTP(Transaction2Model transaction,RoleEntity operateur,boolean bClientMobile) {

        GenericMPayment genericMPayment = Feign.builder()
                .encoder(new JacksonEncoder())
                .target(GenericMPayment.class, "http://localhost:3000");
        String resp = null;

        LocalDateTime localDateTimeNow=LocalDateTime.now(ZoneId.of(Constantes.DEFAULT_TZ));
        String idSession= IdSessionGenerator.generateIdSession(transaction.getInstitutionEmetteur(),1 );

        GenericMPaymentRequestModel reqcashout = GenericMPaymentRequestModel.builder()
                .transactionType(Constantes.Transaction.TransactionType.CashOutATM)
                .transmissionNumber(1L)
                .idSession(idSession )
                .otp(transaction.getTransOTP())
                .serviceProvider(transaction.getInstitutionEmetteur())
                .amount(Double.toString(transaction.getMontant()))
                .providerChannel(Constantes.Transaction.ProviderChannel.ATM)
                .msisdnReceiver(transaction.getTelDonneur())
                .identityValueReceiver(transaction.getTransBenPassTypeIdent())
                .idTerminal("1515151515")
                .build();

        resp = genericMPayment.executeTrxWithOTP(reqcashout);

        log.info(resp);

        JsonParser parser = JsonParserFactory.getJsonParser();
        Map<String, Object> response = null;
        try {
            response = parser.parseMap(resp);
        } catch (JsonParseException e) {
            response = null;
            return null;
        }
        try {
            if (response != null) {
                GenericMPaymentResponseModel genMPaymentRespMod = GenericMPaymentResponseModel.builder()
                        .resultCode(response.get("resultCode").toString())
                        .idTransaction(response.get("idTransaction").toString())
                        .paymentReference(response.get("paymentReference").toString())
                        .paymentDatetime(response.get("paymentDatetime").toString())
                        .receiverReference(response.get("receiverReference").toString())
                        .additionalData(response.get("additionalData") == null ? null
                                : response.get("additionalData").toString())
                        .description(response.get("description").toString())
                        .build();

                // CHANGED: Added cashout outflow tracking for ATM transactions
                if (genMPaymentRespMod.getResultCode().equals("00")) {

                String[] nomPrenomDo;
                String[] nomPrenomBen;

                String nomPassDo = null, prenomPassDo = null, identPassDo = null;
                String nomPassBen = null, prenomPassBen = null, identPassBen = null;

                if (transaction.getTransDoPassNomPrenom() != null) {
                    nomPrenomDo = transaction.getTransDoPassNomPrenom().split("\\s+");
                    nomPassDo = nomPrenomDo[0];
                    prenomPassDo = Tools.join(nomPrenomDo, " ", 1, nomPrenomDo.length);
                    identPassDo = transaction.getTransDoPassIdent();
                }
                if (transaction.getTransBenPassNomPrenom() != null) {
                    nomPrenomBen = transaction.getTransBenPassNomPrenom().split("\\s+");
                    nomPassBen = nomPrenomBen[0];
                    prenomPassBen = Tools.join(nomPrenomBen, " ", 1, nomPrenomBen.length);
                    identPassBen = transaction.getTransBenPassIdent();
                }

                //RoleEntity operateur=getOperateur();
                String matricule=null;
                if (operateur!=null){
                        matricule=operateur.getRoleMatricule();
                        transaction.setCaissierGuichetier(operateur.isRoleBoolCaissier() && operateur.isRoleBoolGuichetier());
                }


                // entity.setTransCommTva(BigDecimal.valueOf(tx.getTva()));
                // entity.setTransCommNet(BigDecimal.valueOf(tx.getTransCommNet()));
                // entity.setTransCommDoTtc(BigDecimal.valueOf(tx.getTransCommTtcDO()));
                // entity.setTransCommBenTtc(BigDecimal.valueOf(tx.getTransCommTtcBEN()));
                // // entity.setTransCommBenTtc(BigDecimal.valueOf(tx.getCommHT() + tx.getTva()));
                // entity.setTransCommTtc(BigDecimal.valueOf(tx.getCommHT() + tx.getTva()));
                // entity.setTransCommAgentPai(BigDecimal.valueOf(tx.getTransCommAgentPai()));

                TransactionEntity transactionEntity = TransactionEntity
                .builder()
                .transBenClientSoldeAvant(BigDecimal.valueOf(transaction.getSoldeAvant()))
                .transBenClientSoldeApres(BigDecimal.valueOf(transaction.getSoldeApres()))
                .transBenClientTelMobileNo(transaction.getTelBeneficiaire())
                .transDoClientTelMobileno(transaction.getTelDonneur())
                .transDoPassTelMobileNo(transaction.getTelDonneur())

                .transDoPassPieceIdentNo(identPassDo)
                .transDoPassNom(nomPassDo)
                .transDoPassPrenom(prenomPassDo)

                .transBenPassPieceIdentNo(transaction.getTransBenPassIdent())
                .transBenPassNom(nomPassBen)
                .transBenPassPrenom(prenomPassBen )

                // .transDoClientWalletNo( (walletDonneur != null) ? walletDonneur.getWalletNo() : "")

                .transMontNominal(BigDecimal.valueOf(transaction.getMontant()))

                .transCommHt(BigDecimal.valueOf(transaction.getCommHT()))
                .transCommTva(BigDecimal.valueOf(transaction.getTva()))
                .transCommTtc(BigDecimal.valueOf(transaction.getTva() + transaction.getCommHT()))

                .transCommNet(BigDecimal.valueOf(transaction.getTransCommNet()))
                .transCommDoTtc(BigDecimal.valueOf(transaction.getTransCommTtcDO()))

                .transCommInterchangeIn(BigDecimal.valueOf(transaction.getTransCommInterchangeIn()))
                .transCommSwitchPai(BigDecimal.valueOf(transaction.getTransCommSwitchPai()))

                .transCommAgentPai(BigDecimal.valueOf(transaction.getTransCommAgentPai()))
                 // .transInfoLibre(transaction.getTransInfoLibre())  //replaced with next
                 .transDoClientLettrageInfo(transaction.getTransDoClientLettrageInfo())

                .transRef(transaction.getTransReference())

                .transGuichetierMatricule(matricule)
                //.transCaissierMatricule(matricule)

                .transProviderPaymentReference(transaction.getPaymentReference())
                .transDate(  localDateTimeNow)
                .transJetonRecuNo(transaction.getTransOTP())
                .transValeurDate(localDateTimeNow.toLocalDate())
                .transComptableDate(localDateTimeNow.toLocalDate())
                .transTypeOpRef("Session "+idSession)
                .build();

                TransactionEntity savedTransaction = transactionRepository.save(transactionEntity);

                if (operateur!=null && !bClientMobile)
                        savedTransaction.setAgentPaiProvider(operateur.getAgentPai());

                DeviseEntity deviseTND = deviseRepository           .findByDeviseCodeAlphaAndDeviseLangue("TND","fr");

                savedTransaction.setDevise(deviseTND);

                InsFinEntity insFinProvider = insFinRepository
                        .findFirstByInsFinCode(transaction.getInstitutionEmetteur());
                InsFinEntity insFinReceiver = insFinRepository
                        .findFirstByInsFinCode(transaction.getInstitutionBenificiaire());
                TypeOpEntity operationEntity = operationRepo.findFirstByOperationCode(transaction.getCodeOperation());

                StatutTransEntity statutTransEntity = null;
                if (transaction.getCaissierGuichetier()) {
                    statutTransEntity = statutTransRepository
                            .findFirstByStatutTransCode(Constantes.Transaction.CodeStatut.Operation_terminee);

                } else {
                    statutTransEntity = statutTransRepository
                            .findFirstByStatutTransCode(
                                    Constantes.Transaction.CodeStatut.Deuxieme_validation_necessaire);

                }

                SwitchEntity switchEntity = switchRepository
                        .findFirstBySwitchPaiCode(Constantes.Transaction.MillimeParams.CODE_SWITCH);
                UniteGestionEntity unitegEntity = uniteGestionRepository
                        .findFirstByUniteGestionCode(Constantes.Transaction.MillimeParams.CODE_UNITE_GESTION);
                if (operateur!=null)
                        unitegEntity=operateur.getUniteGestion();


                PieceIdentiteEntity typePieceIdentDo = pieceIdentiteRepository
                        .findFirstByPieceIdentiteCode(transaction.getTransDoPassTypeIdent());

                PieceIdentiteEntity typePieceIdentBen = pieceIdentiteRepository
                        .findFirstByPieceIdentiteCode(transaction.getTransBenPassTypeIdent());

                savedTransaction.setInsFinProvider(insFinProvider);
                savedTransaction.setInsFinReceiver(insFinReceiver);
                savedTransaction.setStatutTrans(statutTransEntity);
                savedTransaction.setSwitchPai(switchEntity);
                savedTransaction.setSwitchPaiCode(switchEntity != null ? switchEntity.getSwitchPaiCode() : null);
                savedTransaction.setTransSwitchPaiTransNo(genMPaymentRespMod.getIdTransaction());
                savedTransaction.setTypeOpSwitchPaiSmtApiCode(operationEntity.getTypeOpSwitchCode());


                savedTransaction.setTransSwitchPaiTransDate(Tools.DateTimeUtil
                        .parseDateTime(genMPaymentRespMod.getPaymentDatetime(), Tools.DateTimeUtil.DEFAULT_PATTERN2)
                        .toLocalDate());
                savedTransaction.setTypeOperation(operationEntity);
                savedTransaction.setTypeOpCode(operationEntity.getOperationCode());

                savedTransaction.setTypePieceIdentBenPass(typePieceIdentBen);
                savedTransaction.setTypePieceIdentDoPass(typePieceIdentDo);

                savedTransaction.setUniteGestionProvider(unitegEntity);
               // savedTransaction.setTypePieceIdentDoPass(ppDO.getPieceIdentite());
               }
                    return genMPaymentRespMod;

            }
            else
                return null;
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    @Override
    public String initSetDefault(SwitchWalletModel switchWallet) {

        GenericMPayment genericMPayment = Feign.builder()
                .encoder(new JacksonEncoder())
                // .encoder(new SpringFormEncoder())
                .target(GenericMPayment.class, "http://localhost:3000");

        String resp = genericMPayment.initSetDefault(switchWallet);
        ObjectMapper objectMapper = new ObjectMapper();
        SwitchWalletModel.SwitchWalletAddResultModel res=null;

        try {
         res=objectMapper.readValue(resp,
                    SwitchWalletModel.SwitchWalletAddResultModel.class);
        } catch (JsonMappingException e) {
            e.printStackTrace();
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }finally{
                if (res==null)
                return "error";
        }

        log.info (res.getResultCode());

        return res.getResultCode();
    }

    @Override
    public String confirmSetDefault(SwitchWalletModel switchWallet) {

        GenericMPayment genericMPayment = Feign.builder()
                .encoder(new JacksonEncoder())
                // .encoder(new SpringFormEncoder())
                .target(GenericMPayment.class, "http://localhost:3000");

        String resp = genericMPayment.confirmSetDefault(switchWallet);
        ObjectMapper objectMapper = new ObjectMapper();
        SwitchWalletModel.SwitchWalletAddResultModel res=null;


        try {
                 res=  objectMapper.readValue(resp,
                    SwitchWalletModel.SwitchWalletAddResultModel.class);
        } catch (JsonMappingException e) {
            e.printStackTrace();
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }finally{
                if (res==null)
                return "error";
        }

        log.info (res.getResultCode());

        return res.getResultCode();

        // return providersList;
    }

    @Override
    public void notifyTheSwitch(SwitchWalletModel switchWalletAdd) {

        GenericMPayment genericMPayment = Feign.builder()
                .encoder(new JacksonEncoder())
                // .encoder(new SpringFormEncoder())
                .target(GenericMPayment.class, "http://localhost:3000");

        String resp = genericMPayment.notifyTheSwitch(switchWalletAdd);
        ObjectMapper objectMapper = new ObjectMapper();

        try {
            objectMapper.readValue(resp,
                    SwitchWalletModel.SwitchWalletAddResultModel.class);
        } catch (JsonMappingException e) {
            e.printStackTrace();
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
        // return providersList;
    }

    @Override
    public List<ProviderModel> getListServiceProviders() {

        GenericMPayment genericMPayment = Feign.builder()
                .encoder(new JacksonEncoder())
                // .encoder(new SpringFormEncoder())
                .target(GenericMPayment.class, "http://localhost:3000");

        String resp = genericMPayment.getServiceProviders();
        ObjectMapper objectMapper = new ObjectMapper();
        ProviderModel[] providers = null;
        try {
            providers = objectMapper.readValue(resp, ProviderModel[].class);
        } catch (JsonMappingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (JsonProcessingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        List<ProviderModel> providersList = new ArrayList<>(Arrays.asList(providers));
        return providersList;
    }

    @Override
    public RoleEntity getOperateur() throws MimException{
    Map<String, List<String>> attributes = KeycloakHelper.getUserAttributes();
    RoleEntity operateur = null; // can be caissier or guichetier //or have Both roles

    StatutTransEntity statutTransEntity = null;

    if (attributes == null || attributes.size() == 0)
        throw new MimException("CONF",6);


    String matricule = attributes.get("matricule") != null ? attributes.get("matricule").get(0) : null;

    if (matricule == null)
        throw new MimException("CONF",6);


    operateur = roleRepository.findFirstByRoleMatricule(matricule);
    return operateur;
    }

    @Override
    public  SwitchWalletModel.SwitchWalletAddResultModel getIsDefault(SwitchWalletModel switchWallet) {

        GenericMPayment genericMPayment = Feign.builder()
                .encoder(new JacksonEncoder())
                // .encoder(new SpringFormEncoder())
                .target(GenericMPayment.class, "http://localhost:3000");

        String resp = genericMPayment.getIsDefault(switchWallet);
        ObjectMapper objectMapper = new ObjectMapper();
        SwitchWalletModel.SwitchWalletAddResultModel res=null;

        try {
         res=objectMapper.readValue(resp,
                    SwitchWalletModel.SwitchWalletAddResultModel.class);
        } catch (JsonMappingException e) {
            e.printStackTrace();
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }


        return res;
    }

    @Override
    public  SwitchWalletModel.SwitchWalletAddResultModel getStatus(SwitchWalletModel switchWallet) {

        GenericMPayment genericMPayment = Feign.builder()
                .encoder(new JacksonEncoder())
                // .encoder(new SpringFormEncoder())
                .target(GenericMPayment.class, "http://localhost:3000");

        String resp = genericMPayment.getStatus(switchWallet);
        ObjectMapper objectMapper = new ObjectMapper();
        SwitchWalletModel.SwitchWalletAddResultModel res=null;

        try {
         res=objectMapper.readValue(resp,
                    SwitchWalletModel.SwitchWalletAddResultModel.class);
        } catch (JsonMappingException e) {
            e.printStackTrace();
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }


        return res;
    }









}