package com.proxy.pay.services.resolvers;

import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

import com.proxy.pay.config.Constantes;
import com.proxy.pay.entities.WalletEntity;
import com.proxy.pay.entities.composed.UserContext;
import com.proxy.pay.entities.composed.WalletContext;
import com.proxy.pay.entities.CompteEntity;

import com.proxy.pay.models.Transaction2Model;
import com.proxy.pay.services.WalletService;

@Service
@RequiredArgsConstructor
public class WalletResolverService {

    private final WalletService walletService;

    public WalletContext resolveWallets(Transaction2Model transaction, UserContext userContext) {

        String telDonneur = transaction.getTelDonneur();
        String transDoPassIdent = transaction.getTransDoPassIdent();

        WalletEntity walletDonneur = null;
        CompteEntity compteDonneur = null;

        // 1. Resolve walletDonneur
        if (telDonneur != null) {
            walletDonneur = walletService.getWalletByNoTelGestion(telDonneur);
        }
        compteDonneur = walletDonneur != null
        ? walletDonneur.getCompte()
        : null;

        if (walletDonneur == null && transDoPassIdent != null) {
            // Keep logic open for future fallback
        }

        // 2. Resolve compteDonneur
       // compteDonneur = resolveCompte(walletDonneur, userContext.getWalletAgent());

        // 3. Resolve walletBeneficiaire
        String benef = transaction.getTelBeneficiaire();
        if (benef == null && transaction.getTransBenPassIdent() != null) {
            benef = Constantes.NUMS.NUM_CIN + transaction.getTransBenPassIdent();
            transaction.setTelBeneficiaire(null); // fallback to pass ident
        }

        WalletEntity walletBeneficiaire = resolveBenefWallet(benef, transaction.getTransBenPassTypeIdent());

        CompteEntity compteBeneficiaire = walletBeneficiaire != null
                ? walletBeneficiaire.getCompte()
                : null;

        // 4. Flags
        boolean bDoPass = true;
        boolean bBenClient = walletBeneficiaire != null;
        boolean bDoClient = userContext.isClientMobile();

        return WalletContext.builder()
                .walletDonneur(walletDonneur)
                .walletBeneficiaire(walletBeneficiaire)
                .compteDonneur(compteDonneur)
                .compteBeneficiaire(compteBeneficiaire)
                .bDoPass(bDoPass)
                .bBenClient(bBenClient)
                .bDoClient(bDoClient)
                .build();
    }

    // private CompteEntity resolveCompte(WalletEntity walletDonneur, WalletEntity walletAgent) {
    //     if (walletAgent != null) {
    //         return walletAgent.getCompte();
    //     } else if (walletDonneur != null) {
    //         return walletDonneur.getCompte();
    //     }
    //     return null;
    // }



    private WalletEntity resolveBenefWallet(String benef, String passTypeIdent) {
        if (benef == null || benef.length() < 1) return null;
    
        String typeBenef = Constantes.NUMS.NUM_MOBILE;
    
        if (benef.length() == 9) {
            typeBenef = benef.substring(0, 1);
        }
    
        if (typeBenef.equals(Constantes.NUMS.NUM_MOBILE)) {
            // remove prefix before lookup
            String number = benef.length() == 9 ? benef.substring(1) : benef;
            return walletService.getWalletByNoTelGestion(number);
        }
    
        if (typeBenef.equals(Constantes.NUMS.NUM_CIN)) {
            String identNumber = benef.length() >= 2 ? benef.substring(1) : benef;
            return walletService.getWalletByCodeAndNumId(passTypeIdent, identNumber);
        }
    
        return null;
    }
        
}
