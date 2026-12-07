package com.proxy.pay.entities;

import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.proxy.pay.repositories.enc.EncryptionEntityListener;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;
import java.io.Serializable;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

/**
 * The Class PersonnePhysique.
 * 
 * @author brz
 */
@EntityListeners(EncryptionEntityListener.class)
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data 
@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Table(name = "yPp", uniqueConstraints = {
                @UniqueConstraint(name = "UK_NUMPIECE_TYPEPIECE", columnNames = { "yPpPieceIdentiteNo",
                                "xPieceIdentiteIdFk" })
// ,@UniqueConstraint(name = "UK_NUMTEL", columnNames = { "yPpNoTelMobile" })
})

public class PPEntity  implements Serializable {

        private static final long serialVersionUID = 6395640401966812691L;

        @Id
        @Column(name = "yPpId")
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long ppId;

        /** Number of piece. */

        @NotNull
        @Column(name = "yPpPieceIdentiteNo", length = 20)
        private String ppNoPieceIdentite;

        /** Delivery date of the piece. */
        @Column(name = "yPpPieceIdentiteDelivDate")
        private LocalDate ppDateDelivPieceIdentite;

        /*
         */
        /** Delivery Place. */
        @Column(name = "yPpPieceIdentiteDelivLieu", length = 64)
        private String ppLieuDelivPieceIdentite;

        /** Delivery authorithy. */
        @Column(name = "yPpPieceIdentiteAutorite", length = 64)
        private String ppAutoritePieceIdentite;

        /** End of Validity date of the piece. */
        @Column(name = "yPpPieceIdentiteExpireDate")
        private LocalDate ppDateExpirePieceIdentite;
        
//      yPpBoolPep, yPpBoolVip, yPpBoolFatca
        @Column(name = "yPpBoolPep")
        private boolean ppBoolPep;

        @Column(name = "yPpBoolVip")
        private boolean ppBoolVip;

        @Column(name = "yPpBoolFatca")
        private boolean ppBoolFatca;

        @Column(name = "yPpBoolCommerce")
        private boolean ppBoolCommerce;
        
        @NotNull
        @Column(name = "yPpNom", length = 64)
        private String ppNom;

        /** The last name. */
        @NotNull
        @Column(name = "yPpPrenom", length = 64)
        private String ppPrenom;

        /** Alias */
        @Column(name = "yPpAlias", length = 64)
        private String ppAliasFr;

        /** The name. */

        // @Column(name = "yPpNomAr", length = 64)
        // private String ppNomAr;

        // /** The last name. */

        // @Column(name = "yPpPrenomAr", length = 64)
        // private String ppPrenomAr;

        // /** Alias */

        // @Column(name = "yPpAliasAr", length = 64)
        // private String ppAliasAr;

        /** Genre. */
        @NonNull
        @Column(name = "yPpGenre")
        private Character ppGenre;

        /** Birthday. */
        @NonNull
        @Column(name = "yPpNaissanceDate")
        private LocalDate ppDateNaissance;

        /** Birth place */
        @Column(name = "yPpNaissanceLieu", length = 64)
        private String ppLieuNaissance;

        /** The adress Postal. */
        @NonNull
        @Column(name = "yPpAdresse", length = 64)
        private String ppAdresse;

        /** The mail. */
        @Column(name = "yPpEmail", length = 64)
        private String ppEmail;

        /** Mobile Number. */
        @NonNull
        @Column(name = "yPpTelMobileNo", length = 13)
        private String ppNoTelMobile;

        @Column(name = "yPpBoolTun")
        private boolean ppBoolTun;

        @Column(name = "yPpBoolResident")
        private boolean ppBoolResident;

        @Column(name = "yPpBoolHandicapSign")
        private boolean ppBoolHandicap;

        @Column(name = "yPpMotifHandicapSign")
        private String ppMotifHandicap;

        // @Column(name = "yPpBoolAssujettiRs")
        // private boolean ppBoolAssujettiRs;

        @Column(name = "yPpBoolExemptTva")
        private boolean ppBoolExemptTva;

        @Column(name = "yPpExemptTvaDateExpire")
        private LocalDate ppExemptTvaDateExpire;

        @Column(name = "yPpBoolExemptRs")
        private boolean ppBoolExemptRs;

        @Column(name = "yPpExemptRsDateExpire")
        private LocalDate ppExemptRsDateExpire;

        // @Column(name = "yPpBoolAssujettiTva")
        // private boolean ppBoolAssujettiTva;

        @Column(name = "yPpDecesDate")
        @DateTimeFormat(iso = ISO.DATE)
        private LocalDate ppDateDeces;

        /** Info Libre */

        @Column(name = "yPpInfoLibre", length = 64)
        private String ppInfoLibre;
       
       
       @Column(name = "SysUser", length = 32)
      private String SysUser;
     @Column(name = "SysAction", length = 32)
      private String SysAction;
     @Column(name = "SysAdresseIp", length = 32)
      private String SysAdresseIp;
     @Column(name = "SysDate" )
      private LocalDate SysDate;
        

        @JsonIgnoreProperties(value = "personesp", allowSetters = true, allowGetters = false)
        @ManyToOne(fetch = FetchType.LAZY)

        @JoinColumn(name = "xNationaliteIdFk", foreignKey = @ForeignKey(name = "FK_PP_NATIONALITE"), insertable = false, updatable = true)
        private NationaliteEntity nationalite;

        @JsonIgnoreProperties(value = { "personesp" }, allowSetters = true, allowGetters = false)
        @ManyToOne(fetch = FetchType.LAZY)

        @JoinColumn(name = "xProfessionIdFk", foreignKey = @ForeignKey(name = "FK_PP_PROFESSION"), insertable = false, updatable = true)
        private ProfessionEntity profession;

        @JsonIgnoreProperties(value = { "personesp" }, allowSetters = true, allowGetters = false)
        @ManyToOne(fetch = FetchType.LAZY)

        @JoinColumn(name = "xPieceIdentiteIdFk", foreignKey = @ForeignKey(name = "FK_PP_PIECEIDENTITE"), insertable = false, updatable = true)
        private PieceIdentiteEntity pieceIdentite;

        @JsonIgnoreProperties(value = { "docinx", "personnemTitu", "personnepTitu",
                        "personnepMand" }, allowSetters = true, allowGetters = false)
        @OneToMany(mappedBy = "personnepTitu", fetch = FetchType.LAZY)
        @JsonIgnore


        private List<DocInYEntity> dociny;

        @JsonIgnoreProperties(value = { "docinx", "personnemTitu", "personnepTitu",
                        "personnepMand" }, allowSetters = true, allowGetters = false)
        @OneToMany(mappedBy = "personnepMand", fetch = FetchType.LAZY)
        @JsonIgnore


        private List<DocInYEntity> docinyMand;

        @JsonIgnoreProperties(value = { "personnep", "personnem" }, allowSetters = true, allowGetters = false)
        @OneToOne(mappedBy = "personnep", fetch = FetchType.LAZY)
        private AgentEntity agent;

        @JsonIgnoreProperties(value = { "personnepTitu" }, allowSetters = true, allowGetters = false)
        @OneToMany(mappedBy = "personnepTitu", fetch = FetchType.LAZY)
        @JsonIgnore


        private List<DemNewAdrTituEntity> demNewAdrTitus;

        @JsonIgnoreProperties(value = { "personnepMand" }, allowSetters = true, allowGetters = false)
        @OneToMany(mappedBy = "ppTitu", fetch = FetchType.LAZY)
        @JsonIgnore

        private List<DemNewMandEntity> demNewMands;



        @OneToMany(mappedBy = "personnep", fetch = FetchType.LAZY)
        @JsonIgnore

        private List<DemFinActiviteEntity> demFinActivites;



}
