package com.proxy.pay.enums;

import com.proxy.pay.exception.MimException;

public enum CritereTypeEnum {
    INVOICES("invoices","objectReference"),
    RECHARGES("recharges","clientCode");

    

    private final String value;
    private final String varRequestName;


    // Constructor
    CritereTypeEnum(String value,String varRequestName) {
        this.value = value;
        this.varRequestName = varRequestName;

    }

    // Method to get the display name
    public String getValue() {
        return value;
    }

    // Method to get the display name
    public String getVarRequestName() {
            return varRequestName;
    }


        // Static method to find a Day by display name
        public static CritereTypeEnum fromValue(String value) {
            for (CritereTypeEnum day : CritereTypeEnum.values()) {
                if (day.value.equalsIgnoreCase(value)) {
                    return day;
                }
            }
            return INVOICES;
           // throw new BusinessException("No enum constant for value " + value);
        }
}