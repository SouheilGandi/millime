package com.proxy.pay.helpers;

import java.math.BigInteger;

import lombok.Data;

@Data
public class RIB {

    // Tunisian RIB format
    private static final int BANK_CODE_LENGTH = 2;
    private static final int BRANCH_CODE_LENGTH = 3;
    private static final int ACCOUNT_NUMBER_LENGTH = 13;
    private static final int RIB_KEY_LENGTH = 2;

    private String bankCode;
    private String branchCode;
    private String accountNumber;
    private String ribKey;

    // Constructor to initialize RIB components
    public RIB(String bankCode, String branchCode, String accountNumber, String ribKey) {
        if (isValidBankCode(bankCode) && isValidBranchCode(branchCode) && 
            isValidAccountNumber(accountNumber) && isValidRibKey(ribKey)) {
            this.bankCode = bankCode;
            this.branchCode = branchCode;
            this.accountNumber = accountNumber;
            this.ribKey = ribKey;
        } else {
            throw new IllegalArgumentException("Invalid RIB components");
        }
    }

    // Second constructor that takes a full RIB string
    public RIB(String fullRIB) {
        if (isValidFullRIB(fullRIB)) {
            this.bankCode = fullRIB.substring(0, BANK_CODE_LENGTH);
            this.branchCode = fullRIB.substring(BANK_CODE_LENGTH, BANK_CODE_LENGTH + BRANCH_CODE_LENGTH);
            this.accountNumber = fullRIB.substring(BANK_CODE_LENGTH + BRANCH_CODE_LENGTH, BANK_CODE_LENGTH + BRANCH_CODE_LENGTH + ACCOUNT_NUMBER_LENGTH);
            this.ribKey = fullRIB.substring(BANK_CODE_LENGTH + BRANCH_CODE_LENGTH + ACCOUNT_NUMBER_LENGTH);
            
            // Validate the RIB key after extracting it
            if (!validateRib(fullRIB)) {
                throw new IllegalArgumentException("Invalid RIB key.");
            }
        } else {
            throw new IllegalArgumentException("Invalid RIB string");
        }
    }

    // Validate the full RIB string (must be exactly 20 characters)
    private boolean isValidFullRIB(String rib) {
        return rib != null && rib.length() == (BANK_CODE_LENGTH + BRANCH_CODE_LENGTH + ACCOUNT_NUMBER_LENGTH + RIB_KEY_LENGTH)
               && rib.matches("\\d+"); // Ensure all digits
    }

    // Validate the entire RIB, specifically the key
    public boolean isValidRIB() {
        String ribWithoutKey = bankCode + branchCode + accountNumber;
        int calculatedKey = calculateRIBKey(ribWithoutKey);
        return Integer.parseInt(ribKey) == calculatedKey;
    }

    // Helper method to validate the bank code (must be exactly 2 digits)
    private boolean isValidBankCode(String bankCode) {
        return bankCode != null && bankCode.matches("\\d{" + BANK_CODE_LENGTH + "}");
    }

    // Helper method to validate the branch code (must be exactly 3 digits)
    private boolean isValidBranchCode(String branchCode) {
        return branchCode != null && branchCode.matches("\\d{" + BRANCH_CODE_LENGTH + "}");
    }

    // Helper method to validate the account number (must be exactly 13 digits)
    private boolean isValidAccountNumber(String accountNumber) {
        return accountNumber != null && accountNumber.matches("\\d{" + ACCOUNT_NUMBER_LENGTH + "}");
    }

    // Helper method to validate the RIB key (must be exactly 2 digits)
    private boolean isValidRibKey(String ribKey) {
        return ribKey != null && ribKey.matches("\\d{" + RIB_KEY_LENGTH + "}");
    }

    // Calculate the RIB key (checksum) using the MOD 97-10 algorithm
    private int calculateRIBKey(String ribWithoutKey) {
        String ribWithCountryCode = ribWithoutKey + "2710"; // 2710 is the country code for Tunisia
        long ribAsNumber = Long.parseLong(ribWithCountryCode);
        int checksum = (int) (ribAsNumber % 97);
        return 97 - checksum;
    }

    // Generate a valid RIB (for demonstration)
    public static RIB generateValidRIB(String bankCode, String branchCode, String accountNumber) {
        String ribWithoutKey = bankCode + branchCode + accountNumber;
        int ribKey = calculateRIBKeyStatic(ribWithoutKey);
        return new RIB(bankCode, branchCode, accountNumber, String.format("%02d", ribKey));
    }

    // Static method for calculating the RIB key
    private static int calculateRIBKeyStatic(String ribWithoutKey) {
        String ribWithCountryCode = ribWithoutKey + "2710"; // 2710 is the country code for Tunisia
        long ribAsNumber = Long.parseLong(ribWithCountryCode);
        int checksum = (int) (ribAsNumber % 97);
        return 97 - checksum;
    }

    @Override
    public String toString() {
        return bankCode + " " + branchCode + " " + accountNumber + " " + ribKey;
    }


    public static boolean validateRib(String rib) {
        if (rib.length() != 20) {
            return false; // RIB should typically be 24 characters long in the French standard
        }

        // Extract the RIB without the check digits at the end
        String ribWithoutCheck = rib.substring(0, rib.length() - 2);
        String checkDigits = rib.substring(rib.length() - 2);

        // Append "00" to the RIB without the check digits for the validation
        BigInteger bigRibWithoutCheck = new BigInteger(ribWithoutCheck + "00");

        // Calculate the expected check digits
        BigInteger calculatedCheckDigits = BigInteger.valueOf(97).subtract(bigRibWithoutCheck.mod(BigInteger.valueOf(97)));
        String expectedCheckDigits = String.format("%02d", calculatedCheckDigits.intValue());

        return expectedCheckDigits.equals(checkDigits);
    }

    public static void main(String[] args) {   

        // Validate the generated RIB
        boolean isValid = validateRib("55001000000000000104");
        System.out.println("validity:  " + isValid);
        isValid = validateRib("55001000000000000201");


        System.out.println("validity:  " + isValid);
         isValid = validateRib("55001000000000000395");

        System.out.println("validity:  " + isValid);

         isValid = validateRib("55001000000000000492");
        System.out.println("validity:  " + isValid);
    }
}
