import 'package:flutter/material.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';



//constantes

final int CONNECT_CHECK_EVRY_S=10;
final int CODE_TYPE_RECLAM_TRANS=4;
final CANAL_MOBIL="MOBILE";
final EDP_EXPLOITANT="MILLIME";
final EDP_EXPLOITANT_CODE="055";

final QRCODE_TIME_OUT=15;
final wallet_fields=[0,3,5,8,9,17];

const PIN_AUTH_METHOD="pin";
const PIN_LENGTH=6;
const ID_LENGTH=8;

const ASKALWAYSOTP=false; //



const PASSWORD_AUTH_METHOD="password";

final auth_methods=["pin","password"];

final Map<String, Map<String,String>> codePieceToLabelMapper={

  'fr':{
  'TNCIN'   :'CIN',
  'TNPASS'  :'PS',
  'TNRNE'   :'RNE',
  'CIN'     :'CIN',


  },

  'en':{
  'TNCIN'   :'CIN',
  'TNPASS'  :'PS',
  'TNRNE'   :'RNE'},

  'ar':{
  'TNCIN'   :'CIN',
  'TNPASS'  :'PS',
  'TNRNE'   :'RNE'},

} ;




class RegexInfo {
  final RegExp regEx;
  final String errorMessage;

  RegexInfo({required this.regEx, required this.errorMessage});
}

class ValidationResult {
  final bool isValid;
  final String? errorMessage;

  ValidationResult({required this.isValid, this.errorMessage});
}

final Map<String, RegexInfo> regexMap = {
  'TNCIN': RegexInfo(
    regEx: RegExp(r'^[0-9]{8}$'),
    errorMessage: 'err_tncin_regex',
  ),
  'TNPASS': RegexInfo(
    regEx: RegExp(r'^[A-Z][0-9]{6}$'),
    errorMessage: 'err_tnpassport_regex',
  ),
  'YYYY_MM_DD': RegexInfo(
    regEx: RegExp(r'^\d{4}-\d{2}-\d{2}$'),
    errorMessage: 'La valeur doit être une date au format YYYY-MM-DD.',
  ),
};


ValidationResult doesValueMatchRegex(String key, String value) {
  final RegexInfo? regexInfo = regexMap[key];
  if (regexInfo == null) {
    throw ArgumentError('La clé $key n\'existe pas dans la map.');
  }

  if (regexInfo.regEx.hasMatch(value)) {
    return ValidationResult(isValid: true);
  } else {
    return ValidationResult(isValid: false, errorMessage: regexInfo.errorMessage);
  }
}



final kHintTextStyle = TextStyle(
  color: Color.fromARGB(137, 10, 10, 10),
  fontFamily: 'OpenSans',
);

final kLabelStyle = TextStyle(
  color: Color.fromARGB(255, 8, 8, 8),
  fontWeight: FontWeight.bold,
  fontFamily: 'OpenSans',
);




final labelStyle4=const TextStyle(color: Color.fromARGB(255, 11, 11, 11), fontSize: 16, fontWeight: FontWeight.w600);

final labelStyle22=const TextStyle(color: Color.fromARGB(255, 15, 15, 14), fontSize: 14, fontWeight: FontWeight.w400);


final labelStyle2Smaller=const TextStyle(color: Color.fromARGB(255, 54, 53, 61), fontSize: 13, fontWeight: FontWeight.w400);
final labelStyle3Smaller=const TextStyle(color: Color.fromARGB(255, 16, 144, 6), fontSize: 13, fontWeight: FontWeight.w600);


//final greenmim=Color.fromARGB(255, 117, 199, 121);


// final List<String> CANAUX=const ["MOBILE","WEB","POS","ATM"];
final CODE_CANAL_MOBIL="00";

final codeInsFin ="055";
final CGUINDEX =0; 
final PCINDEX = 1;
final FAQINDEX=2;

final DEFAULT_DATE_FORMAT ="yyyy-MM-dd";

final DEFAULT_LOCALE = 'fr';

final CODE_FACTURIER_STEG = '701';
final CODE_FACTURIER_SONEDE = '502';

final CODE_FACTURIER_STA = '003';
final CODE_FACTURIER_CNTE = '004';
final CODE_FACTURIER_TOPNET = '600';

final map_code_facturiers={ 'CNTE':CODE_FACTURIER_CNTE, 'TOPNET':CODE_FACTURIER_TOPNET  };

class Params {
  String? url;
  String? desg;
  String? param;
  Params({
    this.url, 
    this.desg, 
    this. param
  });

}

final Map<String, Map<String, String>> facturierCodeToDsg = 
      {
       "502":       {"dsg":  "SONEDE"},
       "701":       { "dsg" :"STEG" },
       "003":       {"dsg":"STA" },
       "004":       {"dsg":   "CNTE"},
       "600":       {"dsg": "TOPNET"},                     
      } ;


final Map<String, Map<String, Params?>> facturierCodeToCritereType = 
      {
        //"SONEDE" 
       "502":      {  "REFPOLICE":  Params( url: "invoices", desg: 'police'.tr,      param: 'objectReference' ),
                      "REFFACTU":  Params( url: "invoices", desg: 'facture'.tr,      param: 'objectReference' )
       
       },

       // "STEG" 
       "701":       { "REFFACTU" : Params( url: "invoices", desg: 'facture'.tr,     param: 'objectReference' )},

       // "STA"
        "003":      {"CLIENTCODE": Params( url: "recharges",desg: 'codeClient'.tr,  param: 'clientCode')},

        //"CNTE" 
        "004":      {"REFFACTU":   Params( url: "invoices", desg: 'identEleve'.tr,  param: 'objectReference')},

       // "TOPNET" 
       "600":       {"CLIENTCODE": Params( url: "invoices", desg: 'codeClient'.tr,  param: 'clientCode'),
                     "CLIENTCIN":  Params( url: "invoices", desg: 'clientCin'.tr,   param: 'clientCin'),
                     "CLIENTPHONE":Params( url: "invoices", desg: 'clientPhone'.tr, param: 'clientPhone')},
      } ;

  const STEG=         "A00090663";     //: "${base}STEG.png",
  const SONEDE =      "A00090664";     //: "${base}SONEDE.png",
  const STA=          "A00090037";     //: "${base}STA.png",
  const CNTE=         "M10847585";     //: "${base}CNTE.png",
  const TOPNET=       "A04359019";     //: "${base}TOPNET.png",
      
  // Mapping of facturier codes to display labels for Paiement transactions
  const Map<String, String> facturierCodeToLabel = {
    'A00090663': 'STEG',
    'A00090664': 'SONEDE',
    'A00090037': 'STA',
    'M10847585': 'CNTE',
    'A04359019': 'TOPNET',
  };
      
  const SOLDE_STA_MIN_PP =  30000;
  const SOLDE_STA_MAX_PP = 999999999;
  const  CHARGE_STA_MAX_PP = 100000;

  const SOLDE_STA_MIN_PM = 100000;
  const SOLDE_STA_MAX_PM = 999999999;
   const  CHARGE_STA_MAX_PM = 1000000;

  const INTERVAL_STA_PM = 100000;
  const INTERVAL_STA_PP = 10000;
   
  /* QR CODE CONSTANTS */
  const MERCHANT_ACCOUNT_INFORMATION="29";
  const MERCHANT_MSISDN="03";


  const NUM_AFFILIATION= 'A' ;
  const NUM_MOBILE= 'M' ;
  const NUM_WALLET= 'W' ;
  const NUM_RIB= 'R' ;

class EMVcoConstants {
  // Payload Format Indicator (always 01)
  static const String payloadFormatIndicator = "00";
  static const String payloadFormatIndicatorValue = "01";
  
  // Point of Initiation Method (static or dynamic QR code)
  static const String pointOfInitiationMethod = "01";
  static const String pointOfInitiationMethodStatic = "11";
  static const String pointOfInitiationMethodDynamic = "12";
  
  // Merchant Account Information (e.g., globally unique identifier)
  static const String merchantAccountInformation = "26";
  static const String merchantAccountInformationGloballyUniqueIdentifier = "00";

  // Merchant Category Code
  static const String merchantCategoryCode = "52";

  // Transaction Currency
  static const String transactionCurrency = "53";

  // Transaction Amount
  static const String transactionAmount = "54";

  // Country Code
  static const String countryCode = "58";

  // Merchant Name
  static const String merchantName = "59";

  // Merchant City
  static const String merchantCity = "60";

  // Additional Data Field Template
  static const String additionalDataFieldTemplate = "62";

  // Merchant Information Language Template
  static const String merchantInformationLanguageTemplate = "64";

  // CRC (always at the end)
  static const String crc = "63";

  // Additional Data Field Elements
  static const String billNumber = "01";
  static const String mobileNumber = "02";
  static const String storeLabel = "03";
  static const String loyaltyNumber = "04";
  static const String referenceLabel = "05";
  static const String customerLabel = "06";
  static const String terminalLabel = "07";
  static const String purposeOfTransaction = "08";
  static const String additionalConsumerDataRequest = "09";

  // Merchant Information Language Template Elements
  static const String languagePreference = "00";
  static const String merchantNameAlternateLanguage = "01";
  static const String merchantCityAlternateLanguage = "02";
}


