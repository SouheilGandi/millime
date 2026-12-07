package com.proxy.pay.models;

import lombok.Data;
import java.time.LocalDate;

@Data
public class StatutWalletModel {

    private Long statutWalletId;

    
    private String statutWalletCode;

    private String statutWalletDsg;

    private Character statutWalletBoolVerrou;



      private String SysUser;
      private String SysAction;
      private String SysAdresseIp;
      private LocalDate SysDate;
          
}
