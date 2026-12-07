package com.proxy.pay.refacor;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ContextFlags {

    private boolean bDoClient;
    private boolean bBenClient;
    private boolean bDoPass;
    private boolean bBenPass;
    private boolean bAgent;

    private boolean isAgentDonneur;
    private boolean isAgentBeneficiaire;

    private boolean onus;
}
