package com.proxy.pay.helpers;

import java.util.Calendar;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public class IdSessionGenerator {

    // Déclaration de existingIds en tant que membre statique
    private static Set<String> existingIds = new HashSet<>();

    public static String generateIdSession(String codeInsFin, int typeIdSession) {
        if (codeInsFin == null || !codeInsFin.matches("\\d{3}")) {
            throw new IllegalArgumentException("Le code InsFin doit être composé de 3 caractères numériques.");
        }
        if (typeIdSession != 1 && typeIdSession != 2) {
            throw new IllegalArgumentException("Le typeIdSession doit être 1 (Provider) ou 2 (Receiver).");
        }

        // Obtenir l'année actuelle sous forme de 2 caractères (ex: 24 pour 2024)
        String year = String.valueOf(Calendar.getInstance().get(Calendar.YEAR)).substring(2);

        // Obtenir le quantième de l'année (de 001 à 366)
        Calendar calendar = Calendar.getInstance();
        int dayOfYear = calendar.get(Calendar.DAY_OF_YEAR);
        String dayOfYearStr = String.format("%03d", dayOfYear);  // Formater sur 3 caractères

        String randomNum;
        String idSession;

        // Générer un idSession unique
        do {
            // Générer un nombre aléatoire de 11 chiffres non tous nuls
            randomNum = generateRandomNumber(11);
            
            // Construction de l'idSession
            idSession = codeInsFin + typeIdSession + year + dayOfYearStr + randomNum;
        } while (existingIds.contains(idSession));  // Vérifier l'unicité

        // Ajouter l'id généré à l'ensemble des ids existants
        existingIds.add(idSession);

        return idSession;
    }

    // Méthode pour générer un nombre aléatoire de n chiffres non tous nuls
    private static String generateRandomNumber(int length) {
        Random random = new Random();
        StringBuilder randomNumber = new StringBuilder();
        boolean allZeros = true;

        for (int i = 0; i < length; i++) {
            int digit = random.nextInt(10);  // Chiffre entre 0 et 9
            if (digit != 0) {
                allZeros = false;
            }
            randomNumber.append(digit);
        }

        // Si tous les chiffres sont des zéros, recommencer
        if (allZeros) {
            return generateRandomNumber(length);
        }

        return randomNumber.toString();
    }

    public static void main(String[] args) {
        // Générer un idSessionProvider
        String idSessionProvider = generateIdSession("123", 1);
        System.out.println("idSessionProvider: " + idSessionProvider);

        // Générer un idSessionReceiver
        String idSessionReceiver = generateIdSession("123", 2);
        System.out.println("idSessionReceiver: " + idSessionReceiver);
    }
}
