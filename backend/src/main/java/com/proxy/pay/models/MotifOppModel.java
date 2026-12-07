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

public class MotifOppModel {

     private Long motifOppId;

     private String motifOppCode;

     private String motifOppDsg;

   


}
