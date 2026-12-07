package com.proxy.pay.models;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
public class WalletModel {

    private Long walletId;

    private CompteModel compte;

    private String walletNo;

    private LocalDate walletCreationDate;

    private String walletNoTelGestion;

    private String walletEmailGestion;

    private String walletGesNoTelSecours;

    private String walletEmailSecours;

    private LocalDate walletEcheance;

    private boolean walletBoolDefaut;

    private LocalDate walletDefautDate;

    private LocalDate walletOppDate;

    private StatutWalletModel statutWallet;

    private TypeWalletModel typeWallet;

    private MotifOppModel motifOpp;

    private String SysUser;
    private String SysAction;
    private String SysAdresseIp;
    private LocalDate SysDate;

}
