package com.proxy.pay.helpers;

import java.io.File;
import java.util.concurrent.atomic.AtomicInteger;


public class FileNameGenerator {

    private static String noLot;
    public static String getNoLot(){
        return noLot;
    }

    /**
     * Generates the file name based on the given parameters.
     * @param insFin Institution code (BB)
     * @param agence Agency code (AAA)
     * @param valeur Specific value code (10)
     * @param enregistrement Record type (XX)
     * @param noLot Batch number (LLLL)
     * @param datePresentation Presentation date (JJMMAAAA format)
     * @param heureMinuteSeconde Time (HHMNSS format)
     * @param devise Currency code (788 for example)
     * @param extension File extension (.ENV, .RCP, .RJT)
     * @return The formatted file name.
     */
    public static String generateFileName(
            String insFin, 
            String agence, 
            String valeur, 
            //String enregistrement, 
            //String noLot, 
            String datePresentation, 
            String heureMinuteSeconde, 
            String devise, 
            String extension) {

        // Validate the extension to determine enregistrement (11 for ENV and RCP, 22 for RJT)
        String enregistrement;
        if (".ENV".equalsIgnoreCase(extension) || ".RCP".equalsIgnoreCase(extension)) {
            enregistrement = "11";
        } else if (".RJT".equalsIgnoreCase(extension)) {
            enregistrement = "22";
        } else {
            throw new IllegalArgumentException("Invalid file extension: " + extension);
        }
         noLot=generateNoLot( "sibtel",  datePresentation);

        // Construct the file name
        return String.format("%s-%s-%s-%s-%s-%s-%s-%s%s",
                insFin,             // BB
                agence,             // AAA
                valeur,             // 10
                enregistrement,     // XX
                noLot,              // LLLL
                datePresentation,   // JJMMAAAA
                heureMinuteSeconde, // HHMNSS
                devise,             // 788
                extension           // .ENV, .RCP, or .RJT
        );
    }

    // Method to generate the next noLot based on files in the directory
   private static String generateNoLot(String directoryPath, String datePresentation) {
    File directory = new File(directoryPath);
    AtomicInteger count = new AtomicInteger(0);

    // Check if the directory exists; if not, create it
    if (!directory.exists()) {
        boolean created = directory.mkdirs();
        if (!created) {
            throw new RuntimeException("Failed to create directory: " + directoryPath);
        }
    }

    // Get the list of files matching today's date
    File[] matchingFiles = directory.listFiles((dir, name) -> name.contains("-" + datePresentation + "-"));

    // Increment the count based on existing files
    if (matchingFiles != null) {
        count.set(matchingFiles.length);
    }

    // Increment to get the next noLot value
    int nextNoLot = count.incrementAndGet();

    // Return noLot formatted as a 4-digit number (e.g., 0001, 0002)
    noLot =String.format("%04d", nextNoLot);
    return noLot;
}

}
