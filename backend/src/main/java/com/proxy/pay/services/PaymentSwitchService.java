package com.proxy.pay.services;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Arrays;

import org.springframework.http.*;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import com.proxy.pay.config.Constantes;
import com.proxy.pay.config.ExceptionConstantes;
import com.proxy.pay.entities.WalletEntity;
import com.proxy.pay.entities.composed.InstitutionContext;
import com.proxy.pay.entities.composed.UserContext;
import com.proxy.pay.entities.composed.WalletContext;
import com.proxy.pay.exception.EncryptionException;
import com.proxy.pay.exception.MimException;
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
import com.proxy.pay.models.GenericMPaymentResponseModel;
import com.proxy.pay.models.Transaction2Model;
import com.proxy.pay.refacor.ApplicationCurrencyProvider;
import com.proxy.pay.repositories.DeviseRepository;
import com.proxy.pay.repositories.PieceIdentiteRepository;
import com.proxy.pay.repositories.StatutTransRepository;
import com.proxy.pay.repositories.TransactionRepository;
import com.proxy.pay.repositories.enc.EncryptionService;
import com.proxy.pay.services.WalletService;
import com.proxy.pay.services.resolvers.InstitutionResolverService;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentSwitchService {

    private final MBPaymentService mbPaymentService;
    private final TransactionRepository transactionRepository;
    private final EncryptionService encryptionService;
    private final TransactionService transactionService;
    private final OtpService otpService;
    private final CaisseService caisseService;
    private final CompteService compteService;
    private final ApplicationCurrencyProvider currencyProvider;

    private final PieceIdentiteRepository pieceIdentiteRepository;
    private final StatutTransRepository statutTransRepository;
    private final DeviseRepository deviseRepository;

    private final InstitutionResolverService institutionResolverService;
    private final ClearingCompteService clearingCompteService;

    // cashout 11-13 12-14
    public ResponseEntity<Object> handleTransaction(Transaction2Model transaction,
            // TransactionEntity builtEntity,
            UserContext userContext,
            WalletContext walletContext,
            InstitutionContext institutionContext,
            TypeOpEntity operationEntity) throws Exception {

        // if (builtEntity.getStatutTransCode()!=null &&
        // builtEntity.getStatutTransCode().equals(Constantes.Transaction.CodeStatut.Operation_terminee))
        // {
        // TransactionEntity saved = transactionRepository.save(builtEntity);
        // transaction.setTransId(saved.getTransId());
        // transaction.setTransDoClientLettrageInfo(saved.getTransDoClientLettrageInfo());
        // transactionService.notifierUtilisateur(transaction);
        // return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
        // }

        return handleDelegated(transaction, userContext, walletContext, institutionContext, operationEntity);
    }

    private ResponseEntity<Object> handleDelegated(Transaction2Model tx,
            UserContext ctx,
            WalletContext walletCtx,
            InstitutionContext instCtx,
            TypeOpEntity operation) throws Exception {

        GenericMPaymentResponseModel response;
        RoleEntity operateur = ctx.getOperateur();
        WalletEntity walletDonneur = walletCtx.getWalletDonneur();
        CompteEntity compteDonneur = walletCtx.getCompteDonneur();
        WalletEntity walletAgent = ctx.getWalletAgent();
        AgentEntity agent = ctx.getAgent();

        switch (tx.getCodeOperation()) {
            case "CASHOUT":
                response = mbPaymentService.executeTrxWithOTP(tx, operateur, ctx.isClientMobile());

                if ("00".equals(response.getResultCode())) {
                    if (agent == null && operateur.getCaisse() != null) {
                        tx.setTransCaisseSoldeAvant(operateur.getCaisse().getCaisseSolde().floatValue());
                        caisseService.ajouterValeurACaisseSolde(operateur, BigDecimal.valueOf(-tx.getMontant()));
                        tx.setTransCaisseSoldeApres(operateur.getCaisse().getCaisseSolde().floatValue());

                    } else if (walletAgent != null) {
                        tx.setTelBeneficiaire(walletAgent.getWalletNoTelGestion());
                        tx.setSoldeBeneficiaireAvant(
                                compteService.getSoldeByIndicateur(walletAgent.getCompte()).floatValue());

                        compteService.ajouterValeurAIndicateur(walletAgent.getCompte(),
                                Constantes.MILLIMES_INDICATEUR_SOLDE_CODE,
                                BigDecimal.valueOf(tx.getMontant()));

                        tx.setSoldeBeneficiaireApres(
                                compteService.getSoldeByIndicateur(walletAgent.getCompte()).floatValue());
                    } else {
                        throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.AGENT_NON_TROUVE);
                    }
                    tx.setTransClearingInCompte(Constantes.ClearingComptes.SMT_CASHOUT_IN);
                    tx.setTransClearingInSoldeAvant(clearingCompteService
                            .getClearingCompteSolde(Constantes.ClearingComptes.SMT_CASHOUT_IN, "IN", true));
                    clearingCompteService.updateClearingCompte(Constantes.ClearingComptes.SMT_CASHOUT_IN, "IN",
                            BigDecimal.valueOf(tx.getMontant()
                            // +tx.getTransCommNet()
                            ),
                            true);
                    tx.setTransClearingInSoldeApres(clearingCompteService
                            .getClearingCompteSolde(Constantes.ClearingComptes.SMT_CASHOUT_IN, "IN", true));

                }
                break;

            case "TRANFOND":
                response = mbPaymentService.transferer(tx, compteDonneur, walletDonneur, operateur,
                        ctx.isClientMobile());
                break;

            case "PAIEMENT":
                response = mbPaymentService.payerFacture(tx, compteDonneur, walletDonneur, operateur,
                        ctx.isClientMobile());
                break;

            case "PAIECOMM":
                response = mbPaymentService.payerCommercant(tx, compteDonneur, walletDonneur, operateur,
                        ctx.isClientMobile());
                break;

            default:
                throw new MimException("SWITCH", "Operation non supportée: " + tx.getCodeOperation());
        }

        if (response == null) {
            throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.REPONSE_SWITCH_ERR);
        }

        if (!"00".equals(response.getResultCode())) {
            throw new MimException("SWITCH", response.getDescription());
        }

        // Load and enrich saved transaction
        String refEncrypted = encryptionService.encrypt(tx.getTransReference(), 60);
        TransactionEntity persisted = transactionRepository.findFirstByTransRef(refEncrypted);
        if (persisted == null) {
            throw new MimException("BUSINESS", 4, response.getDescription(), tx.getTransReference());
        }

        if (tx.getTransOTP() != null && instCtx.getInsFinReceiver() == null) {
            InsFinEntity ins = otpService.getInstFinFromOTP(tx.getTransOTP());
            instCtx.setInsFinReceiver(ins);
            tx.setInstitutionBenificiaire(ins != null ? ins.getInsFinCode() : null);
        }

        // Set references
        tx.setPaymentReference(response.getReceiverReference());
        // tx.setReceiverReference(tx.getTransReference());
        tx.setStatusCode(persisted.getStatutTransCode());
        tx.setTransId(persisted.getTransId());
        tx.setTransDoClientLettrageInfo(persisted.getTransDoClientLettrageInfo());

        // Update commission payer
        if (instCtx.getInsFinReceiver() != null) {
            tx.setTypeOpBoolQuiPaieCom("InsFin-" + instCtx.getInsFinReceiver().getInsFinCode());
        }

        // Enrich the transaction using fillTransaction()
        fillTransaction(
                persisted, tx,
                null, // devise: resolved inside if needed
                walletCtx.getCompteDonneur(),
                walletCtx.isBBenClient(), walletCtx.isBDoPass(),
                instCtx.getInsFinReceiver(),
                instCtx.getInsFinProvider(),
                null, // StatutTransEntity — will be resolved in fillTransaction
                operation,
                ctx.getOperateur() != null ? ctx.getOperateur().getUniteGestion() : null,
                ctx.getAgent(),
                ctx.getWalletAgent(),
                ctx.getOperateur() == null || ctx.getOperateur().hasRole(operation.getTypeOpRoleV1()),  ////  (ctx.getOperateur() != null && ...) changed to (  ctx.getOperateur() == null ||) to take in account mobile clients
                ctx.getOperateur() == null || ctx.getOperateur().isRoleBoolCaissier(),                  ////   !!!!find better solution
                ctx.getOperateur() == null || ctx.getOperateur().isRoleBoolClient(),
                ctx.getOperateur() == null || ctx.getOperateur().isRoleBoolBackOffice(),
                ctx.getOperateur() == null ||  ctx.getOperateur().isRoleBoolGuichetier(),
                ctx.getOperateur() == null || ctx.getOperateur().hasRole(operation.getTypeOpRoleV2()),
                ctx.getMatricule(),
                ctx.getOperateur());

        transactionService.notifierUtilisateur(tx);
        return ResponseEntity.status(HttpStatus.CREATED).body(tx);
    }

    public TransactionEntity fillTransaction(TransactionEntity entity,
            Transaction2Model tx,
            DeviseEntity devise,
            CompteEntity compteDonneur,
            boolean bBenPass, boolean bDoPass,
            InsFinEntity insFinProvider,
            InsFinEntity insFinReceiver,
            StatutTransEntity statut,
            TypeOpEntity operation,
            UniteGestionEntity ug,
            AgentEntity agent,
            WalletEntity walletAgent,
            boolean v1OK, boolean isCaissier, boolean isClient,
            boolean isBO, boolean isGuichetier, boolean v2OK,
            String matricule, RoleEntity operateur) throws Exception {

        if (!v1OK)
            throw new MimException("CONF", ExceptionConstantes.CONF.OPERATEUR_NON_AUTORISE);

        LocalDateTime now = LocalDateTime.now(ZoneId.of(Constantes.DEFAULT_TZ));

        boolean hasDoubleValidation = operation.getTypeOpRoleV2() != null;

        // 🔵 Determine status
        if (!hasDoubleValidation || v2OK) {
            statut = statutTransRepository
                    .findFirstByStatutTransCode(Constantes.Transaction.CodeStatut.Operation_terminee);
            tx.setStatusCode(statut.getStatutTransCode());
            entity.setTransDate2V(now);
            entity.setTransCaissierMatricule(agent == null ? matricule : null);
        } else {
            statut = statutTransRepository
                    .findFirstByStatutTransCode(Constantes.Transaction.CodeStatut.Deuxieme_validation_necessaire);
            tx.setStatusCode(statut.getStatutTransCode());
        }

        entity.setStatutTrans(statut);
        entity.setStatutTransCode(statut.getStatutTransCode());
        entity.setTransGuichetierMatricule(matricule);
        entity.setTransCaisseNo((operateur != null && operateur.getCaisse() != null)
                ? operateur.getCaisse().getCaisseCode()
                : null);

        entity.setTransProviderChannel(tx.getCanal());
        log.info("bDoPass before is: "+bDoPass );

        String[] stringArray = {"PAIEMENT", "TRANFOND"};

        boolean found = Arrays.stream(stringArray).anyMatch(tx.getCodeOperation()::equals);
        if (found){
                        entity.setTransDoClientTelMobileno(tx.getTelDonneur());
        }else
            entity.setTransDoClientTelMobileno(bDoPass ? null : tx.getTelDonneur());
        log.info("bDoPass after is: "+bDoPass );

        // 🔵 Handle caisse or agent wallet for cashout
        if (isCaissier) {
            if (agent == null) {
                entity.setTransCaisseSoldeAvant(BigDecimal.valueOf(tx.getTransCaisseSoldeAvant()));
                entity.setTransCaisseSoldeApres(BigDecimal.valueOf(tx.getTransCaisseSoldeApres()));

            } else if ("CASHOUT".equals(tx.getCodeOperation())) {
                // case 12 / 14
                entity.setTransBenClientTelMobileNo(tx.getTelBeneficiaire());
                entity.setTransBenClientSoldeAvant(BigDecimal.valueOf(tx.getSoldeBeneficiaireAvant()));
                entity.setTransBenClientSoldeApres(BigDecimal.valueOf(tx.getSoldeBeneficiaireApres()));
                entity.setTransBenClientWalletNo(walletAgent.getWalletNo());
                entity.setTransBenClientRib(walletAgent.getCompte().getCompteRib());

                entity.setWalletBenClient(walletAgent);
                entity.setCompteBenClient(walletAgent.getCompte());

                // Mirror benPass → doPass
                entity.setTransDoPassPieceIdentNo(entity.getTransBenPassPieceIdentNo());
                entity.setTransDoPassNom(entity.getTransBenPassNom());
                entity.setTransDoPassPrenom(entity.getTransBenPassPrenom());
                entity.setTransBenPassTelMobileNo(tx.getTransDoPassTelMobileNo());
                tx.setTransDoPassTypeIdent(tx.getTransBenPassTypeIdent());

            }
            entity.setTransClearingInCompte(tx.getTransClearingInCompte());
            entity.setTransClearingInSoldeAvant(tx.getTransClearingInSoldeAvant());
            entity.setTransClearingInSoldeApres(tx.getTransClearingInSoldeApres());

        }
        entity.setTransSwitchPaiRetourCode(Constantes.Transaction.CodeRetourSwitch.OPERATION_REUSSIE);

        // 🔵 Devise
        devise = currencyProvider.loadDevise(); // deviseRepository.findByDeviseCodeAlphaAndDeviseLangue("TND", "fr");
        entity.setDeviseCodeNum(devise.getDeviseCodeNum());
        entity.setDeviseCodeAlpha(devise.getDeviseCodeAlpha());

        // 🔵 Pièces d'identité
        PieceIdentiteEntity pieceDo = bDoPass
                ? pieceIdentiteRepository.findFirstByPieceIdentiteCode(tx.getTransDoPassTypeIdent())
                : null;
        // PieceIdentiteEntity pieceBen = bBenPass
        // ?
        // pieceIdentiteRepository.findFirstByPieceIdentiteCode(tx.getTransBenPassTypeIdent())
        // : null;
        PieceIdentiteEntity pieceBen = pieceIdentiteRepository
                .findFirstByPieceIdentiteCode(tx.getTransBenPassTypeIdent());

        entity.setTypePieceIdentDoPass(pieceDo);

        entity.setTypePieceIdentDoPassCode(pieceDo != null ? pieceDo.getPieceIdentiteCode() : null);

        entity.setTypePieceIdentBenPass(pieceBen);
        entity.setTypePieceIdentBenPassCode(pieceBen != null ? pieceBen.getPieceIdentiteCode() : null);

        // 🔵 Institutions
        entity.setInsFinProvider(insFinProvider);
        entity.setInsFinProviderCodeNum(insFinProvider != null ? insFinProvider.getInsFinCode() : null);
        entity.setInsFinProviderCodeAlpha(insFinProvider != null ? insFinProvider.getInsFinCodeAlpha() : null);

        entity.setInsFinReceiver(insFinReceiver);
        entity.setInsFinReceiverCodeNum(insFinReceiver != null ? insFinReceiver.getInsFinCode() : null);
        entity.setInsFinReceiverCodeAlpha(insFinReceiver != null ? insFinReceiver.getInsFinCodeAlpha() : null);

        // 🔵 Operation / type
        entity.setTypeOperation(operation);
        entity.setTypeOpCode(operation.getOperationCode());
        entity.setTransTypeOpLibCourt(operation.getTypeOpLibCourt());
        entity.setTransTypeOpLibLong(tx.getTransInfoLibre());
        entity.setTypeOpBoolQuiPaieCom(tx.getTypeOpBoolQuiPaieCom());

        // 🔵 UG / Agent
        entity.setUniteGestionProvider(ug);
        entity.setUniteGestionProviderCode(ug != null ? ug.getUniteGestionCode() : null);

        entity.setAgentPaiProvider(agent);
        entity.setAgentPaiProviderInsFinCode(agent != null ? agent.getAgentPaiCodeEtabPai() : null);
        entity.setAgentPaiProviderRegulateurCode(agent != null ? agent.getAgentPaiCodeRegulateur() : null);

        // 🔵 References
        entity.setTransProviderPaymentReference(tx.getPaymentReference());
        entity.setTransReceiverPaymentReference(tx.getReceiverReference());

        return entity;
    }

}
