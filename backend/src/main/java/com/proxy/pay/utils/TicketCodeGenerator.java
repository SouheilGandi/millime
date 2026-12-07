package com.proxy.pay.utils;


import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

public class TicketCodeGenerator {

    /**
     * Generate the next quantity ticket codes from a batch.
     * Assumes the ticket numbers are sequential integers.
     *
     * @param firstNumber the first ticket number in the batch (as a string)
     * @param sold        how many have already been sold from this batch
     * @param quantity    how many to generate now
     * @return list of generated ticket codes (each as a full 26‑digit string)
     */
    public static List<String> generateNextCodes(String firstNumber, int sold, int quantity) {
        BigInteger start = new BigInteger(firstNumber).add(BigInteger.valueOf(sold));
        List<String> codes = new ArrayList<>();
        for (int i = 0; i < quantity; i++) {
            codes.add(start.add(BigInteger.valueOf(i)).toString());
        }
        return codes;
    }

    /**
     * Format a list of ticket codes for the zRechargeClientPlageTicket field.
     * Each ticket: [serial 12] + [card 14] + [expiry AAAAMMJJ] separated by '/'.
     *
     * @param codes  the list of 26‑digit codes (first 12 = serial, next 14 = card)
     * @param expiry the expiry date in format AAAAMMJJ (e.g., "20000000")
     * @return the concatenated string according to the spec
     */
    public static String formatForPlage(List<String> codes, String expiry) {
        StringBuilder sb = new StringBuilder();
        for (String code : codes) {
            if (code.length() < 26) {
                // fallback for malformed codes – just store the code itself
                sb.append(code).append(expiry).append("/");
            } else {
                String serial = code.substring(0, 12);
                String card = code.substring(12);
                sb.append(serial).append(card).append(expiry).append("/");
            }
        }
        if (sb.length() > 0) sb.setLength(sb.length() - 1);
        return sb.toString();
    }
}