package com.proxy.pay.models;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
public class DemChangeInfosPersoModel {

    //@Column(name = "yWalletSecEmail" , length = 64)
    private String walletEmailSecours;
    //@NonNull
    //@Column(name = "yWalletSecTelMobileNo" , length = 13)
    private String walletGesNoTelSecours;  
    //@NonNull
    //@Column(name = "yWalletGesEmail" , length = 64)
    private String walletEmailGestion;
    // @NonNull
    // @Column(name = "yWalletGesTelMobileNo" , length = 13)
    private String walletNoTelGestion;
    // @NonNull
    // @Column(name = "yPpAdresse", length = 64)
    private String ppAdresse;
    
    //@NotNull
    // @Column(name = "yPpPieceIdentiteNo", length = 20)
    private String ppNoPieceIdentite;
    
    private String pieceIdentiteCode;
  
}
