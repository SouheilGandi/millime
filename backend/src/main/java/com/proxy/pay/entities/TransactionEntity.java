package com.proxy.pay.entities;

import java.io.Serializable;
import java.lang.reflect.Method;
import java.math.BigDecimal;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;

import jakarta.persistence.*;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.proxy.pay.repositories.enc.EncryptionEntityListener;

import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * The Class Transaction.
 * 
 * @author brz
 */
// @EntityListeners(EncryptionEntityListener.class)
// @GenerateFieldList
@Data // setter & getter

@AllArgsConstructor
@Builder
@Entity
// @JsonInclude(JsonInclude.Include.NON_EMPTY)
@Table(name = "zTrans")
public class TransactionEntity implements Serializable, IAuditable, IndexedClass {

    // 73 xUniteGestionReceiverIdFk
    // 74 xUniteGestionReceiverCode
    // 75 yAgentPaiReceiverIdFk
    // 76 yAgentPaiReceiverInsFinCode
    // 77 yAgentPaiReceiverRegulateurCode

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "zTransId")
    private Long transId;

    @Column(name = "xStatutTransCode", length = 8)
    private String statutTransCode;

    @NotNull
    @Column(name = "zTransRef", length = 60) // 30
    private String transRef;

    @NotNull
    @Column(name = "zTransDate")
    private LocalDateTime transDate;

    @Column(name = "xInsFinProviderCodeNum", length = 3)
    private String insFinProviderCodeNum;

    @Column(name = "xInsFinProviderCodeAlpha", length = 8)
    private String insFinProviderCodeAlpha;

    @Column(name = "zTransProviderPaymentReference", length = 12) // 6
    private String transProviderPaymentReference;

    @Column(name = "zTransProviderChannel", length = 3)
    private String transProviderChannel;

    @Column(name = "xUniteGestionProviderCode", length = 8)
    private String uniteGestionProviderCode;

    @Column(name = "yAgentPaiProviderInsFinCode", length = 20)
    private String agentPaiProviderInsFinCode;

    @Column(name = "yAgentPaiProviderRegulateurCode", length = 20)
    private String agentPaiProviderRegulateurCode;

    @Column(name = "zTransProviderTerminalNo", length = 8)
    private String transProviderTerminalNo;

    @Column(name = "zTransDoPassTelMobileNo", length = 26) // 13
    private String transDoPassTelMobileNo;

    @Column(name = "xTypePieceIdentDoPassCode", length = 16) // 8
    private String typePieceIdentDoPassCode;

    @Column(name = "zTransDoPassPieceIdentNo", length = 20)
    private String transDoPassPieceIdentNo;

    @Column(name = "zTransDoPassNom", length = 64)
    private String transDoPassNom;

    @Column(name = "zTransDoPassPrenom", length = 64)
    private String transDoPassPrenom;

    @Column(name = "zTransDoClientTelMobileno", length = 26) // 13
    private String transDoClientTelMobileno;

    @Column(name = "zTransDoClientWalletNo", length = 38)
    private String transDoClientWalletNo;

    @Column(name = "zTransDoClientRib", length = 40)
    private String transDoClientRib;

    @Column(name = "zTransDoClientSoldeAvant", precision = 19, scale = 0)
    private BigDecimal transDoClientSoldeAvant;

    @Column(name = "zTransDoClientSoldeApres", precision = 19, scale = 0)
    private BigDecimal transDoClientSoldeApres;

    @Column(name = "zTransDoClientLettrageInfo", length = 64)
    private String transDoClientLettrageInfo;

    @Column(name = "xTypeOpCode", length = 8)
    private String typeOpCode;
    @Column(name = "xTypeOpSwitchPaiSibtelCode", length = 8)
    private String typeOpSwitchPaiSibtelCode;
    @Column(name = "xTypeOpSwitchPaiClearingCode", length = 8)
    private String typeOpSwitchPaiClearingCode;

    @Column(name = "zTransTypeOpLibLong")
    private String transTypeOpLibLong;


//    @Column(name = "zTransTypeOpSwitchPaiCode", length = 8)
//    private String transTypeOpSwitchPaiCode;

    @Column(name = "xTypeOpSwitchPaiSmtApiCode", length = 8)
    private String typeOpSwitchPaiSmtApiCode;

    @Column(name = "zTransTypeOpRef")
    private String transTypeOpRef;

    @Column(name = "zTransGuichetierMatricule", length = 20)
    private String transGuichetierMatricule;

    @Column(name = "zTransCaissierMatricule", length = 20)
    private String transCaissierMatricule;

    @Column(name = "zTransCaisseNo", length = 20)
    private String transCaisseNo;

    @Column(name = "zTransDate2V")
    private LocalDateTime transDate2V;

    @Column(name = "zTransJetonEmisNo", length = 40) // 20
    private String transJetonEmisNo;

    @Column(name = "zTransJetonEmisExpireDate")
    private LocalDateTime transJetonEmisExpireDate;

    @Column(name = "zTransJetonRecuNo", length = 20)
    private String transJetonRecuNo;

    @Column(name = "zTransTypeOpLibCourt", length = 32) // 16
    private String transTypeOpLibCourt;

    @Column(name = "xFacturierCode", length = 16)
    private String facturierCode;

    @Column(name = "xCritereCode", length = 16)
    private String critereCode;

    @Column(name = "zTransFacturierCritereValue", length = 64)
    private String transFacturierCritereValue;

    @Column(name = "xAgregateurCode", length = 8)
    private Long agregateurCode;

    @Column(name = "zTransInfoLibre", length = 64)
    private String transInfoLibre;

    @Column(name = "zTransQrcode", length = 1024) // 512
    private String transQrcode;

    @Column(name = "zTransMontNominal", precision = 19, scale = 0)
    private BigDecimal transMontNominal;

    @Column(name = "xDeviseCodeNum", length = 6) // 3
    private String deviseCodeNum;

    @Column(name = "xDeviseCodeAlpha", length = 6) // 3
    private String deviseCodeAlpha;

    @Builder.Default
    @Column(name = "xTypeOpBoolQuiPaieCom", length = 12) // 8
    private String typeOpBoolQuiPaieCom = "NONE";

    @Column(name = "zTransCommTtc", precision = 19, scale = 0)
    private BigDecimal transCommTtc;

    @Column(name = "zTransCommTva", precision = 19, scale = 0)
    private BigDecimal transCommTva;

    @Column(name = "zTransCommHt", precision = 19, scale = 0)
    private BigDecimal transCommHt;

    @Builder.Default
    @Column(name = "zTransCommSwitchPai", precision = 19, scale = 0)
    private BigDecimal transCommSwitchPai = BigDecimal.valueOf(0);

    @Builder.Default
    @Column(name = "zTransCommInterchangeIn", precision = 19, scale = 0)
    private BigDecimal transCommInterchangeIn = BigDecimal.valueOf(0);

    @Builder.Default
    @Column(name = "zTransCommAgentPai", precision = 19, scale = 0)
    private BigDecimal transCommAgentPai = BigDecimal.valueOf(0);

    @Column(name = "zTransComptableDate")
    private LocalDate transComptableDate;

    @Column(name = "zTransValeurDate")
    private LocalDate transValeurDate;

    @Column(name = "xInsFinReceiverCodeNum", length = 3)
    private String insFinReceiverCodeNum;

    @Column(name = "xInsFinReceiverCodeAlpha", length = 8)
    private String insFinReceiverCodeAlpha;

    @Column(name = "zTransReceiverPaymentReference", length = 12)
    private String transReceiverPaymentReference;

    // @Column(name = "xUniteGestionReceiverCode",length = 8)
    // private String uniteGestionReceiverCode;

    // @Column(name = "yAgentPaiReceiverInsFinCode",length = 20)
    // private String agentPaiReceiverInsFinCode;

    // @Column(name = "yAgentPaiReceiverRegulateurCode",length = 20)
    // private String agentPaiReceiverRegulateurCode;

    @Column(name = "zTransBenClientTelMobileNo", length = 26) // 13
    private String transBenClientTelMobileNo;

    @Column(name = "zTransBenClientWalletNo", length = 38)
    private String transBenClientWalletNo;

    @Column(name = "zTransBenClientRib", length = 40)
    private String transBenClientRib;

    @Column(name = "zTransBenClientSoldeAvant", precision = 19, scale = 0)
    private BigDecimal transBenClientSoldeAvant;

    @Column(name = "zTransBenClientSoldeApres", precision = 19, scale = 0)
    private BigDecimal transBenClientSoldeApres;

    @Column(name = "zTransBenPassTelMobileNo", length = 26) // 13
    private String transBenPassTelMobileNo;

    @Column(name = "xTypePieceIdentBenPassCode", length = 16) // 8
    private String typePieceIdentBenPassCode;

    @Column(name = "zTransBenPassPieceIdentNo", length = 20) // 10
    private String transBenPassPieceIdentNo;

    @Column(name = "zTransBenPassNom", length = 64)
    private String transBenPassNom;

    @Column(name = "zTransBenPassPrenom", length = 64)
    private String transBenPassPrenom;

    @Column(name = "xSwitchPaiCode", length = 8)
    private String switchPaiCode;

    @Column(name = "zTransSwitchPaiTransNo", length = 30)
    private String transSwitchPaiTransNo;

    @Column(name = "zTransSwitchPaiTransDate", length = 8)
    private LocalDate transSwitchPaiTransDate;

    @Column(name = "zTransSwitchPaiRetourCode", length = 8)
    private String transSwitchPaiRetourCode;

    @Column(name = "zTransClearingDate", length = 8)
    private String transClearingDate;

    @Column(name = "zTransClearingFileName", length = 64)
    private String transClearingFileName;

//    @Column(name = "zTransClearingMontNominal", precision = 19, scale = 0)
//    private BigDecimal transClearingMontNominal;

    @Column(name = "zTransClearingInMontant", precision = 19, scale = 0)
    private BigDecimal transClearingInMontant;

//    @Column(name = "zTransClearingCommInterchange", precision = 19, scale = 0)
//    private BigDecimal transClearingCommInterchange;
@Column(name = "zTransClearingOutMontant", precision = 19, scale = 0)
private BigDecimal transClearingOutMontant;

    @Column(name = "xMotifRejetCode", length = 8)
    private String motifRejetCode;

    // //@NotNull
    // @Column(name = "zTransPprDonneur",length = 9)
    // private String transPprDonneur;

    // //@NotNull
    // @Column(name = "zTransPprBeneficiaire",length = 9)
    // private String transPprBeneficiaire;

    // //@NotNull
    // @Column(name = "zTransRprDonneur",length = 9)
    // private String transRprDonneur;

    // //@NotNull
    // @Column(name = "zTransRprBeneficiaire",length = 9)
    // private String transRprBeneficiaire;
    @Column(name = "zTransUseCase", length = 32) // 20
    private String transUseCase;
    @Column(name = "zTransDoPassRib", length = 40) // 20
    private String transDoPassRib;

    @Column(name = "zTransBenPassRib", length = 40) // 20
    private String transBenPassRib;

    @Column(name = "zTransCaisseSoldeAvant", precision = 19, scale = 0)
    private BigDecimal transCaisseSoldeAvant;

    @Column(name = "zTransCaisseSoldeApres", precision = 19, scale = 0)
    private BigDecimal transCaisseSoldeApres;

    ////
    // xFacturierIdFk
    // xCritereIdFk
    // xAgregateurIdFk
    // yWalletDoClientIdFk
    // yCompteDoClientIdFk
    // yWalletBenClientIdFk
    // yCompteBenClientIdFk

    // zTransCommDoTtc
    // zTransCommBenTtc
    // zTransCommInterchangeOut
    // zTransCommSwitchAgregateur
    // zTransCommNet
    // yCaisseIdFk
    // zTransMiseDispoCompte
    // zTransMiseDispoSoldeAvant
    // zTransMiseDispoSoldeApres
    // zTransClearingInCompte
    // zTransClearingInSoldeAvant
    // zTransClearingInSoldeApres
    // zTransClearingOutCompte
    // zTransClearingOutSoldeAvant
    // zTransClearingOutSoldeApres
    /////
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xFacturierIdFk", insertable = false, updatable = true)
    private FacturierEntity facturier;

    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xCritereIdFk", insertable = false, updatable = true)
    private CritereEntity critere;

    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xAgregateurIdFk", insertable = false, updatable = true)
    private AgregateurEntity agregateur;

    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "yWalletDoClientIdFk", insertable = false, updatable = true)
    private WalletEntity walletDoClient;

    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "yCompteDoClientIdFk", insertable = false, updatable = true)
    private CompteEntity compteDoClient;

    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "yWalletBenClientIdFk", insertable = false, updatable = true)
    private WalletEntity walletBenClient;

    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "yCompteBenClientIdFk", insertable = false, updatable = true)
    private CompteEntity compteBenClient;

    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "yCaisseIdFk", insertable = false, updatable = true)
    private CaisseEntity caisse;

    @Column(name = "zTransCommDoTtc", precision = 19, scale = 0)
    private BigDecimal transCommDoTtc;

    @Column(name = "zTransCommBenTtc", precision = 19, scale = 0)
    private BigDecimal transCommBenTtc;

    @Column(name = "zTransCommInterchangeOut", precision = 19, scale = 0)
    private BigDecimal transCommInterchangeOut;

    @Column(name = "zTransCommSwitchAgregateur", precision = 19, scale = 0)
    private BigDecimal transCommSwitchAgregateur;

    @Column(name = "zTransCommNet", precision = 19, scale = 0)
    private BigDecimal transCommNet;

    @Column(name = "zTransMiseDispoCompte", precision = 19, scale = 0)
    private Integer transMiseDispoCompte;

    @Column(name = "zTransRechargeCompte", precision = 19, scale = 0)
    private Integer transRechargeCompte;

    @Column(name = "zTransMiseDispoSoldeAvant", precision = 19, scale = 0)
    private BigDecimal transMiseDispoSoldeAvant;
    @Column(name = "zTransMiseDispoSoldeApres", precision = 19, scale = 0)
    private BigDecimal transMiseDispoSoldeApres;

    @Column(name = "zTransRechargeSoldeAvant", precision = 19, scale = 0)
    private BigDecimal transRechargeSoldeAvant;

    @Column(name = "zTransRechargeSoldeApres", precision = 19, scale = 0)
    private BigDecimal transRechargeSoldeApres;

    @Column(name = "zTransClearingInCompte", precision = 19, scale = 0)
    private String transClearingInCompte;
    @Column(name = "zTransClearingInSoldeAvant", precision = 19, scale = 0)
    private BigDecimal transClearingInSoldeAvant;
    @Column(name = "zTransClearingInSoldeApres", precision = 19, scale = 0)
    private BigDecimal transClearingInSoldeApres;

    @Column(name = "zTransClearingOutCompte", precision = 19, scale = 0)
    private String transClearingOutCompte;

    @Column(name = "zTransClearingOutSoldeAvant", precision = 19, scale = 0)
    private BigDecimal transClearingOutSoldeAvant;
    @Column(name = "zTransClearingOutSoldeApres", precision = 19, scale = 0)
    private BigDecimal transClearingOutSoldeApres;

    ////

    @JsonIgnoreProperties(value = { "transactions" }, allowSetters = true, allowGetters = false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xStatutTransIdFk", insertable = false, updatable = true)
    private StatutTransEntity statutTrans;

    @JsonIgnoreProperties(value = { "transactionProviders" }, allowSetters = true, allowGetters = false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xInsFinProviderIdFk", insertable = false, updatable = true)
    private InsFinEntity insFinProvider;

    @JsonIgnoreProperties(value = { "transactionProviders" }, allowSetters = true, allowGetters = false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xUniteGestionProviderIdFk", insertable = false, updatable = true)
    private UniteGestionEntity uniteGestionProvider;

    @JsonIgnoreProperties(value = { "transactionProviders" }, allowSetters = true, allowGetters = false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "yAgentPaiProviderIdFk", insertable = false, updatable = true)
    private AgentEntity agentPaiProvider;

    @JsonIgnoreProperties(value = { "transactionDoPasss" }, allowSetters = true, allowGetters = false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xTypePieceIdentDoPassIdFk", insertable = false, updatable = true)
    private PieceIdentiteEntity typePieceIdentDoPass;

    @JsonIgnoreProperties(value = { "transactions" }, allowSetters = true, allowGetters = false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xTypeOpIdFk", insertable = false, updatable = true)
    private TypeOpEntity typeOperation;

    @JsonIgnoreProperties(value = { "transactions" }, allowSetters = true, allowGetters = false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xFacturierCritereIdFk", insertable = false, updatable = true)
    private FacturierCritereEntity facturierCritere;

    @JsonIgnoreProperties(value = { "transactions" }, allowSetters = true, allowGetters = false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xDeviseIdFk", insertable = false, updatable = true)
    private DeviseEntity devise;

    @JsonIgnoreProperties(value = { "transactionReceivers" }, allowSetters = true, allowGetters = false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xInsFinReceiverIdFk", insertable = false, updatable = true)
    private InsFinEntity insFinReceiver;

    // @JsonIgnoreProperties(value={"transactionReceivers"}, allowSetters=true,
    // allowGetters=false)
    // @ManyToOne(fetch = FetchType.LAZY)
    // @JoinColumn(name = "xUniteGestionReceiverIdFk",insertable = false,
    // updatable=true)
    // private UniteGestionEntity uniteGestionReceiver;

    // @JsonIgnoreProperties(value={"transactionReceivers"}, allowSetters=true,
    // allowGetters=false)
    // @ManyToOne(fetch = FetchType.LAZY)
    // @JoinColumn(name = "yAgentPaiReceiverIdFk",insertable = false,
    // updatable=true)
    // private AgentEntity agentPaiReceiver;

    @JsonIgnoreProperties(value = { "transactionBenPasss" }, allowSetters = true, allowGetters = false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xTypePieceIdentBenPassIdFk", insertable = false, updatable = true)
    private PieceIdentiteEntity typePieceIdentBenPass;

    @JsonIgnoreProperties(value = { "transactions" }, allowSetters = true, allowGetters = false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xSwitchPaiIdFk", insertable = false, updatable = true)
    private SwitchEntity switchPai;

    @JsonIgnoreProperties(value = { "transactions" }, allowSetters = true, allowGetters = false)
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xMotifRejetIdFk", insertable = false, updatable = true)
    private MotifRejetEntity motifRejet;

    @OneToMany(mappedBy = "transaction", fetch = FetchType.LAZY)
    @JsonIgnore

    private List<CommEntity> commissions;

    @OneToMany(mappedBy = "transaction", fetch = FetchType.LAZY)
    @JsonIgnore

    private List<EcritureEntity> ecritures;

    @OneToMany(mappedBy = "trans", fetch = FetchType.LAZY)
    @JsonIgnore

    private List<ReclamEntity> reclams;

    @OneToMany(mappedBy = "transRecu", fetch = FetchType.LAZY)
    @JsonIgnore

    private List<MiseDispoEntity> MiseDispoRecus;

    @OneToMany(mappedBy = "transEmis", fetch = FetchType.LAZY)
    @JsonIgnore

    private List<MiseDispoEntity> MiseDispoEmis;

    @Column(name = "SysUser", length = 32)
    private String SysUser;
    @Column(name = "SysAction", length = 32)
    private String SysAction;
    @Column(name = "SysAdresseIp", length = 32)
    private String SysAdresseIp;
    @Column(name = "SysDate")
    private LocalDateTime SysDate;

    public TransactionEntity() {
        this.transCommSwitchPai = BigDecimal.valueOf(0);
        this.transCommInterchangeIn = BigDecimal.valueOf(0);
        this.transCommAgentPai = BigDecimal.valueOf(0);
        this.typeOpBoolQuiPaieCom = "NONE";

    }

    // Field getter and setter mappings
    private static final Map<Integer, Function<TransactionEntity, Object>> getters = new HashMap<>();
    private static final Map<Integer, BiConsumer<TransactionEntity, Object>> setters = new HashMap<>();

    // Static block to initialize getters and setters using reflection
    static {
        int index = 1;
        for (String fieldName : TransactionEntityFields.FIELD_TYPES.keySet()) {
            try {
                Method getterMethod = TransactionEntity.class.getDeclaredMethod("get" + capitalize(fieldName));
                getters.put(index, entity -> {
                    try {
                        return getterMethod.invoke(entity);
                    } catch (Exception e) {
                        throw new RuntimeException("Getter invocation failed for " + fieldName, e);
                    }
                });

                Method setterMethod = TransactionEntity.class.getDeclaredMethod("set" + capitalize(fieldName),
                        getterMethod.getReturnType());
                setters.put(index, (entity, value) -> {
                    try {
                        setterMethod.invoke(entity, value);
                    } catch (Exception e) {
                        throw new RuntimeException("Setter invocation failed for " + fieldName, e);
                    }
                });
            } catch (NoSuchMethodException e) {
                throw new RuntimeException("No getter or setter found for field: " + fieldName, e);
            }
            index++;
        }
    }

    // Implement IndexedClass methods
    @Override
    public Object getField(int index) {
        return getters.get(index).apply(this);
    }

    @Override
    public Object getField(int index, boolean nullIfNotPresent) {

        return getters.get(index).apply(this);
    }

    @Override
    public void setField(int index, Object value) {
        setters.get(index).accept(this, value);
    }

    @Override
    public int getFieldsCount() {
        return TransactionEntityFields.FIELD_TYPES.size();
    }

    private static String capitalize(String str) {
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }

}
