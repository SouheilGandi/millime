package com.proxy.pay.entities;

public interface IndexedClass {
    Object getField(int index);
    // default Object getField(int index, boolean nullIfNotPresent){
    //     return null;
    // };

    Object getField(int index, boolean nullIfNotPresent);


    void setField(int index, Object value);
    int getFieldsCount();

}

