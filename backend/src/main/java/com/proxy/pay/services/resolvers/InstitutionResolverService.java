package com.proxy.pay.services.resolvers;

import java.util.List;
import java.util.Map;


import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

import com.proxy.pay.config.Constantes;
import com.proxy.pay.entities.InsFinEntity;
import com.proxy.pay.entities.composed.InstitutionContext;
import com.proxy.pay.entities.composed.WalletContext;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.helpers.EMVCoFields;
import com.proxy.pay.helpers.Tools;
import com.proxy.pay.helpers.Tools.WalletFieldExtractor.WalletField;
import com.proxy.pay.models.Transaction2Model;
import com.proxy.pay.repositories.InsFinRepository;
import com.proxy.pay.services.OtpService;

@Service
@RequiredArgsConstructor
public class InstitutionResolverService {

    private final InsFinRepository insFinRepository;
    private final OtpService otpService;

    public InstitutionContext resolve(Transaction2Model transaction, WalletContext walletContext) throws MimException {

        String providerCode = normalizeCode(transaction.getInstitutionEmetteur());
        InsFinEntity insFinProvider = providerCode != null
                ? insFinRepository.findFirstByInsFinCode(providerCode)
                : null;

        String receiverCode = normalizeCode(transaction.getInstitutionBenificiaire());
        InsFinEntity insFinReceiver = receiverCode != null
                ? insFinRepository.findFirstByInsFinCode(receiverCode)
                : null;

        // If OTP is present and receiver not found, use OTP to resolve receiver
        if (transaction.getTransOTP() != null && insFinReceiver == null && insFinProvider != null) {
            insFinReceiver = otpService.getInstFinFromOTP(transaction.getTransOTP());
            if (insFinReceiver != null) {
                transaction.setInstitutionBenificiaire(insFinReceiver.getInsFinCode());
            }
        }

        // Get institution exploitant (Millime)
        InsFinEntity instExploitant = insFinRepository.findFirstByInsFinBoolMillimePayTrue();

        boolean onus = isOnus(transaction, walletContext, insFinProvider, insFinReceiver, instExploitant);

        return InstitutionContext.builder()
                .insFinProvider(insFinProvider)
                .insFinReceiver(insFinReceiver)
                .instExploitant(instExploitant)
                .onus(onus)
                .build();
    }

    private boolean isOnus(
        Transaction2Model tx,
        WalletContext walletCtx,
        InsFinEntity provider,
        InsFinEntity receiver,
        InsFinEntity instExploitant
    ) {

        String codeOp = tx.getCodeOperation();
        if (List.of("MSADISPE", "MSADISPR").contains(codeOp) )
            return true;
            

        if (walletCtx.getWalletBeneficiaire() != null &&
            (tx.getInstitutionBenificiaire() == null ||
            tx.getInstitutionBenificiaire().equals(tx.getInstitutionEmetteur()))) {
            return true;
        }

   
        if (walletCtx.getWalletDonneur() != null) {
            if (!List.of("TRANFOND", "PAIEMENT", "PAIECOMM").contains(codeOp)) {
                return true;
            }

            if ("PAIECOMM".equals(codeOp) && tx.getQrCode() != null) {
                Map<String, String> fields = EMVCoFields.parseFields(tx.getQrCode(), EMVCoFields.descriptors, 0);
                String walletId = fields.get("Wallet ID");
                String instCode = Tools.WalletFieldExtractor.getWalletField(walletId, WalletField.INSTITUTION_CODE);
                tx.setInstitutionBenificiaire(instCode);
                return instExploitant.getInsFinCode().equals(instCode);
            }
        }

        if (walletCtx.getWalletDonneur() == null &&
            walletCtx.getWalletBeneficiaire() == null &&
            (tx.getTransDoPassNomPrenom() != null || tx.getTransBenPassNomPrenom() != null)) {
            return false;
        }

        if (walletCtx.getWalletDonneur() == null && walletCtx.getWalletBeneficiaire() == null &&
            (tx.getInstitutionBenificiaire() == null ||
             tx.getInstitutionBenificiaire().equals(tx.getInstitutionEmetteur()))) {

            return List.of("MSADISPE", "MSADISPR").contains(codeOp);
        }

        return false;
    }
    private String normalizeCode(String code) {
        if (code == null) return null;
        return code.replaceFirst("^0+", ""); // e.g., "055" -> "55"
    }
}
