package com.proxy.pay.models;

import lombok.Data;
import java.time.LocalDate;

@Data
public class CompteModel {

    private Long compteId;

    private Long compteRib;
    private String compteIntitule;

    private Character compteOuvMode;

    private LocalDate compteOuvDate;
    private String compteOuvInfo;
    private Character compteCloMode;
    private LocalDate docInDateExpire;

    private LocalDate compteCloDate;

    private String compteCloMotif;

    private String compteCloInfo;

    private Long compteSolde;

      private String SysUser;
      private String SysAction;
      private String SysAdresseIp;

      private LocalDate SysDate;
      

    private StatutCompteModel statutCompte;

    private DeviseModel devise;

    private NiveauCompteModel niveauCompte;
}
