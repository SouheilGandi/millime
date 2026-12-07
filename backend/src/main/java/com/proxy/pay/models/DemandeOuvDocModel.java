package com.proxy.pay.models;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
public class DemandeOuvDocModel {

    
     private Long demandeOuvDocId;

    private byte[] demandeOuvDocImageScan;

    private String demandeOuvDocFileName;

    
    private DemandeOuvCompteTmpModel demandeOuvCompteTmp;


      private String SysUser;
      private String SysAction;
      private String SysAdresseIp;
      private LocalDate SysDate;
      



}
