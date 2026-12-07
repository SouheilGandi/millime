package com.proxy.pay.helpers;


import java.math.BigInteger;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.Random;
import java.util.TimeZone;

import com.proxy.pay.config.Constantes;

public class RefCalculator {
    // public static void main(String[] args) {
    //     String ref1 = generateRef();
    //     System.out.println("REF 1: " + ref1);

    //     String dateTime = "20230623155510";
    //     String randomNumber = "01234567890123";
    //     String ref2 = generateRef(dateTime, randomNumber);
    //     System.out.println("REF 2: " + ref2);
    // }

    public static String generateRef() {
        // SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMddHHmmss");
        // TimeZone systemTimeZone = TimeZone.();
        // Calendar calendar = Calendar.getInstance(systemTimeZone);
        // Date currentTime = calendar.getTime(); TimeZone.getTimeZone("Africa/Tunis")

        ZoneId systemTimeZone =                ZoneId.of(Constantes.DEFAULT_TZ);
        LocalDateTime currentTime = LocalDateTime.now(systemTimeZone);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        String dateTime = currentTime.format(formatter);
   
        String randomNumber = generateRandomNumber(14);

        BigInteger r1 = new BigInteger(dateTime).mod(BigInteger.valueOf(13));
        BigInteger r2 = new BigInteger(randomNumber).mod(BigInteger.valueOf(17));
        BigInteger key = r1.add(r2).mod(BigInteger.valueOf(100));

        return dateTime + randomNumber + String.format("%02d", key);
    }

    public static String generateReclamRef() {
        //SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMddHHmmss");
        // TimeZone systemTimeZone = TimeZone.();
        // Calendar calendar = Calendar.getInstance(systemTimeZone);
        // Date currentTime = calendar.getTime(); TimeZone.getTimeZone("Africa/Tunis")

        ZoneId systemTimeZone =                ZoneId.of(Constantes.DEFAULT_TZ);
        LocalDateTime currentTime = LocalDateTime.now(systemTimeZone);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        String dateTime = currentTime.format(formatter);
   
        String randomNumber = generateRandomNumber(4);

        BigInteger r1 = new BigInteger(dateTime).mod(BigInteger.valueOf(13));
        BigInteger r2 = new BigInteger(randomNumber).mod(BigInteger.valueOf(17));
        BigInteger key = r1.add(r2).mod(BigInteger.valueOf(100));

        return dateTime + randomNumber + String.format("%02d", key);
    }

    public static String generateRef(String dateTime, String randomNumber) {
        BigInteger r1 = new BigInteger(dateTime).mod(BigInteger.valueOf(13));
        BigInteger r2 = new BigInteger(randomNumber).mod(BigInteger.valueOf(17));
        BigInteger key = r1.add(r2).mod(BigInteger.valueOf(100));

        return dateTime + randomNumber + String.format("%02d", key);
    }

    public static String generateRandomNumber(int length) {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        int previousdigit=0;

        for (int i = 0; i < length; i++) {
            int digit = 0;
            while (digit==previousdigit)
                digit = random.nextInt(10);
            previousdigit=digit;

            sb.append(digit);
        }

        return sb.toString();
    }

    public static boolean checkKey(String ref) {
        String keyString = ref.substring(ref.length() - 2);
        int key = Integer.parseInt(keyString);
        return key < 28;
    }

    public static boolean checkRef(String ref) {
        String dateTimeString = ref.substring(0, 14);
        String randomNumberString = ref.substring(14, ref.length() - 2);
        String keyString = ref.substring(ref.length() - 2);

        BigInteger r1 = new BigInteger(dateTimeString).mod(BigInteger.valueOf(13));
        BigInteger r2 = new BigInteger(randomNumberString).mod(BigInteger.valueOf(17));
        BigInteger key = new BigInteger(keyString);

        BigInteger calculatedKey = r1.add(r2).mod(BigInteger.valueOf(100));

        return key.equals(calculatedKey);
    }
	public static void main(String[] args) {
        System.out.println( RefCalculator.generateRef() );
    }

}
