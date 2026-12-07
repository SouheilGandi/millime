package com.proxy.pay.entities;


import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.*;



import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Table(name = "zViremPerm")
public class ViremPermEntity implements Serializable, IAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "zViremPermId")
    private Long viremPermId;

    // @Override
    // public Object getId() {
    //     return viremPermId;
    // }

    @Column(name = "zViremPermCanal", length = 3)
    private String viremPermCanal;    

    @Column(name = "zViremPermNo", length = 7)
    private String viremPermNo;

    @NotNull
    @Column(name = "zViremPermDoRib", length = 20)
    private String viremPermDoRib;

    @NotNull
    @Column(name = "zViremPermDoNom", length = 64)
    private String viremPermDoNom;
    
    @Column(name = "zViremPermDoPrenom", length = 64)
    private String viremPermDoPrenom;

    @NotNull
    @Column(name = "zViremPermBenRib", length = 20)
    private String viremPermBenRib;

    @NotNull
    @Column(name = "zViremPermBenNom", length = 30)
    private String viremPermBenNom;
    
    @Column(name = "zViremPermBenPrenom", length = 30)
    private String viremPermBenPrenom;

    @NotNull
    @Column(name = "zViremPermMont", length = 15)
    private float viremPermMont;


    @NotNull
    @Column(name = "xDeviseCodeNum", length = 6)//3
    private String deviseCodeNum;



    @Column(name = "zViremPermDateDeb")
    private LocalDate viremPermDateDeb;


    @Column(name = "zViremPermDateFin" )
    private LocalDate viremPermDateFin;


    @Column(name = "zViremPermCreationDate")
    private LocalDate viremPermCreationDate;

    @Column(name = "zViremPermPeriodicite", length = 4)
    private String viremPermPeriodicite;



    @Column(name = "sysUser", length = 32)
    private String sysUser;

    @Column(name = "sysAction", length = 32)
    private String sysAction;

    @Column(name = "sysAdresseIp", length = 32)
    private String sysAdresseIp;

    @Column(name = "sysDate")
    private LocalDateTime sysDate;
}
