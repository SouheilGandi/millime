package com.proxy.pay.entities;


import java.io.IOException;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

public class FieldListProcessor {

    private static final String PACKAGE_NAME = "com.proxy.pay.entities"; // Change as needed
    private static final String CLASS_NAME = "ViremEntityFields"; // Change as needed

    public void generateFieldTypes(Class<?> clazz) {
        // Start building the generated class content
        StringBuilder builder = new StringBuilder();
        builder.append("package ").append(PACKAGE_NAME).append(";\n\n");
        builder.append("import java.util.Map;\n");
        builder.append("import java.util.HashMap;\n\n");
        builder.append("public class ").append(CLASS_NAME).append(" {\n");
        builder.append("    public static final Map<String, String> FIELD_TYPES = new HashMap<>();\n\n");

        builder.append("    static {\n");

        // List each field with name and type
        Field[] fields = clazz.getDeclaredFields();
        for (Field field : fields) {
            String fieldName = field.getName();
            String fieldType = field.getType().getSimpleName();
            builder.append("        FIELD_TYPES.put(\"").append(fieldName).append("\", \"")
                   .append(fieldType).append("\");\n");
        }

        // Close the static initializer and class
        builder.append("    }\n");
        builder.append("}\n");

        // Print the generated class content to the console
        System.out.println(builder.toString());
    }

    public static void main(String[] args) {
        FieldListProcessor processor = new FieldListProcessor();

        // Call the generateFieldTypes method with ViremEntity.class for testing
        try {
            processor.generateFieldTypes(ViremEntity.class);
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error generating field types: " + e.getMessage());
        }
    }
}
