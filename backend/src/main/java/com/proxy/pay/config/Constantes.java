package com.proxy.pay.config;

import java.util.AbstractMap;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.apache.commons.collections.map.StaticBucketMap;

public final class Constantes {

	private Constantes() {
		throw new IllegalStateException("Utility class");
	}

	public static final String CODE_INST_EXPLOITANT = "55";

	public static final Float TVA = 0.19F;
	public static final int PRECISION = 3;
	public static final double SEUIL = 0.4;
	// 00 : MOBILE
	// 01 : WEB (Agence / Agent / Unité de gestion autre qu’agence)
	// 02 : POS
	// 03 : ATM

	public static final int CASHOUT_MULTIPLE_DE_ = 10000;
	public static final int CASHOUT_MAX_RETRAIT = 2000000;

	public final static class NUMS {
		public static final String NUM_AFFILIATION = "A";
		public static final String NUM_MOBILE = "M";
		public static final String NUM_WALLET = "W";
		public static final String NUM_RIB = "R";
		public static final String NUM_CIN = "C";

	}

	public final static class Virement {
		public final static Map<Integer, String> mapEnvDetail = Map.ofEntries(
			Map.entry(1, "1"),
			Map.entry(3, "1"),
			Map.entry(5, "000"),
			Map.entry(7, "0001"),
			Map.entry(8, "21"),
			Map.entry(10, "00"),
			Map.entry(16, "000"),
			Map.entry(19, " "),
			Map.entry(20, "0"),
			Map.entry(21, "00"),
			Map.entry(23, " "),
			Map.entry(24, " "),
			Map.entry(25, "0"),
			Map.entry(26, "1"),
			Map.entry(27, " "),
			Map.entry(28, " "),
			Map.entry(29, " ")
		);
		public final static Map<Integer, String> mapEnvGlobal = Map.ofEntries(
			Map.entry(1, "1"),
			Map.entry(2, "10"),
			Map.entry(3, "1"),
			Map.entry(4, "55"),
			Map.entry(5, "000"),
			Map.entry(7, "0001"),
			Map.entry(8, "11"),
			Map.entry(9, "788"),
			Map.entry(10, "00")

		);
	}
	public final static Map<String, String> mapCodePieceId = Map.of(
			"TNCIN", "CIN",
			"TNPASS", "PS",
			"TNRNE", "RNE");

	public final static class Transaction {

		// public final static int DOCLIENTLETTRAGEINFO_LENGTH=10;
		public final static Map<String, String> MCANAUX = Stream.of(
				new AbstractMap.SimpleImmutableEntry<>("00", "MOBILE"),
				new AbstractMap.SimpleImmutableEntry<>("011", "AGENCE"),
				new AbstractMap.SimpleImmutableEntry<>("012", "AGENT"),
				new AbstractMap.SimpleImmutableEntry<>("02", "POS"),
				new AbstractMap.SimpleImmutableEntry<>("03", "ATM"),
				new AbstractMap.SimpleImmutableEntry<>("SWITCH", "SWITCH"))
				.collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

		// public final static String[] CANAUX={ "MOBILE","WEB","POS","ATM" };
		public final static String[] CANAUX = { "MOBILE", "AGENCE", "AGENT", "POS", "ATM", "SWITCH" };
		public final static String[] XCOMBOOLINSFINPROFITQUAND = { "RealTime", "Clearing", "Period" };

		public final static class OTP_STATUT_CODE {
			public static final String CONSOMME = "CONSOMME";
			public static final String EXPIRE = "EXPIRE";

			// public static final String OTPUTSE = "OTPUTSE" ;

		}

		public final static class MIM_TYPE_CODE {
			public static final String CASHIN = "CASHIN";
			public static final String CASHOUT = "CASHOUT";
			public static final String CASHOUTATM = "CASHOUTA";

			public static final String CHADRESS = "CHADRESS";
			public static final String CLCOMPTE = "CLCOMPTE";
			public static final String NVCOMPTE = "NVCOMPTE";
			public static final String NVMANDAT = "NVMANDAT";
			public static final String TRANFOND = "TRANFOND";
			public static final String GENOTP = "GENOTP";
			public static final String RECLAM = "RECLAM";

			public static final String PAIEMENT = "PAIEMENT";
			public static final String PAIECOMM = "PAIECOMM";
			public static final String VIREM = "VIREM";

			// public static final String OTPUTSE = "OTPUTSE" ;

		}

		public final static class Otp {
			public static final String OTP_NCONSOMME = "NCONSOMME";
			public static final String OTP_VERIFIE = "VERIFIE";
			public static final String OTP_EXPIRE = "EXPIRE";
			public static final String OTP_CONSOMME = "CONSOMME";
		}

		public final static class Commissions {

			public static final Float COM_MAJORANT_MAX = 9999999F;

			public final static class Type {

				public static final String COMAGENT = "COMAGENT";
				public static final String COMINTERCHANGE = "COMINTERCHANGE";
				public static final String COMSWITCHING = "COMSWITCHING";
				public static final String COMMONTANT = "COMMONTANT";
				public static final String COMTTC = "COMTTC";

				public static final String COMTTCDO = "COMTTCDO";
				public static final String COMTTCBEN = "COMTTCBEN";


			}
		}

// UseCase 05, 06, 08, 09 	 Channel = Switch-API-Notify
// UseCase 07, 10 			 Channel = Switch-API-CashOutATM
// UseCase 11, 13 			 Channel = agence
// UseCase 12, 14 			 Channel = agent
// UseCase 15, 16 			 Channel = Switch-API-CashOutATM
// UseCase 17, 18 			 Channel = Switch-API-CashOutATM

		public final class ProviderChannel {
			public static final String MOBILE = "00";
			public static final String WEB = "01";
			public static final String POS = "02";
			public static final String ATM = "03";
			public static final String USSD = "04";
			public static final String KIOSK = "05";
			public static final String SWITCH = "55";
			public static final String SWITCH_CASHOUTATM = "56";
			public static final String SWITCH_NOTIFY = "57";

		}

		public final class TransactionType {
			public static final String Paiement_commercant = "00";
			public static final String Transfert = "01";
			public static final String CashIn = "02";
			public static final String CashOut = "03";
			public static final String CashOutATM = "04";
			public static final String AnnulationCashOutATM = "05";

			public static final String Paiement_facture = "06";
		}

		public final class MillimeParams {
			public static final String CODE_SWITCH = "01";
			public static final String CODE_SWITCH_SIBTEL = "02";

			public static final String CODE_UNITE_GESTION = "UMANAR";
			public static final String CODE_AGENCE_REGULATEUR = "02";
			public static final String CODE_AGENT_PAI_REGULATEUR = "03";
			public static final String CODE_ETAB = "055";
			public static final String CODE_UNITE_GESTION_ATM = "UATM";
			public static final String CODE_CAISSE_ATM = "CATM";



		}

		public final class CodeRetourSwitch {

			public static final String OPERATION_REUSSIE = "00";
			public static final String EREUR_INPUT_RECEIVER_INFO = "44";
			public static final String EREUR_INPUT_PROVIDER_INFO = "45";
			public static final String EREUR_INPUT_PAY_DATETIME = "46";
			public static final String EREUR_INPUT_PAY_REF = "47";
			public static final String EREUR_INPUT_ID_TRN = "48";
			public static final String ERREUR_INPUT_DETAILS = "49";
			public static final String ERREUR_GENERALE = "50";
			public static final String ERREUR_INPUT_TRANSACTION_TYPE = "51";
			public static final String ERREUR_INPUT_TRANSMISSION_NUMBER = "52";
			public static final String ERREUR_INPUT_ID_SESSION = "53";
			public static final String ERREUR_INPUT_SERVICE_PROVIDER = "54";
			public static final String ERREUR_INPUT_SERVICE_RECEIVER = "55";
			public static final String ERREUR_INPUT_QR_CODE = "56";
			public static final String ERREUR_INPUT_AMOUNT = "57";
			public static final String ERREUR_INPUT_ADDITIONAL_AMOUNT = "58";
			public static final String ERREUR_INPUT_PROVIDER_CHANNEL = "59";
			public static final String ERREUR_INPUT_MSISDN_PROVIDER = "60";
			public static final String ERREUR_INPUT_MSISDN_RECEIVER = "61";
			public static final String EREUR_INPUT_WALLET = "62";
			public static final String EREUR_INPUT_IDENTITY_TYPE = "63";
			public static final String EREUR_INPUT_IDENTITY_NUM = "64";
			public static final String EREUR_INPUT_FULLNAME = "65";
			public static final String ERREUR_ENVOI_SMS = "66";
			public static final String EREUR_STATUS_WALLET = "67";
			public static final String EREUR_ASSOCIATION_WALLET_SERVICE_PROVIDER = "89";
			public static final String ERREUR_SOLDE_INSUFFISANT = "91";
			public static final String ERREUR_DEFAUT_WALLET_NOT_DEFINED = "92";
			public static final String ERREUR_OTP_ERRONE = "93";
			public static final String ERREUR_OTP_EXPIRE = "94";
			public static final String EREUR_INIT_SET_DEFAULT_NOT_FOUND = "95";
			public static final String ERREUR_RESULT_CODE_INVALIDE = "100";
			public static final String ERREUR_WALLET_EXPIREE = "222";
			public static final String ERREUR_TRANSACTION_INVALIDE = "223";
			public static final String ERREUR_WALLET_INVALIDE = "224";
			public static final String ERREUR_WALLET_MISE_EN_DISPOSITION = "225";
			public static final String ERREUR_AUTORISATION_IMPOSSIBLE = "226";
			public static final String ERREUR_PLAFOND_REFUND_ATTEINT = "227";
			public static final String ERREUR_NOMBRE_TRANSACTIONS_DEPASSEE = "228";
			public static final String ERREUR_PLAFOND_ATTEINT = "229";
			public static final String ERREUR_NOMBRE_TENTATIVE_DE_REFUND_DEPASSEE = "230";
			public static final String ERREUR_UTILISATION_ABUSIVE_FRAUDE = "231";
			public static final String ERREUR_MONTANT_NON_AUTORISE = "232";
			public static final String ERREUR_ASSOCIATION_MSISDN_ET_NUM_WALLET = "233";
			public static final String ERREUR_TRANSACTION_NOT_FOUND = "234";

		}

		public static final class IdentityType {
			public static final String CIN = "01";
			public static final String Passeport = "02";
			public static final String MF_RNE = "03";

			public static String getIdentityType(String code) {
				switch (code) {
					case CIN:
						return "TNCIN";
					case Passeport:
						return "TNPASS";
					case MF_RNE:
						return "TNRNE";
					default:
						return "unknown"; // or throw an exception based on your requirement
				}
			}
		}

		public final class CodeStatut {
			public static final String Operation_terminee = "00";
			public static final String Deuxieme_validation_necessaire = "01";
			public static final String Operation_non_reussie = "02";
		}
	}

	public final class Wallet {
		public final class WalletType {
			public static final String SOCIAL = "00";
			public static final String STANDARD = "01";
			public static final String COMMERCIAL = "02";
		}
	}

	public final class Services {
		public static final int DEM_NEW_COMPTE = 10;
		public static final int DEM_NEW_MAND = 20;
		public static final int DEM_CLO_COMPTE = 30;

		public static final int DEM_NEW_COMPTE_Val = 40;
		public static final int DEM_NEW_MAND_Val = 50;
		public static final int DEM_CLO_COMPTE_Val = 60;

	}

	public static final String MILLIMES_NOTIFICATION_SUBJECT = "Compte Millime";

	public static final String MILLIMES_NOTIFICATION_MESSAGE = "Votre Demande a été déposée";
	public static final String MILLIMES_NOTIFICATION_DESTINATAIRE_ADMIN = "test-admin";

	public static final String MILLIMES_NOTIFICATION_METHODE_EMAIL = "EMAIL";
	public static final String MILLIMES_NOTIFICATION_METHODE_SMS = "SMS";
	public static final String MILLIMES_NOTIFICATION_METHODE_USER = "USER";

	public static final String MILLIMES_NOTIFICATION_WALLET = "Votre wallet millime a été créé ";
	public static final String MILLIMES_NOTIFICATION_MDP = "Le mot de passe temporaire est : ";

	public static final String MILLIMES_NOTIFICATION_CONNEXION = "Pour se connecter utiliser votre numéro de téléphone et le mot de passe: ";
	public static final String MILLIMES_NOTIFICATION_WALLET_MSG = "Wallet cré pour l'utilisateur ";
	public static final String MILLIMES_NOTIFICATION_MSG_USER = "Une Demande à été déposée pour par l'utilisateur ";

	public static final String MILLIMES_MODE_OUV_COMPTE_MOBILE = "MOBILE";

	public static final String MILLIMES_DOCINX_CODE_CINR = "CINR";
	public static final String MILLIMES_DOCINX_CODE_SELFIE = "SELFIE";
	public static final String MILLIMES_DOCINX_CODE_SIGN = "SIGN";
	public static final String MILLIMES_DOCINX_CODE_PREUVEIE = "PREUVEIE";

	public static final String MILLIMES_IMAGE_CONTENT_TYPE_PNG = "image/png";
	public static final String MILLIMES_IMAGE_CONTENT_TYPE_ZIP = "application/zip";

	public static final String MILLIMES_IMAGE_FILE_NAME_CINR = "cinr.jpg";
	public static final String MILLIMES_IMAGE_FILE_NAME_SELFIE = "selfie.jpg";
	public static final String MILLIMES_IMAGE_FILE_NAME_SIGN = "signature.png";
	public static final String MILLIMES_IMAGE_FILE_NAME_PREUVEIE = "preuvevie";

	/**
	 * Type Personne
	 * 
	 */

	public static final String MILLIMES_PERSONNE_PHYSIQUE = "P";
	public static final String MILLIMES_PERSONNE_MORALE = "M";

	/**
	 * Message retournée par le traitement automatique de la demande
	 * 
	 * 
	 */

	public static final String MILLIMES_MESSAGE_ETUDE_BACKOFFICE = "Demande à l’étude en back office, son sort vous sera notifié très prochainement";
	public static final String MILLIMES_MESSAGE_ERREUR_TRT_DOCS_MANDATAIRE = "Erreur lors du traitement des documents du Mandataire ";
	public static final String MILLIMES_MESSAGE_ERREUR_TRT_AUTOMATIQUE_DMD = "Erreur lors du traitement automatique de la demande ";


	public static final String MILLIMES_CODE_N1 = "N1";
	public static final String MILLIMES_CODE_N2 = "N2";

	public static final String MILLIMES_CODE_N3 = "N3";
	public static final String MILLIMES_CODE_N4 = "N4";
	public static final String MILLIMES_CODE_N5 = "N5";

	/**
	 * indicateurs prédéfinie
	 * 
	 * 
	 */
	public final static class MillimeIndicators {
		// Master indicators
		public static final String SOLDE_MAX = "SOLDE_MAX";
		public static final String SORTIE_MAX = "SORTIE_MAX";

		// Detail indicators (children)
		public static final String SOLDE_CLI = "SOLDE_CLI"; // Child of SOLDE_MAX
		public static final String SORTIE_CLI = "SORTIE_CLI"; // Child of SORTIE_MAX
		public static final String SORTIE_TRANSFER = "SORTIE_TRANSFER"; // For tracking transfer outflow
		public static final String SORTIE_CASHOUT = "SORTIE_CASHOUT"; // For tracking cashout outflow
	}
	public static final String MILLIMES_INDICATEUR_SOLDE_CODE = "SOLDE";
	/**	cumul des sorties de fonds : cumul total   */
	public static final String MILLIMES_INDICATEUR_PLAFOND_TRANSACTIONS_CODE = "CUMULT";
	/**	cumul des sorties de fonds en espèces : cumul cash out  */
	public static final String MILLIMES_INDICATEUR_PLAFOND_CASHOUT_CODE = "CUMULCH";


	/**
	 * Status Code
	 * 
	 * 
	 */
	public static final String MILLIMES_DEMANDE_DEPOSEE = "DEPOSEE";
	// public static final String MILLIMES_DEMANDE_DEPOSEE="DEPOSEE";

	/**
	 * statut Compte et Wallet
	 * 
	 * 
	 */

	public static final String MILLIMES_COMPTE_ACTIF = "ACTIF";
	public static final String MILLIMES_COMPTE_FERME = "FERME";
	public static final String MILLIMES_COMPTE_SUSPENDU = "SUSP";

	public static final String MILLIMES_WALLET_ACTIF = "ACTIF";
	public static final String MILLIMES_WALLET_FERME = "FERME";
	public static final String MILLIMES_WALLET_SUSPENDU = "SUSP";

	public static final String MILLIMES_PDF_NAME = "contrat.pdf";

	public static final String MILLIMES_CODE_STATUT_VIREM_ATTENTE = "ATTENTE";
	public static final String MILLIMES_CODE_STATUT_VIREM_EXECUTE = "EXECUTE";


	/*
	 * User Message
	 */

	public static final String MILLIMES_MESSAGE_USER_UPDATE = "User Details Updated Successfully.";
	public static final String MILLIMES_MESSAGE_USER_DELETED = "User Deleted Successfully.";

	public static final String MILLIMES_MESSAGE_USER_EMAIL_VERIF = "Verification Link Send to Registered E-mail Id.";

	public static final String MILLIMES_MESSAGE_USER_RESET_PWD = "Reset Password Link Send Successfully to Registered E-mail Id.";
	/**
	 * Separateur
	 */
	public static final String LIST_SEPARATEUR = ",";
	public static final String UNDERSCORE = "_";
	public static final String EQUAL = "=";
	public static final String COMMA = ",";
	public static final String WHITE_SPACE = " ";
	public static final String DASH = "-";
	public static final String RETURN_TO_LINE = "\n";

	/**
	 * Default language
	 */
	public static final String DEFAULT_LANGUAGE = "fr";
	public static final String DEFAULT_TZ = "Africa/Tunis";

	/**
	 * msg
	 */
	public static final String ERROR_INVALID_PHONE_NUMBER_MSG = "Invalid format phone number";
	public static final String ERROR_INVALID_EMAIL_FORMAT_MSG = "Invalid email format";
	public static final String ERROR_DUPLICATED_MAIL_MSG = "MAIL used";
	public static final String ERROR_USER_NOT_FOUND_MSG = "User not found!";

	public static final String ERROR_KEYGEN_TYPE_NULL = "KEYGEN_TYPE_NULL";
	public static final String ERROR_GENERATE_KEY = "INVALID_GENERATE_KEY";
	public static final String ERROR_INVALIF_KEY_TYPE = "INVALID_KEY_TYPE";

	/**
	 * Error codes
	 */
	// HttpStatus.NOT_FOUND
	public static final String ERROR_USER_NOT_FOUND = "USER_NOT_FOUND";
	public static final String ERROR_EMAIL_NOT_FOUND = "ERROR_EMAIL_NOT_FOUND";
	public static final String ERROR_PROFILE_NOT_FOUND = "PROFILE_NOT_FOUND";
	public static final String ERROR_SPECIALITE_NOT_FOUND = "SPECIALITE_NOT_FOUND";
	public static final String ERROR_LINK_NOT_FOUND = "LINK_NOT_FOUND";
	public static final String ERROR_PV_NOT_FOUND = "PV_NOT_FOUND";
	public static final String ERROR_FILE_NOT_FOUND = "FILE_NOT_FOUND";
	public static final String ERROR_ADDITIONAL_INFO_NOT_FOUND = "ADDITIONAL_INFO_NOT_FOUND";
	public static final String ERROR_ADDITIONAL_INFO_REQUEST_NOT_FOUND = "ADDITIONAL_INFO_REQUEST_NOT_FOUND";

	public static final String ERROR_DCI_NOT_FOUND = "FILE_NOT_FOUND";

	public static final String XLS_EXTENSION = "xls";
	public static final String XLSX_EXTENSION = "xlsx";
	public static final String TXT_EXTENSION = "txt";





	public final class ClearingComptes {

		// SMT : Paiement Marchand
		public static final String SMT_PAIEMENT_MARCHAND_IN  = "5xxx-1-01-1";
		public static final String SMT_PAIEMENT_MARCHAND_OUT = "5xxx-1-01-2";
	
		// SMT : CashOut Mobile
		public static final String SMT_CASHOUT_IN  = "5xxx-1-02-1";
		public static final String SMT_CASHOUT_OUT = "5xxx-1-02-2";
	
		// SMT : Retrait ATM Mobile
		public static final String SMT_RETRAIT_ATM_IN  = "5xxx-1-04-1";
		public static final String SMT_RETRAIT_ATM_OUT = "5xxx-1-04-2";
	
		// SMT : Transfert Mobile
		public static final String SMT_TRANSFERT_IN  = "5xxx-1-06-1";
		public static final String SMT_TRANSFERT_OUT = "5xxx-1-06-2";
	
		// SMT : Paiement Facture
		public static final String SMT_FACTURE_IN  = "5xxx-1-07-1";
		public static final String SMT_FACTURE_OUT = "5xxx-1-07-2";
	
		// SMT : Charge Back Achat
		public static final String SMT_CBA_ACHAT_IN  = "5xxx-1-11-1";
		public static final String SMT_CBA_ACHAT_OUT = "5xxx-1-11-2";
	
		// SMT : Charge Back Retrait ATM Mobile
		public static final String SMT_CBA_RETRAIT_ATM_IN  = "5xxx-1-14-1";
		public static final String SMT_CBA_RETRAIT_ATM_OUT = "5xxx-1-14-2";
	
		// SMT : Charge Back Transfert Mobile
		public static final String SMT_CBA_TRANSFERT_IN  = "5xxx-1-16-1";
		public static final String SMT_CBA_TRANSFERT_OUT = "5xxx-1-16-2";
	
		// SIBTEL : Virement
		public static final String SIBTEL_VIREMENT_IN  = "5xxx-2-10-1";
		public static final String SIBTEL_VIREMENT_OUT = "5xxx-2-10-2";
	
		// SIBTEL : Prélèvement
		public static final String SIBTEL_PRELEVEMENT_IN  = "5xxx-2-20-1";
		public static final String SIBTEL_PRELEVEMENT_OUT = "5xxx-2-20-2";
	
	}
	

}
