package com.proxy.pay.entities;

import java.util.Map;
import java.util.HashMap;
import java.util.LinkedHashMap;

public class ViremHistEntityFields {
    public static final Map<String,                                   String> FIELD_TYPES = new LinkedHashMap<>();
static {
       
        FIELD_TYPES.put("viremHistId",                                   "Long");
        FIELD_TYPES.put("statutViremHist",                                   "StatutViremEntity");
        FIELD_TYPES.put("statutViremHistCode",                                   "String");
        FIELD_TYPES.put("viremHistSens",                                   "String");
        FIELD_TYPES.put("viremHistCanal",                                   "String");
        FIELD_TYPES.put("viremHistNo",                                   "String");
        FIELD_TYPES.put("viremHistDate",                                   "String");
        FIELD_TYPES.put("viremHistPerm",                                   "String");
        FIELD_TYPES.put("viremHistPermNo",                                   "String");
        FIELD_TYPES.put("switchPaiCode",                                   "String");
        FIELD_TYPES.put("typeOpCode",                                   "String");        
        FIELD_TYPES.put("typeOpSwitchPaiCode",                                   "String");
        FIELD_TYPES.put("viremHistCreationNo",                                   "String");  
        FIELD_TYPES.put("viremHistCreationDate",                                   "LocalDateTime");
        FIELD_TYPES.put("insFinDoCodeNum",                                   "String");
        FIELD_TYPES.put("viremHistDoRib",                                   "String");
        FIELD_TYPES.put("viremHistDoNom",                                   "String");
        FIELD_TYPES.put("insFinBenCodeNum",                                   "String");
        FIELD_TYPES.put("viremHistBenRib",                                   "String");
        FIELD_TYPES.put("viremHistBenNom",                                   "String");
        FIELD_TYPES.put("viremHistMontant",                                   "BigDecimal");
        FIELD_TYPES.put("deviseCodeNum",                                   "String");
        FIELD_TYPES.put("viremHistLibelle",                                   "String");
        FIELD_TYPES.put("viremHistEcheance",                                   "String");
        FIELD_TYPES.put("viremHistClearingDate",                                   "String");
        FIELD_TYPES.put("viremHistRejetDate",                                   "String");
        FIELD_TYPES.put("motifRejetCode",                                   "String");
        FIELD_TYPES.put("sysUser",                                   "String");
        FIELD_TYPES.put("sysAction",                                   "String");
        FIELD_TYPES.put("sysAdresseIp",                                   "String");
        FIELD_TYPES.put("sysDate",                                   "LocalDateTime");

    }
}
