package com.proxy.pay.helpers;

import java.io.*;
import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.nio.file.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

import com.proxy.pay.config.Constantes;
import com.proxy.pay.config.ExceptionConstantes;
import com.proxy.pay.exception.MimException;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Data
public class FixedLengthFileManager {
    private int recordLength;
    private boolean hasHeader;
    
    private Charset encoding;
    private List<ColumnDefinition> columns;
    private List<ColumnDefinition> headers;

    private int gLineLength; // Global line length
    private String fileOutputName;

    private Map<Integer, String> altMap =  new HashMap<>(Constantes.Virement.mapEnvDetail);
    private Map<Integer, String> altHeaderMap = new HashMap<>(Constantes.Virement.mapEnvGlobal);

    private Map<String, Object> requiredDetailfieldValuesMap;

    public FixedLengthFileManager(String configFile, String structureFile) throws IOException {
        columns = new ArrayList<>();
        loadConfig(configFile);
        columns = loadStructureFile("structure.txt");
        headers = loadStructureFile("hstructure.txt");
        calculateRecordLength();

    }

    private void loadConfig(String configFile) throws IOException {
        Properties config = new Properties();
        try (InputStream input = new FileInputStream(configFile)) {
            config.load(input);
            this.hasHeader = Boolean.parseBoolean(config.getProperty("hasHeader", "true"));
            this.encoding = Charset.forName(config.getProperty("encoding", "UTF-8"));
            this.gLineLength = Integer.parseInt(config.getProperty("gLineLength"));
            this.fileOutputName = config.getProperty("fileOutputName");
        }
    }

    private List<ColumnDefinition> loadStructureFile(String structureFile) throws IOException {
        List<ColumnDefinition> _columns = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(structureFile), encoding)) {
            int totalFieldLength = 0;
            String line;
            int index = 1;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length < 3) {
                    throw new IllegalArgumentException("Invalid structure file format");
                }
                String name = parts[0];
                String type = parts[1];
                int length = Integer.parseInt(parts[2]);
                String format = parts.length > 3 ? parts[3] : null;

                _columns.add(new ColumnDefinition(index++, name, type, length, format));
                totalFieldLength += length;
            }

            if (totalFieldLength != gLineLength) {
                throw new IllegalArgumentException("Total field length (" + totalFieldLength
                        + ") does not match gLineLength (" + gLineLength + ")");
            }
            return _columns;
        }
    }

    private void calculateRecordLength() {
        this.recordLength = columns.stream().mapToInt(ColumnDefinition::getLength).sum();
        if (recordLength != gLineLength) {
            throw new IllegalArgumentException(
                    "Record length (" + recordLength + ") does not match expected gLineLength (" + gLineLength + ")");
        }
    }

    public boolean validateSum(String fieldName, BigDecimal expectedSum, List<LinkedHashMap<String, Object>> records) {
        BigDecimal sum = BigDecimal.ZERO;
        BigDecimal expectedSumX2 = expectedSum.multiply(BigDecimal.valueOf(2));
        for (LinkedHashMap<String, Object> record : records) {
            Object fieldValue = record.get(fieldName);
            if (fieldValue instanceof BigDecimal) {
                sum = sum.add((BigDecimal) fieldValue);
            } else {
                throw new IllegalArgumentException("Field " + fieldName + " is not of type BigDecimal");
            }
        }
        return sum.compareTo(expectedSumX2) == 0; // Returns true if sum matches
    }

    void archive(String filePath) {

        try {
            Tools.moveFile(filePath, "sibtel/archive");

        } catch (IOException e) {
            System.err.println("Error moving file: " + e.getMessage());
        }
    }

    public List<LinkedHashMap<String, Object>> readRecords(String filePath) throws IOException, MimException {
        List<LinkedHashMap<String, Object>> records = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(filePath), encoding)) {
            String line;
            LinkedHashMap<String, Object> header = null;
            int l = 1;
            if (hasHeader) {
                line = reader.readLine(); // skip header if present
                header = parseRecord(line, headers);
                records.add(header);
                l++;
            }
            while ((line = reader.readLine()) != null) {
                if (line.length() != recordLength) {

            log.info("Record length " + line.length() + "of line " + l
            + " does not match expected length of " + recordLength);
            throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.SIBTEL_ERR);

                }
                l++;
                records.add(parseRecord(line, columns));
            }
            if (header == null){
                log.info("Parsing RCP, no header found");
                throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.SIBTEL_ERR);
            }
            //////////////////////// Nbre Global
            String fieldNameNbreGlobal = "Nbre global";
            Object objExpectedNbreGlobal = header.get(fieldNameNbreGlobal);
            if (objExpectedNbreGlobal.getClass() != java.lang.Integer.class){
                log.info("Parsing Nbre Global in RCP Error");
                throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.SIBTEL_ERR);
            }
            if (!validateRecordCount((Integer) objExpectedNbreGlobal, records)){
                log.info("Parsing Nbre Global in RCP Matching Error");
                throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.SIBTEL_ERR);
            }
            //////////////////////// Montant
            String fieldNameMontant = "Montant";
            Object objExpectedMontant = header.get(fieldNameMontant);
            if (objExpectedMontant.getClass() != java.math.BigDecimal.class){
                log.info("Parsing Montant in RCP Error");
                throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.SIBTEL_ERR);

            }

            boolean validationResultSum = validateSum(fieldNameMontant, (BigDecimal) objExpectedMontant, records);
            if (!validationResultSum){
                log.info("Montant Global not matching");
                throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.SIBTEL_ERR);
            }
            log.info("validation of amount : " + (validationResultSum?"OK":"KO" ));
            ////////////////////////
            boolean valid = validateDetailFieldValues(requiredDetailfieldValuesMap, records);
            if (!valid){
                log.info("fichier non valide");
                throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.SIBTEL_ERR);
            }

        }

        archive(filePath);
        return records;
    }

    public boolean validateDetailFieldValues(Map<String, Object> requiredDetailFieldValues,
            List<LinkedHashMap<String, Object>> records) {
        // Get the subset of records starting from the second record (ignoring the
        // header record)
        List<LinkedHashMap<String, Object>> details = records.subList(1, records.size());

        for (LinkedHashMap<String, Object> record : details) {
            for (Map.Entry<String, Object> entry : requiredDetailFieldValues.entrySet()) {
                String fieldName = entry.getKey();
                Object expectedValue = entry.getValue();

                Object fieldValue = record.get(fieldName);
                if (fieldValue == null) {
                    // Fail validation if the field does not exist in the record
                    return false;
                }

                if (!isEqual(fieldValue, expectedValue)) {
                    // Validation fails if any field does not match the expected value
                    return false;
                }
            }
        }
        return true; // All fields in all records match their expected values
    }

    private boolean isEqual(Object fieldValue, Object expectedValue) {
        // Handle date comparison
        if (fieldValue instanceof Date && expectedValue instanceof LocalDate) {
            LocalDate fieldDate = ((Date) fieldValue).toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate();
            return fieldDate.isEqual((LocalDate) expectedValue);
        }

        // Default equality check
        return expectedValue.equals(fieldValue);
    }

    public boolean validateHeaderFieldValues(Map<String, Object> requiredHeaderfieldValues,
            LinkedHashMap<String, Object> header) {

        for (Map.Entry<String, Object> entry : requiredHeaderfieldValues.entrySet()) {
            String fieldName = entry.getKey();
            Object expectedValue = entry.getValue();

            Object fieldValue = header.get(fieldName);
            if (!expectedValue.equals(fieldValue)) {
                return false; // Validation fails if any field doesn't match the expected value
            }
        }

        return true; // All fields in all records match their expected values
    }

    public boolean validateRecordCount(int expectedCount, List<LinkedHashMap<String, Object>> records) {

        // records.subList(expectedCount, expectedCount);

        return records.size() == expectedCount + 1; // Compare the record count + 1 for the header
    }

    private LinkedHashMap<String, Object> parseRecord(String line, List<ColumnDefinition> pColumns) {
        LinkedHashMap<String, Object> record = new LinkedHashMap<>();
        int position = 0;
        for (ColumnDefinition column : pColumns) {
            if (position + column.length > line.length()) {
                throw new IllegalArgumentException("Field length out of bounds for column " + column.name);
            }

            String rawValue = line.substring(position, position + column.length).trim();
            record.put(column.name, parseValue(rawValue, column));
            position += column.length;
        }
        return record;
    }

    private Object parseValue(String rawValue, ColumnDefinition column) {
        if (rawValue.length() > column.length) {
            throw new IllegalArgumentException("Value length for column " + column.name + " exceeds defined length");
        }

        String paddedValue = String.format("%-" + column.length + "s", rawValue);

        try {
            switch (column.type.toLowerCase()) {
                case "int":
                case "num":
                    return paddedValue.trim().length() == 0 ? Integer.valueOf(0) : Integer.parseInt(paddedValue.trim());
                case "bigdecimal":
                    return paddedValue.trim().length() == 0 ? BigDecimal.valueOf(0)
                            : new BigDecimal(paddedValue.trim());
                case "date":
                    return column.format != null ? parseDate(paddedValue.trim(), column.format) : paddedValue.trim();
                default:
                    return paddedValue.trim();
            }
        } catch (Exception e) {
            throw new IllegalArgumentException(
                    "Error parsing value for column " + column.index + "." + column.name + ": " + e.getMessage());
        }
    }

    private Date parseDate(String dateString, String format) {
        try {
            return new SimpleDateFormat(format).parse(dateString);
        } catch (ParseException e) {
            throw new IllegalArgumentException("Date parsing error for value " + dateString + " with format " + format);
        }
    }

    public boolean validateFieldValue(String fieldName, Object expectedValue,
            List<LinkedHashMap<String, Object>> records) {
        for (LinkedHashMap<String, Object> record : records) {
            Object fieldValue = record.get(fieldName);
            if (!expectedValue.equals(fieldValue)) {
                return false; // Validation fails if any record doesn't match
            }
        }
        return true; // All records pass validation
    }

    private void validateRecord(String record) throws IOException {
        if (record.length() != gLineLength) {
            throw new IOException("Record length does not match global line length: " + record.length());
        }

        int currentPosition = 0;
        for (ColumnDefinition field : columns) {
            String fieldValue = record.substring(currentPosition, currentPosition + field.getLength()).trim();
            if (!isValid(fieldValue, field.getType())) {
                throw new IOException("Invalid field value: " + fieldValue + " for field type: " + field.getType());
            }
            currentPosition += field.getLength();
        }
    }

    private boolean isValid(String value, String type) {
        switch (type.toLowerCase()) {
            case "int":
                return value.matches("\\d+");
            case "date":
                return value.matches("\\d{8}"); // YYYYMMDD format
            case "num":
                return value.matches("\\d+\\.\\d+"); // Example for decimal
            case "string":
                return true; // Any string is valid
            default:
                return false;
        }
    }

    public static BigDecimal calculateSum(List<Map<String, Object>> records) {
        BigDecimal sum = BigDecimal.ZERO;

        for (Map<String, Object> record : records) {
            // Retrieve the 'amount' field and cast it to BigDecimal
            Object amountObj = record.get("Montant");
            if (amountObj instanceof BigDecimal) {
                BigDecimal amount = (BigDecimal) amountObj;
                sum = sum.add(amount);
            }
        }

        return sum;
    }

    public void writeRecords(String filePath, List<Map<String, Object>> records, String noLot) throws IOException {
        Map<String, Object> header = new LinkedHashMap<>();
        // records
        LocalDate localDateNow = LocalDate.now(ZoneId.of(Constantes.DEFAULT_TZ));

        BigDecimal montant = calculateSum(records);
        header.put("Montant", montant);
        header.put("Nbre global", records.size());
        header.put("Date", localDateNow);
        header.put("Num lot", noLot);

        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(filePath), encoding)) {
            if (hasHeader) {
                writer.write(formatRecord(header, headers, true));
                writer.newLine();
            }
            for (Map<String, Object> record : records) {
                record.put("Num lot", noLot);

                writer.write(formatRecord(record, columns));
                writer.newLine();
            }
        }
    }

    private String formatRecord(Map<String, Object> record, List<ColumnDefinition> columns) {

        return formatRecord(record, columns, false);
    }

    private String formatRecord(Map<String, Object> record, List<ColumnDefinition> columns, boolean isHeader) {
        StringBuilder formattedRecord = new StringBuilder();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");

        // for (ColumnDefinition column : columns) {
        for (int j = 0; j < columns.size(); j++) {
            ColumnDefinition column = columns.get(j);
            Object obj = record.getOrDefault(column.name, ""); // Default to empty if null
            String value;

            // Format Date fields as yyyyMMdd
            if (obj instanceof LocalDate && "Date".equalsIgnoreCase(column.getType())) {
                value = ((LocalDate) obj).format(formatter);
            } else if (obj instanceof Integer || obj instanceof Long ||
                    obj instanceof BigDecimal) {
                // Zero-pad for numeric fields
                value = String.format("%0" + column.length + "d", new BigDecimal(obj.toString()).longValue());
            } else if (obj != null && !obj.toString().isEmpty()) { // obj.toString().trim().equals(obj.toString())) {
                value = obj.toString();
            } else if (isHeader ? altHeaderMap.get(column.index) != null : altMap.get(column.index) != null) {
                value = isHeader ? altHeaderMap.get(column.index) : altMap.get(column.index); // Fallback for nulls
            } else {
                value = ""; // Fallback for nulls
            }

            // Ensure the value meets the field's fixed length requirements
            if (value.length() > column.length) {
                value = value.substring(0, column.length); // Trim if too long||
                                                           // "int".equalsIgnoreCase(column.getType()) ||
                                                           // "num".equalsIgnoreCase(column.getType())
            } else if (!(obj instanceof Integer || obj instanceof Long || obj instanceof BigDecimal
                    || "int".equalsIgnoreCase(column.getType()) || "num".equalsIgnoreCase(column.getType()))) {
                // Left-pad with spaces only if non-numeric
                value = String.format("%-" + column.length + "s", value);
            }

            formattedRecord.append(value); // Append formatted value
        }
        return formattedRecord.toString();
    }

    public void printRecord(Map<String, Object> record) {
        record.forEach((key, value) -> System.out.println(key + ": " + value));
    }

    @Data
    public static class ColumnDefinition {
        int index;
        String name;
        String type;
        int length;
        String format;

        ColumnDefinition(int index, String name, String type, int length, String format) {
            this.index = index;

            this.name = name;
            this.type = type;
            this.length = length;
            this.format = format;
        }
    }

    public static void main(String[] args) {
        try {
            // Load configuration and structure files
            FixedLengthFileManager manager = new FixedLengthFileManager("config.properties", "structure.txt");

            // Define sample records to write
            List<Map<String, Object>> records = new ArrayList<>();
            Map<String, Object> record1 = new LinkedHashMap<>();
            record1.put("Sens", 1);
            record1.put("Code valeurs", 99);
            record1.put("Code natures des établissements", 1);
            record1.put("Code institution", 10);
            record1.put("Code centres régionaux et agences", 555);
            record1.put("Date", "20000000"); // Expected in format YYYYMMDD
            record1.put("Num lot", 1234);
            record1.put("Code enregistrements", 99);
            record1.put("Code devises", 123);
            record1.put("Constante", 10);
            record1.put("Montant", "100000.50");
            record1.put("Attribué par institution remettante", 1234567);
            record1.put("Rib donneur", "12345678901234567890");
            record1.put("Nom prenom Donneur", "John Doe");
            record1.put("Code institution Dest", 20);
            record1.put("Code centres régionaux et agences", 333);
            record1.put("Rib BEN", "98765432109876543210");
            record1.put("Nom prenom BEN", "Jane Doe");
            record1.put("Num Ref", "ABC123456789");
            record1.put("Code enregistrement", 1);
            record1.put("Nbre enreg", 1);
            record1.put("Motif", "Transfer Payment");
            record1.put("Date Comp init", "20000000");
            record1.put("Code rejet", "OK");
            record1.put("Résident/Non résident", 1);
            record1.put("Compte type", 1);
            record1.put("Compte spécial", "Y");
            record1.put("Si oui", "N");
            record1.put("Zone libre", "Reserved for future use");
            records.add(record1);

            // Write records to file

            // Read records from file and print
            // List<Map<String, Object>> readRecords =
            manager.readRecords("sibtel/RCP/03-CAG-10-21-0012-06122024-143000-788.RCP")
                    .forEach(r -> manager.printRecord(r));

            // readRecords.add(record1);
            // manager.writeRecords(".ENV", readRecords);

            // for (Map<String, Object> record : readRecords) {
            // System.out.println(record);
            // }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
