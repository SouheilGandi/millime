package com.proxy.pay.services.impl;

import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

import com.proxy.pay.config.Constantes;
import com.proxy.pay.config.ExceptionConstantes;
import com.proxy.pay.entities.CompteEntity;
import com.proxy.pay.entities.CompteExtended;
import com.proxy.pay.entities.DeviseEntity;
import com.proxy.pay.entities.InsFinEntity;
import com.proxy.pay.entities.RoleEntity;
import com.proxy.pay.entities.StatutTransEntity;
import com.proxy.pay.entities.StatutViremEntity;
import com.proxy.pay.entities.SwitchEntity;
import com.proxy.pay.entities.TransactionEntity;
import com.proxy.pay.entities.TypeOpEntity;
import com.proxy.pay.entities.ViremEntity;
import com.proxy.pay.entities.ViremHistEntity;
import com.proxy.pay.entities.ViremPermEntity;
import com.proxy.pay.entities.WalletEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.helpers.FileNameGenerator;
import com.proxy.pay.helpers.FixedLengthFileManager;
import com.proxy.pay.helpers.RIB;
import com.proxy.pay.helpers.RefCalculator;
import com.proxy.pay.helpers.Tools;
import com.proxy.pay.helpers.TransferNumberGenerator;
import com.proxy.pay.helpers.mapper.MappingService;
import com.proxy.pay.helpers.mapper.MappingSituation;
import com.proxy.pay.helpers.mapper.MaptoTransactionCommon;
import com.proxy.pay.helpers.mapper.OrderedIndexedClass;
import com.proxy.pay.helpers.mapper.ViremMapper;
import com.proxy.pay.helpers.mapper.ViremPermMapper;
import com.proxy.pay.models.Transaction2Model;
import com.proxy.pay.models.ViremModel;
import com.proxy.pay.models.ViremPermModel;
import com.proxy.pay.repositories.CompteRepository;
import com.proxy.pay.repositories.DeviseRepository;
import com.proxy.pay.repositories.InsFinRepository;
import com.proxy.pay.repositories.OperationRepository;
import com.proxy.pay.repositories.StatutTransRepository;
import com.proxy.pay.repositories.StatutViremRepository;
import com.proxy.pay.repositories.SwitchRepository;
import com.proxy.pay.repositories.TransactionRepository;
import com.proxy.pay.repositories.ViremHistRepository;
import com.proxy.pay.repositories.ViremPermRepository;
import com.proxy.pay.repositories.ViremRepository;
import com.proxy.pay.repositories.WalletRepository;
import com.proxy.pay.services.CompteService;
import com.proxy.pay.services.TransactionService;
import com.proxy.pay.services.ViremService;
import com.proxy.pay.services.WalletService;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class ViremServiceImpl implements ViremService {
    private String entityName = "virem";

    @Autowired
    private ViremRepository viremRepository;

    @Autowired
    private ViremPermRepository viremPermRepository;

    @Autowired
    private ViremHistRepository viremHistRepository;

    @Autowired
    SwitchRepository switchRepository;
    @Autowired
    MappingService mappingService;
    @Autowired
    StatutTransRepository statutTransRepository;

    @Override
    public ViremEntity create(ViremEntity e) throws Exception {

        // if (!viremRepository.findByViremCode(e.getViremCode()).isEmpty())
        // throw new MimException("CRUD",
        // ExceptionConstantes.CRUD.ENTITE_DUPLIQUEE, entityName, e.getViremCode() );

        return viremRepository.save(e);
    }

    @Autowired
    OperationRepository operationRepo;
    @Autowired
    DeviseRepository deviseRepository;
    @Autowired
    StatutViremRepository statutViremRepository;
    @Autowired
    InsFinRepository insFinRepository;
    @Autowired
    private WalletService walletService;

    @Autowired
    WalletRepository walletRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    MaptoTransactionCommon maptoTransactionCommon;
    @Autowired
    CompteService compteService;
    @Autowired
    CompteRepository compteRepo;

//    Transaction2Model executeViremOnCompteDo(CompteEntity compteDo, CompteEntity compteBen,
//            Transaction2Model transaction)
//            throws MimException {
//        if (compteDo!=null){
//        transaction.setSoldeAvant(compteService.getSoldeByIndicateur(compteDo).floatValue());
//
//        compteService.ajouterValeurAIndicateur(compteDo,
//                Constantes.MILLIMES_INDICATEUR_PLAFOND_TRANSACTIONS_CODE,
//                BigDecimal.valueOf(transaction.getMontant()));
//        }
//        if (compteBen != null) {
//            transaction.setSoldeBeneficiaireAvant(compteService.getSoldeByIndicateur(compteBen).floatValue());
//
//            compteService.ajouterValeurAIndicateur(compteBen,
//                    Constantes.MILLIMES_INDICATEUR_SOLDE_CODE,
//                    BigDecimal.valueOf(transaction.getMontant()));
//
//            transaction.setSoldeBeneficiaireApres(compteService.getSoldeByIndicateur(compteBen).floatValue());
//
//        }
//        if (compteDo!=null){
//        compteService.ajouterValeurAIndicateur(compteDo, Constantes.MILLIMES_INDICATEUR_SOLDE_CODE,
//                BigDecimal.valueOf((transaction.getMontant() +
//                        transaction.getCommHT() +
//                        transaction.getTva()) * -1));
//
//        transaction.setSoldeApres(compteService.getSoldeByIndicateur(compteDo).floatValue());
//        }
//
//        return transaction;
//    }
Transaction2Model executeViremOnCompteDo(CompteEntity compteDo, CompteEntity compteBen,
                                         Transaction2Model transaction) throws MimException {

    if (compteDo != null) {
        transaction.setSoldeAvant(compteService.getSoldeByIndicateur(compteDo).floatValue());

        // Update transfer outflow for virement
        compteService.ajouterValeurAIndicateur(compteDo,
                Constantes.MillimeIndicators.SORTIE_TRANSFER,
                BigDecimal.valueOf(transaction.getMontant()));
    }

    if (compteBen != null) {
        transaction.setSoldeBeneficiaireAvant(compteService.getSoldeByIndicateur(compteBen).floatValue());

        // Update beneficiary balance
        compteService.ajouterValeurAIndicateur(compteBen,
                Constantes.MillimeIndicators.SOLDE_CLI,
                BigDecimal.valueOf(transaction.getMontant()));

        transaction.setSoldeBeneficiaireApres(compteService.getSoldeByIndicateur(compteBen).floatValue());
    }

    if (compteDo != null) {
        // Update donor balance
        compteService.ajouterValeurAIndicateur(compteDo, Constantes.MillimeIndicators.SOLDE_CLI,
                BigDecimal.valueOf((transaction.getMontant() +
                        transaction.getCommHT() +
                        transaction.getTva()) * -1));

        transaction.setSoldeApres(compteService.getSoldeByIndicateur(compteDo).floatValue());
    }

    return transaction;
}

    @Autowired
    TransactionService transactionService;

    private ViremEntity completeReceivedViremPopulation (ViremEntity virem)throws MimException{

        LocalDateTime localDateTimeNow = LocalDateTime.now(ZoneId.of(Constantes.DEFAULT_TZ));

        if ( virem.getViremDoRib()==null || virem.getViremBenRib()==null){

            log.info("Rib nul");
            throw new MimException("BUSINESS",ExceptionConstantes.BUSINESS.PARAM_OBG_NUL);
        }

        RIB doRib = new RIB(virem.getViremDoRib());
        RIB benRib = new RIB(virem.getViremBenRib());

        InsFinEntity insFinDo = insFinRepository
                .findFirstByInsFinCode(String.format("%1$3s", doRib.getBankCode()).replace(' ', '0'));

        //walletService.findFirstByNumTelGestion(entityName);
        TypeOpEntity operationEntity = operationRepo
                .findFirstByOperationCode(Constantes.Transaction.MIM_TYPE_CODE.VIREM);
        DeviseEntity deviseTND = deviseRepository.findByDeviseCodeAlphaAndDeviseLangue("TND", "fr");// findFirstByDeviseCodeAlpha("TND");
        Optional<StatutViremEntity> opStatutTransEntity = statutViremRepository
                .findFirstByStatutViremCode(Constantes.MILLIMES_CODE_STATUT_VIREM_ATTENTE);

        StatutViremEntity statutVirem = opStatutTransEntity
                .orElseThrow(() -> new MimException("CRUD",ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE));


            virem.setSwitchPaiCode(Constantes.Transaction.MillimeParams.CODE_SWITCH_SIBTEL);
            virem.setTypeOpCode(Constantes.Transaction.MIM_TYPE_CODE.VIREM);
            virem.setViremEcheance(virem.getViremCreationDate());
            virem.setViremCanal("RCP");
            virem.setStatutVirem(statutVirem);
            virem.setStatutViremCode(Constantes.MILLIMES_CODE_STATUT_VIREM_ATTENTE);
        
        return virem;

    }

    @Override
    @Transactional
    public ViremEntity create(ViremModel viremModel) throws Exception {

        LocalDateTime localDateTimeNow = LocalDateTime.now(ZoneId.of(Constantes.DEFAULT_TZ));

        RIB doRib = new RIB(viremModel.getViremDoRib());
        RIB benRib = new RIB(viremModel.getViremBenRib());

        InsFinEntity insFinDo = insFinRepository
                .findFirstByInsFinCode(String.format("%1$3s", doRib.getBankCode()).replace(' ', '0'));

        //walletService.findFirstByNumTelGestion(entityName);
        TypeOpEntity operationEntity = operationRepo
                .findFirstByOperationCode(Constantes.Transaction.MIM_TYPE_CODE.VIREM);
        DeviseEntity deviseTND = deviseRepository.findByDeviseCodeAlphaAndDeviseLangue("TND", "fr");// findFirstByDeviseCodeAlpha("TND");
        Optional<StatutViremEntity> opStatutTransEntity = statutViremRepository
                .findFirstByStatutViremCode(Constantes.MILLIMES_CODE_STATUT_VIREM_ATTENTE);

        StatutViremEntity statutVirem = opStatutTransEntity
                .orElseThrow(() -> new MimException("CRUD",ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE));


        ZonedDateTime zonedDateTimeEcheance = null;
        if (viremModel.getViremEcheance() != null) {
            zonedDateTimeEcheance = ZonedDateTime.parse(
                    viremModel.getViremEcheance(),
                    DateTimeFormatter.ISO_DATE_TIME).withZoneSameInstant(ZoneId.of(Constantes.DEFAULT_TZ));
        }

        String viremCreationNo = TransferNumberGenerator.generateTransferNumber();
        while (viremRepository.findByViremNo(viremCreationNo).isPresent() )
            viremCreationNo = TransferNumberGenerator.generateTransferNumber();

        ViremEntity virem = ViremEntity.builder()
                // .viremSens("Emis")
                .viremCreationNo(viremCreationNo)
                .viremNo(viremCreationNo)
                .switchPaiCode(Constantes.Transaction.MillimeParams.CODE_SWITCH_SIBTEL)
                .typeOpCode(Constantes.Transaction.MIM_TYPE_CODE.VIREM)
                .typeOpSwitchPaiCode(operationEntity.getTypeOpSwitchCode())
                .viremCreationDate(localDateTimeNow.toLocalDate())
                .insFinDoCodeNum(doRib.getBankCode())
                .viremDoRib(viremModel.getViremDoRib())
                .viremDoNom(viremModel.getViremDoNom())
                // .viremEcheance(LocalDateTime.parse(viremModel.getViremEcheance()).toLocalDate())
                // .viremEcheance(viremModel.getViremEcheance()==null?localDateTimeNow.toLocalDate():
                // LocalDateTime.parse(viremModel.getViremEcheance()).toLocalDate())
                .viremEcheance(zonedDateTimeEcheance == null ? localDateTimeNow.toLocalDate()
                        : zonedDateTimeEcheance.toLocalDate())

                .insFinBenCodeNum(benRib.getBankCode())
                .viremBenRib(viremModel.getViremBenRib())
                .viremBenNom(viremModel.getViremBenNom())
                .viremMontant(BigDecimal.valueOf(viremModel.getViremMontant()))
                .deviseCodeNum(deviseTND.getDeviseCodeNum())
                .viremLibelle(viremModel.getViremLibelle())
                .viremCanal(viremModel.getViremCanal())
                .statutVirem(statutVirem)
                .statutViremCode(Constantes.MILLIMES_CODE_STATUT_VIREM_ATTENTE)
                .build();

        return viremRepository.save(virem);

    }

    public List<ViremEntity> filterReadyVirems() {
        // date echeance
        // virements intra à gérer
        // si virement non executer, deplacer vers virm histo, ajouter motif de rejet
        LocalDate localDate = LocalDate.now(ZoneId.of(Constantes.DEFAULT_TZ));

        return viremRepository.findByViremEcheance(localDate);
    }


@Transactional
public void processReadyViremsvv() throws Exception {

    List<ViremEntity> readyvirems = filterReadyVirems();
    List<ViremHistEntity> histVirems;
    List<ViremEntity> rejectedVirems = new ArrayList<>();

    log.info("SIBTEL processing Virems number: {}", readyvirems.size());

    // Filter out failed transfers into rejectedVirems and retain valid ones
    List<ViremEntity> successfulVirems = readyvirems.stream()
        .filter(virem -> {
            try {
                processVirem2Trans(virem);
                return true; // Keep this ViremEntity
            } catch (MimException mimex) {
                log.info("Rejected Virem ID: {} due to MimException: {}", virem.getViremId(), mimex.getMessage());
                rejectedVirems.add(virem);
            } catch (Exception ex) {
                log.info("Rejected Virem ID: {} due to Exception: {}", virem.getViremId(), ex.getMessage());
                rejectedVirems.add(virem);
            }
            return false; // Remove this ViremEntity
        })
        .collect( Collectors.toList());

    log.info("Successfully processed Virems: {}", successfulVirems.size());
    log.info("Rejected Virems: {}", rejectedVirems.size());

    // Process successful virems to be stored into .ENV
    processVirems2filerecord(successfulVirems,"ENV");
    
    ///save rejected virems 
    processVirems2filerecord(rejectedVirems,"RJT");

    

    // Save historical data for successful virems
    histVirems = ViremMapper.mapToViremHistEntities(successfulVirems);
    viremHistRepository.saveAll(histVirems);

    // Delete processed virems from the database
    viremRepository.deleteAllInBatch(successfulVirems);
}



@Transactional
@Override
public void processReadyVirems() throws Exception {
    List<ViremEntity> readyvirems = filterReadyVirems();
    List<ViremHistEntity> histVirems;
    List<ViremEntity> successfulVirems = new ArrayList<>();
    List<ViremEntity> rejectedVirems = new ArrayList<>();

    log.info("SIBTEL processing Virems number: {}", readyvirems.size());

    // Separate processing into success and rejection
    for (ViremEntity virem : readyvirems) {
        try {
            processVirem2Trans(virem);
            successfulVirems.add(virem); // Add to successful list
        } catch (MimException mimex) {
            log.warn("Rejected Virem ID: {} due to MimException: {}", virem.getViremId(), mimex.getMessage());
            rejectedVirems.add(virem); // Add to rejected list
        } catch (Exception ex) {
            log.warn("Rejected Virem ID: {} due to Exception: {}", virem.getViremId(), ex.getMessage());
            rejectedVirems.add(virem); // Add to rejected list
        }
    }

    log.info("Successfully processed Virems: {}", successfulVirems.size());
    log.info("Rejected Virems: {}", rejectedVirems.size());

    // Process successful virems
    processVirems2filerecord(successfulVirems, "ENV");

    // Save rejected virems to a different file record
    processVirems2filerecord(rejectedVirems, "RJT");

    // Save historical data for successful virems
    histVirems = ViremMapper.mapToViremHistEntities(successfulVirems);
    viremHistRepository.saveAll(histVirems);

    // Delete processed virems from the database
    viremRepository.deleteAllInBatch(successfulVirems);
}

    @Transactional
    @Scheduled(cron = "#{@batchProcessingCronExpression}")
    public void schedledProcessReadyVirems() throws Exception {

        try{
        LocalDateTime localDateTimeNow = LocalDateTime.now(ZoneId.of(Constantes.DEFAULT_TZ));

        log.info("SIBTEL start @ " + localDateTimeNow.toString());
        log.info("SIBTEL Processing RCP File@ " + localDateTimeNow.toString());
        List<ViremEntity> virems = processFile2Virems();
        viremRepository.saveAll(virems);

        log.info("SIBTEL Processing Ready Virems@ " + localDateTimeNow.toString());
        processReadyVirems();
        log.info("SIBTEL end @ " + localDateTimeNow.toString());
        }catch (MimException mimex){
            log.error(mimex.getMessage());
        }

    }



    List<ViremEntity>  processFile2Virems() throws Exception {

        FixedLengthFileManager manager = new FixedLengthFileManager("config.properties", "structure.txt");        
        String directoryPath = "sibtel/RCP/";
        String regex = ".*\\.RCP"; // Matches files with .txt extension
        List<ViremEntity> virems=new ArrayList<>();

        List<File> files =Tools.getFilesMatchingRegex(directoryPath, regex);        
        //Path sourcePath = Path.of("sibtel/RCP/");

        for (File file : files) {
        
        List<LinkedHashMap<String, Object>> records = new ArrayList<>();        
        LocalDate todayLocalDate = LocalDate.now(ZoneId.of(Constantes.DEFAULT_TZ));

        //01, 02, 03, 05, 06, 07, 09, 10   
        Map<String, Object> requiredDetailfieldValues=Map.ofEntries(Map.entry(manager.getColumns().get(0).getName(),"2"),               
                                                                    Map.entry(manager.getColumns().get(1).getName(),"10"),
                                                                    Map.entry(manager.getColumns().get(2).getName(),"1"),
                                                                    Map.entry(manager.getColumns().get(4).getName(),""),  
        Map.entry(manager.getColumns().get(5).getName(),todayLocalDate ),
                                                                    Map.entry(manager.getColumns().get(6).getName(),"0013"),
                                                                    Map.entry(manager.getColumns().get(8).getName(),"788"),
                                                                    Map.entry(manager.getColumns().get(9).getName(),"00")                          
                                                                   ) ;
        manager.setRequiredDetailfieldValuesMap(requiredDetailfieldValues)  ;                                                                                                                              

        records=manager.readRecords(file.getPath());  
       
        for (int i = 1; i < records.size(); i++) {

            ViremEntity virem=new ViremEntity();
            OrderedIndexedClass orderedIndexedClass=new OrderedIndexedClass(records.get(i) );
            
            virem = mappingService.mapFVEntity(orderedIndexedClass, virem,
                    MappingSituation.SITUATION_FILE_2_VIREM);
            completeReceivedViremPopulation(virem);
            // Adding non mapped fields, Code du centre régional ou de l’agence du remettant
            virems.add(virem);
            
        }
    }
       
        return virems;
        //if (!records.isEmpty())
        // manager.readRecords(".ENV").forEach(r->manager.printRecord(r));

    }

    void processVirems2filerecord(List<ViremEntity> virems,String type) throws Exception {

        FixedLengthFileManager manager = new FixedLengthFileManager("config.properties", "structure.txt");
        List<Map<String, Object>> records = new ArrayList<>();
        InsFinEntity instExploitant = insFinRepository.findFirstByInsFinBoolMillimePayTrue();


        for (int i = 0; i < virems.size(); i++) {
            OrderedIndexedClass orderedIndexedClass = new OrderedIndexedClass();

            orderedIndexedClass = mappingService.mapVFEntity(virems.get(i), orderedIndexedClass,
                    MappingSituation.SITUATION_VIREM_2_FILE);
            // Adding non mapped fields, Code du centre régional ou de l’agence du remettant
            // = 000
            // Code du centre régional ou de l’agence du destinataire = 000 //05 et 16

            RIB doRib = new RIB(virems.get(i).getViremDoRib());
            RIB benRib = new RIB(virems.get(i).getViremBenRib());
           
    if (!instExploitant.getInsFinCode().equals( String.format("%1$3s", benRib.getBankCode()).replace(' ', '0')) )
           //(!doRib.getBankCode().equals(benRib.getBankCode()))
        records.add(orderedIndexedClass.getFields());
    else if (type.equals("RJT") ){
        records.add(orderedIndexedClass.getFields());
    }
            
        }
        
        if (!records.isEmpty()){
        String fileName = FileNameGenerator.generateFileName(
                "55", // Institution code
                "001", // Agency code
                "10", // Fixed value for this context
                // "", // Record type (XX will be determined by the extension)
                // "0001", // Batch number
                Tools.DateTimeUtil.getCurrentDateInJJMMAAAA(), // Presentation date in JJMMAAAA
                Tools.DateTimeUtil.getCurrentTimeInHHMNSS(), // Time in HHMNSS
                "788", // Currency code
                "."+type // File extension
        );
            if (type.equals("RJT")){
                manager.getAltHeaderMap().put(8,"12");
                manager.getAltMap().put(8,"22");
            }else if (type.equals("ENV")){
                manager.getAltHeaderMap().put(8,"11");
                manager.getAltMap().put(8,"21");
            }
       
       
            manager.writeRecords("sibtel/"+type+"/"+fileName, records, FileNameGenerator.getNoLot());
        }
        // manager.readRecords(".ENV").forEach(r->manager.printRecord(r));

    }

    void processVirem2Trans(ViremEntity virem) throws Exception {

        LocalDateTime localDateTimeNow = LocalDateTime.now(ZoneId.of(Constantes.DEFAULT_TZ));
        InsFinEntity instExploitant = insFinRepository.findFirstByInsFinBoolMillimePayTrue();


        SwitchEntity switchEntity = switchRepository
                .findFirstBySwitchPaiCode(Constantes.Transaction.MillimeParams.CODE_SWITCH_SIBTEL);
        DeviseEntity deviseTND = deviseRepository.findByDeviseCodeAlphaAndDeviseLangue("TND", "fr");// findFirstByDeviseCodeAlpha("TND");
        TypeOpEntity operationEntity = operationRepo
                .findFirstByOperationCode(Constantes.Transaction.MIM_TYPE_CODE.VIREM);
        Transaction2Model transaction2 = new Transaction2Model();

        RIB doRib = new RIB(virem.getViremDoRib());
        RIB benRib = new RIB(virem.getViremBenRib());

        InsFinEntity insFinDo = insFinRepository
                .findFirstByInsFinCode(String.format("%1$3s", doRib.getBankCode()).replace(' ', '0'));
        InsFinEntity insFinBen = insFinRepository
                .findFirstByInsFinCode(String.format("%1$3s", benRib.getBankCode()).replace(' ', '0'));

        CompteEntity compteDo = compteRepo.findFirstByCompteRib(virem.getViremDoRib());

        CompteEntity compteBen = null;
        if (insFinBen.getInsFinCode().equals(instExploitant.getInsFinCode()) || insFinDo.getInsFinCode().equals(insFinBen.getInsFinCode())) {
            compteBen = compteRepo.findFirstByCompteRib(virem.getViremBenRib());
            WalletEntity wallet= walletRepository.findFirstByCompte(compteBen);
            transaction2.setTelBeneficiaire(wallet.getWalletNoTelGestion());
        }

        WalletEntity walletDo = compteDo!=null? walletRepository.findFirstByCompte(compteDo):null;
        // CompteExtended compteExDo =
        // compteService.findFirstByNumTelGestion(walletDo.getWalletNoTelGestion());

        StatutTransEntity statutTransEntity = statutTransRepository
                .findFirstByStatutTransCode(
                        Constantes.Transaction.CodeStatut.Operation_terminee);
        TransactionEntity trans = TransactionEntity.builder().transRef(RefCalculator.generateRef()).build();

        trans = mappingService.mapVTEntity(virem, trans, MappingSituation.SITUATION_ONE);
        trans.setTransDate(virem.getViremCreationDate().atStartOfDay());

        transaction2.setCanal(virem.getViremCanal());
        transaction2.setTelDonneur(walletDo !=null?walletDo.getWalletNoTelGestion():null);
        transaction2.setMontant(virem.getViremMontant().floatValue());
        transaction2.setInstitutionEmetteur(insFinDo.getInsFinCode());
        transaction2.setInstitutionBenificiaire(insFinBen.getInsFinCode());
        transaction2.setCodeOperation(Constantes.Transaction.MIM_TYPE_CODE.VIREM);

        Transaction2Model transaction = transactionService.getCommissions(transaction2);

        transaction = executeViremOnCompteDo(compteDo, compteBen, transaction);

        // MaptoTransactionCommon maptoTransactionCommon=new MaptoTransactionCommon();
        maptoTransactionCommon.initOperateur();
        RoleEntity operateur = maptoTransactionCommon.operateur;

        boolean haveTheRequiredRoleV1 = false, caissier = false, client = false, backOffice = false,
                guichetier = false, haveTheRequiredRoleV2 = false;

        if (operateur != null) {
            caissier = operateur.isRoleBoolCaissier();
            guichetier = operateur.isRoleBoolGuichetier();
            client = operateur.isRoleBoolClient();
            backOffice = operateur.isRoleBoolBackOffice();
            haveTheRequiredRoleV1 = checkBooleanWithString(client, backOffice, guichetier,
                    caissier, operationEntity.getTypeOpRoleV1());
        }
        maptoTransactionCommon.fillTransaction(trans,
                transaction,
                deviseTND,
                null, // compteDonneur,
                true, false,
                insFinDo, // insFinReceiver, // institution donneur
                insFinBen, // insFinProvider, // institution beneficiaire
                null, // statutTransEntity,
                operationEntity,
                null, // unitegEntity,
                null, // agent,
                true, // haveTheRequiredRoleV1,
                caissier, client, backOffice,
                guichetier, haveTheRequiredRoleV2,
                maptoTransactionCommon.matriculeOperateur,
                operateur);
        TransactionEntity savedTrans = transactionRepository.save(trans);
        savedTrans.setStatutTransCode(statutTransEntity.getStatutTransCode());

        savedTrans.setInsFinProvider(insFinDo);
        savedTrans.setInsFinReceiver(insFinBen);
        savedTrans.setDevise(deviseTND);

        savedTrans.setStatutTrans(statutTransEntity);
        savedTrans.setTypeOperation(operationEntity);
        savedTrans.setTypeOpCode(operationEntity.getOperationCode());
        savedTrans.setTransDoClientTelMobileno(walletDo!=null?walletDo.getWalletNoTelGestion():null);
        savedTrans.setTransDoClientWalletNo(walletDo!=null?walletDo.getWalletNo():null);

        BigDecimal bigDeCommHT = BigDecimal.valueOf(transaction.getCommHT());
        BigDecimal bigDeTva = BigDecimal.valueOf(transaction.getTva());
        BigDecimal bigTransCommSwitchPai = BigDecimal.valueOf(transaction.getTransCommSwitchPai());

        BigDecimal bigCommTTC = bigDeCommHT.add(bigDeTva);
        savedTrans.setTransDoClientSoldeAvant(BigDecimal.valueOf(transaction.getSoldeAvant()));
        savedTrans.setTransDoClientSoldeApres(BigDecimal.valueOf(transaction.getSoldeApres()));
        savedTrans.setTransBenClientSoldeAvant(BigDecimal.valueOf(transaction.getSoldeBeneficiaireAvant()));
        savedTrans.setTransBenClientSoldeApres(BigDecimal.valueOf(transaction.getSoldeBeneficiaireApres()));
        savedTrans.setTransMontNominal(BigDecimal.valueOf(transaction.getMontant()));

        savedTrans.setTransCommHt(bigDeCommHT);
        savedTrans.setTransCommTva(bigDeTva);
        savedTrans.setTransCommSwitchPai(bigTransCommSwitchPai);

        savedTrans.setTransCommTtc(bigCommTTC);
        savedTrans.setTypeOpBoolQuiPaieCom("CLDO");
        savedTrans.setSwitchPai(switchEntity);
        savedTrans.setTransTypeOpLibLong(virem.getViremLibelle());
        savedTrans.setTransComptableDate(localDateTimeNow.toLocalDate());
        savedTrans.setTransValeurDate(localDateTimeNow.toLocalDate());

        ////////// end TRANS

        transactionRepository.save(trans);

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

    @Override
    public ViremEntity update(Long id, ViremEntity e) throws Exception {
        if (!viremRepository.findById(id).isPresent()) {

            throw new MimException("CRUD",
                    ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE,
                    entityName,
                    id.toString());
        }

        // if
        // ((!viremRepository.findById(id).get().getViremCode().equals(e.getViremCode()))
        // &&
        // !viremRepository.findByViremCode(e.getViremCode()).isEmpty() )

        // throw new MimException("CRUD",
        // ExceptionConstantes.CRUD.ENTITE_DUPLIQUEE,entityName,e.getViremCode() );

        e.setViremId(id);
        return viremRepository.save(e);
    }

    @Override
    public boolean delete(Long id) throws Exception {
        try {
        if (!viremRepository.findById(id).isPresent())

            throw new MimException("CRUD",
                    ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE, entityName,
                    id.toString());

        viremRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public boolean deleteIDS(Long[] ids) throws Exception {

        viremRepository.deleteViremByIds(Arrays.asList(ids));
        return true;
    }

    @Override
    public ViremEntity getOne(Long id) throws Exception {
        if (!viremRepository.findById(id).isPresent())
            throw new MimException("CRUD",
                    ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE,
                    entityName,
                    id.toString());
        return viremRepository.findById(id).get();
    }

    @Override
    public List<ViremEntity> getAll() {

        List<ViremEntity> listVirem = new ArrayList<ViremEntity>();
        viremRepository.findAll().forEach(listVirem::add);
        return listVirem;
    }

    @Override
    public Page<ViremEntity> getAll(Pageable pageable) {
        Page<ViremEntity> profPage = viremRepository.findAll(pageable);
        return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
    }

    @Transactional
    public List<ViremEntity> generateViremEntities(ViremPermModel viremPermModel) throws Exception {
        List<ViremEntity> generatedEntities = new ArrayList<>();

        // LocalDate startDate = LocalDateTime.parse(viremPermModel.getViremPermDateDeb()).toLocalDate();
        // LocalDate endDate = LocalDateTime.parse(viremPermModel.getViremPermDateFin()).toLocalDate();
        
        LocalDate startDate = Tools.DateTimeUtil.zonedFormatted2LocalDate(viremPermModel.getViremPermDateDeb());
        LocalDate endDate = Tools.DateTimeUtil.zonedFormatted2LocalDate(viremPermModel.getViremPermDateFin());

        viremPermModel.setViremPermDateDeb(startDate.atStartOfDay().toString());
        viremPermModel.setViremPermDateFin(endDate.atStartOfDay().toString());

        
        LocalDate todayLocalDate = LocalDate.now(ZoneId.of(Constantes.DEFAULT_TZ));

        String periodicity = viremPermModel.getViremPermPeriodicite();
        String nextViremPermNo = getNextAlphaNumericNumber();
        viremPermModel.setViremPermNo(nextViremPermNo);
        ViremPermEntity viremPermEntity = ViremPermMapper.toEntity(viremPermModel);

        viremPermEntity.setViremPermCreationDate(todayLocalDate);

        viremPermEntity = viremPermRepository.save(viremPermEntity);

        // Iterate over the period based on periodicity
        LocalDate currentDate = startDate;
        while (!currentDate.isAfter(endDate)) {
            // Generate a new ViremEntity for the current date
            ViremEntity viremEntity = createViremEntityFromModel(viremPermModel, currentDate);
            generatedEntities.add(viremEntity);

            viremEntity.setViremPerm(viremPermEntity);

            // Move to the next interval based on periodicity
            if ("JJ".equalsIgnoreCase(periodicity)) {
                currentDate = currentDate.plus(1, ChronoUnit.DAYS);
            } else if ("MM".equalsIgnoreCase(periodicity)) {
                currentDate = currentDate.plus(1, ChronoUnit.MONTHS);
            } else {
                throw new IllegalArgumentException("Unknown periodicity: " + periodicity);
            }
        }

        // Save all generated entities to the database
        return viremRepository.saveAll(generatedEntities);
    }

    public String getNextAlphaNumericNumber() {
        List<String> sortedNumbers = viremPermRepository.findSortedAlphaNumericNumbers();
        if (sortedNumbers.isEmpty()) {
            return "P000001"; // Starting value if no records exist
        }

        String maxAlphaNumeric = sortedNumbers.get(0);
        // Add custom logic here to increment the alphanumeric value
        return incrementAlphaNumeric(maxAlphaNumeric);
    }

    public String incrementAlphaNumeric(String current) {
        // Extract numeric part from the alphanumeric string
        String numericPart = current.replaceAll("[^0-9]", "");
        int number = Integer.parseInt(numericPart);

        // Increment the number
        number++;

        // Rebuild the alphanumeric string with zero-padding if needed
        String incrementedNumber = String.format("P%06d", number); // Adjust padding as needed
        return incrementedNumber;
    }

    private ViremEntity createViremEntityFromModel(ViremPermModel viremPermModel, LocalDate date) throws Exception {
        // Get the current timestamp for creation date
        LocalDate localDate = LocalDate.now(ZoneId.of(Constantes.DEFAULT_TZ));

        // Get necessary RIB information
        RIB doRib = new RIB(viremPermModel.getViremPermDoRib());
        RIB benRib = new RIB(viremPermModel.getViremPermBenRib());

        walletService.findFirstByNumTelGestion(entityName);
        TypeOpEntity operationEntity = operationRepo
                .findFirstByOperationCode(Constantes.Transaction.MIM_TYPE_CODE.VIREM);
        DeviseEntity deviseTND = deviseRepository.findByDeviseCodeAlphaAndDeviseLangue("TND", "fr");
        Optional<StatutViremEntity> opStatutTransEntity = statutViremRepository
                .findFirstByStatutViremCode(Constantes.MILLIMES_CODE_STATUT_VIREM_ATTENTE);

        StatutViremEntity statutVirem = opStatutTransEntity
                .orElseThrow(() -> new MimException("CRUD",ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE));

        // Generate transfer number
        String viremCreationNo = TransferNumberGenerator.generateTransferNumber();

        // Create the ViremEntity
        ViremEntity virem = ViremEntity.builder()
                // .viremSens()
                .viremCreationNo(viremCreationNo)
                .viremNo(viremCreationNo)
                .viremPermNo(viremPermModel.getViremPermNo())

                .switchPaiCode(Constantes.Transaction.MillimeParams.CODE_SWITCH_SIBTEL)
                .typeOpCode(Constantes.Transaction.MIM_TYPE_CODE.VIREM)
                .typeOpSwitchPaiCode(operationEntity.getTypeOpSwitchCode())
                .viremCreationDate(localDate)
                .viremEcheance(date)
                .insFinDoCodeNum(doRib.getBankCode())
                .viremDoRib(viremPermModel.getViremPermDoRib())
                .viremDoNom(viremPermModel.getViremPermDoNom())

                .insFinBenCodeNum(benRib.getBankCode())
                .viremBenRib(viremPermModel.getViremPermBenRib())
                .viremBenNom(viremPermModel.getViremPermBenNom())
                .viremMontant(BigDecimal.valueOf(viremPermModel.getViremPermMont()))
                .deviseCodeNum(deviseTND.getDeviseCodeNum())
                .viremLibelle("virem du " + date.toString())
                .viremCanal(viremPermModel.getViremPermCanal())
                .statutVirem(statutVirem)
                .statutViremCode(Constantes.MILLIMES_CODE_STATUT_VIREM_ATTENTE)
                .build();

        return virem;
    }

}