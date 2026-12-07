package com.proxy.pay.models;

import java.time.LocalDate;

import lombok.Data;

@Data
public class TypeWalletModel {

    private Long typeWalletId;


    private String typeWalletCode;

    private String typeWalletDsg;

    private boolean typeWalletBoolExemptCom;

      private String SysUser;
      private String SysAction;
      private String SysAdresseIp;
      private LocalDate SysDate;
          
}
