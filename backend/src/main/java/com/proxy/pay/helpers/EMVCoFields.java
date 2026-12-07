package com.proxy.pay.helpers;

import lombok.extern.slf4j.Slf4j;
import java.nio.charset.StandardCharsets;
import java.util.*;


class FieldDescriptor {
    final String name;
    final String code;
    final String bMandatory;
    final boolean bComposed;
    final List<FieldDescriptor> subFields;

    public FieldDescriptor(String name, String code, String bMandatory, boolean bComposed, List<FieldDescriptor> subFields) {
        this.name = name;
        this.code = code;
        this.bMandatory = bMandatory;
        this.bComposed = bComposed;
        this.subFields = subFields != null ? subFields : new ArrayList<>();
    }

    public FieldDescriptor(String name, String code, String bMandatory, boolean bComposed) {
        this(name, code, bMandatory, bComposed, null);
    }
}

@Slf4j
public class EMVCoFields {

    private static final List<FieldDescriptor> nameNotSpecified = List.of(
            new FieldDescriptor("Globally Unique Identifier", "00", "C", false),
            new FieldDescriptor("Bill identifier", "01", "C", false)
    );

    private static final List<FieldDescriptor> merchantAccountInfoSubFields = List.of(
            new FieldDescriptor("Globally Unique Identifier", "00", "M", false),
            new FieldDescriptor("Affiliation No", "01", "M", false),
            new FieldDescriptor("Wallet ID", "02", "M", false),
            new FieldDescriptor("MerchantMsisdn", "03", "M", false)
    );

    private static final List<FieldDescriptor> additionalDataSubFields = List.of(
            new FieldDescriptor("Bill Number", "01", "C", false),
            new FieldDescriptor("Store Label", "03", "C", false),
            new FieldDescriptor("Payment Code", "05", "O", false),
            new FieldDescriptor("Customer Label", "06", "O", false),
            new FieldDescriptor("Code Service", "08", "C", false),
            new FieldDescriptor("Signature", "99", "O", false)
    );

    private static final List<FieldDescriptor> merchantInfoLangTemplateSubFields = List.of(
            new FieldDescriptor("Language preference", "00", "M", false),
            new FieldDescriptor("Merchant name / Alternate language", "01", "M", false),
            new FieldDescriptor("Merchant city / Alternate language", "02", "O", false)
    );

    public static final List<FieldDescriptor> descriptors = List.of(
            new FieldDescriptor("Payload Format Indicator", "00", "M", false),
            new FieldDescriptor("Point of Initiation Method", "01", "M", false),
            new FieldDescriptor("MerchantAccountInformation", "29", "M", true, merchantAccountInfoSubFields),
            new FieldDescriptor("Merchant Commercial Code", "52", "M", false),
            new FieldDescriptor("Currency Code", "53", "M", false),
            new FieldDescriptor("amount", "54", "C", false),
            new FieldDescriptor("Country Code", "58", "M", false),
            new FieldDescriptor("merchantName", "59", "M", false),
            new FieldDescriptor("Merchant City", "60", "M", false),
            new FieldDescriptor("Additional data", "62", "C", true, additionalDataSubFields),
            new FieldDescriptor("Merchant Information Language Template", "64", "O", true, merchantInfoLangTemplateSubFields),
            new FieldDescriptor("nameNotSpecified", "85", "O", true, nameNotSpecified),
            new FieldDescriptor("CRC", "63", "M", false)
    );

    public static void printFields(String inputString, List<FieldDescriptor> descriptors, int level) {
        int currentIndex = 0;
        int inputLength = inputString.length();
        String indent = "\t".repeat(level);

        while (currentIndex < inputLength) {
            if (currentIndex + 4 > inputLength) {
                log.info("{}Incomplete field at position {}", indent, currentIndex);
                break;
            }

            String header = inputString.substring(currentIndex, currentIndex + 2);
            int fieldLength;
            try {
                fieldLength = Integer.parseInt(inputString.substring(currentIndex + 2, currentIndex + 4));
            } catch (NumberFormatException e) {
                log.info("{}Invalid field length for header {} at position {}", indent, header, currentIndex);
                break;
            }

            if (currentIndex + 4 + fieldLength > inputLength) {
                log.info("{}Incomplete field value for header {} at position {}", indent, header, currentIndex);
                break;
            }

            String fieldValue = inputString.substring(currentIndex + 4, currentIndex + 4 + fieldLength);

            Optional<FieldDescriptor> fieldDescriptor = descriptors.stream().filter(d -> d.code.equals(header)).findFirst();

            if (fieldDescriptor.isEmpty()) {
                log.info("{}Unknown field with header: {}", indent, header);
            } else if (fieldDescriptor.get().bComposed && !fieldDescriptor.get().subFields.isEmpty()) {
                log.info("{}Header: {} (composed field)", indent, fieldDescriptor.get().name);
                printFields(fieldValue, fieldDescriptor.get().subFields, level + 1);
            } else {
                log.info("{}Header: {}, Value: {}", indent, fieldDescriptor.get().name, fieldValue);
            }

            currentIndex += 4 + fieldLength;
        }
    }

    public static Map<String, String> parseFields(String inputString, List<FieldDescriptor> descriptors, int level) {
        int currentIndex = 0;
        int inputLength = inputString.length();
        Map<String, String> result = new HashMap<>();

        while (currentIndex < inputLength) {
            if (currentIndex + 4 > inputLength) {
                result.put("error", "Incomplete field at position " + currentIndex);
                break;
            }

            String header = inputString.substring(currentIndex, currentIndex + 2);
            int fieldLength;
            try {
                fieldLength = Integer.parseInt(inputString.substring(currentIndex + 2, currentIndex + 4));
            } catch (NumberFormatException e) {
                result.put("error", "Invalid field length for header " + header + " at position " + currentIndex);
                break;
            }

            if (currentIndex + 4 + fieldLength > inputLength) {
                result.put("error", "Incomplete field value for header " + header + " at position " + currentIndex);
                break;
            }

            String fieldValue = inputString.substring(currentIndex + 4, currentIndex + 4 + fieldLength);

            Optional<FieldDescriptor> fieldDescriptor = descriptors.stream().filter(d -> d.code.equals(header)).findFirst();

            if (fieldDescriptor.isEmpty()) {
                result.put("Unknown field " + header + " at position " + currentIndex, fieldValue);
            } else if (fieldDescriptor.get().bComposed && !fieldDescriptor.get().subFields.isEmpty()) {
                result.putAll(parseFields(fieldValue, fieldDescriptor.get().subFields, level + 1));
            } else {
                result.put(fieldDescriptor.get().name, fieldValue);
            }

            currentIndex += 4 + fieldLength;
        }

        return result;
    }

    public static boolean verifyCRC(String inputString) {
        int crcIndex = inputString.indexOf("6304");
        if (crcIndex == -1 || crcIndex + 8 != inputString.length()) {
            log.info("Invalid format: CRC not found or incorrect length.");
            return false;
        }

        String dataPart = inputString.substring(0, crcIndex + 4);
        String providedCRC = inputString.substring(crcIndex + 4);

        String calculatedCRC = calculateCRC16(dataPart, 0x1021, 0xFFFF);

        if (providedCRC.equalsIgnoreCase(calculatedCRC)) {
            log.info("CRC verification successful.");
            return true;
        } else {
            log.info("CRC verification failed. Provided CRC: {}, Calculated CRC: {}", providedCRC, calculatedCRC);
            return false;
        }
    }

    private static String calculateCRC16(String data, int polynomial, int initialValue) {
        byte[] bytes = data.getBytes(StandardCharsets.UTF_8);
        int crc = initialValue;

        for (byte b : bytes) {
            crc ^= (b << 8) & 0xFFFF;
            for (int j = 0; j < 8; j++) {
                if ((crc & 0x8000) != 0) {
                    crc = ((crc << 1) ^ polynomial) & 0xFFFF;
                } else {
                    crc = crc << 1;
                }
            }
        }

        return String.format("%04X", crc & 0xFFFF);
    }

    public static void main(String[] args) {
        String sampleInput = "00020101021129370016A00000067701011136040007PTID12345670503HKD01071122590228DUKPT02171320302001PT03011114303";
        
        
        String sampleInput2 =   "0002010102125204231253037885404450058037885905Tarek6005tunis29720015com.DigiPay.www" +
                                "0114522526566622650219100302148009111350003082958652562160506DI9ALP08020064240002" +
                                "FR0105Tarek0205tunis6304EF73";
        
        
        if (verifyCRC(sampleInput)) {
            log.info("CRC is valid.");
        } else {
            log.info("CRC is invalid.");
        }
        printFields(sampleInput, descriptors, 0);
    }
}











