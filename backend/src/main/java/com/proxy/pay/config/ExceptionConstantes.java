package com.proxy.pay.config;

import org.springframework.http.*;

public final class ExceptionConstantes {

    private ExceptionConstantes() {
		throw new IllegalStateException("Utility class");
    }

    public final static HttpStatus CANAL=HttpStatus.UNPROCESSABLE_ENTITY;
    //familles
    public final static class KEYCLOAK {
      public static final int ACCESS_DENIED=1;        
    }
    public final static class CRUD {
      //les numeros d'ordre
        public static final int ENTITE_NON_TROUVEE=1;        
        public static final int ENTITE_DUPLIQUEE=2;
        public static final int CONSTRAINTE_NON_RESPECTEE=3;  
        public static final int CONSTRAINTE_UK_NON_RESPECTEE=4;  
        public static final int CONSTRAINTE_GENERALE_NON_RESPECTEE=5;  
        public static final int CREATION_ERR=6;  

        
    }
    public final static class SWITCH {

        public static final int OPERATION_REUSSIE = 00;
        public static final int EREUR_INPUT_RECEIVER_INFO = 44;
        public static final int EREUR_INPUT_PROVIDER_INFO = 45;
        public static final int EREUR_INPUT_PAY_DATETIME = 46;
        public static final int EREUR_INPUT_PAY_REF = 47;
        public static final int EREUR_INPUT_ID_TRN = 48;
        public static final int ERREUR_INPUT_DETAILS = 49;
        public static final int ERREUR_GENERAL = 50;
        public static final int ERREUR_INPUT_TRANSACTION_TYPE = 51;
        public static final int ERREUR_INPUT_TRANSMISSION_NUMBER = 52;
        public static final int ERREUR_INPUT_ID_SESSION = 53;
        public static final int ERREUR_INPUT_SERVICE_PROVIDER = 54;
        public static final int ERREUR_INPUT_SERVICE_RECEIVER = 55;
        public static final int ERREUR_INPUT_QR_CODE = 56;
        public static final int ERREUR_INPUT_AMOUNT = 57;
        public static final int ERREUR_INPUT_ADDITIONAL_AMOUNT = 58;
        public static final int ERREUR_INPUT_PROVIDER_CHANNEL = 59;
        public static final int ERREUR_INPUT_MSISDN_PROVIDER = 60;
        public static final int ERREUR_INPUT_MSISDN_RECEIVER = 61;
        public static final int EREUR_INPUT_WALLET = 62;
        public static final int EREUR_INPUT_IDENTITY_TYPE = 63;
        public static final int EREUR_INPUT_IDENTITY_NUM = 64;
        public static final int EREUR_INPUT_FULLNAME = 65;
        public static final int ERREUR_ENVOI_SMS = 66;
        public static final int EREUR_STATUS_WALLET = 67;
        public static final int EREUR_ASSOCIATION_WALLET_SERVICE_PROVIDER = 89;
        public static final int ERREUR_SOLDE_INSUFFISANT = 91;
        public static final int ERREUR_DEFAUT_WALLET_NOT_DEFINED = 92;
        public static final int ERREUR_OTP_ERRONE = 93;
        public static final int ERREUR_OTP_EXPIRE = 94;
        public static final int EREUR_INIT_SET_DEFAULT_NOT_FOUND = 95;
        public static final int ERREUR_RESULT_CODE_INVALIDE = 100;
        public static final int ERREUR_WALLET_EXPIREE = 222;
        public static final int ERREUR_TRANSACTION_INVALIDE = 223;
        public static final int ERREUR_WALLET_INVALIDE = 224;
        public static final int ERREUR_WALLET_MISE_EN_DISPOSITION = 225;
        public static final int ERREUR_AUTORISATION_IMPOSSIBLE = 226;
        public static final int ERREUR_PLAFOND_REFUND_ATTEINT = 227;
        public static final int ERREUR_NOMBRE_TRANSACTIONS_DEPASSEE = 228;
        public static final int ERREUR_PLAFOND_ATTEINT = 229;
        public static final int ERREUR_NOMBRE_TENTATIVE_DE_REFUND_DEPASSEE = 230;
        public static final int ERREUR_UTILISATION_ABUSIVE_FRAUDE = 231;
        public static final int ERREUR_MONTANT_NON_AUTORISE = 232;
        public static final int ERREUR_ASSOCIATION_MSISDN_ET_NUM_WALLET = 233;
        public static final int ERREUR_TRANSACTION_NOT_FOUND = 234;
        





    }

    public final static class CONF {
      public static final int DEVISE_PAR_DEFAUT_NCONF=1; //Devise par défaut non configurée
      public static final int OPERATEUR_NON_AUTORISE=2;  //Opérateur {0} non autorisé 
      public static final int OPERATEUR_NON_CONF=6;  //Opérateur non configuré   
      public static final int OPERATEUR_NON_CAISSIER=8;  //Operateur n'est pas caissier

      public static final int UTILISATEUR_NON_CONF=9;    //Utilisateur non configuré
      public static final int NO_ENTITY_MANAGER=10;  //Erreur au niveau de l'EntityManager
 
      public static final int UG_NON_CONFIGUREE=11;    // ("UG non configurée");                                          
      public static final int CAISSE_NON_CONFIGUREE=12;    // ("Caisse non configurée");                                          
      public static final int AGENT_NON_CONFIGUREE=13;    // ("Agent non configurée");      

    }

    public final static class BUSINESS {
      public static final int SOLDE_INSUFFISANT=3;       
      public static final int DONNEUR_NON_TROUVE=5; 
      public static final int AGENT_NON_TROUVE=6; 
      public static final int QR_CODE_NULL=7; 
      public static final int PAYMENT_REF_ERR=8; 
      public static final int REPONSE_SWITCH_ERR=9; 
      public static final int TRANSACTION_NON_TROUVEE=10; // Transaction non trouvée
      public static final int TYPE_OP_NONTROUVEE=11; // Type Opération non trouvée
      public static final int STATUT_TRANS_ERR=12; //Impossible de changer le statut de la transaction
      public static final int GEN_RECU_ERR=13; //Erreur de génération de reçu
      public static final int OP_INTER_AGENT_NON_AUTORISE=14; //"Opération  entre agents non autorisée"
      public static final int OP_NON_AUTORISE=15; //"Opération  entre agents non autorisée"
      public static final int OP_ERR=16; //Erreur pendant le traitement de l'opération
      public static final int PARAM_OBG_NUL=17; //paramètre obligatoire nul


      public static final int OTP_EXPIRE=18;            // -- "OTP Expiré "
      public static final int OTP_NON_TROUVE=19;        // -- "OTP non trouvée"
      public static final int OTP_NON_VALIDE=20;        // -- "OTP non valide"
      public static final int INST_NON_CONFORME=21;     // -- "Institution " + otp.substring(0, 3) + " non conforme"
      public static final int COMPTE_NON_TROUVE=22;
      public static final int AGENT_GEN_OTP_ERR=23;     //  "un agent ne peut pas générer un OTP"
      public static final int INST_EXPLOIT_NON_CONF=24; //Institution non configurée
      public static final int SIBTEL_ERR=25;
      public static final int PAS_DE_FACTURE=26;
      public static final int SOLDE_CAISSE_INSUFFISANT=27;
      public static final int PERSONNE_NON_TROUVEE=28;     //Personne non Trouvée
      public static final int MILLIMES_MESSAGE_ETUDE_BACKOFFICE=29;     
      public static final int DEMANDE_EXISTANTE=30;    
      public static final int DEMANDE_TRAITEE=31;     

      public static final int STATUT_ERR=32;
      public static final int CLEARING_COMPTE_EXCEEDS_AFFECTE = 33;     

       

      



      
    }

    

}
