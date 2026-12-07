package com.proxy.pay.refacor;

import java.util.List;

import org.springframework.stereotype.Service;

import com.proxy.pay.entities.composed.InstitutionContext;
import com.proxy.pay.entities.composed.UserContext;
import com.proxy.pay.entities.composed.WalletContext;
import com.proxy.pay.models.Transaction2Model;

@Service
public class TransactionContextResolver {

    public ContextFlags computeContextFlags(Transaction2Model tx,
            UserContext userCtx,
            WalletContext walletCtx,
            InstitutionContext instCtx) {

        boolean bAgent = userCtx.getWalletAgent() != null;
        boolean onus = instCtx.isOnus();
        boolean bDoClient = false;// = walletCtx.getWalletDonneur() != null && !userCtx.isClientMobile();
        boolean bBenClient = false;// = walletCtx.getWalletBeneficiaire() != null;
        boolean bDoPass = false;// = tx.getTransDoPassNomPrenom() != null || tx.getTransDoPassIdent() != null;
        boolean bBenPass = false;// = tx.getTransBenPassNomPrenom() != null || tx.getTransBenPassIdent() != null;

        // Agent as donneur or bénéficiaire
        boolean isAgentDonneur = false;
        boolean isAgentBeneficiaire = false;
        String codeOp = tx.getCodeOperation();

        if (bAgent) {
            isAgentBeneficiaire = List.of("CASHOUT", "TRANFOND", "PAIECOMM").contains(codeOp);
            isAgentDonneur = List.of("CASHIN").contains(codeOp);
        }

        switch (codeOp) {
            case "CASHIN":
                bBenClient = true;
                if (bAgent)
                    bDoClient = true;
                bDoPass = true;
                break;

            case "CASHOUT":
                bDoClient = true;
                if (bAgent)
                    bBenClient = true;
                bBenPass = true;

                break;
            case "TRANFOND":
            case "PAIECOMM":
                isAgentDonneur = bAgent;
                bDoClient = true;
                bBenClient = true;
                break;
                
             case "PAIEMENT":
                isAgentDonneur = bAgent;
                bDoClient = true;
                bBenClient = true;
                break;

            case "MSADISPE":
            case "MSADISPR":
                bDoPass = true;
                bBenPass = true;
                break;

            // default:
            // bDoClient = (walletDonneur != null);
            // bBenClient = (walletBeneficiaire != null);
            // bDoPass = tx.getTransDoPassNomPrenom() != null;
            // bBenPass = tx.getTransBenPassNomPrenom() != null;
        }

        return ContextFlags.builder()
                .bDoClient(bDoClient)
                .bBenClient(bBenClient)
                .bDoPass(bDoPass)
                .bBenPass(bBenPass)
                .bAgent(bAgent)
                .isAgentDonneur(isAgentDonneur)
                .isAgentBeneficiaire(isAgentBeneficiaire)
                .onus(onus)
                .build();
    }
}
