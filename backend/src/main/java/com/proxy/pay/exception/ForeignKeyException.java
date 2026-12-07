package com.proxy.pay.exception;

public class ForeignKeyException extends MimException {

    private static final long serialVersionUID = -3260745311457353809L;

    public ForeignKeyException(String entityName, String usedBy) {
        super("CRUD", 3, entityName, usedBy); // Use the correct constructor with proper parameters
    }
}