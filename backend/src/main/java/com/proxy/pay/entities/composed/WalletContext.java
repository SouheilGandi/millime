package com.proxy.pay.entities.composed;


import com.proxy.pay.entities.CompteEntity;
import com.proxy.pay.entities.WalletEntity;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class WalletContext {
    private WalletEntity walletDonneur;
    private WalletEntity walletBeneficiaire;
    private CompteEntity compteDonneur;
    private CompteEntity compteBeneficiaire;
    private boolean bDoPass;
    private boolean bDoClient;
    private boolean bBenClient;
    private boolean bBenPass;

}
