package com.proxy.pay.entities;


import java.io.Serializable;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;

import jakarta.persistence.*;

import com.fasterxml.jackson.annotation.*;

import com.fasterxml.jackson.annotation.JsonIgnore;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.proxy.pay.helpers.Tools;
import com.proxy.pay.repositories.enc.EncryptionEntityListener;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@EntityListeners(EncryptionEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Table(name = "zVirem", 

uniqueConstraints = {
   // @UniqueConstraint(name = "VIREM_UNIQUE_VIREMNO", columnNames = {"zViremCreationDate ","zViremNo"}),
    //@UniqueConstraint(name = "VIREM_UNIQUE_VIREMDATE", columnNames = {"zViremPermNo","zViremDoRib", "zViremMontant", "zViremBenRib","zViremEcheance"}),
    @UniqueConstraint(name = "VIREM_UNIQUE_VIREMCLEARING_FILE_NAME", columnNames = {"zViremClearingFileName", "zViremNo", "zViremDoRib", "zViremBenRib", "zViremMontant"}),

})

public class ViremEntity implements Serializable, IAuditable,IndexedClass {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "zViremId")
    private Long viremId;

    // @Override
    // public Object getId() {
    //     return viremId;
    // }

    // Foreign Key to StatutVirem
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "xStatutViremIdFk", referencedColumnName = "xStatutViremId")
    private StatutViremEntity statutVirem;


    @Column(name = "xStatutViremCode", length = 8)
    private String statutViremCode;

    // Foreign Key to ViremPerm
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "zViremPermIdFk", referencedColumnName = "zViremPermId")
    private ViremPermEntity viremPerm;

    @Column(name = "zViremPermNo", length = 7)
    private String viremPermNo;

    @Builder.Default
    @Column(name = "zViremSens", length = 10)
    private String viremSens="Wait";

    @Column(name = "zViremCanal", length = 3)
    private String viremCanal;        

    ///C'est le No virement à destination SIBTEL si telecompensable
    @Column(name = "zViremNo", length = 14)//7
    private String viremNo;

    @NotNull
    @Column(name = "xSwitchPaiCode", length = 8)
    private String switchPaiCode;

    @NotNull
    @Column(name = "xTypeOpCode", length = 16)//8
    private String typeOpCode;

    @NotNull
    @Column(name = "xTypeOpSwitchPaiCode", length = 8)
    private String typeOpSwitchPaiCode;

    @Column(name = "zViremCreationDate ")
    private LocalDate viremCreationDate ;

    @NotNull
    @Column(name = "xInsFinDoCodeNum", length = 3)
    private String insFinDoCodeNum;

    @NotNull
    @Column(name = "zViremDoRib", length = 40)//20
    private String viremDoRib;

    @NotNull
    @Column(name = "zViremDoNom", length = 64)
    private String viremDoNom;

    @NotNull
    @Column(name = "xInsFinBenCodeNum", length = 3)
    private String insFinBenCodeNum;

    @NotNull
    @Column(name = "zViremBenRib", length = 40)//20
    private String viremBenRib;

    @NotNull
    @Column(name = "zViremBenNom", length = 30)
    private String viremBenNom;

    @NotNull
    @Column(name = "zViremMontant", precision = 15, scale = 0)
    private BigDecimal viremMontant;  

    @NotNull
    @Column(name = "xDeviseCodeNum", length = 6)//3
    private String deviseCodeNum;

    @NotNull
    @Column(name = "zViremLibelle", length = 45)
    private String viremLibelle;

    @Column(name = "zViremEcheance")
    private LocalDate viremEcheance;

    @Column(name = "zViremClearingDate", length = 8)
    private String viremClearingDate;

    @Column(name = "zViremRejetDate", length = 8)
    private String viremRejetDate;

    @Column(name = "xMotifRejetCode", length = 8)
    private String motifRejetCode;

    @Column(name = "zViremDate ")
    private LocalDate viremDate ;

    @Column(name = "zViremCreationNo", length = 7)
    private String viremCreationNo;

    @Column(name = "zViremClearingFileName", length = 64)
    private String viremClearingFileName;
    

    


    @Column(name = "SysUser", length = 32)
    private String sysUser;
     @Column(name = "SysAction", length = 32)
    private String sysAction;
    @Column(name = "sysAdresseIp", length = 32)
    private String sysAdresseIp;
    @Column(name = "SysDate" )
    private LocalDateTime sysDate;

     // Field getter and setter mappings
    private static final Map<Integer, Function<ViremEntity, Object>> getters = new HashMap<>();
    private static final Map<Integer, BiConsumer<ViremEntity, Object>> setters = new HashMap<>();

//  Static block to initialize getters and setters using reflection
 static {
    int index = 1;
    for (String fieldName : ViremEntityFields.FIELD_TYPES.keySet()) {
        try {
            Method  getterMethod = ViremEntity.class.getDeclaredMethod("get" + capitalize(fieldName));
            getters.put(index, entity -> {
                try {
                    return getterMethod.invoke(entity);
                } catch (Exception e) {
                    throw new RuntimeException("Getter invocation failed for " + fieldName, e);
                }
            });

            Method setterMethod = ViremEntity.class.getDeclaredMethod("set" + capitalize(fieldName), getterMethod.getReturnType());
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
        Function<ViremEntity, Object> getter = getters.get(index);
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
        LocalDate date=null;
        LocalDate bigdecimal=null;

        if (value.getClass()==java.util.Date.class)
            value=LocalDate.ofInstant(((java.util.Date)value).toInstant(), ZoneId.systemDefault());

        // if (value.getClass()==java.math.BigDecimal.class)
        //     bigdecimal=LocalDate.ofInstant(((java.util.Date)value).toInstant(), ZoneId.systemDefault());

        setters.get(index).accept(this,value);
    }

    @Override
    public int getFieldsCount() {
        return ViremEntityFields.FIELD_TYPES.size();
    }

    private static String capitalize(String str) {
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }


}
