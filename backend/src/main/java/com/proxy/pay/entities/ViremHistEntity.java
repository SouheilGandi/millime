package com.proxy.pay.entities;


import java.io.Serializable;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;

import jakarta.persistence.*;

import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonIgnore;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Table(name = "zViremHist", 

uniqueConstraints = {
   // @UniqueConstraint(name = "VIREM_UNIQUE_VIREMNO", columnNames = {"zViremHistCreationDate ","zViremHistNo"}),
   // @UniqueConstraint(name = "VIREM_UNIQUE_VIREMDATE", columnNames = {"zViremHistCreationDate ","zViremHistDoRib", "zViremHistMontant", "zViremHistBenRib"}),
})

public class ViremHistEntity implements Serializable, IAuditable,IndexedClass {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "zViremHistId")
    private Long viremHistId;

    // @Override
    // public Object getId() {
    //     return viremHistId;
    // }

    // Foreign Key to StatutViremHist
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xStatutViremIdFk", referencedColumnName = "xStatutViremId")
    private StatutViremEntity statutViremHist;


    @Column(name = "xStatutViremHistCode", length = 8)
    private String statutViremHistCode;

    // Foreign Key to ViremHistPerm
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "zViremPermIdFk", referencedColumnName = "zViremPermId")
    private ViremPermEntity viremHistPerm;

    @Column(name = "zViremHistPermNo", length = 7)
    private String viremHistPermNo;

    @Column(name = "zViremHistSens", length = 10)
    private String viremHistSens;

    @Column(name = "zViremHistCanal", length = 3)
    private String viremHistCanal;        

    ///C'est le No viremHistent à destination SIBTEL si telecompensable
    @Column(name = "zViremHistNo", length = 7)
    private String viremHistNo;

    @NotNull
    @Column(name = "xSwitchPaiCode", length = 8)
    private String switchPaiCode;

    @NotNull
    @Column(name = "xTypeOpCode", length = 8)
    private String typeOpCode;

    @NotNull
    @Column(name = "xTypeOpSwitchPaiCode", length = 8)
    private String typeOpSwitchPaiCode;

    @Column(name = "zViremHistCreationDate ")
    private LocalDate viremHistCreationDate ;

    @NotNull
    @Column(name = "xInsFinDoCodeNum", length = 3)
    private String insFinDoCodeNum;

    @NotNull
    @Column(name = "zViremHistDoRib", length = 20)
    private String viremHistDoRib;

    @NotNull
    @Column(name = "zViremHistDoNom", length = 64)
    private String viremHistDoNom;

    @NotNull
    @Column(name = "xInsFinBenCodeNum", length = 3)
    private String insFinBenCodeNum;

    @NotNull
    @Column(name = "zViremHistBenRib", length = 20)
    private String viremHistBenRib;

    @NotNull
    @Column(name = "zViremHistBenNom", length = 30)
    private String viremHistBenNom;

    @NotNull
    @Column(name = "zViremHistMontant", precision = 15, scale = 0)
    private BigDecimal viremHistMontant;  

    @NotNull
    @Column(name = "xDeviseCodeNum", length = 6) //3
    private String deviseCodeNum;

    @NotNull
    @Column(name = "zViremHistLibelle", length = 45)
    private String viremHistLibelle;

    @Column(name = "zViremHistEcheance", length = 8)
    private LocalDate viremHistEcheance;

    @Column(name = "zViremHistClearingDate", length = 8)
    private String viremHistClearingDate;

    @Column(name = "zViremHistRejetDate", length = 8)
    private String viremHistRejetDate;

    @Column(name = "xMotifRejetCode", length = 8)
    private String motifRejetCode;

    @Column(name = "zViremHistDate ")
    private LocalDate viremHistDate ;


    @Column(name = "zViremHistCreationNo", length = 7)
    private String viremHistCreationNo;


    @Column(name = "zViremHistClearingFileName", length = 64)
    private String viremHistClearingFileName;


    @Column(name = "SysUser", length = 32)
    private String SysUser;
     @Column(name = "SysAction", length = 32)
    private String SysAction;
    @Column(name = "SysAdresseIp", length = 32)
    private String SysAdresseIp;
    @Column(name = "SysDate" )
    private LocalDateTime SysDate;

     // Field getter and setter mappings
    private static final Map<Integer, Function<ViremHistEntity, Object>> getters = new HashMap<>();
    private static final Map<Integer, BiConsumer<ViremHistEntity, Object>> setters = new HashMap<>();

//  Static block to initialize getters and setters using reflection
 static {
    int index = 1;
    for (String fieldName : ViremHistEntityFields.FIELD_TYPES.keySet()) {
        try {
            Method  getterMethod = ViremHistEntity.class.getDeclaredMethod("get" + capitalize(fieldName));
            getters.put(index, entity -> {
                try {
                    return getterMethod.invoke(entity);
                } catch (Exception e) {
                    throw new RuntimeException("Getter invocation failed for " + fieldName, e);
                }
            });

            Method setterMethod = ViremHistEntity.class.getDeclaredMethod("set" + capitalize(fieldName), getterMethod.getReturnType());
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
        Function<ViremHistEntity, Object> getter = getters.get(index);
        if (getter == null) {
            if (nullIfNotPresent) {
                return null; // Return null if the field is not present and the flag is set
            }
            throw new IllegalArgumentException("No getter found for index: " + index);
        }
        return getter.apply(this);
    }

    @Override
    public void setField(int index, Object value) {
        setters.get(index).accept(this, value);
    }
    @Override
    public int getFieldsCount() {
        return ViremHistEntityFields.FIELD_TYPES.size();
    }
    private static String capitalize(String str) {
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }
}
