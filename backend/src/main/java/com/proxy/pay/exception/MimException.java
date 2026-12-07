package com.proxy.pay.exception;


import java.util.HashMap;
import java.util.Map;

import lombok.Getter;

@Getter
public class MimException extends Exception {

    private final String[]    customParameters;
    private final String      joinedCustomParameters;

    private final String    famille;
    private final Integer   noOrdre;

    private Map<String, String> infos= new HashMap<>();

    public void addAdditionalInfo(String key, String value) {
        this.infos.put(key, value);
    }

    public MimException(String famille, Integer noOrdre, String... customParameters) {
        super(famille + " "+ noOrdre);

        this.famille=famille;
        this.noOrdre=noOrdre;

        if (customParameters!=null){
           this.joinedCustomParameters = String.join("," , customParameters);
           this.customParameters = customParameters;
        }

        else {
            this.customParameters = null;
            this.joinedCustomParameters = null;

        }

    }

    //for backward compatib
    public MimException(String famille, String... customParameters) {
        super(famille + " 1");

        this.famille=famille;
        this.noOrdre=1;

        if (customParameters!=null){
            this.joinedCustomParameters = String.join("," , customParameters);    
            this.customParameters = customParameters;
        
        }
        else {
            this.customParameters = null;
            this.joinedCustomParameters = null;
        }

    }
}

