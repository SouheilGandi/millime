package com.proxy.pay.refacor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;

import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import com.proxy.pay.config.Constantes;
import com.proxy.pay.entities.AgentEntity;
import com.proxy.pay.entities.CaisseEntity;
import com.proxy.pay.entities.CompteEntity;
import com.proxy.pay.entities.DeviseEntity;
import com.proxy.pay.entities.InsFinEntity;
import com.proxy.pay.entities.PieceIdentiteEntity;
import com.proxy.pay.entities.RoleEntity;
import com.proxy.pay.entities.TransactionEntity;
import com.proxy.pay.entities.TypeOpEntity;
import com.proxy.pay.entities.UniteGestionEntity;
import com.proxy.pay.entities.WalletEntity;
import com.proxy.pay.entities.composed.InstitutionContext;
import com.proxy.pay.entities.composed.UserContext;
import com.proxy.pay.entities.composed.WalletContext;
import com.proxy.pay.models.Transaction2Model;
import com.proxy.pay.repositories.StatutTransRepository;
import com.proxy.pay.repositories.TransactionRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TransactionBuilderService {

    private final TransactionRepository transactionRepository;
    private final StatutTransRepository statutTransRepository;

    @Lazy
    private final ApplicationCurrencyProvider currencyProvider;

    public TransactionEntity buildInitialTransaction(Transaction2Model tx, LocalDateTime now) {
        TransactionEntity initial = TransactionEntity.builder()
                .transRef(tx.getTransReference())
                .transDate(now)
                .transValeurDate(now.toLocalDate())
                .transComptableDate(now.toLocalDate())
                .transMontNominal(BigDecimal.valueOf(tx.getMontant()))
                .transTypeOpLibLong(tx.getTransInfoLibre())
                .typeOpBoolQuiPaieCom(tx.getTypeOpBoolQuiPaieCom())
                .build();

        return transactionRepository.save(initial);
    }

    public void applyEntityMetadata(TransactionEntity entity,
            Transaction2Model tx,
            UserContext userCtx,
            InstitutionContext instCtx,
            TypeOpEntity operationEntity,
            CompteEntity referenceCompte, // optional
            PieceIdentiteEntity pieceIdentDoPass,
            PieceIdentiteEntity pieceIdentBenPass) {

        // 1. Status
        entity.setStatutTransCode(tx.getStatusCode());
        entity.setStatutTrans(statutTransRepository
                .findFirstByStatutTransCode(
                        Constantes.Transaction.CodeStatut.Operation_terminee));

        if (Constantes.Transaction.CodeStatut.Operation_terminee.equals(tx.getStatusCode()) ) {
            if (userCtx.getOperateur() != null && !userCtx.isClientMobile() && userCtx.getAgent()==null) {
                entity.setTransCaissierMatricule(userCtx.getOperateur().getRoleMatricule());
            }
        }

        // 2. Institution Donneur
        InsFinEntity insFinDo = instCtx.getInsFinProvider();
        if (insFinDo != null) {
            entity.setInsFinProviderCodeNum(insFinDo.getInsFinCode());
            entity.setInsFinProviderCodeAlpha(insFinDo.getInsFinCodeAlpha());
        }

        // 3. Institution Bénéficiaire
        InsFinEntity insFinBen = instCtx.getInsFinReceiver();
        if (insFinBen != null) {
            entity.setInsFinReceiverCodeNum(insFinBen.getInsFinCode());
            entity.setInsFinReceiverCodeAlpha(insFinBen.getInsFinCodeAlpha());
            entity.setInsFinReceiver(insFinBen);
        }

        // 4. Operator & Guichetier
        RoleEntity role = userCtx.getOperateur();
        if (role != null && role.isRoleBoolGuichetier()) {
            entity.setTransGuichetierMatricule(role.getRoleMatricule());
        }

        // 5. Agent info (if bAgent)
        AgentEntity agent = userCtx.getAgent();
        if (agent != null) {
            entity.setAgentPaiProvider(agent);
            entity.setAgentPaiProviderInsFinCode(agent.getAgentPaiCodeEtabPai());
            entity.setAgentPaiProviderRegulateurCode(agent.getAgentPaiCodeRegulateur());

        }

        // 6. TypeOp info
        if (operationEntity != null) {
            entity.setTypeOperation(operationEntity);
            entity.setTypeOpCode(operationEntity.getOperationCode());
            entity.setTransTypeOpLibCourt(operationEntity.getTypeOpLibCourt());
        }

        // // 7. Devise (from compte, if available)
        // if (referenceCompte != null && referenceCompte.getDevise() != null) {
        //     DeviseEntity devise = referenceCompte.getDevise();
        //     entity.setDevise(devise);
        //     entity.setDeviseCodeNum(devise.getDeviseCodeNum());
        //     entity.setDeviseCodeAlpha(devise.getDeviseCodeAlpha());
        // }

        // 8. Pièce identité
        if (pieceIdentDoPass != null) {
            entity.setTypePieceIdentDoPass(pieceIdentDoPass);
            entity.setTypePieceIdentDoPassCode(pieceIdentDoPass.getPieceIdentiteCode());
        }

        if (pieceIdentBenPass != null) {
            entity.setTypePieceIdentBenPass(pieceIdentBenPass);
            entity.setTypePieceIdentBenPassCode(pieceIdentBenPass.getPieceIdentiteCode());
        }

        // 9. Provider channel
        entity.setTransProviderChannel(tx.getCanal()); // Example: static value or infer from request context

        // 10. Fallback fields from input
        // entity.setTransDoPassTelMobileNo(tx.getTelDonneur());

        // 11. Boolean field already passed early, but if missed:
        if (entity.getTypeOpBoolQuiPaieCom() == null && tx.getTypeOpBoolQuiPaieCom() != null) {
            entity.setTypeOpBoolQuiPaieCom(tx.getTypeOpBoolQuiPaieCom());
        }

        // ✅ Unité de gestion (provider)
        if (!userCtx.isClientMobile()
                && userCtx.getOperateur() != null
                && userCtx.getOperateur().getUniteGestion() != null) {

            UniteGestionEntity ug = userCtx.getOperateur().getUniteGestion();
            entity.setUniteGestionProvider(ug);
            entity.setUniteGestionProviderCode(ug.getUniteGestionCode());
        }

    }

    public void applyTransactionDetails(TransactionEntity entity,
            Transaction2Model tx,
            ContextFlags flags,
            UserContext userCtx,
            WalletContext walletCtx,
            InstitutionContext instCtx,
            LocalDateTime now) {

        if (flags.isBDoClient()) {
            applyDoClientFields(entity, tx, walletCtx, userCtx);
        }

        if (flags.isBBenClient()) {
            applyBenClientFields(entity, tx, walletCtx);
        }

        if (flags.isBDoPass()) {
            applyDoPassFields(entity, tx);
        }

        if (flags.isBBenPass()) {
            applyBenPassFields(entity, tx);
        }

        if (flags.isBAgent()) {
            applyAgentFields(entity, tx, userCtx, flags);
        }

        applyCoreSystemFields(entity, tx, instCtx, userCtx, now);
    }
    private void applyDoClientFields(TransactionEntity entity, Transaction2Model tx,
            WalletContext ctx, UserContext userCtx) {
        entity.setTransDoClientTelMobileno(tx.getTelDonneur());
        entity.setTransDoClientSoldeAvant(BigDecimal.valueOf(tx.getSoldeAvant()));
        entity.setTransDoClientSoldeApres(BigDecimal.valueOf(tx.getSoldeApres()));
       
        entity.setTransDoClientWalletNo(getWalletNo(ctx.getWalletDonneur(), userCtx.getWalletAgent()));
        entity.setWalletDoClient(ctx.getWalletDonneur());

        entity.setTransDoClientRib(getRib(ctx.getCompteDonneur()));
        entity.setCompteDoClient(ctx.getCompteDonneur());
    }

    private void applyBenClientFields(TransactionEntity entity, Transaction2Model tx, WalletContext ctx) {
        entity.setTransBenClientTelMobileNo(tx.getTelBeneficiaire());
        entity.setTransBenClientSoldeAvant(BigDecimal.valueOf(tx.getSoldeBeneficiaireAvant()));
        entity.setTransBenClientSoldeApres(BigDecimal.valueOf(tx.getSoldeBeneficiaireApres()));
        entity.setTransBenClientWalletNo(getWalletNo(ctx.getWalletBeneficiaire(), null));
        entity.setTransBenClientRib(getRib(ctx.getCompteBeneficiaire()));
        entity.setCompteBenClient(ctx.getCompteBeneficiaire());
        entity.setWalletBenClient(ctx.getWalletBeneficiaire());
    }
    private void applyDoPassFields(TransactionEntity entity, Transaction2Model tx) {
        entity.setTransDoPassPieceIdentNo(tx.getTransDoPassIdent());
        entity.setTransDoPassNom(extractFirstName(tx.getTransDoPassNomPrenom()));
        entity.setTransDoPassPrenom(extractLastName(tx.getTransDoPassNomPrenom()));
        entity.setTransDoPassTelMobileNo(tx.getTelPassDonneur());
    }
    private void applyBenPassFields(TransactionEntity entity, Transaction2Model tx) {
        entity.setTransBenPassPieceIdentNo(tx.getTransBenPassIdent());
        entity.setTransBenPassNom(extractFirstName(tx.getTransBenPassNomPrenom()));
        entity.setTransBenPassPrenom(extractLastName(tx.getTransBenPassNomPrenom()));
        entity.setTransBenPassTelMobileNo(tx.getTelPassBeneficiaire());
    }
    private void applyAgentFields(TransactionEntity entity, Transaction2Model tx,
            UserContext userCtx, ContextFlags flags) {
        WalletEntity walletAgent = userCtx.getWalletAgent();
        if (walletAgent == null)
            return;
        if (flags.isAgentDonneur()) {
            entity.setTransDoClientWalletNo(walletAgent.getWalletNo());
            entity.setTransDoClientTelMobileno(walletAgent.getWalletNoTelGestion());
            entity.setTransDoClientSoldeAvant(BigDecimal.valueOf(tx.getSoldeAvant()));
            entity.setTransDoClientSoldeApres(BigDecimal.valueOf(tx.getSoldeApres()));
            entity.setWalletDoClient(walletAgent);
            entity.setCompteDoClient(walletAgent.getCompte());
        }
        if (flags.isAgentBeneficiaire()) {
            entity.setTransBenClientWalletNo(walletAgent.getWalletNo());
            entity.setTransBenClientTelMobileNo(walletAgent.getWalletNoTelGestion());
            entity.setTransBenClientSoldeAvant(BigDecimal.valueOf(tx.getSoldeBeneficiaireAvant()));
            entity.setTransBenClientSoldeApres(BigDecimal.valueOf(tx.getSoldeBeneficiaireApres()));
            entity.setWalletBenClient(walletAgent);
            entity.setCompteBenClient(walletAgent.getCompte());
            entity.setTransBenClientRib(getRib(walletAgent.getCompte()));
        }
    }

    private void applyCoreSystemFields(TransactionEntity entity,
            Transaction2Model tx,
            InstitutionContext instCtx,
            UserContext userCtx,
            LocalDateTime now) {
        entity.setTransProviderPaymentReference(tx.getPaymentReference());
        entity.setTransReceiverPaymentReference(tx.getReceiverReference());
        entity.setTransCommHt(BigDecimal.valueOf(tx.getCommHT()));
        entity.setTransCommTva(BigDecimal.valueOf(tx.getTva()));

        entity.setTransCommNet(BigDecimal.valueOf(tx.getTransCommNet()));

        entity.setTransCommDoTtc(BigDecimal.valueOf(tx.getTransCommTtcDO()));
        entity.setTransCommBenTtc(BigDecimal.valueOf(tx.getTransCommTtcBEN()));

        // entity.setTransCommBenTtc(BigDecimal.valueOf(tx.getCommHT() + tx.getTva()));

        entity.setTransCommTtc(BigDecimal.valueOf(tx.getCommHT() + tx.getTva()));
        entity.setTransCommAgentPai(BigDecimal.valueOf(tx.getTransCommAgentPai()));

        entity.setInsFinProvider(instCtx.getInsFinProvider());
        entity.setInsFinReceiver(instCtx.getInsFinReceiver());
        entity.setTransCaisseSoldeAvant(BigDecimal.valueOf(tx.getTransCaisseSoldeAvant()));
        entity.setTransCaisseSoldeApres(BigDecimal.valueOf(tx.getTransCaisseSoldeApres()));

        if (userCtx.getOperateur() != null && userCtx.getOperateur().getCaisse() != null) {
            CaisseEntity caisse = userCtx.getOperateur().getCaisse();
            entity.setCaisse(caisse);
            entity.setTransCaisseNo(caisse.getCaisseCode()); // Or caisse.getCode() if field is different
        }

        entity.setTransQrcode(tx.getQrCode());
        entity.setTransDoClientLettrageInfo(tx.getTransDoClientLettrageInfo());

        DeviseEntity devise =         currencyProvider.loadDevise();
        entity.setDevise(devise);
        entity.setDeviseCodeNum(devise.getDeviseCodeNum());
        entity.setDeviseCodeAlpha(devise.getDeviseCodeAlpha());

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

    private String getWalletNo(WalletEntity primary, WalletEntity fallback) {
        if (primary != null)
            return primary.getWalletNo();
        if (fallback != null)
            return fallback.getWalletNo();
        return null;
    }

    private String getRib(CompteEntity compte) {
        return (compte != null) ? compte.getCompteRib() : null;
    }

    public String computeTypeOpQuiPaieCom(Transaction2Model tx,
            TypeOpEntity operationEntity,
            ContextFlags flags,
            InstitutionContext instCtx,
            AgentEntity agent) {

        String codeOperation = tx.getCodeOperation();
        String typeOpBoolQuiPaieCom = "NONE";

        InsFinEntity instExploitant = instCtx.getInstExploitant();
        String instCode = instExploitant != null ? instExploitant.getInsFinCode() : null;

        if ("CASHIN".equals(codeOperation)) {
            tx.setInstitutionBenificiaire(instCode);

            if (instCtx.getInsFinReceiver() == null && instExploitant != null) {
                instCtx.setInsFinReceiver(instExploitant); // update context safely
            }

            if (agent != null) {
                typeOpBoolQuiPaieCom = "DO=agent";
            }

        } else if ("CASHOUT".equals(codeOperation)) {
            tx.setInstitutionEmetteur(instCode);

            if (!flags.isBBenPass()) {
                tx.setInstitutionBenificiaire(instCode);
            }

            if (flags.isBBenPass() && flags.isBDoPass() && instExploitant != null) {
                typeOpBoolQuiPaieCom = "CRINSBEN";
            }

            if (agent != null) {
                typeOpBoolQuiPaieCom = "CLDO"; // final overwrite as in original
            }
        }

        // Fallback to TypeOp value if not CASHIN or CASHOUT
        if ("NONE".equals(typeOpBoolQuiPaieCom) && operationEntity != null) {
            typeOpBoolQuiPaieCom = Optional.ofNullable(operationEntity.getTypeOpBoolQuiPaieCom()).orElse("NONE");
        }

        return typeOpBoolQuiPaieCom;
    }

}
