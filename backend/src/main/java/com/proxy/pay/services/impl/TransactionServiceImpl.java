package com.proxy.pay.services.impl;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

import jakarta.persistence.Column;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import com.proxy.pay.config.Constantes;
import com.proxy.pay.config.ExceptionConstantes;
import com.proxy.pay.config.Constantes.Transaction;
import com.proxy.pay.entities.ActiviteEntity;
import com.proxy.pay.entities.AgentEntity;
import com.proxy.pay.entities.CaisseEntity;
import com.proxy.pay.entities.CategorieAgentPaiEntity;
import com.proxy.pay.entities.ComEntity;
import com.proxy.pay.entities.CompteEntity;
import com.proxy.pay.entities.CompteExtended;
import com.proxy.pay.entities.DelegationOperationEntity;
import com.proxy.pay.entities.DeviseEntity;
import com.proxy.pay.entities.EcritureEntity;
import com.proxy.pay.entities.InsFinEntity;
import com.proxy.pay.entities.MessageErreurEntity;
import com.proxy.pay.entities.MiseDispoEntity;
import com.proxy.pay.entities.NiveauCompteEntity;
import com.proxy.pay.entities.NotificationEntity;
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
import com.proxy.pay.entities.composed.InstitutionContext;
import com.proxy.pay.entities.composed.UserContext;
import com.proxy.pay.entities.composed.WalletContext;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.helpers.EMVCoFields;
import com.proxy.pay.helpers.GetDocument;
import com.proxy.pay.helpers.KeycloakHelper;
import com.proxy.pay.helpers.Mim;
import com.proxy.pay.helpers.NumToWords;
import com.proxy.pay.helpers.PaymentReferenceCalculator;
import com.proxy.pay.helpers.RefCalculator;
import com.proxy.pay.helpers.Tools;
import com.proxy.pay.helpers.Tools.WalletFieldExtractor.WalletField;
import com.proxy.pay.models.GenericMPaymentResponseModel;
import com.proxy.pay.models.Transaction2Model;
import com.proxy.pay.repositories.AgenceRepository;
import com.proxy.pay.repositories.AgentRepository;
import com.proxy.pay.repositories.ComRepository;
import com.proxy.pay.repositories.DelegationOperationRepository;
import com.proxy.pay.repositories.DeviseRepository;
import com.proxy.pay.repositories.DocInYRepository;
import com.proxy.pay.repositories.InsFinRepository;
import com.proxy.pay.repositories.MessageErreurRepository;
import com.proxy.pay.repositories.OperationRepository;
import com.proxy.pay.repositories.OtpHistRepository;
import com.proxy.pay.repositories.OtpRepository;
import com.proxy.pay.repositories.PPRepository;
import com.proxy.pay.repositories.PalierRepository;
import com.proxy.pay.repositories.PieceIdentiteRepository;
import com.proxy.pay.repositories.RoleRepository;
import com.proxy.pay.repositories.StatutTransRepository;
import com.proxy.pay.repositories.TransactionRepository;
import com.proxy.pay.repositories.UniteGestionRepository;
import com.proxy.pay.repositories.enc.EncryptionService;
import com.proxy.pay.services.BalanceService;
import com.proxy.pay.services.CaisseService;
import com.proxy.pay.services.CompteService;
import com.proxy.pay.services.DocINYService;
import com.proxy.pay.services.MBPaymentService;
import com.proxy.pay.services.MessageErreurService;
import com.proxy.pay.services.MiseDispoService;
import com.proxy.pay.services.NotificationService;
import com.proxy.pay.services.OtpService;
import com.proxy.pay.services.PaymentSwitchService;
import com.proxy.pay.services.ReferenceGeneratorService;
import com.proxy.pay.services.RoleCheckService;
import com.proxy.pay.services.TransactionService;
import com.proxy.pay.services.UserContextService;
import com.proxy.pay.services.WalletService;
import com.proxy.pay.services.resolvers.WalletResolverService;

import com.proxy.pay.services.resolvers.InstitutionResolverService;

import feign.Feign;
import feign.Response;
import feign.RetryableException;
import feign.form.FormData;
import feign.form.FormEncoder;
import feign.form.spring.SpringFormEncoder;
import feign.jackson.JacksonDecoder;
import feign.jackson.JacksonEncoder;
import lombok.extern.slf4j.Slf4j;
import net.minidev.json.JSONObject;

import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.math3.util.Precision;
import org.apache.http.impl.client.NullBackoffStrategy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.json.JsonParser;
import org.springframework.boot.json.JsonParserFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.*;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

@Slf4j
@Service
public class TransactionServiceImpl implements TransactionService {

    @Autowired
    PieceIdentiteRepository pieceIdentiteRepository;

    @Autowired
    UniteGestionRepository uniteGestionRepository;

    @Autowired
    AgenceRepository agenceRepository;

    @Autowired
    AgentRepository agentRepository;

    @Autowired
    StatutTransRepository statutTransRepository;

    @Autowired
    OperationRepository operationRepo;

    @Autowired
    OtpHistRepository otpHistRepository;

    // @Autowired
    // TransactionService transactionService;

    @Autowired
    MessageErreurService messageErreurService;

    @Autowired
    MBPaymentService mbPaymentService;

    @Autowired
    MessageErreurRepository messageErreurRepository;

    @Autowired
    PPRepository ppRepository;

    @Autowired
    CaisseService caisseService;
    ///////////////////////////////////////

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private OperationRepository operationRepository;

    @Autowired
    private OtpRepository otpRepository;

    @Autowired
    private OtpHistRepository otpHistoRepository;

    @Autowired
    DeviseRepository deviseRepository;

    @Autowired
    OtpService otpService;

    @Autowired
    MiseDispoService miseDispoService;

    @Autowired
    EncryptionService encryptionService;

    // @Value("${entity.name.partenaire}")
    private String entityName = "transaction";

    @Override
    public List<TransactionEntity> getAllTransByUserNMothsAgo(String don, String ben, int months) throws Exception {

        List<TransactionEntity> listTransaction = new ArrayList<TransactionEntity>();
        // LocalDateTime lastMonth = LocalDateTime.now().minusMonths(1);

        LocalDateTime now = LocalDateTime.now();
        // LocalDateTime startOfLastMonth =
        // now.minusMonths(1).withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);

        // Calculate the first day of the month n months ago
        LocalDateTime firstDayOfNMonthsAgo = now.minusMonths(months).withDayOfMonth(1).withHour(0).withMinute(0)
                .withSecond(0);

        // Calculate the last day of the month n months ago
        LocalDateTime lastDayOfNMonthsAgo = firstDayOfNMonthsAgo
                .withDayOfMonth(
                        firstDayOfNMonthsAgo.getMonth().length(Year.of(firstDayOfNMonthsAgo.getYear()).isLeap()))
                .withHour(23).withMinute(59).withSecond(59);

        // transactionRepository.findByTransDoClientTelMobilenoOrTransBenClientTelMobileNo(don,
        // ben)
        transactionRepository.findByTransDoClientTelMobilenoOrTransBenClientTelMobileNoOrderByTransDateAsc(don, ben)
                .forEach(listTransaction::add);

        return listTransaction.stream()
                .filter(t -> t.getTransDate().isAfter(firstDayOfNMonthsAgo))
                .filter(t -> t.getTransDate().isBefore(lastDayOfNMonthsAgo))
                .collect(Collectors.toList());

        // return listTransaction;
        // return
        // transactionRepository.findByTransDoClientTelMobileNoOrTransBenClientTelMobileNo(don,
        // ben);
    }

    public List<EcritureEntity> preProcessTransactionsForEcritures(List<TransactionEntity> transactions) {
        List<EcritureEntity> ecritures = new ArrayList<>();

        for (TransactionEntity t : transactions) {

            BigDecimal montant = t.getTransMontNominal() != null ? t.getTransMontNominal() : BigDecimal.valueOf(0.0);
            // int sens = (montant < 0) ? -1 : 1;

            EcritureEntity e = EcritureEntity.builder()
                    // .compte(t.getcomp)
                    // .critereCode(entityName)
                    // .ecritureId()
                    // .compteNo()
                    // .compteRib()
                    .transRef(t.getTransRef())
                    .SysDate(t.getTransDate())
                    .typeOpCode(t.getTypeOpCode())
                    // .transTypeOpLibCourt(t.get)
                    // .transDoClientLettrageInfo()
                    // .facturierCode()
                    // .critereCode()
                    // .critereValue()
                    // .transComptableDate()
                    // .transValeurDate()
                    .ecritureMont(t.getTransMontNominal())
                    .deviseCodeNum(t.getDeviseCodeNum())
                    .deviseCodeAlpha(t.getDeviseCodeAlpha())
                    // .ecritureSens(t) //
                    .ecritureLib("Nominal") /// Nominal / CommHt / CommTva / CommAgentPai
                    // .ecritureNo()
                    .build();

            if (t.getTransCommHt() != null && t.getTransCommHt().signum() > 0) {
            }

            if (t.getTransCommTva() != null && t.getTransCommTva().signum() > 0) {
            }
        }

        return ecritures;
    }

    @Override
    public List<TransactionEntity> getTransactionsNDaysAgo(String don, String ben, int days) throws Exception {
        List<TransactionEntity> listTransaction = new ArrayList<>();

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startOfToday = now.withHour(0).withMinute(0).withSecond(0);
        LocalDateTime startOfNDaysAgo = startOfToday.minusDays(1);

        transactionRepository.findByTransDoClientTelMobilenoOrTransBenClientTelMobileNoOrderByTransDateAsc(don, ben)
                .forEach(listTransaction::add);

        return listTransaction.stream()
                .filter(t -> t.getSysDate().isAfter(startOfNDaysAgo))
                .filter(t -> t.getSysDate().isBefore(startOfToday))
                .collect(Collectors.toList());
    }

    @Override
    public List<TransactionEntity> getAllTransByUser(String don, String ben) throws Exception {

        List<TransactionEntity> listTransaction = new ArrayList<TransactionEntity>();
        // LocalDateTime lastMonth = LocalDateTime.now().minusMonths(1);

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startOfLastMonth = now.minusMonths(1).withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);

        // transactionRepository.findByTransDoClientTelMobilenoOrTransBenClientTelMobileNo(don,
        // ben)
        transactionRepository.findByTransDoClientTelMobilenoOrTransBenClientTelMobileNoOrderByTransDateAsc(don, ben)
                .forEach(listTransaction::add);

        return listTransaction.stream()
                .filter(t -> t.getSysDate().isAfter(startOfLastMonth))
                .filter(t -> t.getSysDate().getMonth() != now.getMonth())
                .collect(Collectors.toList());

        // return listTransaction;
        // return
        // transactionRepository.findByTransDoClientTelMobileNoOrTransBenClientTelMobileNo(don,
        // ben);
    }

    @Override
    public List<TransactionEntity> getAllTransAndOtpByUser(String don, String ben) throws Exception {

        List<TransactionEntity> listTransaction = new ArrayList<TransactionEntity>();
        TypeOpEntity genOtpOperation = operationRepository
                .findFirstByOperationCode(Constantes.Transaction.MIM_TYPE_CODE.GENOTP);
        // TypeOpEntity expOtpOperation =
        // operationRepository.findFirstByOperationCode(Constantes.Transaction.MIM_TYPE_CODE.OTPUTSE);

        String canalCode = Transaction.ProviderChannel.MOBILE;

        List<OtpEntity> listOtp = otpRepository.findByWallet_WalletNoTelGestion(don);
        List<TransactionEntity> listMappedOtp = listOtp.stream().map(otp -> TransactionEntity.builder()
                .transDoClientTelMobileno(don)
                .transJetonEmisNo(otp.getOtpNo())
                .transDate(otp.getOtpCreationDateTime())
                .transJetonEmisExpireDate(otp.getOtpCreationDateTime().plusMinutes(otp.getOtpExpireDelaiCommun()))
                .transMontNominal(otp.getOtpMontAutorise())
                .transProviderChannel(canalCode)
                /// added to name an otp benficiary
                .transBenPassNom(otp.getOtpBenNom())
                .transBenPassPrenom(otp.getOtpBenPrenom())
                .transBenPassPieceIdentNo(otp.getOtpBenPieceIdentNo())
                .typePieceIdentBenPassCode(otp.getOtpBenTypePieceIdentCode())

                .typeOperation(genOtpOperation)
                .build()

        ).collect(Collectors.toList());
        listMappedOtp.forEach(listTransaction::add);

        // List<OtpHistEntity> listOtpHisto =
        // otpHistoRepository.findByWallet_WalletNoTelGestion(don);
        // List<TransactionEntity> listMappedOtpHisto = listOtpHisto.stream().map(otp ->
        // TransactionEntity.builder()
        // .transDoClientTelMobileno(don)
        // .transJetonEmisNo(otp.getOtpNo())
        // .transJetonEmisExpireDate(otp.getOtpCreationDateTime().plusMinutes(otp.getOtpExpireDelaiCommun()))
        // .transMontNominal(otp.getOtpMontAutorise())
        // .transProviderChannel(canalCode)

        // .typeOperation(expOtpOperation)
        // .build()

        // ).collect(Collectors.toList());

        // listMappedOtpHisto.forEach(listTransaction::add);

        transactionRepository.findByTransDoClientTelMobilenoOrTransBenClientTelMobileNo(don, ben)
                .forEach(listTransaction::add);
        return listTransaction;

    }

    @Override
    public List<TransactionEntity> getAllTransOtpAndReclamByUser(String don, String ben) throws Exception {

        List<TransactionEntity> transOtpAndReclamByUser = getAllTransAndOtpByUser(don, ben);
        TypeOpEntity reclamOperation = operationRepository
                .findFirstByOperationCode(Constantes.Transaction.MIM_TYPE_CODE.RECLAM);

        List<TransactionEntity> transformedTransactions = transOtpAndReclamByUser != null
                ? transOtpAndReclamByUser.stream()
                        .flatMap(t -> {

                            List<TransactionEntity> tempList = new ArrayList<>();
                            tempList.add(t);

                            if (t.getReclams() != null && t.getReclams().size() > 0) {

                                if (t.getReclams().get(0).getWallet().getWalletNoTelGestion().equals(don))
                                    tempList.add(
                                            TransactionEntity.builder()
                                                    .transId(t.getTransId())
                                                    .transDoClientTelMobileno(t.getTransDoClientTelMobileno())
                                                    .transRef(t.getTransRef())
                                                    .typeOperation(reclamOperation)
                                                    // now map the beneficiary
                                                    .transBenPassNom(t.getTransBenPassNom())
                                                    .transBenPassPrenom(t.getTransBenPassPrenom())
                                                    .transBenPassPieceIdentNo(t.getTransBenPassPieceIdentNo())
                                                    .typePieceIdentBenPassCode(t.getTypePieceIdentBenPassCode())

                                                    .build()

                        );
                            }
                            return tempList.stream();

                        }).collect(Collectors.toList())
                : new ArrayList<>();

        return transformedTransactions;

    }

    @Override
    public TransactionEntity create(TransactionEntity entity) throws Exception {
        // if
        // (!transactionRepository.findByTransactionCode(entity.getTransactionCode()).isEmpty())
        // throw new Exception("Code " +entity.getTransactionCode()+" dupliqué ");//+
        // entityName);

        return transactionRepository.save(entity);
    }

    @Override
    public TransactionEntity update(Long id, TransactionEntity entity) throws Exception {
        if (!transactionRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        // if
        // ((!transactionRepository.findById(id).get().getTransactionCode().equals(entity.getTransactionCode()))
        // &&
        // !transactionRepository.findByTransactionCode(entity.getTransactionCode()).isEmpty()
        // )
        // throw new Exception("Code " +entity.getTransactionCode()+" dupliqué "); //+
        // entityName);

        // entity.setTransactionId(id);
        return transactionRepository.save(entity);
    }

    @Override
    public boolean delete(Long id) throws Exception {
        try {
        if (!transactionRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        transactionRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public boolean deleteIDS(Long[] ids) throws Exception {

        // transactionRepository.deleteTransactionByIds(Arrays.asList(ids));
        return true;

    }

    @Override
    public TransactionEntity getOne(Long id) throws Exception {
        if (!transactionRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return transactionRepository.findById(id).get();
    }

    // @Override
    public List<TransactionEntity> getAllTransactions() {

        // return only agent or agence transactions
        List<TransactionEntity> listTransaction = new ArrayList<TransactionEntity>();
        transactionRepository.findAll().forEach(listTransaction::add);
        return listTransaction;
    }

    @Autowired
    RoleRepository roleRepository;

    @Override
    public List<TransactionEntity> getAll() {

        List<TransactionEntity> listTrans = new ArrayList<TransactionEntity>();
        transactionRepository.findAll().forEach(listTrans::add);
        return listTrans;
    }

    @Override
    public List<TransactionEntity> getAllByCurrentOperator() throws MimException {
        Map<String, List<String>> attributes = KeycloakHelper.getUserAttributes();
        RoleEntity operateur = null; // can be caissier or guichetier //or have Both roles

        if (attributes == null || attributes.size() == 0)
            throw new MimException("CONF", 6);

        String matricule = attributes.get("matricule") != null ? attributes.get("matricule").get(0) : null;

        if (matricule == null)
            throw new MimException("CONF", 6);

        operateur = roleRepository.findFirstByRoleMatricule(matricule);

        if (operateur == null || (operateur.getAgentPai() == null && operateur.getUniteGestion() == null))
            throw new MimException("CONF", 6);

        if (operateur.getAgentPai() != null && operateur.getUniteGestion() != null)
            throw new MimException("CONF", 6);

        if (!operateur.isRoleBoolStatut())
            throw new MimException("CONF", 6);

        List<TransactionEntity> listTransaction = null;
        if (operateur.getAgentPai() != null)
            return transactionRepository.findByAgentPaiProvider(operateur.getAgentPai());

        if (operateur.getUniteGestion() != null)
            return transactionRepository.findByUniteGestionProvider(operateur.getUniteGestion());

        return listTransaction;
    }

    @Override
    public Page<TransactionEntity> getAll(Pageable pageable) {
        Page<TransactionEntity> profPage = transactionRepository.findAll(pageable);
        return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
    }

    @Value("${url.pdfGenerated}")
    String urlPdfGenerated;

    @Value("${url.n2w}")
    String urlN2W;

    @Override
    public Response getCashInReceipt(Map<String, String> queryMap) {
        try {
            if (queryMap != null && !queryMap.isEmpty()) {

                GetDocument getDocument = Feign.builder()
                        // .encoder(new FormEncoder())
                        .encoder(new SpringFormEncoder())
                        // .decoder(new JacksonDecoder())
                        // .target(GetContract.class, "http://localhost:3003");
                        .target(GetDocument.class, urlPdfGenerated);

                JSONObject queryMapserialized = new JSONObject(queryMap);
                FormData data = new FormData();
                data.setData(queryMapserialized.toString().getBytes(StandardCharsets.UTF_8));
                Response resp = getDocument.cashinReceipt(data);
                return resp;
            }

        } catch (Exception e) {
            // TODO Auto-generated catch block

            e.printStackTrace();
            return null;
        }
        return null;
    }

    @Override
    public Response getTransFondsReceipt(Map<String, String> queryMap) {
        try {
            if (queryMap != null && !queryMap.isEmpty()) {

                GetDocument getDocument = Feign.builder()
                        // .encoder(new FormEncoder())
                        .encoder(new SpringFormEncoder())
                        // .decoder(new JacksonDecoder())
                        // .target(GetContract.class, "http://localhost:3003");
                        .target(GetDocument.class, urlPdfGenerated);

                JSONObject queryMapserialized = new JSONObject(queryMap);
                FormData data = new FormData();
                data.setData(queryMapserialized.toString().getBytes(StandardCharsets.UTF_8));
                Response resp = getDocument.transfondsReceipt(data);
                return resp;
            }

        } catch (Exception e) {
            // TODO Auto-generated catch block

            e.printStackTrace();
            return null;
        }
        return null;
    }

    @Override
    public String getMontantEnLettres(Map<String, String> queryMap) {
        try {
            if (queryMap != null && !queryMap.isEmpty()) {

                NumToWords numToWords = Feign.builder()
                        // .encoder(new FormEncoder())
                        .encoder(new SpringFormEncoder())
                        // .encoder(new JacksonEncoder())
                        // .decoder(new JacksonDecoder())
                        // .encoder(new FormEncoder())
                        // .decoder(new JacksonDecoder())
                        .target(NumToWords.class, urlN2W);

                log.info("sending to ... " + urlN2W);

                String resp = numToWords.numToWords(
                        queryMap.get("montantInput"),
                        queryMap.get("langueInput"),
                        queryMap.get("currencyInput"),
                        queryMap.get("millimeCentimeInput"),
                        queryMap.get("millimeCents"),
                        queryMap.get("devise")

                );
                return resp;
            }

        } catch (Exception e) {
            // TODO Auto-generated catch block

            e.printStackTrace();
            return null;
        }
        return null;
    }

    @Override
    public Response getReceipt2t(Map<String, String> queryMap) {
        try {
            if (queryMap != null && !queryMap.isEmpty()) {

                GetDocument getDocument = Feign.builder()
                        // .encoder(new FormEncoder())
                        .encoder(new SpringFormEncoder())
                        // .decoder(new JacksonDecoder())
                        // .target(GetContract.class, "http://localhost:3003");
                        .target(GetDocument.class, urlPdfGenerated);
                log.info("urlPdfGenerated is ... " + urlPdfGenerated);

                JSONObject queryMapserialized = new JSONObject(queryMap);
                FormData data = new FormData();
                data.setData(queryMapserialized.toString().getBytes(StandardCharsets.UTF_8));
                Response resp = getDocument.receipt2t(data, null);
                return resp;
            }

        } catch (Exception e) {
            // TODO Auto-generated catch block

            e.printStackTrace();
            return null;
        }
        return null;
    }

    @Autowired
    WalletService walletService;
    @Autowired
    DocInYRepository docinyRepo;
    @Autowired
    CompteService compteService;
    @Autowired
    private NotificationService notificationService;
    @Autowired
    InsFinRepository insFinRepository;
    @Autowired
    DocINYService docinyService;
    @Autowired
    PalierRepository comPalierRepo;
    @Autowired
    DelegationOperationRepository delegOpRepo;
    @PersistenceContext
    private EntityManager entityManager;
    @Autowired
    ComRepository comRepo;

    @Override
    public void notifierUtilisateur(Transaction2Model transaction) throws MimException {

        InsFinEntity instFin = insFinRepository.findFirstByInsFinCode(Constantes.CODE_INST_EXPLOITANT);
        if (instFin == null || !instFin.isInsFinBoolMillimePay())
            throw new MimException("CONF", 5, "");

        LocalDateTime localDateTimeNow = LocalDateTime.now(ZoneId.of(Constantes.DEFAULT_TZ));
        TypeOpEntity operation = operationRepository.findFirstByOperationCode(transaction.getCodeOperation());

        String destinataire;
        if (transaction.getTelDonneur() == null)
            destinataire = transaction.getTelBeneficiaire();
        else
            destinataire = transaction.getTelDonneur();

        NotificationEntity notif = NotificationEntity.builder()
                // .subject(transaction.getCodeOperation()) operation
                .subject(operation.getOperationDsg())
                .message("Votre " + operation.getOperationDsg() + " de "
                        + Tools.formatAsFixed(transaction.getMontant() / 1000, 3) + "  à été éffectué")
                .methode("USER")
                .destinataire(destinataire)
                .source(instFin.getInsFinCodeAlpha())
                .notifDate(localDateTimeNow)
                .lue(false)
                .build();
        notificationService.processTask(notif);
    }

    public Transaction2Model getCommissionsATM(Transaction2Model transaction ) throws MimException {
        return     getCommissions(transaction, false,true ) ;
    }

    public Transaction2Model getCommissions(Transaction2Model transaction ) throws MimException {
        return     getCommissions(transaction, false,false ) ;
    }
    public Transaction2Model getCommissions(Transaction2Model transaction, boolean bCheckOperateur, boolean atm) throws MimException {
        try {
            CompteExtended cptexDON = docinyService.findFirstByNumTelGestion(transaction.getTelDonneur());
            transaction.setMontant(Precision.round(transaction.getMontant(), 3));
            TypeOpEntity operationEntity = operationRepository.findFirstByOperationCode(transaction.getCodeOperation());

            operateurIsAuthorized(operationEntity, cptexDON != null ? cptexDON.getNiveauCompte() : null);

            boolean onus = false;
            String[] agentLevels = { Constantes.MILLIMES_CODE_N4, Constantes.MILLIMES_CODE_N5 };

            RoleEntity operateur = Mim.getRole(entityManager);
            if (operateur == null && bCheckOperateur)
                throw new MimException("CONF", 2, " ");

            if (transaction.getInstitutionBenificiaire() != null && transaction.getInstitutionEmetteur() != null)
                if (transaction.getInstitutionBenificiaire().equals(transaction.getInstitutionEmetteur()))
                    onus = true;

            WalletEntity walletDonneur = walletService.getWalletByNoTelGestion(transaction.getTelDonneur());
            CompteEntity compteDonneur = walletDonneur != null ? walletDonneur.getCompte() : null;

            WalletEntity walletBeneficiaire = walletService.getWalletByNoTelGestion(transaction.getTelBeneficiaire());
            CompteEntity compteBeneficiaire = null;

            if (walletBeneficiaire != null
                    && (transaction.getInstitutionBenificiaire() == null || transaction.getInstitutionBenificiaire()
                    .equals(transaction.getInstitutionEmetteur()))) {

                compteBeneficiaire = walletBeneficiaire.getCompte();
                CompteExtended cptexBeneficiaire = docinyService
                        .findFirstByNumTelGestion(transaction.getTelBeneficiaire());
                if (transaction.getCodeOperation().equals("CASHIN")) {

                    if (operateur != null && operateur.getAgentPai() != null
                            && operateur.getAgentPai().getPersonnep() != null &&
                            operateur.getAgentPai().getPersonnep().getPpNoPieceIdentite() != null &&
                            cptexBeneficiaire != null && cptexBeneficiaire.getPersonnePTitu() != null &&
                            cptexBeneficiaire.getPersonnePTitu().getPpNoPieceIdentite() != null) {

                        PPEntity pp = cptexBeneficiaire.getPersonnePTitu();
                        AgentEntity agentBenef = agentRepository.findFirstByPersonnep(pp);
                        if (agentBenef != null)
                            throw new MimException("BUSINESS",
                                    ExceptionConstantes.BUSINESS.OP_INTER_AGENT_NON_AUTORISE);

                        if (operateur.getAgentPai().getPersonnep().getPpNoPieceIdentite()
                                .equals(cptexBeneficiaire.getPersonnePTitu().getPpNoPieceIdentite()))
                            throw new MimException("BUSINESS",
                                    ExceptionConstantes.BUSINESS.OP_INTER_AGENT_NON_AUTORISE);

                    }

                    if (operateur != null && operateur.getAgentPai() != null
                            && operateur.getAgentPai().getPersonnem() != null &&
                            operateur.getAgentPai().getPersonnem().getPmNoPieceIdentite() != null &&
                            cptexBeneficiaire != null && cptexBeneficiaire.getPersonneMTitu() != null &&
                            cptexBeneficiaire.getPersonneMTitu().getPmNoPieceIdentite() != null)

                        if (operateur.getAgentPai().getPersonnem().getPmNoPieceIdentite()
                                .equals(cptexBeneficiaire.getPersonneMTitu().getPmNoPieceIdentite()))
                            throw new MimException("BUSINESS",
                                    ExceptionConstantes.BUSINESS.OP_INTER_AGENT_NON_AUTORISE);

                }
                if (cptexBeneficiaire != null && transaction.getCodeOperation().equals("TRANFOND")) {
                    PPEntity pp = cptexBeneficiaire.getPersonnePTitu();
                    AgentEntity agentBenef = agentRepository.findFirstByPersonnep(pp);

                    if (agentBenef != null && cptexDON != null
                            && !Arrays.stream(agentLevels).anyMatch(
                            element -> element.equals(cptexDON.getNiveauCompte().getNiveauCompteCode())))
                        throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.OP_NON_AUTORISE);
                }
                ///
                onus = true;

            } else if (walletDonneur != null
                    && (transaction.getInstitutionBenificiaire() == null || transaction.getInstitutionBenificiaire()
                    .equals(transaction.getInstitutionEmetteur()))) {

                compteDonneur = walletDonneur.getCompte();
                onus = true;

            } else if (walletBeneficiaire == null && walletDonneur == null && transaction.getTransOTP() == null
                    && transaction.getMontantEnLettres() == null && transaction.getTransDoPassIdent() == null &&
                    transaction.getCodeOperation() == null) {
                throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.OP_ERR, " ");

            } else if (((walletBeneficiaire == null && transaction.getTransDoPassNomPrenom() == null
                    && transaction.getCodeOperation() != null
                    && transaction.getCodeOperation().equals("CASHIN"))
                    || (walletDonneur == null && transaction.getTransBenPassNomPrenom() == null))
                    && Objects.equals(transaction.getInstitutionBenificiaire(), transaction.getInstitutionEmetteur())
                    && !transaction.getCodeOperation().equals("CASHOUTA")

            ) {

                if (transaction.getCodeOperation().equals("CASHIN")) {
                    if (transaction.getMontantEnLettres() != null)
                        transaction.setMontantEnLettres(getMontantEnLettres(transaction));

                    log.info("Amount is: " + transaction.getMontantEnLettres());
                }
            }

            boolean bMSADISP = transaction.getCodeOperation().equals("MSADISPE")
                    || transaction.getCodeOperation().equals("MSADISPR");

            // ========================================================================
            // NEW VALIDATION LOGIC - VALIDATE BEFORE PROCESSING
            // ========================================================================
            if (!bMSADISP) {
                String operationType = transaction.getCodeOperation();
                BigDecimal amount = BigDecimal.valueOf(transaction.getMontant());

                // VALIDATION 1: For CASHIN - validate beneficiary can receive
                if ("CASHIN".equals(operationType) && compteBeneficiaire != null && onus) {
                    compteService.validateTransaction(compteBeneficiaire, amount, "CASHIN");
                }

                // VALIDATION 2: For operations with outflow (CASHOUT, TRANSFER, etc.)
                if (!operationType.equals("CASHIN") && compteDonneur != null) {
                    // Check if donor has sufficient balance
                    BigDecimal currentBalance = compteService.getSoldeByIndicateur(compteDonneur);
                    if (currentBalance.compareTo(amount) < 0) {
                        throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.SOLDE_INSUFFISANT);
                    }

                    // Validate outflow limits based on operation type
                    if ("CASHOUT".equals(operationType) || "CASHOUTA".equals(operationType)) {
                        compteService.validateTransaction(compteDonneur, amount, "CASHOUT");
                    } else if ("TRANFOND".equals(operationType) ||
                            "PAIEMENT".equals(operationType) ||
                            "PAIECOMM".equals(operationType) ||
                            "VIREM".equals(operationType)) {
                        compteService.validateTransaction(compteDonneur, amount, "TRANFOND");
                    }
                }
            }
            // ========================================================================

            AgentEntity agent = null;

            try {
                agent = Mim.getAgent(entityManager);
            } catch (Exception e) {
                log.info("Error getting Agent");
            }

            // debut verif si agent alors operateur Donneur est l'agent lui meme,
            if (agent != null && cptexDON != null && transaction.getCodeOperation().equals("TRANFOND")) {

                WalletEntity walletAgent = walletService.getWalletByCodeAndNumId(
                        agent.getPersonnep().getPieceIdentite().getPieceIdentiteCode(),
                        agent.getPersonnep().getPpNoPieceIdentite());

                if (Arrays.stream(agentLevels)
                        .anyMatch(element -> element.equals(cptexDON.getNiveauCompte().getNiveauCompteCode())))
                    if (!walletAgent.getWalletNoTelGestion().equals(transaction.getTelDonneur())) {
                        throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.OP_INTER_AGENT_NON_AUTORISE);

                    }

            }

            if (cptexDON != null && cptexDON.getWallet().getTypeWallet().isTypeWalletBoolExemptCom())
                return transaction;

            String walletTypeCode = Constantes.Wallet.WalletType.STANDARD;
            walletTypeCode = (cptexDON != null) ? cptexDON.getWallet().getTypeWallet().getTypeWalletCode()
                    : walletTypeCode;

            String canalLbl = Transaction.MCANAUX.get(transaction.getCanal());

            int l = ArrayUtils.indexOf(Transaction.CANAUX, canalLbl);
            List<ComEntity> comms = comRepo.findCommissions_statutCom_indaterange(
                    transaction.getCodeOperation(),
                    walletTypeCode,
                    onus ? "OnusEmis" : "OffusEmis",
                    l + 1, "ACTIVE");

            if (agent == null)
                comms.removeIf((com) -> {
                    return com.getTypeCom().getTypeComCode().equals(Constantes.Transaction.Commissions.Type.COMAGENT);
                });

            boolean tituExempTva = false;
            LocalDate exemptTvaDateExpire = null;

            if (cptexDON != null) {
                if (cptexDON.getPersonnePTitu() != null) {
                    tituExempTva = cptexDON.getPersonnePTitu().isPpBoolExemptTva();
                    exemptTvaDateExpire = cptexDON.getPersonnePTitu().getPpExemptTvaDateExpire();
                } else if (cptexDON.getPersonneMTitu() != null) {
                    tituExempTva = cptexDON.getPersonneMTitu().isPmBoolTituExemptTva();
                    exemptTvaDateExpire = cptexDON.getPersonneMTitu().getPmTituExemptTvaDateExpire();
                }

                if (tituExempTva && exemptTvaDateExpire != null) {
                    tituExempTva = LocalDate.now(ZoneId.of(Constantes.DEFAULT_TZ)).isBefore(exemptTvaDateExpire);
                }
            }

            BigDecimal montant = BigDecimal.valueOf(transaction.getMontant());
            ComEntity com = null;
            float commHT = 0.0F, base = 0.0F;
            float commsHT = 0.0F, bases = 0.0F;
            float commsAgent = 0.0F;
            float commsInterchange = 0.0F;

            float commSwitchPai = 0.0F;
            float commTTC = 0.0F;

            float commTTCDO = 0.0F;
            float commTTCBEN = 0.0F;

            if (comms != null)
                for (int i = 0; i < comms.size(); i++) {
                    base = 0.0F;
                    commHT = 0.0F;
                    com = comms.get(i);

                    boolean bCommAgent = false;
                    boolean bCommsInterchange = false;
                    boolean bCommSwitchPai = false;
                    boolean bCommTTCDO = false;
                    boolean bCommTTCBEN = false;

                    if (com.getTypeCom().getTypeComCode().equals(Constantes.Transaction.Commissions.Type.COMAGENT)) {
                        bCommAgent = true;
                    }
                    if (com.getTypeCom().getTypeComCode()
                            .equals(Constantes.Transaction.Commissions.Type.COMINTERCHANGE)) {
                        bCommsInterchange = true;
                    }
                    if (com.getTypeCom().getTypeComCode()
                            .equals(Constantes.Transaction.Commissions.Type.COMSWITCHING)) {
                        bCommSwitchPai = true;
                    }
                    if (com.getTypeCom().getTypeComCode().equals(Constantes.Transaction.Commissions.Type.COMTTCDO)) {
                        bCommTTCDO = true;
                    }
                    if (com.getTypeCom().getTypeComCode().equals(Constantes.Transaction.Commissions.Type.COMTTCBEN)) {
                        bCommTTCBEN = true;
                    }

                    if (com.getComBoolMethode().equals("CUMUL")) {
                        List<PalierEntity> paliers = comPalierRepo.findByCom(com);
                        Collections.sort(paliers, (p2, p1) -> {
                            return (int) (p1.getComPalierNo() - p2.getComPalierNo());
                        });
                        BigDecimal borneInf = BigDecimal.valueOf(0), coeffdirecteur = BigDecimal.valueOf(0);
                        BigDecimal montantRestatant = BigDecimal.valueOf(transaction.getMontant());

                        for (int j = 0; j < paliers.size(); j++) {
                            coeffdirecteur = BigDecimal.valueOf(paliers.get(j).getComPalierCoefDirect());
                            base += paliers.get(j).getComPalierConstante();
                            borneInf = paliers.get(j).getComPalierBorneInf();

                            if (montantRestatant.compareTo(borneInf) == 1) {
                                commHT += coeffdirecteur
                                        .multiply((montant.subtract(borneInf).add(BigDecimal.valueOf(1)))).floatValue();
                                montantRestatant = borneInf.subtract(BigDecimal.valueOf(1));
                            }
                        }
                        commHT += base;
                        if (commHT > com.getComMajorant())
                            commHT = com.getComMajorant();
                        if (commHT < com.getComMinorant())
                            commHT = com.getComMinorant();

                    } else if (com.getComBoolMethode().equals("ALTER")) {
                        PalierEntity palier = comPalierRepo
                                .findFirstByComAndComPalierBorneInfLessThanAndComPalierBorneSupGreaterThan(
                                        com,
                                        montant,
                                        montant);
                        if (palier != null) {
                            base += palier.getComPalierConstante();
                            commHT += palier.getComPalierCoefDirect()
                                    * (montant.doubleValue() - palier.getComPalierBorneInf().doubleValue()) + base;
                        }
                    }
                    if (bCommAgent && agent != null) {
                        commsAgent += commHT;
                    }
                    if (bCommsInterchange && !onus) {
                        commsInterchange += commHT;
                    } else if (bCommSwitchPai && (!onus || atm)) {
                        commSwitchPai += commHT;
                    } else if (bCommTTCDO) {
                        commTTCDO += commHT;
                    } else if (bCommTTCBEN) {
                        commTTCBEN += commHT;
                    }

                    commsHT += commHT;
                } // end comm for

            transaction.setTransCommInterchangeIn(Precision.round(commsInterchange, 3, BigDecimal.ROUND_DOWN));
            transaction.setTransCommSwitchPai(Precision.round(commSwitchPai, 3, BigDecimal.ROUND_DOWN));
            transaction.setTransCommAgentPai(Precision.round(commsAgent, 3, BigDecimal.ROUND_DOWN));

            commTTC = commTTCDO + commTTCBEN;

            float tva = 0.0F;
            if (com != null && (com.getTypeOp().isTypeOpBoolExemptTva() || tituExempTva)) {
                transaction.setTva(0.0F);
                float tvaExemptee = 0.0F;

                tvaExemptee = (Constantes.TVA / (1 + Constantes.TVA)) * commTTC;
                tvaExemptee = Precision.round(tvaExemptee, 3, BigDecimal.ROUND_DOWN);
                commTTC = commTTC - tvaExemptee;

            } else {
                tva = (Constantes.TVA / (1 + Constantes.TVA)) * commTTC;
                tva = Precision.round(tva, 3, BigDecimal.ROUND_DOWN);
                transaction.setTva(tva);
            }
            transaction.setTransCommTtc(commTTC < 0 ? 0.0F : commTTC);
            transaction.setTransCommTtcDO(commTTC < 0 ? 0.0F : commTTCDO);
            transaction.setTransCommTtcBEN(commTTC < 0 ? 0.0F : commTTCBEN);

            transaction.setCommHT(commTTC - tva);

            float commNet = transaction.getCommHT() + transaction.getTransCommInterchangeIn() -
                    transaction.getTransCommAgentPai() -
                    transaction.getTransCommSwitchPai() -
                    transaction.getTransCommInterchangeOut() -
                    transaction.getTransCommSwitchAgregateur();

            transaction.setTransCommNet(commNet);

            float montantttc = (transaction.getMontant() +
                    transaction.getCommHT() +
                    transaction.getTva());

            montantttc = Precision.round(montantttc, 0);
            if (!bMSADISP && !transaction.getCodeOperation().equals("CASHIN") && compteDonneur != null) {
                BigDecimal currentBalance = compteService.getSoldeByIndicateur(compteDonneur);
                BigDecimal nominalAmount = BigDecimal.valueOf(transaction.getMontant());
                BigDecimal totalAmount = BigDecimal.valueOf(montantttc);

                // Check if balance is sufficient for nominal amount (already checked above)
                if (currentBalance.compareTo(nominalAmount) >= 0) {
                    // Balance is sufficient for nominal amount, now check for total amount
                    if (currentBalance.compareTo(totalAmount) < 0) {
                        // Balance is sufficient for nominal but NOT for nominal + commissions
                        throw new MimException("BUSINESS", 99);
                    }
                }
            }
            if (transaction.getMontantEnLettres() != null && transaction.getMontantEnLettres().startsWith("{"))
                transaction.setMontantEnLettres(getMontantEnLettres(transaction));

            // ========================================================================
            // FINAL VALIDATIONS WITH COMMISSIONS INCLUDED
            // ========================================================================

            // For agent-based operations, validate agent has sufficient balance
            if (agent != null && List.of("CASHIN", "MSADISPE", "PAIEMENT").contains(transaction.getCodeOperation())) {

                WalletEntity wallet = walletService.getWalletByCodeAndNumId(
                        agent.getPersonnep().getPieceIdentite().getPieceIdentiteCode(),
                        agent.getPersonnep().getPpNoPieceIdentite());

                // Validate agent has sufficient balance to deduct (amount + commission)
                BigDecimal agentDeduction = BigDecimal.valueOf((transaction.getMontant() + transaction.getTransCommTtc()) * -1);
                BigDecimal agentBalance = compteService.getSoldeByIndicateur(wallet.getCompte());

                if (agentBalance.add(agentDeduction).compareTo(BigDecimal.ZERO) < 0) {
                    throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.SOLDE_INSUFFISANT);
                }
            }

            // For donor operations (non-CASHIN), validate with full amount including commissions
            if (compteDonneur != null && !transaction.getCodeOperation().equals("CASHIN") && !bMSADISP) {
                BigDecimal totalDeduction = BigDecimal.valueOf(montantttc);
                BigDecimal donneurBalance = compteService.getSoldeByIndicateur(compteDonneur);

                // Check sufficient balance
                if (donneurBalance.compareTo(totalDeduction) < 0) {
                    throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.SOLDE_INSUFFISANT);
                }
            }
            // ========================================================================

        } catch (MimException bex) {
            bex.addAdditionalInfo("info", "entityName");
            throw bex;
        } catch (Exception e) {
            throw e;
        }
        return transaction;
    }    // on calcule les commisions ttc d'abord, soustraction des autres commissions
    // ---->v2
    // 1 Mai 2025, les comms sont calculées independaments les unes des autres
    // ---->v3
//    public Transaction2Model getCommissions(Transaction2Model transaction, boolean bCheckOperateur, boolean atm) throws MimException {
//        try {
//
//            CompteExtended cptexDON = docinyService.findFirstByNumTelGestion(transaction.getTelDonneur());
//            transaction.setMontant(Precision.round(transaction.getMontant(), 3));
//            TypeOpEntity operationEntity = operationRepository.findFirstByOperationCode(transaction.getCodeOperation());
//
//            operateurIsAuthorized(operationEntity, cptexDON != null ? cptexDON.getNiveauCompte() : null);
//
//            boolean onus = false;
//            String[] agentLevels = { Constantes.MILLIMES_CODE_N4, Constantes.MILLIMES_CODE_N5 };
//
//            RoleEntity operateur = Mim.getRole(entityManager);
//            if (operateur == null && bCheckOperateur)
//                throw new MimException("CONF", 2, " ");
//
//            if (transaction.getInstitutionBenificiaire() != null && transaction.getInstitutionEmetteur() != null)
//                if (transaction.getInstitutionBenificiaire().equals(transaction.getInstitutionEmetteur()))
//                    onus = true;
//
//            WalletEntity walletDonneur = walletService.getWalletByNoTelGestion(transaction.getTelDonneur());
//            CompteEntity compteDonneur = walletDonneur != null ? walletDonneur.getCompte() : null;
//
//            WalletEntity walletBeneficiaire = walletService.getWalletByNoTelGestion(transaction.getTelBeneficiaire());
//            CompteEntity compteBeneficiaire = null;
//
//            if (walletBeneficiaire != null
//                    && (transaction.getInstitutionBenificiaire() == null || transaction.getInstitutionBenificiaire()
//                            .equals(transaction.getInstitutionEmetteur()))) {
//
//                compteBeneficiaire = walletBeneficiaire.getCompte();
//                CompteExtended cptexBeneficiaire = docinyService
//                        .findFirstByNumTelGestion(transaction.getTelBeneficiaire());
//                if (transaction.getCodeOperation().equals("CASHIN")) {
//
//                    if (operateur != null && operateur.getAgentPai() != null
//                            && operateur.getAgentPai().getPersonnep() != null &&
//                            operateur.getAgentPai().getPersonnep().getPpNoPieceIdentite() != null &&
//                            cptexBeneficiaire != null && cptexBeneficiaire.getPersonnePTitu() != null &&
//                            cptexBeneficiaire.getPersonnePTitu().getPpNoPieceIdentite() != null) {
//
//                        PPEntity pp = cptexBeneficiaire.getPersonnePTitu();
//                        AgentEntity agentBenef = agentRepository.findFirstByPersonnep(pp);
//                        if (agentBenef != null)
//                            throw new MimException("BUSINESS",
//                                    ExceptionConstantes.BUSINESS.OP_INTER_AGENT_NON_AUTORISE);
//
//                        if (operateur.getAgentPai().getPersonnep().getPpNoPieceIdentite()
//                                .equals(cptexBeneficiaire.getPersonnePTitu().getPpNoPieceIdentite()))
//                            throw new MimException("BUSINESS",
//                                    ExceptionConstantes.BUSINESS.OP_INTER_AGENT_NON_AUTORISE);
//
//                    }
//
//                    if (operateur != null && operateur.getAgentPai() != null
//                            && operateur.getAgentPai().getPersonnem() != null &&
//                            operateur.getAgentPai().getPersonnem().getPmNoPieceIdentite() != null &&
//                            cptexBeneficiaire != null && cptexBeneficiaire.getPersonneMTitu() != null &&
//                            cptexBeneficiaire.getPersonneMTitu().getPmNoPieceIdentite() != null)
//
//                        if (operateur.getAgentPai().getPersonnem().getPmNoPieceIdentite()
//                                .equals(cptexBeneficiaire.getPersonneMTitu().getPmNoPieceIdentite()))
//                            throw new MimException("BUSINESS",
//                                    ExceptionConstantes.BUSINESS.OP_INTER_AGENT_NON_AUTORISE);
//
//                }
//                if (cptexBeneficiaire != null && transaction.getCodeOperation().equals("TRANFOND")) {
//                    PPEntity pp = cptexBeneficiaire.getPersonnePTitu();
//                    AgentEntity agentBenef = agentRepository.findFirstByPersonnep(pp);
//
//                    if (agentBenef != null && cptexDON != null
//                            && !Arrays.stream(agentLevels).anyMatch(
//                                    element -> element.equals(cptexDON.getNiveauCompte().getNiveauCompteCode())))
//                        throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.OP_NON_AUTORISE);
//                }
//                ///
//                onus = true;
//
//            } else if (walletDonneur != null
//                    && (transaction.getInstitutionBenificiaire() == null || transaction.getInstitutionBenificiaire()
//                            .equals(transaction.getInstitutionEmetteur()))) {
//
//                compteDonneur = walletDonneur.getCompte();
//                onus = true;
//
//            } else if (walletBeneficiaire == null && walletDonneur == null && transaction.getTransOTP() == null
//                    && transaction.getMontantEnLettres() == null && transaction.getTransDoPassIdent() == null &&
//                    transaction.getCodeOperation() == null) {
//                throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.OP_ERR, " ");
//
//            } else if (((walletBeneficiaire == null && transaction.getTransDoPassNomPrenom() == null
//                    && transaction.getCodeOperation() != null
//                    && transaction.getCodeOperation().equals("CASHIN"))
//                    || (walletDonneur == null && transaction.getTransBenPassNomPrenom() == null))
//                    && Objects.equals(transaction.getInstitutionBenificiaire(), transaction.getInstitutionEmetteur())
//                    && !transaction.getCodeOperation().equals("CASHOUTA")
//
//                    ) {
//
//                if (transaction.getCodeOperation().equals("CASHIN")) {
//                    if (transaction.getMontantEnLettres() != null)
//                        transaction.setMontantEnLettres(getMontantEnLettres(transaction));
//
//                    log.info("Amount is: " + transaction.getMontantEnLettres());
//                }
//                // log.info("Error on: " + transaction.getCodeOperation());
//                // throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.OP_ERR, transaction.getCodeOperation());
//            }
//
//            boolean bMSADISP = transaction.getCodeOperation().equals("MSADISPE")
//                    || transaction.getCodeOperation().equals("MSADISPR");
//            if (!bMSADISP) {
//
//                if (onus && compteBeneficiaire != null) {
//                    compteService.checkAjouterValeurAIndicateur(compteBeneficiaire,
//                            Constantes.MILLIMES_INDICATEUR_SOLDE_CODE,
//                            BigDecimal.valueOf(transaction.getMontant()));
//                }
//                if (!transaction.getCodeOperation().equals("CASHIN") && compteDonneur != null)
//                    compteService.checkAjouterValeurAIndicateur(compteDonneur,
//                            Constantes.MILLIMES_INDICATEUR_PLAFOND_TRANSACTIONS_CODE,
//                            BigDecimal.valueOf(transaction.getMontant()));
//            }
//            AgentEntity agent = null;
//
//            try {
//                agent = Mim.getAgent(entityManager);
//            } catch (Exception e) {
//                log.info("Error getting Agent");
//            }
//            // debut verif si agent alors operateur Donneur est l'agent lui meme,
//            if (agent != null && cptexDON != null && transaction.getCodeOperation().equals("TRANFOND")) {
//
//                WalletEntity walletAgent = walletService.getWalletByCodeAndNumId(
//                        agent.getPersonnep().getPieceIdentite().getPieceIdentiteCode(),
//                        agent.getPersonnep().getPpNoPieceIdentite());
//
//                if (Arrays.stream(agentLevels)
//                        .anyMatch(element -> element.equals(cptexDON.getNiveauCompte().getNiveauCompteCode())))
//                    if (!walletAgent.getWalletNoTelGestion().equals(transaction.getTelDonneur())) {
//                        throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.OP_INTER_AGENT_NON_AUTORISE);
//
//                    }
//
//            }
//
//            //// fin verif si agent alors operateur Donneur est l'agent lui meme
//
//            // commented 16 avril, commisions if canal==agence is possible
//            // if (transaction.getCodeOperation().equals("CASHIN") && agent == null) {//
//            // ||transaction.getCodeOperation().equals("MSADISPE")
//            // // ) {
//
//            // if (transaction.getMontantEnLettres() != null &&
//            // transaction.getMontantEnLettres().startsWith("{")) {
//            // transaction.setMontantEnLettres(getMontantEnLettres(transaction));
//            // log.info("Result is: " + transaction.getMontantEnLettres());
//            // }
//            // }
//
//            if (cptexDON != null && cptexDON.getWallet().getTypeWallet().isTypeWalletBoolExemptCom())
//                return transaction;
//
//            String walletTypeCode = Constantes.Wallet.WalletType.STANDARD;
//            walletTypeCode = (cptexDON != null) ? cptexDON.getWallet().getTypeWallet().getTypeWalletCode()
//                    : walletTypeCode;
//
//            String canalLbl = Transaction.MCANAUX.get(transaction.getCanal());
//
//            int l = ArrayUtils.indexOf(Transaction.CANAUX, canalLbl);
//            // List<ComEntity> comms = comRepo.findCommissions(
//            List<ComEntity> comms = comRepo.findCommissions_statutCom_indaterange(
//                    transaction.getCodeOperation(),
//                    walletTypeCode,
//                    onus ? "OnusEmis" : "OffusEmis",
//                    l + 1, "ACTIVE");
//
//            if (agent == null)
//                comms.removeIf((com) -> {
//                    return com.getTypeCom().getTypeComCode().equals(Constantes.Transaction.Commissions.Type.COMAGENT);
//                });
//
//            boolean tituExempTva = false;
//            LocalDate exemptTvaDateExpire = null;
//
//            if (cptexDON != null) {
//                if (cptexDON.getPersonnePTitu() != null) {
//                    tituExempTva = cptexDON.getPersonnePTitu().isPpBoolExemptTva();
//                    exemptTvaDateExpire = cptexDON.getPersonnePTitu().getPpExemptTvaDateExpire();
//                } else if (cptexDON.getPersonneMTitu() != null) {
//                    tituExempTva = cptexDON.getPersonneMTitu().isPmBoolTituExemptTva();
//                    exemptTvaDateExpire = cptexDON.getPersonneMTitu().getPmTituExemptTvaDateExpire();
//                }
//
//                if (tituExempTva && exemptTvaDateExpire != null) {
//                    tituExempTva = LocalDate.now(ZoneId.of(Constantes.DEFAULT_TZ)).isBefore(exemptTvaDateExpire);
//                }
//            }
//
//            BigDecimal montant = BigDecimal.valueOf(transaction.getMontant());
//            ComEntity com = null;
//            float commHT = 0.0F, base = 0.0F;
//            float commsHT = 0.0F, bases = 0.0F;
//            float commsAgent = 0.0F;
//            float commsInterchange = 0.0F;
//
//            float commSwitchPai = 0.0F;
//            float commTTC = 0.0F;
//
//            float commTTCDO = 0.0F;
//            float commTTCBEN = 0.0F;
//
//            if (comms != null)
//                for (int i = 0; i < comms.size(); i++) {
//                    base = 0.0F;
//                    commHT = 0.0F;
//                    com = comms.get(i);
//
//                    boolean bCommAgent = false;
//                    boolean bCommsInterchange = false;
//                    boolean bCommSwitchPai = false;
//                    boolean bCommTTCDO = false;
//                    boolean bCommTTCBEN = false;
//
//                    if (com.getTypeCom().getTypeComCode().equals(Constantes.Transaction.Commissions.Type.COMAGENT)) {
//                        bCommAgent = true;
//                    }
//                    if (com.getTypeCom().getTypeComCode()
//                            .equals(Constantes.Transaction.Commissions.Type.COMINTERCHANGE)) {
//                        bCommsInterchange = true;
//                    }
//                    if (com.getTypeCom().getTypeComCode()
//                            .equals(Constantes.Transaction.Commissions.Type.COMSWITCHING)) {
//                        bCommSwitchPai = true;
//                    }
//                    if (com.getTypeCom().getTypeComCode().equals(Constantes.Transaction.Commissions.Type.COMTTCDO)) {
//                        bCommTTCDO = true;
//                    }
//                    if (com.getTypeCom().getTypeComCode().equals(Constantes.Transaction.Commissions.Type.COMTTCBEN)) {
//                        bCommTTCBEN = true;
//                    }
//
//                    if (com.getComBoolMethode().equals("CUMUL")) {
//                        List<PalierEntity> paliers = comPalierRepo.findByCom(com);
//                        Collections.sort(paliers, (p2, p1) -> {
//                            return (int) (p1.getComPalierNo() - p2.getComPalierNo());
//                        });
//                        BigDecimal borneInf = BigDecimal.valueOf(0), coeffdirecteur = BigDecimal.valueOf(0);
//                        BigDecimal montantRestatant = BigDecimal.valueOf(transaction.getMontant());
//
//                        for (int j = 0; j < paliers.size(); j++) {
//                            coeffdirecteur = BigDecimal.valueOf(paliers.get(j).getComPalierCoefDirect());
//                            base += paliers.get(j).getComPalierConstante();
//                            borneInf = paliers.get(j).getComPalierBorneInf();
//
//                            if (montantRestatant.compareTo(borneInf) == 1) {
//                                commHT += coeffdirecteur
//                                        .multiply((montant.subtract(borneInf).add(BigDecimal.valueOf(1)))).floatValue();
//                                montantRestatant = borneInf.subtract(BigDecimal.valueOf(1));
//                            }
//                        }
//                        commHT += base;
//                        if (commHT > com.getComMajorant())
//                            commHT = com.getComMajorant();
//                        if (commHT < com.getComMinorant())
//                            commHT = com.getComMinorant();
//
//                    } else if (com.getComBoolMethode().equals("ALTER")) {
//                        PalierEntity palier = comPalierRepo
//                                .findFirstByComAndComPalierBorneInfLessThanAndComPalierBorneSupGreaterThan(
//                                        com,
//                                        montant,
//                                        montant);
//                        if (palier != null) {
//                            base += palier.getComPalierConstante();
//                            commHT += palier.getComPalierCoefDirect()
//                                    * (montant.doubleValue() - palier.getComPalierBorneInf().doubleValue()) + base;
//                        }
//                    }
//                    if (bCommAgent && agent != null) {
//                        commsAgent += commHT;
//                    }
//                    if (bCommsInterchange && !onus) {
//                        commsInterchange += commHT;
//                    } else if (bCommSwitchPai && (!onus || atm)) {
//                        commSwitchPai += commHT;
//                    } else if (bCommTTCDO) {
//                        commTTCDO += commHT;
//                    } else if (bCommTTCBEN) {
//                        commTTCBEN += commHT;
//                    }
//
//                    commsHT += commHT;
//                } // end comm for
//
//            transaction.setTransCommInterchangeIn(Precision.round(commsInterchange, 3, BigDecimal.ROUND_DOWN));
//            transaction.setTransCommSwitchPai(Precision.round(commSwitchPai, 3, BigDecimal.ROUND_DOWN));
//            transaction.setTransCommAgentPai(Precision.round(commsAgent, 3, BigDecimal.ROUND_DOWN));
//
//            commTTC = commTTCDO + commTTCBEN;
//
//            float tva = 0.0F;
//            if (com != null && (com.getTypeOp().isTypeOpBoolExemptTva() || tituExempTva)) {
//                transaction.setTva(0.0F);
//                float tvaExemptee = 0.0F;
//
//                tvaExemptee = (Constantes.TVA / (1 + Constantes.TVA)) * commTTC;
//                tvaExemptee = Precision.round(tvaExemptee, 3, BigDecimal.ROUND_DOWN);
//                commTTC = commTTC - tvaExemptee;
//
//            } else {
//                // float tva = commsHT * Constantes.TVA;
//                tva = (Constantes.TVA / (1 + Constantes.TVA)) * commTTC;
//                tva = Precision.round(tva, 3, BigDecimal.ROUND_DOWN);
//                transaction.setTva(tva);
//            }
//            transaction.setTransCommTtc(commTTC < 0 ? 0.0F : commTTC);
//            transaction.setTransCommTtcDO(commTTC < 0 ? 0.0F : commTTCDO);
//            transaction.setTransCommTtcBEN(commTTC < 0 ? 0.0F : commTTCBEN);
//
//            transaction.setCommHT(commTTC - tva);
//
//            // zTransCommHt
//            // zTransCommInterchangeIn
//
//            // zTransCommAgentPai
//            // zTransCommSwitchPai
//            // zTransCommInterchangeOut
//            // zTransCommSwitchAgregateur
//            float commNet = transaction.getCommHT() + transaction.getTransCommInterchangeIn() -
//                    transaction.getTransCommAgentPai() -
//                    transaction.getTransCommSwitchPai() -
//                    transaction.getTransCommInterchangeOut() -
//                    transaction.getTransCommSwitchAgregateur();
//
//            transaction.setTransCommNet(commNet);
//
//            // if (agent != null && commTTC > 0)
//            // commsAgent = (commTTC - tva - commsInterchange - commSwitchPai) / 2;
//            // else if (agent != null && commTTC == 0) { ///
//            // commTTC = commsAgent;
//            // transaction.setTransCommTtc(commTTC);
//
//            // tva = (Constantes.TVA / (1 + Constantes.TVA)) * commTTC;
//            // tva = Precision.round(tva, 3, BigDecimal.ROUND_DOWN);
//            // transaction.setTva(tva);
//            // transaction.setCommHT(commsAgent - tva);
//            // }
//
//            // transaction.setTransCommAgentPai(Precision.round(commsAgent, 3,
//            // BigDecimal.ROUND_DOWN));
//
//            // // //{montantInput: '5656', langueInput: 'fr', currencyInput: 'Dinars',
//            // // millimeCentimeInput: 'Millimes', millimeCents: '3'}
//
//            float montantttc = (transaction.getMontant() +
//                    transaction.getCommHT() +
//                    transaction.getTva());
//
//            montantttc = Precision.round(montantttc, 0);
//            if (transaction.getMontantEnLettres() != null && transaction.getMontantEnLettres().startsWith("{"))
//                transaction.setMontantEnLettres(getMontantEnLettres(transaction));
//
//            if (agent != null && List.of("CASHIN", "MSADISPE", "PAIEMENT").contains(transaction.getCodeOperation())) {
//
//                WalletEntity wallet = walletService.getWalletByCodeAndNumId(
//                        agent.getPersonnep().getPieceIdentite().getPieceIdentiteCode(),
//                        agent.getPersonnep().getPpNoPieceIdentite());
//
//                compteService.checkAjouterValeurAIndicateur(wallet.getCompte(),
//                        Constantes.MILLIMES_INDICATEUR_SOLDE_CODE,
//                        BigDecimal.valueOf((transaction.getMontant() + transaction.getTransCommTtc()) * -1));
//
//            }
//
//            if (compteDonneur != null && !transaction.getCodeOperation().equals("CASHIN") && !bMSADISP)
//                compteService.checkAjouterValeurAIndicateur(compteDonneur,
//                        Constantes.MILLIMES_INDICATEUR_SOLDE_CODE,
//                        BigDecimal.valueOf(montantttc * -1));
//
//            // if (transaction.getCodeOperation().equals("CASHOUT"))
//            if (compteDonneur != null && transaction.getCodeOperation().equals("CASHOUT"))
//                compteService.checkAjouterValeurAIndicateur(compteDonneur,
//                        Constantes.MILLIMES_INDICATEUR_PLAFOND_CASHOUT_CODE,
//                        BigDecimal.valueOf(montantttc));
//
//        } catch (MimException bex) {
//            bex.addAdditionalInfo("info", "entityName");
//            throw bex;
//        } catch (Exception e) {
//            throw e;
//        }
//        return transaction;
//    }

    DelegationOperationEntity operateurIsAuthorized(TypeOpEntity operationEntity, NiveauCompteEntity niveau)
            throws MimException {
        RoleEntity operateur = null;
        Map<String, List<String>> attributes = KeycloakHelper.getUserAttributes();
        if (attributes == null || attributes.size() == 0 || attributes.get("pin") != null)
            return null;

        List<String> matricules = attributes.get("matricule");
        List<String> users = attributes.get("user");

        if (matricules == null && users == null)
            throw new MimException("CONF", ExceptionConstantes.CONF.OPERATEUR_NON_CONF);

        if (matricules != null) {
            operateur = roleRepository.findFirstByRoleMatricule(matricules.get(0));

            if (operateur == null)
                throw new MimException("CONF", ExceptionConstantes.CONF.OPERATEUR_NON_CONF);

            boolean actif = operateur.isRoleBoolStatut();
            if (!actif)
                throw new MimException("CONF", 2, matricules.get(0));

            CaisseEntity caisse = operateur.getCaisse();
            AgentEntity agentPai = operateur.getAgentPai();
            if (caisse != null && agentPai == null)
                return null;

            if (caisse == null && agentPai == null)
                throw new MimException("CONF", ExceptionConstantes.CONF.OPERATEUR_NON_CONF);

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
                throw new MimException("CONF", ExceptionConstantes.CONF.OPERATEUR_NON_CONF);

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
                throw new MimException("CONF", ExceptionConstantes.CONF.OPERATEUR_NON_AUTORISE);

            return deleg;
        }

        else {

            return null;
        }

    }

    String getMontantEnLettres(Transaction2Model trans) {

        if (trans.getMontantEnLettres() == null)
            return "{}";
        JsonParser parser = JsonParserFactory.getJsonParser();
        Map<String, Object> queryMap2 = parser.parseMap(trans.getMontantEnLettres());

        // float montantttc = (trans.getMontant() + trans.getCommHT() + trans.getTva());
        float montantttc = (trans.getMontant() + trans.getTransCommTtc());

        montantttc = Precision.round(montantttc, 3, BigDecimal.ROUND_DOWN);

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

        String resp = getMontantEnLettres(queryMap);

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
            if (caissier) {
                savedTransaction.setTransCaisseSoldeAvant(BigDecimal.valueOf(transaction.getTransCaisseSoldeAvant()));
                savedTransaction.setTransCaisseSoldeApres(BigDecimal.valueOf(transaction.getTransCaisseSoldeApres()));

            }

        } else
            throw new MimException("CONF", ExceptionConstantes.CONF.OPERATEUR_NON_AUTORISE);

        // uniteGestionRepository
        // .findFirstByUniteGestionCode(Constantes.Transaction.MillimeParams.CODE_UNITE_GESTION);

        if (compteDonneur != null)
            devise = deviseRepository
                    .findByDeviseCodeAlphaAndDeviseLangue(compteDonneur.getDevise().getDeviseCodeAlpha(), "fr");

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
        // savedTransaction.setTransRprBeneficiaire(transaction.getRprBeneficiaire());
        // savedTransaction.setTransRprDonneur(transaction.getRprDonneur());
        savedTransaction.setTransTypeOpLibLong(transaction.getTransInfoLibre());
        savedTransaction.setTypeOpBoolQuiPaieCom(transaction.getTypeOpBoolQuiPaieCom());

        return savedTransaction;
    }

}