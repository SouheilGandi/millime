// package com.proxy.pay.services;

// import java.math.BigDecimal;
// import java.time.LocalDateTime;
// import java.time.ZoneId;
// import java.util.Arrays;

// import org.springframework.stereotype.Service;

// import com.proxy.pay.entities.TransactionEntity;
// import com.proxy.pay.entities.WalletEntity;
// import com.proxy.pay.config.Constantes;
// import com.proxy.pay.entities.CompteEntity;
// import com.proxy.pay.entities.PieceIdentiteEntity;

// import com.proxy.pay.entities.composed.UserContext;
// import com.proxy.pay.entities.composed.WalletContext;
// import com.proxy.pay.exception.MimException;
// import com.proxy.pay.entities.composed.InstitutionContext;

// import com.proxy.pay.models.Transaction2Model;
// import com.proxy.pay.repositories.PieceIdentiteRepository;

// import lombok.RequiredArgsConstructor;

// @Service
// @RequiredArgsConstructor
// public class TransactionAssembler {

//     private final CompteService compteService;
//     private final PieceIdentiteRepository pieceIdentiteRepository;

//     public TransactionEntity build(Transaction2Model tx,
//                                    UserContext userCtx,
//                                    WalletContext walletCtx,
//                                    InstitutionContext instCtx) throws MimException {

//         float soldeAvant = getSolde(walletCtx.getCompteDonneur());
//         float soldeApres = getSolde(walletCtx.getCompteDonneur()); // may be updated later

//         float soldeBenAvant = getSolde(walletCtx.getCompteBeneficiaire());
//         float soldeBenApres = getSolde(walletCtx.getCompteBeneficiaire()); // same here

//         BigDecimal commHT = BigDecimal.valueOf(tx.getCommHT());
//         BigDecimal tva = BigDecimal.valueOf(tx.getTva());
//         BigDecimal commTTC = commHT.add(tva);

//         LocalDateTime now = LocalDateTime.now(ZoneId.of(Constantes.DEFAULT_TZ));

//         PieceIdentiteEntity pieceDo = getPiece(walletCtx.isBDoPass(), tx.getTransDoPassTypeIdent());
//         PieceIdentiteEntity pieceBen = getPiece(walletCtx.isBBenClient(), tx.getTransBenPassTypeIdent());

//         return TransactionEntity.builder()
//                 .transDate(now)
//                 .transValeurDate(now.toLocalDate())
//                 .transComptableDate(now.toLocalDate())

//                 .transRef(tx.getTransReference())
//                 .transProviderPaymentReference(tx.getPaymentReference())
//                 .transReceiverPaymentReference(tx.getReceiverReference())

//                 .transCommHt(commHT)
//                 .transCommTva(tva)
//                 .transCommTtc(commTTC)
//                 .transCommAgentPai(BigDecimal.valueOf(tx.getTransCommAgentPai()))

//                 .transMontNominal(BigDecimal.valueOf(tx.getMontant()))
//                 .transTypeOpLibLong(tx.getTransInfoLibre())

//                 .transDoClientTelMobileno(walletCtx.isBDoClient() ? tx.getTelDonneur() : null)
//                 .transDoClientSoldeAvant(walletCtx.isBDoClient() ? BigDecimal.valueOf(soldeAvant) : null)
//                 .transDoClientSoldeApres(walletCtx.isBDoClient() ? BigDecimal.valueOf(soldeApres) : null)
//                 .transDoClientWalletNo(resolveWalletNo(walletCtx.getWalletDonneur(), userCtx.getWalletAgent(), walletCtx.isBDoClient()))
//                 .transDoClientRib(walletCtx.isBDoClient() ? getRib(walletCtx.getCompteDonneur()) : null)

//                 .transBenClientTelMobileNo(tx.getTelBeneficiaire())
//                 .transBenClientSoldeAvant(BigDecimal.valueOf(soldeBenAvant))
//                 .transBenClientSoldeApres(BigDecimal.valueOf(soldeBenApres))
//                 .transBenClientWalletNo(resolveWalletNo(walletCtx.getWalletBeneficiaire(), userCtx.getWalletAgent(), walletCtx.isBBenClient()))
//                 .transBenClientRib(walletCtx.isBBenClient() ? getRib(walletCtx.getCompteBeneficiaire()) : null)

//                 .transDoPassPieceIdentNo(walletCtx.isBDoPass() ? tx.getTransDoPassIdent() : null)
//                 .transDoPassNom(walletCtx.isBDoPass() ? extractFirstName(tx.getTransDoPassNomPrenom()) : null)
//                 .transDoPassPrenom(walletCtx.isBDoPass() ? extractLastName(tx.getTransDoPassNomPrenom()) : null)

//                 .transBenPassPieceIdentNo(walletCtx.isBBenClient() ? tx.getTransBenPassIdent() : null)
//                 .transBenPassNom(walletCtx.isBBenClient() ? extractFirstName(tx.getTransBenPassNomPrenom()) : null)
//                 .transBenPassPrenom(walletCtx.isBBenClient() ? extractLastName(tx.getTransBenPassNomPrenom()) : null)

//                 .transQrcode(tx.getQrCode())
//                 .transDoClientLettrageInfo(tx.getTransDoClientLettrageInfo())
//                 .typeOpBoolQuiPaieCom(tx.getTypeOpBoolQuiPaieCom())

//                 .insFinProvider(instCtx.getInsFinProvider())
//                 .insFinReceiver(instCtx.getInsFinReceiver())

//                 .typePieceIdentDoPass(pieceDo)
//                 .typePieceIdentBenPass(pieceBen)

//                 .build();
//     }

//     private float getSolde(CompteEntity compte) throws MimException {
//         return compte != null ? compteService.getSoldeByIndicateur(compte).floatValue() : 0f;
//     }

//     private String getRib(CompteEntity compte) {
//         return compte != null ? compte.getCompteRib() : null;
//     }

//     private String extractFirstName(String fullName) {
//         if (fullName == null) return null;
//         String[] parts = fullName.split("\\s+");
//         return parts.length > 0 ? parts[0] : null;
//     }

//     private String extractLastName(String fullName) {
//         if (fullName == null) return null;
//         String[] parts = fullName.split("\\s+");
//         return parts.length > 1 ? String.join(" ", Arrays.copyOfRange(parts, 1, parts.length)) : null;
//     }

//     private String resolveWalletNo(WalletEntity primary, WalletEntity agent, boolean preferPrimary) {
//         if (preferPrimary && primary != null) return primary.getWalletNo();
//         if (agent != null) return agent.getWalletNo();
//         return null;
//     }

//     private PieceIdentiteEntity getPiece(boolean condition, String code) {
//         return (condition && code != null)
//                 ? pieceIdentiteRepository.findFirstByPieceIdentiteCode(code)
//                 : null;
//     }
// }
