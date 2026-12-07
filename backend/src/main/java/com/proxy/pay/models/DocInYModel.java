package com.proxy.pay.models;

import java.time.LocalDate;

public class DocInYModel {
    private Long docInId;

   private LocalDate docInDateDelivrance;
   private LocalDate docInDateExpire;
   private String docInImageScan;
   private LocalDate docInDateEffet;
   private LocalDate docInDateRelance;
   private String SysUser;
   private String SysAction;
   private LocalDate SysDate;


   private DocInModel docinxModel;
   private PpModel personnepModel;
   private PmModel personnemModel;
}
