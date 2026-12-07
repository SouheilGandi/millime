package com.proxy.pay.helpers;



import java.io.*;
import java.util.*;

public class CSVMapper {
    private List<ColumnConfig> columns;
    private File csvFile;
    private char separator;
    private boolean addHeader;

    public CSVMapper(String structureFilePath, String configFilePath, String csvFilePath) throws IOException {
        this.columns = loadStructure(structureFilePath);
        loadConfig(configFilePath);
        this.csvFile = new File(csvFilePath);

        if (addHeader && csvFile.length() == 0) {
            addHeader();
        }
    }

    // Load column configurations (structure.txt)
    private List<ColumnConfig> loadStructure(String structureFilePath) throws IOException {
        List<ColumnConfig> columnConfigs = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(structureFilePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                columnConfigs.add(new ColumnConfig(parts[0], parts[1], Integer.parseInt(parts[2])));
            }
        }
        return columnConfigs;
    }

    // Load general configurations (config.txt)
    private void loadConfig(String configFilePath) throws IOException {
        Properties props = new Properties();
        try (BufferedReader reader = new BufferedReader(new FileReader(configFilePath))) {
            props.load(reader);
            this.separator = props.getProperty("separator", ",").charAt(0);
            this.addHeader = Boolean.parseBoolean(props.getProperty("addHeader", "false"));
        }
    }

    // Add header to CSV
    private void addHeader() throws IOException {
        StringBuilder header = new StringBuilder();
        for (int i = 0; i < columns.size(); i++) {
            header.append(columns.get(i).name);
            if (i < columns.size() - 1) {
                header.append(separator);
            }
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(csvFile, true))) {
            writer.write(header.toString());
            writer.newLine();
        }
    }

    // Create a new record with validation
    public void create(String[] values) throws IOException {
        if (!check(values)) {
            throw new IllegalArgumentException("Invalid record data.");
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(csvFile, true))) {
            writer.write(String.join(String.valueOf(separator), values));
            writer.newLine();
        }
    }

    // Check if a record is valid in terms of types and lengths
    private boolean check(String[] values) {
        if (values.length != columns.size()) {
            return false;
        }
        for (int i = 0; i < values.length; i++) {
            String value = values[i];
            ColumnConfig column = columns.get(i);

            // Check length
            if (value.length() > column.length) {
                System.out.println("Length check failed for column: " + column.name);
                return false;
            }

            // Check type
            if (column.type.equals("Integer")) {
                try {
                    Integer.parseInt(value);
                } catch (NumberFormatException e) {
                    System.out.println("Type check failed for column: " + column.name);
                    return false;
                }
            } else if (column.type.equals("Double")) {
                try {
                    Double.parseDouble(value);
                } catch (NumberFormatException e) {
                    System.out.println("Type check failed for column: " + column.name);
                    return false;
                }
            }
        }
        return true;
    }

    // Read all records
    public List<String[]> readAll() throws IOException {
        List<String[]> records = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(csvFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                records.add(line.split(String.valueOf(separator)));
            }
        }
        return records;
    }

    // Update a record by row number
    public void update(int rowNumber, String[] newValues) throws IOException {
        List<String[]> records = readAll();
        if (rowNumber < 0 || rowNumber >= records.size()) throw new IllegalArgumentException("Invalid row number");
        records.set(rowNumber, newValues);
        writeAll(records);
    }

    // Delete a record by row number
    public void delete(int rowNumber) throws IOException {
        List<String[]> records = readAll();
        if (rowNumber < 0 || rowNumber >= records.size()) throw new IllegalArgumentException("Invalid row number");
        records.remove(rowNumber);
        writeAll(records);
    }

    // Write all records back to the file
    private void writeAll(List<String[]> records) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(csvFile))) {
            if (addHeader) {
                addHeader();
            }
            for (String[] record : records) {
                writer.write(String.join(String.valueOf(separator), record));
                writer.newLine();
            }
        }
    }

    // Column configuration class
    private static class ColumnConfig {
        String name;
        String type;
        int length;

        public ColumnConfig(String name, String type, int length) {
            this.name = name;
            this.type = type;
            this.length = length;
        }
    }

    public static void main(String[] args) {
        try {
            // Initialize the CSVMapper with structure and config files
            CSVMapper mapper = new CSVMapper("structure.txt", "config.txt", "data.csv");

            // Create new records
            mapper.create(new String[]{
                "1",                // Sens (int, 1): Max length 1 (e.g., "1")
                "99",               // Code valeurs (int, 2): Max length 2 (e.g., "99")
                "2",                // Code natures des établissements (int, 1): Max length 1 (e.g., "2")
                "25",               // Code institution (int, 2): Max length 2 (e.g., "25")
                "99",               // Code centres régionaux et agences (int, 3): Max length 3 (e.g., "99")
                "20000000",      // Date (Date, 8): Max length 10 (format "YYYY-MM-DD")
                "456",              // Num lot (int, 4): Max length 4 (e.g., "456")
                "88",               // Code enregistrements (num, 2): Max length 2 (e.g., "88")
                "840",              // Code devises (num, 3): Max length 3 (e.g., "840")
                "10",         // Constante (num, 2)
                "2000.00",         // Montant (String, 15): Max length 15 (e.g., "2000.00")
                "7654321",         // Attribué par institution remettante (num, 7): Max length 7 (e.g., "7654321")
                "12345678901234567890", // Rib donneur (String, 20): Max length 20 (e.g., "12345678901234567890")
                "Jane Doe",        // Nom prenom Donneur (String, 30): Max length 30 (e.g., "Jane Doe")
                "33",               // Code institution Dest (num, 2): Max length 2 (e.g., "33")
                "44",               // Code centres régionaux et agences (num, 3): Max length 3 (e.g., "44")
                "0987654321",      // Rib BEN (String, 20): Max length 20 (e.g., "0987654321")
                "John Smith",      // Nom prenom BEN (String, 30): Max length 30 (e.g., "John Smith")
                "ABC123",          // Num Ref (String, 20): Max length 20 (e.g., "ABC123")
                "1",                // Code enregistrement (num, 1): Max length 1 (e.g., "1")
                "5",                // Nbre enreg (num, 2): Max length 2 (e.g., "5")
                "Reason",          // Motif (String, 45): Max length 45 (e.g., "Reason")
                "20000000",      // Date Comp init (Date, 8): Max length 10 (format "YYYY-MM-DD")
                "R001",            // Code rejet (String, 8): Max length 8 (e.g., "R001")
                "1",                // Résident/Non résident (num, 1): Max length 1 (e.g., "1")
                "1",                // Compte type (num, 1): Max length 1 (e.g., "1")
                "Y",                // Compte spécial (String, 1): Max length 1 (e.g., "Y")
                "N",                // Si oui (String, 1): Max length 1 (e.g., "N")
                "Free Zone Space"  // Zone libre (String, 37): Max length 37 (e.g., "Free Zone Space")
            });
            

            // Read all records
            System.out.println("All records:");
            List<String[]> records = mapper.readAll();
            for (String[] record : records) {
                System.out.println(Arrays.toString(record));
            }

            // Update a record (update row 0)
            mapper.update(0, new String[]{"John", "26", "3200.00"});
            System.out.println("\nRecords after update:");
            records = mapper.readAll();
            for (String[] record : records) {
                System.out.println(Arrays.toString(record));
            }

            // Delete a record (delete row 1)
            mapper.delete(1);
            System.out.println("\nRecords after deletion:");
            records = mapper.readAll();
            for (String[] record : records) {
                System.out.println(Arrays.toString(record));
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }




}
