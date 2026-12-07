package com.proxy.pay.refacor;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import com.proxy.pay.models.Transaction2Model;
import com.proxy.pay.repositories.CommRepository;
import com.proxy.pay.repositories.OperationRepository;
import com.proxy.pay.repositories.OtpHistRepository;
import com.proxy.pay.repositories.PieceIdentiteRepository;
import com.proxy.pay.repositories.TransactionRepository;
import com.proxy.pay.services.BalanceService;
import com.proxy.pay.services.MessageErreurService;
import com.proxy.pay.services.MiseDispoService;
import com.proxy.pay.services.OtpService;
import com.proxy.pay.services.PaymentSwitchService;
import com.proxy.pay.services.ReferenceGeneratorService;
import com.proxy.pay.services.RoleCheckService;
import com.proxy.pay.services.UserContextService;
import com.proxy.pay.services.resolvers.InstitutionResolverService;
import com.proxy.pay.services.resolvers.WalletResolverService;
import com.proxy.pay.config.Constantes;
import com.proxy.pay.entities.CommEntity;
import com.proxy.pay.entities.MessageErreurEntity;
import com.proxy.pay.entities.MiseDispoEntity;
import com.proxy.pay.entities.OtpEntity;
import com.proxy.pay.entities.OtpHistEntity;
import com.proxy.pay.entities.PieceIdentiteEntity;
import com.proxy.pay.entities.TransactionEntity;
import com.proxy.pay.entities.TypeOpEntity;
import com.proxy.pay.entities.WalletEntity;
import com.proxy.pay.entities.composed.InstitutionContext;
import com.proxy.pay.entities.composed.UserContext;
import com.proxy.pay.entities.composed.WalletContext;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.helpers.Tools;
import com.proxy.pay.services.TransactionService;
import com.proxy.pay.services.UserContextService;
import com.proxy.pay.services.WalletService;
import com.proxy.pay.services.resolvers.WalletResolverService;

import com.proxy.pay.services.resolvers.InstitutionResolverService;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import jakarta.persistence.EntityManager;

import org.springframework.http.*;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TransactionProcessingService {

    private final UserContextService userContextService;
    private final WalletResolverService walletResolverService;
    private final InstitutionResolverService institutionResolverService;
    private final ReferenceGeneratorService referenceGeneratorService;
    private final RoleCheckService roleCheckService;
    private final TransactionBuilderService transactionBuilderService;
    private final TransactionContextResolver contextResolver;
    private final OperationRepository operationRepo;
    private final MessageErreurService messageErreurService;
    private final BalanceService balanceService;
    private final OtpService otpService;
    private final MiseDispoService miseDispoService;
    private final CommRepository commRepository;
    private final TransactionRepository transactionRepository;
    private final TransactionService transactionService;
    private final PieceIdentiteRepository pieceIdentiteRepository;
    private final PaymentSwitchService paymentSwitchService;
    private final OtpHistRepository otpHistRepository;

    private EntityManager entityManager;

    private PieceIdentiteEntity resolvePieceIdentite(String code, boolean apply) {
        return (apply && code != null) ? pieceIdentiteRepository.findFirstByPieceIdentiteCode(code) : null;
    }

    public ResponseEntity<Object> handleTransaction(Transaction2Model transaction) {
        try {
            LocalDateTime now = LocalDateTime.now(ZoneId.of(Constantes.DEFAULT_TZ));
            Transaction2Model tx = transactionService.getCommissions(transaction);

            // 1. Resolve context
            UserContext userCtx = userContextService.resolve();
            WalletContext walletCtx = walletResolverService.resolveWallets(tx, userCtx);
            InstitutionContext instCtx = institutionResolverService.resolve(tx, walletCtx);
            TypeOpEntity operationEntity = operationRepo.findFirstByOperationCode(tx.getCodeOperation());

            // 2. Role checks + refs
            roleCheckService.validate(userCtx, tx, operationEntity);
            referenceGeneratorService.populateReferences(tx, walletCtx);
            ContextFlags flags = contextResolver.computeContextFlags(tx, userCtx, walletCtx, instCtx);

            String quiPaieCom = transactionBuilderService.computeTypeOpQuiPaieCom(
                    tx,
                    operationEntity,
                    flags,
                    instCtx,
                    userCtx.getAgent());
            tx.setTypeOpBoolQuiPaieCom(quiPaieCom);

//            if (!flags.isOnus()) {
//                return paymentSwitchService.handleTransaction(tx, userCtx, walletCtx, instCtx, operationEntity);
//
//            }
            if (!flags.isOnus()) {
                try {
                    return paymentSwitchService.handleTransaction(tx, userCtx, walletCtx, instCtx, operationEntity);
                } catch (Exception e) {
                    // Throw a custom MimException that will be translated
                    throw new MimException("BUSINESS", 9);                }
            }
            TransactionEntity entity = transactionBuilderService.buildInitialTransaction(tx, now);
            if (flags.isOnus()) {
                balanceService.applyLocalTransaction(tx, userCtx, walletCtx, instCtx, operationEntity);
            }
            

            transactionBuilderService.applyTransactionDetails(entity, tx, flags, userCtx, walletCtx, instCtx, now);

            PieceIdentiteEntity pieceDo = resolvePieceIdentite(
                    tx.getTransDoPassTypeIdent(),
                    flags.isBDoPass());

            PieceIdentiteEntity pieceBen = resolvePieceIdentite(
                    tx.getTransBenPassTypeIdent(),
                    flags.isBBenPass());

            transactionBuilderService.applyEntityMetadata(entity, tx, userCtx, instCtx, operationEntity,
                    walletCtx.getCompteDonneur(), pieceDo, pieceBen);

            OtpEntity otpEntity = consumeOtpIfNeeded(tx, walletCtx.getWalletDonneur(), flags.isOnus());
            if (otpEntity != null) {

                      entity.setTransJetonEmisNo(otpEntity.getOtpNo());
        

                    if (otpEntity.getOtpCreationDateTime() != null ) {
                        entity.setTransJetonEmisExpireDate(
                            otpEntity.getOtpCreationDateTime().plusMinutes(otpEntity.getOtpExpireDelaiCommun())
                        );
                    }
                
                //transactionBuilderService.applyOtpToTransaction(entity, otpEntity);
            }
            // 6. Save updated entity (2nd save)
            TransactionEntity saved = transactionRepository.save(entity);
            tx.setTransId(saved.getTransId());
            // 7. Special OTP / mise à dispo logic
            if ("MSADISPE".equals(tx.getCodeOperation())) {
                MiseDispoEntity madsp = miseDispoService.createMiseDispoFromTrans(saved, userCtx.getOperateur());
                tx.setTransOTP(madsp.getMiseDispoOtp());
                saved.setTransJetonEmisNo(madsp.getMiseDispoOtp());
            }

            if ("MSADISPR".equals(tx.getCodeOperation())) {
                saved.setTransJetonEmisNo(tx.getTransOTP());
                MiseDispoEntity madsp = miseDispoService.populateMiseDispoFromTrans(saved, userCtx.getOperateur());
                miseDispoService.archiveMiseDispoFromTrans(madsp);
                tx.setTransOTP(madsp.getMiseDispoOtp());
                saved.setTransJetonEmisNo(madsp.getMiseDispoOtp());
            }

            // 8. Save final changes (e.g. OTP set)
            transactionRepository.save(saved);

            // 9. Optional: save commission
            if (userCtx.getAgent() != null) {
                CommEntity comm = CommEntity.builder()
                        .commToAgentPaiMontant(saved.getTransCommAgentPai())
                        .transaction(saved)
                        .agent(userCtx.getAgent())
                        .build();
                commRepository.save(comm);
            }

            // 10. Final notification
            transactionService.notifierUtilisateur(tx);
            tx.setTransDoClientLettrageInfo(saved.getTransDoClientLettrageInfo());

            return ResponseEntity.status(HttpStatus.CREATED).body(tx);

        } catch (MimException e) {
            List<MessageErreurEntity> messages = messageErreurService.getByMimException(e);
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(messages);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body(e.getMessage());
        }
    }

    private OtpEntity consumeOtpIfNeeded(Transaction2Model tx,
            WalletEntity walletDonneur,
            boolean onus) throws MimException {

        if (tx.getTransBenPassNomPrenom() == null ||
                tx.getTransOTP() == null ||
                "MSADISPR".equals(tx.getCodeOperation())) {
            return null;
        }

        // Split name (optional – if needed elsewhere)
        String[] nomPrenomBen = tx.getTransBenPassNomPrenom().split("\\s+");
        String nomPassBen = nomPrenomBen[0];
        String prenomPassBen = Tools.join(nomPrenomBen, " ", 1, nomPrenomBen.length);
        String identPassBen = tx.getTransBenPassIdent();

        OtpEntity otpEntity = otpService.getOTPEntity(
                tx.getTelDonneur(),
                tx.getTransOTP(),
                onus);

        if (otpEntity != null) {
            // < OtpHistEntity otpHist = OtpHistEntity.builder()
            // .otpNo(otpEntity.getOtpNo())
            // .otpCreationDateTime(otpEntity.getOtpCreationDateTime())
            // .otpExpireDelaiCommun(otpEntity.getOtpExpireDelaiCommun())
            // .otpExpireDelaiSpecifique(otpEntity.getOtpExpireDelaiSpecifique())
            // .otpMontAutorise(otpEntity.getOtpMontAutorise())
            // .otpHistStatut(Constantes.Transaction.OTP_STATUT_CODE.CONSOMME)
            // .wallet(walletDonneur)
            // .build();

            // otpHistRepository.save(otpHist);

            // // Remove OTP from active table>
            // entityManager.remove(otpEntity);
            otpService.archive(otpEntity);
        }

        return otpEntity;
    }

}
