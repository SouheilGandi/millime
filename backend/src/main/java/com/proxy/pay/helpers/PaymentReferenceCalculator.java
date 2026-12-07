package com.proxy.pay.helpers;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.Optional;
import java.util.Random;

import com.proxy.pay.config.Constantes;
import com.proxy.pay.config.ExceptionConstantes;
import com.proxy.pay.entities.PprEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.repositories.PprRepository;

import lombok.extern.slf4j.Slf4j;

// z = x + y + date.getDayOfMonth() + 100 * date.getHour() + date.getMinute();
@Slf4j
public class PaymentReferenceCalculator {
    private static final String[] base20 = {"0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "A", "B", "C", "D", "E", "F", "G", "H", "K", "L"};


    public static String calculatePaymentReferencev2(String don, boolean idDon, String ben, boolean idBen,  LocalDate date, int hh, int mn) {
      int intd,intb,q, q1, q2, r1, r2, x, y, z, z1, z2, z3;
      String ppr = "";
      String d=don.substring(don.length()-8),b=ben.substring(ben.length()-8);

      // if ( d.length() > 8 )
      //   d=d.substring(d.length()-8);

      intd=Integer.parseInt(d);
      q1 = intd / 1_000_000;
      r1 = intd - 1_000_000 * q1;
      q2 = intd / 9;
      r2 = intd - 9 * q2;
      x = r1 + r2 + q1 + 1;
      if ( idDon )
        x= x + x % 10;
      if (x > 1_000_000)
        x=x%1_000_000;


      intb=Integer.parseInt(b);
      q1 = intb / 1_000_000;
      r1 = intb - 1_000_000 * q1;
      y = r1 + q1;
      if ( idBen)
        y= y + y % 10;
      if (y > 1_000_000)
        y = y%1_000_000;

      z = x + y + date.getDayOfYear() + (100 * hh) + mn;
      q = z / 1_000_000;
      r1 = z - 1_000_000 * q;
      z = r1 + q;
      z1 = z / 10_000;
      r1 = z - 10_000 * z1;
      z2 = r1 / 100;
      z3 = r1 - 100 * z2;

      // Convert z1 to base 20
      q = z1 / 20;
      r1 = z1 - 20 * q;
     // ppr = base20[q] + base20[r1 + 1];
      ppr =  base20[q]+base20[r1 ];
      // Convert z2 to base 20
      q = z2 / 20;
      r1 = z2 - 20 * q;
     // ppr += base20[q] + base20[r1 + 1];
      ppr +=base20[q]+base20[r1 ];

      // Convert z3 to base 20
      q = z3 / 20;
      r1 = z3 - 20 * q;
    //  ppr += base20[q] + base20[r1 + 1];
      ppr +=base20[q]+base20[r1 ];
      return ppr;
  }

// payment provider reference
    public static String calculatePaymentReference(String d, String b, LocalDate date, int hh, int mn) {
        int q, q1, q2, r1, r2, x, y, z, z1, z2, z3;
        String ppr = "";

        if (b==null )
          b="1";
        q1 = Integer.parseInt(d) / 1_000_000;
        r1 = Integer.parseInt(d) - 1_000_000 * q1;
        q2 = Integer.parseInt(d) / 9;
        r2 = Integer.parseInt(d) - 9 * q2;
        x = r1 + r2 + q1 + 1;
        q1 = Integer.parseInt(b) / 1_000_000;
        r1 = Integer.parseInt(b) - 1_000_000 * q1;
        y = r1 + q1;
        z = x + y + date.getDayOfYear() + (100 * hh) + mn;
        q = z / 1_000_000;
        r1 = z - 1_000_000 * q;
        z = r1 + q;
        z1 = z / 10_000;
        r1 = z - 10_000 * z1;
        z2 = r1 / 100;
        z3 = r1 - 100 * z2;

        // Convert z1 to base 20
        q = z1 / 20;
        r1 = z1 - 20 * q;
       // ppr = base20[q] + base20[r1 + 1];
        ppr =  base20[q]+base20[r1 ];
        // Convert z2 to base 20
        q = z2 / 20;
        r1 = z2 - 20 * q;
       // ppr += base20[q] + base20[r1 + 1];
        ppr +=base20[q]+base20[r1 ];

        // Convert z3 to base 20
        q = z3 / 20;
        r1 = z3 - 20 * q;
      //  ppr += base20[q] + base20[r1 + 1];
        ppr +=base20[q]+base20[r1 ];
        return ppr;
    }
    public static void main2(String[] args) {
      String don = "20000000";  // Example donor number
      String ben = "12341234";  // Example beneficiary number
    
      // Get current date and time
      LocalDateTime now = LocalDateTime.now();
      LocalDate date = now.toLocalDate();
      int hh = now.getHour();
      int mn = now.getMinute();

      // Generate payment reference using current date and time
      String ppr = calculatePaymentReference(don, ben, date, hh, mn);
      String rpr = calculatePaymentReference(don, ben, date, hh, mn);


      // Output the payment reference
      System.out.println("Payment reference: " + ppr +"\nReceiver reference: " + rpr);
  }


    // Method to generate the desired PPR array
    public static String generatePPR2(PprRepository pprrepo) throws MimException {
      // Initialize arrays
      if (pprrepo==null){
        log.info("generate PPR ERROR");
        throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.OP_ERR); 
      }

      int[] ti = new int[6];
      String[] ppr = new String[6];
      String[] b = {"0", "A", "2", "B", "4", "C", "6", "D", "8", "E", "1", "F", "3", "G", "5", "H", "7", "K", "9", "L"};

      int limiteCompteur = 10;
      Random random = new Random();

      for (int i = 0; i < 6; i++) {
          int compteur = 0;
          int valeurRandom;

          // Find a non-zero random number with up to six digits
          do {
              valeurRandom = random.nextInt(100000); // Random number between 0 and 99999
              compteur++;
              if (compteur == limiteCompteur) {
                  valeurRandom = 1; // Fallback value if limit is reached
              }
              if (compteur==0)
                log.info("zero detected" );
          } while (valeurRandom == 0);

          // Calculate remainder of the random number by 20
          ti[i] = valeurRandom % 20;

          // Store the corresponding value from array b
          int j = ti[i] + 1;
          ppr[i] = b[j];

          // Rotate the array b based on ti[i]
          for (int k = 0; k < i; k++) {
              for (int l = 0; l < 20; l++) {
                  String temp = b[l];
                  b[l] = b[20 - l];
                  b[20 - l] = temp;
              }
          }
      }
      // Check if the generated PPR exists in the table zPpr
      boolean exists = false;

      //pprrepo.findFirstByPprCode(String.join("", ppr)).orElse(()->generatePPR(pprrepo) );
      pprrepo.findFirstByPprCode(String.join("", ppr)).ifPresent((v)->{
        try {
         log.info("PPR found "+String.join("", ppr));
         generatePPR(pprrepo);
        } catch (MimException e) {
          // TODO Auto-generated catch block
          e.printStackTrace();
        }
      } );

      return String.join("", ppr);
  }



  public static String generatePPR(PprRepository pprrepo) throws MimException {

    if (pprrepo==null){
      log.info("generate PPR ERROR");
      throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.OP_ERR); 
    }

    String[] ppr = generatePPRArray();
    Optional <PprEntity> optPprEntity= pprrepo.findFirstByPprCode(String.join("", ppr));
    if (optPprEntity.isPresent()){
      log.info("ppr collision detected");
      return String.join("", generatePPRArray()); 
    }

    LocalDate ldt=LocalDate.now(ZoneId.of(Constantes.DEFAULT_TZ));
    PprEntity pprEntity = PprEntity.builder().pprCode(String.join("", ppr)).pprDate(ldt).build();

    pprrepo.save(pprEntity);

    return String.join("", ppr); 
  }

    // Method to generate the desired PPR array
    public static String[] generatePPRArray() {
        // Initialize arrays
        int[] ti = new int[6];
        String[] ppr = new String[6];
        String[] b = {"0", "A", "2", "B", "4", "C", "6", "D", "8", "E", "1", "F", "3", "G", "5", "H", "7", "K", "9", "L"};

        int limiteCompteur = 10;
        Random random = new Random();

        for (int i = 0; i < 6; i++) {
            int compteur = 0;
            int valeurRandom;

            // Find a non-zero random number with up to six digits
            do {
                valeurRandom = random.nextInt(100000); // Random number between 0 and 99999
                compteur++;
                if (compteur == limiteCompteur) {
                    valeurRandom = 1; // Fallback value if limit is reached
                }
                if (valeurRandom==0)
                    System.out.println("zero detected compteur=="+compteur );
            } while (valeurRandom == 0);

            // Calculate remainder of the random number by 20
            ti[i] = valeurRandom % 20;

            // Store the corresponding value from array b
            int j = ti[i];
            ppr[i] = b[j];

            // Rotate the array b based on ti[i]
            rotateArray(b, i);
        }
        return ppr;
    }

    // Helper method to rotate the array b
    private static void rotateArray(String[] b, int rotations) {
        for (int k = 0; k < rotations; k++) {
            String lastElement = b[b.length - 1];
            for (int l = b.length - 1; l > 0; l--) {
                b[l] = b[l - 1];
            }
            b[0] = lastElement;
        }
    }

    public static void main(String[] args) {

      String[] ref=null;
      for (int l=0; l<100000;l++){
        ref=generatePPRArray();
        if (l%1000==0)
          System.out.println("Generated PPR: " + String.join("", ref));

      }
    }
}





