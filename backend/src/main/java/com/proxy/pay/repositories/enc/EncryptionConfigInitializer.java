package com.proxy.pay.repositories.enc;

import org.springframework.stereotype.Component;



import lombok.extern.slf4j.Slf4j;

import javax.annotation.PostConstruct;

// public class EncryptionConfigInitializer {

//     public void initialize() {
//         EncryptionConfig.registerEncryptedFields(NationaliteEntity.class, List.of("nationaliteDsg"));

//         EncryptionConfig.registerEncryptedFields(InsFinEntity.class, List.of("insFinDsg"));

//     }
// }

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;

import java.io.FileReader;
import java.io.IOException;
import java.util.*;

@Slf4j
@Component
public class EncryptionConfigInitializer {

    private final Map<String, Set<String>> encryptionFieldsMap = new HashMap<>();
    final String FILE_PATH = "conf/enc_entity_fields.csv";

    /**
     * Initializes the encryption fields from a CSV file.
     * 
     * @param csvFilePath The path to the CSV file containing encryption
     *                    configuration.
     */

    @PostConstruct
    public void initialize() {
        try {
            Map<Class<?>, List<String>> encryptedFields = parseEncryptionConfigFromCsv(FILE_PATH);
            log.info("Encryption configuration initializing ... ");

            // Dynamically register encrypted fields
            encryptedFields
                    .forEach((entityClass, fields) -> EncryptionConfig.registerEncryptedFields(entityClass, fields));

            log.info("Encryption configuration initialized with:" + encryptedFields);

        } catch (IOException | CsvException | ClassNotFoundException e) {
            // throw new RuntimeException("Failed to initialize encryption config", e);
            log.warn("Failed to initialize encryption config");
        }
    }

    /**
     * Parses encryption configuration from a CSV file using OpenCSV.
     *
     * @param csvFilePath The path to the CSV file.
     * @return A map where the key is the entity class and the value is the list of
     *         fields.
     * @throws IOException            If an error occurs during file reading.
     * @throws CsvException           If an error occurs during CSV parsing.
     * @throws ClassNotFoundException If an entity class cannot be found.
     */
    private Map<Class<?>, List<String>> parseEncryptionConfigFromCsv(String csvFilePath)
            throws IOException, CsvException, ClassNotFoundException {
        Map<Class<?>, List<String>> encryptionFieldsMap = new HashMap<>();

        String basePackage = "com.proxy.pay.entities.";

        try (CSVReader csvReader = new CSVReader(new FileReader(csvFilePath))) {
            List<String[]> records = csvReader.readAll();

            if (records.isEmpty()) {
                // throw new IllegalArgumentException("CSV file is empty.");
                log.warn("initialize encryption config is empty");

            }

            // The first row contains the headers (entity class names)
            String[] headers = records.get(0);

            // Initialize a list for each header
            for (String header : headers) {
                try {
                    Class<?> entityClass = Class.forName(basePackage + header.trim());
                    encryptionFieldsMap.put(entityClass, new ArrayList<>());

                } catch (ClassNotFoundException ex) {
                    log.warn("Failed to find " + header + " class");
                }
            }

            // Process each subsequent row
            for (int i = 1; i < records.size(); i++) {
                String[] row = records.get(i);

                for (int j = 0; j < headers.length; j++) {
                    if (j < row.length && !row[j].trim().isEmpty()) {
                        String field = row[j].trim();
                        try {
                            Class<?> entityClass = Class.forName(basePackage+ headers[j].trim());
                            encryptionFieldsMap.get(entityClass).add(field);

                        } catch (ClassNotFoundException ex) {
                            log.warn("Failed to find " + headers[j] + " class " + row[j]);
                        }
                    }
                }
            }
        }

        return encryptionFieldsMap;
    }

    /**
     * Returns the fields to encrypt for a given entity class.
     *
     * @param entityClassName The entity class name.
     * @return A set of field names to encrypt.
     */
    public Set<String> getFieldsToEncrypt(String entityClassName) {
        return encryptionFieldsMap.getOrDefault(entityClassName, Collections.emptySet());
    }
}
