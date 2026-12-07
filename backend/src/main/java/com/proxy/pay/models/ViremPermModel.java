package com.proxy.pay.models;


import java.time.LocalDateTime;
import lombok.*;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ViremPermModel {  // implements Serializable, IAuditable {

    private Long   viremPermId;

    private String viremPermNo;

    private String viremPermDoRib;

    private String viremPermDoNom;

    private String viremPermDoPrenom;

    private String viremPermBenRib;

    private String viremPermBenNom;

    private String viremPermBenPrenom;

    private float viremPermMont;

    private String deviseCodeNum;

    private String viremPermDateDeb;

    private String viremPermDateFin;

    private String viremPermPeriodicite;

    private String viremPermCreationDate ;
    private String viremPermCanal;

    private String sysUser;

    private String sysAction;

    private String sysAdresseIp;

    private LocalDateTime sysDate;
}
