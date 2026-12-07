package com.proxy.pay.helpers.mapper;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.proxy.pay.config.Constantes;
import com.proxy.pay.config.ExceptionConstantes;
import com.proxy.pay.entities.AgentEntity;
import com.proxy.pay.entities.CompteEntity;
import com.proxy.pay.entities.DeviseEntity;
import com.proxy.pay.entities.InsFinEntity;
import com.proxy.pay.entities.PieceIdentiteEntity;
import com.proxy.pay.entities.RoleEntity;
import com.proxy.pay.entities.StatutTransEntity;
import com.proxy.pay.entities.TransactionEntity;
import com.proxy.pay.entities.TypeOpEntity;
import com.proxy.pay.entities.UniteGestionEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.helpers.KeycloakHelper;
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
import com.proxy.pay.repositories.PPRepository;
import com.proxy.pay.repositories.PalierRepository;
import com.proxy.pay.repositories.PieceIdentiteRepository;
import com.proxy.pay.repositories.RoleRepository;
import com.proxy.pay.repositories.StatutTransRepository;
import com.proxy.pay.repositories.TransactionRepository;
import com.proxy.pay.repositories.UniteGestionRepository;
import com.proxy.pay.services.CompteService;
import com.proxy.pay.services.DocINYService;
import com.proxy.pay.services.MBPaymentService;
import com.proxy.pay.services.MessageErreurService;
import com.proxy.pay.services.OtpService;
import com.proxy.pay.services.TransactionService;
import com.proxy.pay.services.WalletService;

@Component
public class MaptoTransactionCommon {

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
    DelegationOperationRepository delegOpRepo;
    @PersistenceContext
    private EntityManager entityManager;

     DeviseEntity devise;
     InsFinEntity insFinProvider;
     InsFinEntity insFinReceiver;
     CompteEntity compteDonneur;
     StatutTransEntity statutTransEntity;
     TypeOpEntity operationEntity;
     UniteGestionEntity unitegEntity;
     AgentEntity agent;
    public  RoleEntity operateur;

    public  void init(TransactionEntity savedTransaction) {
        if (devise == null)
            devise = deviseRepository.findFirstByDeviseBoolPaiTrue();

    }

    public  TransactionEntity fillTransaction(TransactionEntity savedTransaction,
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
            boolean guichetier, boolean haveTheRequiredRoleV2, 
            String matricule,
            RoleEntity operateur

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

                    savedTransaction.setTransGuichetierMatricule(matricule);
                    savedTransaction.setTransCaissierMatricule((agent == null) ? matricule : null);
                    savedTransaction.setTransCaisseNo(
                            operateur.getCaisse() != null ? operateur.getCaisse().getCaisseCode() : null);

                    savedTransaction.setStatutTransCode(statutTransEntity.getStatutTransCode());

                } else {

                    statutTransEntity = statutTransRepository
                            .findFirstByStatutTransCode(
                                    Constantes.Transaction.CodeStatut.Deuxieme_validation_necessaire);
                    savedTransaction.setTransGuichetierMatricule(matricule);
                    savedTransaction.setStatutTransCode(statutTransEntity.getStatutTransCode());

                }
            } // else de operationEntity.isTypeOpBoolDoubleValidation()
            else {

                statutTransEntity = statutTransRepository
                        .findFirstByStatutTransCode(
                                Constantes.Transaction.CodeStatut.Operation_terminee);

                // savedTransaction
                //         // .setTransDate2V(LocalDateTime.now(ZoneId.of(Constantes.DEFAULT_TZ)));
                //         .setTransDate2V(localDateTimeNow);

                savedTransaction.setTransGuichetierMatricule(matricule);
                savedTransaction.setTransCaissierMatricule((agent == null) ? matricule : null);
                savedTransaction.setTransCaisseNo(
                        (operateur != null && operateur.getCaisse() != null) ? operateur.getCaisse().getCaisseCode()
                                : null);

                savedTransaction.setStatutTransCode(statutTransEntity.getStatutTransCode());

            }
            // } //else de if (haveTheRequiredRoleV1) {
           // savedTransaction.setTransProviderChannel(transaction.getCanal());
            savedTransaction.setTransDoClientTelMobileno(bDoPass ? null : transaction.getTelDonneur());

        } else
            throw new MimException("CONF", ExceptionConstantes.CONF.OPERATEUR_NON_AUTORISE );


        // uniteGestionRepository
        // .findFirstByUniteGestionCode(Constantes.Transaction.MillimeParams.CODE_UNITE_GESTION);

        if (compteDonneur != null)
            devise = deviseRepository
                    .findFirstByDeviseCodeAlpha(compteDonneur.getDevise().getDeviseCodeAlpha());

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

        savedTransaction.setTransProviderPaymentReference(transaction.getPaymentReference());
        savedTransaction.setTransReceiverPaymentReference(transaction.getReceiverReference());
        //savedTransaction.setTransRprBeneficiaire(transaction.getRprBeneficiaire());
        //savedTransaction.setTransRprDonneur(transaction.getRprDonneur());
        //savedTransaction.setTransTypeOpLibLong(transaction.getTransInfoLibre());

        return savedTransaction;
    }

    public  boolean checkBooleanWithString(boolean isClient, boolean isBackoffice, boolean isGuichetier,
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

    public  String matriculeOperateur;
    public  void initOperateur() throws MimException
    {

        boolean bClientMobile = false;
        Map<String, List<String>> attributes = KeycloakHelper.getUserAttributes();
        //RoleEntity operateur = null; // can be caissier or guichetier //or have Both roles

        if (attributes == null)
            bClientMobile = true;

        if (attributes != null && attributes.size() == 0)
            throw new MimException("CONF",6);


        String matricule = null;
        if (!bClientMobile){
            matricule = attributes.get("matricule") != null ? attributes.get("matricule").get(0) : null;
            matriculeOperateur=matricule;

        }

        if (!bClientMobile && matricule == null)
            throw new MimException("CONF",6);

        else if (matricule!=null)
            operateur = roleRepository.findFirstByRoleMatricule(matricule);

        if (!bClientMobile) {
            unitegEntity = operateur.getUniteGestion();

            agent = operateur.getAgentPai();

        }

    }
}
