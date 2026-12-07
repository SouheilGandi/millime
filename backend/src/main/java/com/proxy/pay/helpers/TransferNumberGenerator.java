package com.proxy.pay.helpers;

import java.time.LocalDateTime;
import java.util.Random;

public  class TransferNumberGenerator {

    static long seed = System.nanoTime() ^ (new Random().nextLong());
    static Random random = new Random(seed);


    // Function to calculate the Luhn check digit
    private static int calculateLuhnKey(String num) {
        int sum = 0;
        boolean alternate = true;

        for (int i = num.length() - 1; i >= 0; i--) {
            int digit = Character.getNumericValue(num.charAt(i));

            if (alternate) {
                digit *= 2;
                if (digit > 9) {
                    digit -= 9;
                }
            }
            sum += digit;
            alternate = !alternate;
        }
        return (10 - (sum % 10)) % 10;
    }

    // Main function to generate the transfer number
    public static String generateTransferNumber(
            int year, int month, int day, int hour, int minute, int second, String randomNumber) {

        // Combine the timestamp parts to create X and Y
        String X = String.format("%04d%02d%02d%02d%02d%02d", year, month, day, hour, minute, second);
        String Y = randomNumber;

        // Calculate NM and PQ
        int NM = (int) (Long.parseLong(X) % 13);
        int PQ = (int) (Long.parseLong(Y) % 17);

        // Calculate EF
        int EF = NM + PQ;

        // Form the NMPQEF sequence
        String NMPQEF = String.format("%02d%02d%02d", NM, PQ, EF);

        // Calculate Luhn key for NMPQEF
        int LuhnKey = calculateLuhnKey(NMPQEF);

        // Concatenate NMPQEF with LuhnKey to get the transfer number
        return NMPQEF + LuhnKey;
    }


        // Method to generate the transfer number using the current date and a random 14-digit number
    public static String generateTransferNumber() {
        // Get the current date and time
        LocalDateTime now = LocalDateTime.now();
        
        // Format the date and time components
        int year = now.getYear();
        int month = now.getMonthValue();
        int day = now.getDayOfMonth();
        int hour = now.getHour();
        int minute = now.getMinute();
        int second = now.getSecond();

        // Generate a random 14-digit number
        String randomNumber = generateRandom14DigitNumber();

        // Generate and return the transfer number
        return generateTransferNumber(year, month, day, hour, minute, second, randomNumber);
    }

    // Helper method to generate a random 14-digit number as a string
    private static String generateRandom14DigitNumber() {
        
        StringBuilder randomNumber = new StringBuilder(14);
        for (int i = 0; i < 14; i++) {
            randomNumber.append(random.nextInt(10)); // Generate a random digit (0-9)
        }
        return randomNumber.toString();
    }

    public static void main(String[] args) {
        // Example usage
        int year = 2023;
        int month = 6;
        int day = 23;
        int hour = 15;
        int minute = 55;
        int second = 10;
        String randomNumber = "01234567890123";

        String transferNumber = generateTransferNumber(year, month, day, hour, minute, second, randomNumber);
        System.out.println("Numéro de virement: " + transferNumber);

        String transferNumber2 = generateTransferNumber();
        System.out.println("Numéro de virement: " + transferNumber2);
    }
}

