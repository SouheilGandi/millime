package com.proxy.pay.entities;


import java.io.Serializable;

import java.time.LocalDate;

import jakarta.persistence.*;
import lombok.Data;

import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * The Class Activity.
 * 
 * @author brz
 */

@Data // setter & getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Table(name = "yBlackList")
public class BlackListEntity implements Serializable {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "yBlackListId")
	private Long blackListId;

    @JsonIgnoreProperties(value = { "personesp" }, allowSetters = true, allowGetters = false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xPieceIdentiteIdFk",foreignKey=@ForeignKey(name="FK_BLACKL_PIECEID") , insertable = false, updatable = true)
    private PieceIdentiteEntity pieceIdentite;


    @NotNull
    @Column(name = "yBlackListPieceIdentiteNo", length = 20)
    private String blackListPieceIdentiteNo;

	@NotNull
	@Column(name = "yBlackListNom",length=64)
	private String blackListNom;

	@NotNull
	@Column(name = "yBlackListPrenom",length=64)
	private String blackListPrenom;

    //@NonNull
    @Column(name = "yBlackListNaissanceDate")
    private LocalDate blackListNaissanceDate;

    //@NonNull
    @Column(name = "yBlackListNaissanceLieu", length = 64)
    private String blackListNaissanceLieu;

    //@NonNull
    @Column(name = "yBlackListAdresse", length = 64)
    private String blackListAdresse;


    //@NonNull
    @Column(name = "yBlackListJutif", length = 64)
    private String blackListJutif;

    //@NonNull
    @Column(name = "yBlackListDate")
    private LocalDate blackListDate;

    //@NonNull
    @Column(name = "yBlackListDecision", length = 20)
    private String blackListDecision;




    //@NonNull
    @Column(name = "yBlackListPubWebDate")
    private LocalDate blackListPubWebDate;


    //@NonNull
    @Column(name = "yBlackListMajDate")
    private LocalDate blackListMajDate;


    //@NonNull
    @Column(name = "yBlackListImportDate")
    private LocalDate blackListImportDate;



    @JsonIgnoreProperties(value = "blacklist", allowSetters = true, allowGetters = false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xNationaliteIdFk",foreignKey=@ForeignKey(name="FK_BLACKL_NAT") , insertable = false, updatable = true)
    private NationaliteEntity nationalite;

    @Column(name = "SysUser", length = 32)
      private String SysUser;
     @Column(name = "SysAction", length = 32)
      private String SysAction;
     @Column(name = "SysAdresseIp", length = 32)
      private String SysAdresseIp;
     @Column(name = "SysDate" )
      private LocalDate SysDate;
    

}
//yBlackListId xPieceIdentiteIdFk yBlackListPieceIdentiteNo yBlackListNom yBlackListPrenom yBlackListNaissanceDate yBlackListNaissanceLieu yBlackListAdresse
//xNationaliteIdFk yBlackListJutif yBlackListDate yBlackListDecision yBlackListPubWebDate yBlackListMajDate yBlackListImportDate SysUser SysAction SysDate