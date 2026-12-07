package com.proxy.pay.models;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import com.proxy.pay.entities.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompteExtendedModel {
    private PPEntity personnePTitu;
    private PMEntity personneMTitu;
    private PPEntity personnePMand;
    private NiveauCompteEntity niveauCompte;
    private String compteRib;
    private ModeOuvCompteEntity modeOuvCompte;
    private LocalDate compteOuvDate;
    private String compteIntitule;
    private String compteOuvInfo;
    private StatutCompteEntity statutCompte;
    private DeviseEntity devise;
    private Long compteId;
    private WalletModel wallet;
    private Float compteSolde;
}