package com.proxy.pay.config;




import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.fasterxml.jackson.databind.cfg.MapperConfig;
import com.fasterxml.jackson.databind.introspect.AnnotatedField;
import com.fasterxml.jackson.databind.introspect.AnnotatedMethod;
import com.fasterxml.jackson.databind.introspect.AnnotatedParameter;

public class CaseInsensitiveFirstCharNamingStrategy extends PropertyNamingStrategy {

    @Override
    public String nameForField(MapperConfig<?> config, AnnotatedField field, String defaultName) {
        return transformFirstCharToLowerCase(defaultName);
    }

    @Override
    public String nameForGetterMethod(MapperConfig<?> config, AnnotatedMethod method, String defaultName) {
        return transformFirstCharToLowerCase(defaultName);
    }

    @Override
    public String nameForSetterMethod(MapperConfig<?> config, AnnotatedMethod method, String defaultName) {
        return transformFirstCharToLowerCase(defaultName);
    }

    @Override
    public String nameForConstructorParameter(MapperConfig<?> config, AnnotatedParameter ctorParam, String defaultName) {
        return transformFirstCharToLowerCase(defaultName);
    }

    private String transformFirstCharToLowerCase(String name) {
        if (name == null || name.isEmpty()) {
            return name;
        }
        // Transform only the first character to lowercase
        return Character.toLowerCase(name.charAt(0)) + name.substring(1);
    }
}
