// lib/profile/fiche_client/data.dart
// CustomData class for PDF generation in Fiche Client

import 'package:intl/intl.dart' as intl;
import 'package:millime/localizationMillime/localization/app_localization.dart';
import 'package:millime/models/docInY.dart';

class CustomData {
  CustomData({
    this.compte,
    this.docinys,
    this.senario,
    this.devise,
  });

  final dynamic compte;
  final List<DocInY>? docinys;
  final String? senario;
  final String? devise;

  static Map<String, String> infosTituP = {
    'key_type_et_piece': '',
    'key_nom_et_prenom': '',
    'key_date_naissance': '',
    'key_adresse': '',
    'key_tel': '',
  };

  static Map<String, String> infosTituM = {
    'key_type_et_piece': '',
    'key_raison_soc2': '',
    'key_date_creation2': '',
    'key_adresse': '',
    'key_tel': '',
  };

  static String? currentDateTimeFormat;
  static String? defaultDateTimeFormat;
  static String? currentDateTimeFormatOnlyDate;

  String? currentLg = AppLocalization.of().locale.languageCode;

  static intl.DateFormat? defaultFormatter;
  static intl.DateFormat? currentFormatter;
  static intl.DateFormat? currentFormatterOnlyDate;

  Map<String, String> loadInfosfromCompte2({
    String pppm = "pp",
    String mandtitu = "titu",
  }) {
    Map<String, String> infosP = {};
    Map<String, String> infosM = infosTituM;
    dynamic personne;
    String dateFormat = 'dd/MM/yyyy';
    
    try {
      currentDateTimeFormatOnlyDate = 'key_current_date_format'.tr;
      currentFormatterOnlyDate = intl.DateFormat(currentDateTimeFormatOnlyDate, 'fr_TN');
    } catch (e) {
      currentFormatterOnlyDate = intl.DateFormat('dd/MM/yyyy', 'fr_TN');
    }
    
    if (mandtitu == "titu" && pppm == "pp") {
      personne = compte['personnePTitu'];
    } else if (mandtitu == "titu" && pppm == "pm") {
      personne = compte['personneMTitu'];
    } else if (mandtitu == "mand" && pppm == "pp") {
      personne = compte['personnePMand'];
    }

    if (pppm == "pp") {
      String nomprenom = '${personne['ppNom'] ?? ''} ${personne['ppPrenom'] ?? ''}';
      infosP['key_type_et_piece'] =
          '${personne['pieceIdentite']?['pieceIdentiteCode'] ?? ''} ${personne['ppNoPieceIdentite'] ?? ''}';

      infosP['key_nom_prenom'] = nomprenom;

      String strDateN = personne['ppDatenaissance'] ?? '';
      if (strDateN.isNotEmpty) {
        try {
          DateTime? dateNaaiss = _parseCustomDate(strDateN, dateFormat);
          if (dateNaaiss != null) {
            infosP['key_date_naissance'] =
                currentFormatterOnlyDate?.format(dateNaaiss) ?? '';
          }
        } catch (e) {
          infosP['key_date_naissance'] = strDateN;
        }
      }

      if (mandtitu != "mand") {
        infosP['key_adresse'] = personne['ppAdresse'] ?? '';
        infosP['key_tel'] = compte['wallet']?['walletNoTelGestion'] ?? '';
      }

      return infosP;
    }

    if (pppm == "pm") {
      infosM['key_type_et_piece'] =
          '${personne['pieceIdentite']?['pieceIdentiteCode'] ?? ''} ${personne['pmNoPieceIdentite'] ?? ''}';

      String strDateCr = personne["pmDateCreation"] ?? '';
      if (strDateCr.isNotEmpty) {
        try {
          DateTime? dateCreation = _parseCustomDate(strDateCr, dateFormat);
          if (dateCreation != null) {
            infosM['key_date_creation2'] =
                currentFormatterOnlyDate?.format(dateCreation) ?? '';
          }
        } catch (e) {
          infosM['key_date_creation2'] = strDateCr;
        }
      }

      infosM['key_raison_soc2'] = personne["pmRaisonSociale"] ?? '';
      infosM['key_adresse'] = personne['pmAdresse'] ?? '';
      infosM['key_tel'] = compte['wallet']?['walletNoTelGestion'] ?? '';
      return infosM;
    }

    return infosTituP;
  }

  DateTime? _parseCustomDate(String dateStr, String format) {
    try {
      // Try parsing with the given format
      return intl.DateFormat(format).parse(dateStr);
    } catch (e) {
      // Try alternative formats
      final formats = [
        'yyyy-MM-dd',
        'dd/MM/yyyy',
        'yyyy/MM/dd',
        'dd-MM-yyyy',
      ];
      for (final fmt in formats) {
        try {
          return intl.DateFormat(fmt).parse(dateStr);
        } catch (_) {
          continue;
        }
      }
      return null;
    }
  }
}
