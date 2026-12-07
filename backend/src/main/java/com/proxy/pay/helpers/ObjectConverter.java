package com.proxy.pay.helpers;


import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;

public class ObjectConverter {

    @SuppressWarnings("unchecked")
    public static <T> T convert(Object x, Class<T> targetType) {
        if (x == null) {
            return null; // Return null if input is null
        }

        try {
            // Handle common type conversions
            if (targetType.isInstance(x)) {
                return (T) x; // No conversion needed
            }

            String stringValue = x.toString();

            if (targetType == String.class) {
                return (T) stringValue;
            } else if (targetType == Integer.class) {
                return (T) Integer.valueOf(stringValue);
            } else if (targetType == Long.class) {
                return (T) Long.valueOf(stringValue);
            } else if (targetType == Double.class) {
                return (T) Double.valueOf(stringValue);
            } else if (targetType == BigDecimal.class) {
                return (T) new BigDecimal(stringValue);
            } else if (targetType == Date.class) {
                // Assuming x is a date string in ISO or epoch milliseconds
                if (x instanceof Long) {
                    return (T) new Date((Long) x);
                } else {
                    return (T) Date.from(LocalDateTime.parse(stringValue, DateTimeFormatter.ISO_DATE_TIME)
                            .atZone(ZoneId.systemDefault()).toInstant());
                }
            } else if (targetType == LocalDateTime.class) {
                // Assuming x is a date string or epoch milliseconds
                if (x instanceof Long) {
                    return (T) LocalDateTime.ofInstant(new Date((Long) x).toInstant(), ZoneId.systemDefault());
                } else {
                    return (T) LocalDateTime.parse(stringValue, DateTimeFormatter.ISO_DATE_TIME);
                }
            }
        } catch (Exception e) {
            // Conversion failed
            return null;
        }

        // Unsupported target type
        return null;
    }

    public static void main(String[] args) {
        // Test cases
        System.out.println(convert("123", Integer.class)); // Output: 123
        System.out.println(convert(123, String.class)); // Output: "123"
        System.out.println(convert("2024-12-04T10:15:30", LocalDateTime.class)); // Output: LocalDateTime representation
        System.out.println(convert(1670351123000L, Date.class)); // Output: Date representation
        System.out.println(convert("invalid", Integer.class)); // Output: null
    }
}
