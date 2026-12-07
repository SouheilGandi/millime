package com.proxy.pay.services;

import com.proxy.pay.config.Constantes;
import com.proxy.pay.config.ExceptionConstantes;
import com.proxy.pay.entities.AgentEntity;
import com.proxy.pay.entities.CompteEntity;
import com.proxy.pay.entities.RoleEntity;
import com.proxy.pay.entities.TypeOpEntity;
import com.proxy.pay.entities.WalletEntity;
import com.proxy.pay.entities.composed.InstitutionContext;
import com.proxy.pay.entities.composed.UserContext;
import com.proxy.pay.entities.composed.WalletContext;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.models.Transaction2Model;

import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
@Slf4j
@Service
@RequiredArgsConstructor
public class BalanceService {

    private final CompteService compteService;
    private final CaisseService caisseService;

    public void applyLocalTransaction(Transaction2Model tx,
                                      UserContext userCtx,
                                      WalletContext walletCtx,
                                      InstitutionContext instCtx,
                                      TypeOpEntity operationEntity) throws MimException {

        log.info("====== applyLocalTransaction START ======");
        log.info("Operation: {}", tx.getCodeOperation());
        log.info("Donor Tel: {}", tx.getTelDonneur());
        log.info("Beneficiary Tel: {}", tx.getTelBeneficiaire());
        log.info("Amount (millimes): {}", tx.getMontant());
        log.info("Agent present: {}", userCtx.getAgent() != null);
        log.info("Operator present: {}", userCtx.getOperateur() != null);

        if (walletCtx.getCompteDonneur() != null) {
            log.info("Donor Account ID: {}", walletCtx.getCompteDonneur().getCompteId());
        }
        if (walletCtx.getCompteBeneficiaire() != null) {
            log.info("Beneficiary Account ID: {}", walletCtx.getCompteBeneficiaire().getCompteId());
        }

        RoleEntity operateur = userCtx.getOperateur();
        AgentEntity agent = userCtx.getAgent();
        boolean caissier = operateur != null && operateur.isRoleBoolCaissier();

        float montant = tx.getMontant();
        float commHT = tx.getCommHT();
        float tva = tx.getTva();
        float montantTTC = montant + commHT + tva;

        switch (tx.getCodeOperation()) {
            case "MSADISPR":
            case "MSADISPE":
                log.info("Processing MSADISPE/R operation");
                if (caissier && operateur.getCaisse() != null) {
                    tx.setTransCaisseSoldeAvant(operateur.getCaisse().getCaisseSolde().floatValue());
                    caisseService.ajouterValeurACaisseSolde(operateur, BigDecimal.valueOf(
                            "MSADISPR".equals(tx.getCodeOperation()) ? -montant : montant));
                    tx.setTransCaisseSoldeApres(operateur.getCaisse().getCaisseSolde().floatValue());
                }
                break;

            case "CASHIN":
                log.info("Processing CASHIN operation");
                tx.setTelPassDonneur(tx.getTelDonneur());
                if (agent == null) {
                    log.info("No agent - using caisse");
                    updateCaisseAndBeneficiaire(tx, operateur, walletCtx);
                } else {
                    log.info("Agent present - processing agent cashin");
                    updateAgentAndBeneficiaire(tx, userCtx.getWalletAgent(), walletCtx.getCompteBeneficiaire(),
                            montantTTC, montant);

                    tx.setTelDonneur(userCtx.getWalletAgent().getWalletNoTelGestion());
                }
                break;

            case "CASHOUT":
                log.info("Processing CASHOUT operation");

                // For CASHOUT, beneficiary doesn't get wallet credit - they get physical cash
                // So we should NOT update beneficiary's wallet balance
                // Only debit donor and update caisse/agent

                if (agent == null) {
                    log.info("No agent - using caisse for CASHOUT");
                    updateCaisseAndDonneurForCashout(tx, operateur, walletCtx, montantTTC);
                } else {
                    log.info("Agent present - processing agent CASHOUT");
                    updateAgentAndDonneurForCashout(tx, userCtx.getWalletAgent(), walletCtx.getCompteDonneur(), montant,
                            montantTTC);
                }
                break;

            case "TRANFOND":
                log.info("Processing TRANSFER operation");
                // For TRANSFER, beneficiary gets wallet credit
                transferFromDonneurToBeneficiaire(tx, walletCtx, montant, montantTTC);
                break;

            default:
                log.info("Processing default operation: {}", tx.getCodeOperation());
                transferFromDonneurToBeneficiaire(tx, walletCtx, montant, montantTTC);
                break;
        }

        // CRITICAL: For CASHOUT, we should NOT update beneficiary balance
        // Only update beneficiary balance for CASHIN and TRANSFER operations
        if (!"CASHOUT".equals(tx.getCodeOperation()) && walletCtx.getCompteBeneficiaire() != null) {
            BigDecimal benefBalance = compteService.getSoldeByIndicateur(walletCtx.getCompteBeneficiaire());
            tx.setSoldeBeneficiaireApres(benefBalance.floatValue());
            log.info("Beneficiary final balance: {}", benefBalance);
        }

        // Update donor balance if compteDonneur is used
        if (walletCtx.getCompteDonneur() != null) {
            BigDecimal donneurBalance = compteService.getSoldeByIndicateur(walletCtx.getCompteDonneur());
            tx.setSoldeApres(donneurBalance.floatValue());
            log.info("Donor final balance: {}", donneurBalance);
        }

        log.info("====== applyLocalTransaction END ======");
    }
private void updateCaisseAndBeneficiaire(Transaction2Model tx, RoleEntity op, WalletContext ctx)
        throws MimException {

    // VALIDATION: Check if adding this amount would exceed SOLDE_MAX for beneficiary
    compteService.validateTransaction(
            ctx.getCompteBeneficiaire(),
            BigDecimal.valueOf(tx.getMontant()),
            "CASHIN"
    );

    tx.setTransCaisseSoldeAvant(op.getCaisse().getCaisseSolde().floatValue());
    caisseService.ajouterValeurACaisseSolde(op, BigDecimal.valueOf(tx.getMontant()));
    tx.setTransCaisseSoldeApres(op.getCaisse().getCaisseSolde().floatValue());
    tx.setSoldeBeneficiaireAvant(compteService.getSoldeByIndicateur(ctx.getCompteBeneficiaire()).floatValue());

    // Update beneficiary balance
    compteService.ajouterValeurAIndicateur(ctx.getCompteBeneficiaire(),
            Constantes.MillimeIndicators.SOLDE_CLI, BigDecimal.valueOf(tx.getMontant()));

    tx.setSoldeBeneficiaireApres(compteService.getSoldeByIndicateur(ctx.getCompteBeneficiaire()).floatValue());
}

//    private void updateCaisseAndDonneur(Transaction2Model tx, RoleEntity op, WalletContext ctx, float montantTTC)
//            throws MimException {
//        tx.setTransCaisseSoldeAvant(op.getCaisse().getCaisseSolde().floatValue());
//        tx.setSoldeAvant(compteService.getSoldeByIndicateur(ctx.getCompteDonneur()).floatValue());
//
//        caisseService.ajouterValeurACaisseSolde(op, BigDecimal.valueOf(-tx.getMontant()));
//
//        compteService.ajouterValeurAIndicateur(ctx.getCompteDonneur(),
//                Constantes.MILLIMES_INDICATEUR_SOLDE_CODE, BigDecimal.valueOf(montantTTC * -1));
//        tx.setTransCaisseSoldeApres(op.getCaisse().getCaisseSolde().floatValue());
//        tx.setSoldeApres(compteService.getSoldeByIndicateur(ctx.getCompteDonneur()).floatValue());
//
//    }
private void  updateCaisseAndDonneurForCashout(Transaction2Model tx, RoleEntity op, WalletContext ctx, float montantTTC)
            throws MimException {

        log.info("=== updateCaisseAndDonneurForCashout START ===");
        log.info("Operation Type: {}", tx.getCodeOperation());
        log.info("Donor Account: {}", ctx.getCompteDonneur() != null ? ctx.getCompteDonneur().getCompteId() : "null");
        log.info("Caisse: {}", op.getCaisse() != null ? op.getCaisse().getCaisseCode() : "null");
        log.info("Amount (millimes): {}", tx.getMontant());
        log.info("Total TTC (donor pays, millimes): {}", montantTTC);

        // VALIDATION: Check if donor has sufficient balance
        BigDecimal donneurBalance = compteService.getSoldeByIndicateur(ctx.getCompteDonneur());
        BigDecimal donneurMaxLimit = compteService.getLimitForIndicator(ctx.getCompteDonneur(), Constantes.MillimeIndicators.SOLDE_MAX);

        log.info("Donor balance check:");
        log.info("  Current balance: {}", donneurBalance);
        log.info("  SOLDE_MAX limit: {}", donneurMaxLimit);
        log.info("  Required debit: {}", montantTTC);

        if (donneurBalance.compareTo(BigDecimal.valueOf(montantTTC)) < 0) {
            log.error("Donor has insufficient balance: {} < {}", donneurBalance, montantTTC);
            throw new MimException("BUSINESS", "INSUFFICIENT_BALANCE");
        }

        // VALIDATION: Check cashout limits for donor
        log.info("Validating donor outflow limits for CASHOUT...");
        compteService.validateTransaction(
                ctx.getCompteDonneur(),
                BigDecimal.valueOf(tx.getMontant()),
                "CASHOUT"
        );

        tx.setTransCaisseSoldeAvant(op.getCaisse().getCaisseSolde().floatValue());
        tx.setSoldeAvant(compteService.getSoldeByIndicateur(ctx.getCompteDonneur()).floatValue());

        // Caisse pays out cash (negative amount for caisse)
        log.info("Caisse paying out cash: {} millimes", tx.getMontant());
        caisseService.ajouterValeurACaisseSolde(op, BigDecimal.valueOf(-tx.getMontant()));

        // Debit donor (includes commissions)
        log.info("Debiting donor with {} millimes (TTC)", montantTTC * -1);
        compteService.ajouterValeurAIndicateur(ctx.getCompteDonneur(),
                Constantes.MillimeIndicators.SOLDE_CLI, BigDecimal.valueOf(montantTTC * -1));

        // Update cashout outflow indicator for donor
        log.info("Updating donor's SORTIE_CASHOUT with {} millimes", tx.getMontant());
        compteService.ajouterValeurAIndicateur(ctx.getCompteDonneur(),
                Constantes.MillimeIndicators.SORTIE_CASHOUT,
                BigDecimal.valueOf(tx.getMontant()));

        tx.setTransCaisseSoldeApres(op.getCaisse().getCaisseSolde().floatValue());
        tx.setSoldeApres(compteService.getSoldeByIndicateur(ctx.getCompteDonneur()).floatValue());

        log.info("CASHOUT completed:");
        log.info("  Caisse paid out: {} millimes", tx.getMontant());
        log.info("  Donor new balance: {}", compteService.getSoldeByIndicateur(ctx.getCompteDonneur()));
        log.info("=== updateCaisseAndDonneurForCashout END ===");
    }
//    private void updateAgentAndBeneficiaire(Transaction2Model tx, WalletEntity walletAgent, CompteEntity compteBenef,
//            float debit, float credit) throws MimException {
//        if (walletAgent == null)
//            throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.AGENT_NON_TROUVE);
//
//        tx.setSoldeAvant(compteService.getSoldeByIndicateur(walletAgent.getCompte()).floatValue());
//        tx.setSoldeBeneficiaireAvant(compteService.getSoldeByIndicateur(compteBenef).floatValue());
//
//        compteService.ajouterValeurAIndicateur(walletAgent.getCompte(),
//                Constantes.MILLIMES_INDICATEUR_SOLDE_CODE, BigDecimal.valueOf(debit * -1));
//
//        tx.setSoldeApres(compteService.getSoldeByIndicateur(walletAgent.getCompte()).floatValue());
//
//        compteService.ajouterValeurAIndicateur(compteBenef,
//                Constantes.MILLIMES_INDICATEUR_SOLDE_CODE, BigDecimal.valueOf(credit));
//        tx.setSoldeBeneficiaireApres(compteService.getSoldeByIndicateur(compteBenef).floatValue());
//    }
private void updateAgentAndBeneficiaire(Transaction2Model tx, WalletEntity walletAgent, CompteEntity compteBenef,
                                        float debit, float credit) throws MimException {
    if (walletAgent == null)
        throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.AGENT_NON_TROUVE);

    // VALIDATION: Check if adding credit would exceed beneficiary's SOLDE_MAX
    compteService.validateTransaction(
            compteBenef,
            BigDecimal.valueOf(credit),
            "CASHIN"
    );

    // VALIDATION: Check if agent has sufficient balance
    BigDecimal agentBalance = compteService.getSoldeByIndicateur(walletAgent.getCompte());
    if (agentBalance.compareTo(BigDecimal.valueOf(debit)) < 0) {
        throw new MimException("BUSINESS", "AGENT_INSUFFICIENT_BALANCE");
    }

    tx.setSoldeAvant(compteService.getSoldeByIndicateur(walletAgent.getCompte()).floatValue());
    tx.setSoldeBeneficiaireAvant(compteService.getSoldeByIndicateur(compteBenef).floatValue());

    // Debit agent account
    compteService.ajouterValeurAIndicateur(walletAgent.getCompte(),
            Constantes.MillimeIndicators.SOLDE_CLI, BigDecimal.valueOf(debit * -1));

    tx.setSoldeApres(compteService.getSoldeByIndicateur(walletAgent.getCompte()).floatValue());

    // Credit beneficiary account
    compteService.ajouterValeurAIndicateur(compteBenef,
            Constantes.MillimeIndicators.SOLDE_CLI, BigDecimal.valueOf(credit));

    tx.setSoldeBeneficiaireApres(compteService.getSoldeByIndicateur(compteBenef).floatValue());
}


//    private void updateAgentAndDonneur(Transaction2Model tx, WalletEntity walletAgent, CompteEntity compteDonneur,
//            float credit, float debit) throws MimException {
//        if (walletAgent == null)
//            throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.AGENT_NON_TROUVE);
//
//        tx.setSoldeBeneficiaireAvant(compteService.getSoldeByIndicateur(walletAgent.getCompte()).floatValue());
//        tx.setSoldeAvant(compteService.getSoldeByIndicateur(compteDonneur).floatValue());
//
//        compteService.ajouterValeurAIndicateur(walletAgent.getCompte(),
//                Constantes.MILLIMES_INDICATEUR_SOLDE_CODE, BigDecimal.valueOf(credit));
//        compteService.ajouterValeurAIndicateur(compteDonneur,
//                Constantes.MILLIMES_INDICATEUR_SOLDE_CODE, BigDecimal.valueOf(debit * -1));
//
//
//        BigDecimal soldeApres = compteService.getSoldeByIndicateur(walletAgent.getCompte());
//        tx.setSoldeBeneficiaireApres(soldeApres.floatValue());
//        tx.setSoldeApres(compteService.getSoldeByIndicateur(compteDonneur).floatValue());
//    }
private void updateAgentAndDonneurForCashout(Transaction2Model tx, WalletEntity walletAgent, CompteEntity compteDonneur,
                                             float cashAmount, float totalDebit) throws MimException {

    log.info("=== updateAgentAndDonneurForCashout START ===");
    log.info("Agent CASHOUT - Agent pays physical cash to donor");
    log.info("Cash amount (millimes): {}", cashAmount);
    log.info("Total debit from donor (with commissions, millimes): {}", totalDebit);

    if (walletAgent == null) {
        log.error("Agent wallet is null!");
        throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.AGENT_NON_TROUVE);
    }

    // VALIDATION: Check if donor has sufficient balance
    BigDecimal donneurBalance = compteService.getSoldeByIndicateur(compteDonneur);

    log.info("Donor balance check:");
    log.info("  Current balance: {}", donneurBalance);
    log.info("  Required debit: {}", totalDebit);

    if (donneurBalance.compareTo(BigDecimal.valueOf(totalDebit)) < 0) {
        log.error("Donor has insufficient balance: {} < {}", donneurBalance, totalDebit);
        throw new MimException("BUSINESS", "INSUFFICIENT_BALANCE");
    }

    // VALIDATION: Check cashout limits for donor
    log.info("Validating donor outflow limits for CASHOUT...");
    compteService.validateTransaction(
            compteDonneur,
            BigDecimal.valueOf(cashAmount),
            "CASHOUT"
    );

    tx.setSoldeAvant(donneurBalance.floatValue());

    // Debit donor (includes commissions)
    log.info("Debiting donor with {} millimes (TTC)", totalDebit * -1);
    compteService.ajouterValeurAIndicateur(compteDonneur,
            Constantes.MillimeIndicators.SOLDE_CLI,
            BigDecimal.valueOf(totalDebit * -1));

    // Update cashout outflow indicator for donor
    log.info("Updating donor's SORTIE_CASHOUT with {} millimes", cashAmount);
    compteService.ajouterValeurAIndicateur(compteDonneur,
            Constantes.MillimeIndicators.SORTIE_CASHOUT,
            BigDecimal.valueOf(cashAmount));

    tx.setSoldeApres(compteService.getSoldeByIndicateur(compteDonneur).floatValue());

    log.info("Agent CASHOUT completed:");
    log.info("  Agent pays physical cash: {} millimes", cashAmount);
    log.info("  Donor new balance: {}", compteService.getSoldeByIndicateur(compteDonneur));
    log.info("=== updateAgentAndDonneurForCashout END ===");
}
//    private void transferFromDonneurToBeneficiaire(Transaction2Model tx, WalletContext ctx, float montant,
//                                                   float montantTTC) throws MimException {
//        tx.setSoldeBeneficiaireAvant(compteService.getSoldeByIndicateur(ctx.getCompteBeneficiaire()).floatValue());
//
//        compteService.ajouterValeurAIndicateur(ctx.getCompteDonneur(),
//                Constantes.MILLIMES_INDICATEUR_PLAFOND_TRANSACTIONS_CODE, BigDecimal.valueOf(montant));
//        compteService.ajouterValeurAIndicateur(ctx.getCompteBeneficiaire(),
//                Constantes.MILLIMES_INDICATEUR_SOLDE_CODE, BigDecimal.valueOf(montant));
//        compteService.ajouterValeurAIndicateur(ctx.getCompteDonneur(),
//                Constantes.MILLIMES_INDICATEUR_SOLDE_CODE, BigDecimal.valueOf(montantTTC * -1));
//
//        // ADD THIS: Set beneficiary balance AFTER the update
//        tx.setSoldeBeneficiaireApres(compteService.getSoldeByIndicateur(ctx.getCompteBeneficiaire()).floatValue());
//    }
private void transferFromDonneurToBeneficiaire(Transaction2Model tx, WalletContext ctx, float montant,
                                               float montantTTC) throws MimException {

    // VALIDATION: Check if donor has sufficient balance
    BigDecimal donneurBalance = compteService.getSoldeByIndicateur(ctx.getCompteDonneur());
    if (donneurBalance.compareTo(BigDecimal.valueOf(montantTTC)) < 0) {
        throw new MimException("BUSINESS", "INSUFFICIENT_BALANCE");
    }

    // VALIDATION: Check if beneficiary can receive (SOLDE_MAX)
    compteService.validateTransaction(
            ctx.getCompteBeneficiaire(),
            BigDecimal.valueOf(montant),
            "CASHIN"
    );

    // VALIDATION: Check transfer limits for donor
    compteService.validateTransaction(
            ctx.getCompteDonneur(),
            BigDecimal.valueOf(montant),
            "TRANFOND"
    );

    tx.setSoldeBeneficiaireAvant(compteService.getSoldeByIndicateur(ctx.getCompteBeneficiaire()).floatValue());

    // Update transfer outflow indicator
    compteService.ajouterValeurAIndicateur(ctx.getCompteDonneur(),
            Constantes.MillimeIndicators.SORTIE_TRANSFER,
            BigDecimal.valueOf(montant));

    // Update beneficiary balance
    compteService.ajouterValeurAIndicateur(ctx.getCompteBeneficiaire(),
            Constantes.MillimeIndicators.SOLDE_CLI,
            BigDecimal.valueOf(montant));

    // Update donor balance
    compteService.ajouterValeurAIndicateur(ctx.getCompteDonneur(),
            Constantes.MillimeIndicators.SOLDE_CLI,
            BigDecimal.valueOf(montantTTC * -1));

    tx.setSoldeBeneficiaireApres(compteService.getSoldeByIndicateur(ctx.getCompteBeneficiaire()).floatValue());
}
//    private void addToPlafond(CompteEntity compte, float montant) throws MimException {
//        compteService.ajouterValeurAIndicateur(compte,
//                Constantes.MILLIMES_INDICATEUR_PLAFOND_TRANSACTIONS_CODE,
//                BigDecimal.valueOf(montant));
//        compteService.ajouterValeurAIndicateur(compte,
//                Constantes.MILLIMES_INDICATEUR_PLAFOND_CASHOUT_CODE,
//                BigDecimal.valueOf(montant));
//    }
private void addToPlafond(CompteEntity compte, float montant) throws MimException {
    compteService.ajouterValeurAIndicateur(compte,
            Constantes.MillimeIndicators.SORTIE_MAX,
            BigDecimal.valueOf(montant));
    compteService.ajouterValeurAIndicateur(compte,
            Constantes.MillimeIndicators.SORTIE_CASHOUT,
            BigDecimal.valueOf(montant));
}
}
