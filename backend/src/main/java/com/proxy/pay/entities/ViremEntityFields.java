package com.proxy.pay.entities;

import java.util.Map;
import java.util.HashMap;
import java.util.LinkedHashMap;

public class ViremEntityFields {
    public static final Map<String, String> FIELD_TYPES = new LinkedHashMap<>();
    static {

        FIELD_TYPES.put("viremId",                  "Long");
        FIELD_TYPES.put("statutVirem",              "StatutViremEntity");
        FIELD_TYPES.put("statutViremCode",          "String");
        FIELD_TYPES.put("viremSens",                "String");
        FIELD_TYPES.put("viremCanal",               "String");
        FIELD_TYPES.put("viremNo",                  "String");
        FIELD_TYPES.put("viremDate",                "String");
        FIELD_TYPES.put("viremPerm",                "String");
        FIELD_TYPES.put("viremPermNo",              "String");
        FIELD_TYPES.put("switchPaiCode",            "String");
        FIELD_TYPES.put("typeOpCode",               "String");
        FIELD_TYPES.put("typeOpSwitchPaiCode",      "String");
        FIELD_TYPES.put("viremCreationNo",          "String");
        FIELD_TYPES.put("viremCreationDate",        "LocalDateTime");
        FIELD_TYPES.put("insFinDoCodeNum",          "String");
        FIELD_TYPES.put("viremDoRib",               "String");
        FIELD_TYPES.put("viremDoNom",               "String");
        FIELD_TYPES.put("insFinBenCodeNum",         "String");
        FIELD_TYPES.put("viremBenRib",              "String");
        FIELD_TYPES.put("viremBenNom",              "String");
        FIELD_TYPES.put("viremMontant",             "BigDecimal");
        FIELD_TYPES.put("deviseCodeNum",            "String");
        FIELD_TYPES.put("viremLibelle",             "String");
        FIELD_TYPES.put("viremEcheance",            "String");
        FIELD_TYPES.put("viremClearingDate",        "String");
        FIELD_TYPES.put("viremRejetDate",           "String");
        FIELD_TYPES.put("motifRejetCode",           "String");
        FIELD_TYPES.put("sysUser",                  "String");
        FIELD_TYPES.put("sysAction",                "String");
        FIELD_TYPES.put("sysAdresseIp",             "String");
        FIELD_TYPES.put("sysDate",                  "LocalDateTime");

    }
}