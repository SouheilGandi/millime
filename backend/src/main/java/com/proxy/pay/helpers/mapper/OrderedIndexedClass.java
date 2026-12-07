package com.proxy.pay.helpers.mapper;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;

import com.proxy.pay.entities.IndexedClass;
import com.proxy.pay.entities.ViremEntityFields;

import lombok.Data;

@Data
public class OrderedIndexedClass implements IndexedClass {
    // Field type mappings (populated from structure.txt file)
    private static final Map<String, String> FIELD_TYPES = new LinkedHashMap<>();

    // Field getter and setter mappings
    private static final Map<Integer, Function<OrderedIndexedClass, Object>> getters = new HashMap<>();
    private static final Map<Integer, BiConsumer<OrderedIndexedClass, Object>> setters = new HashMap<>();

    // Instance fields
    private final LinkedHashMap<String, Object> fields;

    // Static block to initialize FIELD_TYPES, getters, and setters
    static {
        initializeFieldTypes("structure.txt"); // Replace with actual path to structure file
        initializeGettersAndSetters();
    }

    // Zero-argument constructor
    public OrderedIndexedClass() {
        // Initialize fields with keys from FIELD_TYPES, all values initially set to
        // null
        this.fields = new LinkedHashMap<>();
        for (String key : FIELD_TYPES.keySet()) {
            fields.put(key, null);
        }
    }

    // Constructor
    public OrderedIndexedClass(LinkedHashMap<String, Object> fields) {
        this.fields = fields;
    }

    // Parse structure file to populate FIELD_TYPES map
    private static void initializeFieldTypes(String filePath) {
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.trim().split(",");// .split("\\s+");
                if (parts.length >= 2) {
                    FIELD_TYPES.put(parts[0], parts[1]); // parts[0] is the label, parts[1] is the type
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Error reading structure file: " + e.getMessage(), e);
        }
    }

    // Static method to initialize getters and setters
    private static void initializeGettersAndSetters() {
        int index = 1;
        for (String label : FIELD_TYPES.keySet()) {
            // Use lambda expressions to access fields by label directly
            getters.put(index, entity -> entity.fields.get(label));
            setters.put(index, (entity, value) -> entity.fields.put(label, value));
            index++;
        }
    }

    // Implement IndexedClass methods using getters and setters maps
    @Override
    public Object getField(int index) {
        Function<OrderedIndexedClass, Object> getter = getters.get(index);
        if (getter == null) {
            throw new IndexOutOfBoundsException("No getter found for index: " + index);
        }
        return getter.apply(this);
    }

    // Implement IndexedClass methods using getters and setters maps
    @Override
    public Object getField(int index,boolean nullIfNotPresent) {
        Function<OrderedIndexedClass, Object> getter = getters.get(index);

        if (getter == null ) {
            if ( nullIfNotPresent)  
                return null;   
            throw new IndexOutOfBoundsException("No getter found for index: " + index);
        }
        return getter.apply(this);
    }

    @Override
    public void setField(int index, Object value) {
        BiConsumer<OrderedIndexedClass, Object> setter = setters.get(index);
        if (setter == null) {
            throw new IndexOutOfBoundsException("No setter found for index: " + index);
        }
        setter.accept(this, value);
    }

    @Override
    public int getFieldsCount() {
        return FIELD_TYPES.size();
    }

    // For debugging purposes, prints the fields in insertion order
    public void printFields() {
        fields.forEach((key, value) -> System.out.println(key + ": " + value));
    }
}
