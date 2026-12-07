package com.proxy.pay.models;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
public class MessageErreurModel {
    
    private Long xMessageErreurId;

    private String xMessageCode;

    private String xMessageErreurLangue;

    private String xMessageErreurDsg;
}
