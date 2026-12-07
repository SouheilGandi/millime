import 'dart:convert';
import 'dart:math';

import 'package:currency_text_input_formatter/currency_text_input_formatter.dart';
import 'package:flutter/material.dart';
import 'package:millime/core/build_info.dart';
import 'package:millime/core/provider/auth_provider.dart';
import 'package:millime/core/utils/http_client_wrapper.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';
import 'package:millime/models/transaction.dart';
import 'package:intl/intl.dart' as intl;
import 'package:millime/features/transactions/emvco.dart';
import 'package:millime/features/transactions/paiement/constants.dart';

import 'package:millime/core/utils/functions.dart';
import 'package:provider/provider.dart';

class TransListState {
  double compteSolde = 0.0;
  String? solde;
  String? devisestr;
  bool isSoldeHidden = true;

  Map<String, String> canalLabels = {
    // "00":  "Mobile"   ,
    // "011": "Agence"  ,
    // "012": "Agent"   ,
    // "02":  "POS"      ,
    // "03":  "ATM"
  };
  Map<String, String> canalLabels_LG = {
    "00": "key_canal_mobile",
    "011": "key_canal_agence",
    "012": "key_canal_agent",
    //   "02": "key_canal_pos",
    "03": "key_canal_atm",
  };
  Map<String, String> loadCanalLabels_LG() => {
    for (var e in canalLabels_LG.entries)
      //(myStore?.translationsInstance?.text(e.key))!:e.value
      // e.key:(myStore?.translationsInstance?.text(e.value))!
      e.key: (e.value.tr),
  };
  Map<String, String> loadOpLabels_LG() => {
    for (var e in operationsLabels_lg.entries)
      // (myStore?.translationsInstance?.text(e.key))!:e.value
      (e.key.tr): e.value,
  };
  Map<String, String> operationsLabels_lg = {
    "key_op_cash_out": "Cash out",
    "key_op_cash_out_atm": "Cash out ATM",
    "key_op_transfert": "Transfert",
    "key_op_cash_in": "Cash in",
    "key_op_paiement": "Paiement",
    "key_op_paiecomm": "Paiement Marchand",
    "key_op_virem": "Virement",
    "key_op_otp": "Generation OTP",
    //  "Génération OTP ": "OTP utilise"
  };
  Map<String, String> operationsLabels = {};
  Map reverseMap(Map map) => {for (var e in map.entries) e.value: e.key};

  CurrencyTextInputFormatter? _formatter;
  String? DECIMAL_SEP_LG;

  loadLocals() {
    rtl = AppLocalization.of().locale.languageCode == 'ar';
    DECIMAL_SEP_LG = 'key_decimal_sep'.tr;

    _formatter = CurrencyTextInputFormatter(
      intl.NumberFormat.currency(locale: 'mm', symbol: '', decimalDigits: 3),
      enableNegative: false,
    );
  }

  String deviseCodeAlpha = "TND";
  String? EXPIRE_LG;
  String? NON_INDIQUE_LG;
  String? OTP_LG;

  String? DEBIT_LG;
  String? CREDIT_LG;

  String? ONUS_LG;
  String? OFFUS_LG;
  String? operation_LG;
  String? canal_LG;

  String? partieversante_LG;
  String? moimeme_LG;
  String? currentLg;
  String? par_defaut;
  String? PPR_LG;
  String? FACTURIER_LG;
  String? REF_LG;
  String? INFOLIBRE_LG;

  bool? rtl;

  List<Map<String, dynamic>> _items = [];
  List<Map<String, dynamic>>? _allItems;

  List<Transaction>? transactions;
  String? currentDateTimeFormat;
  String? defaultDateTimeFormat;
  String? currentDateTimeFormatOnlyDate;

  intl.DateFormat? defaultFormatter;
  intl.DateFormat? currentFormatter;
  intl.DateFormat? currentFormatterOnlyDate;
  bool montantNul(String montant) {
    return '0'.allMatches(montant).length == 12 ||
        ('0'.allMatches(montant).length == 4 && montant.length == 5);
  }

  Future<List<Transaction>> pickedTransactions(
    List<Transaction> transactions,
    intl.DateFormat formatter,
  ) async {
    //old
    // transactions.removeWhere((e) => (e.paymentDatetime ?? "" ).length==0);

    // transactions.sort((a, b) => formatter.parse(b.paymentDatetime ?? "")
    // .compareTo(formatter.parse(a.paymentDatetime ?? "")));
    // List<Transaction> mostRecentActions = transactions.take(2).toList();

    // return mostRecentActions;

    //new

    transactions.removeWhere((e) => (e.paymentDatetime ?? "").length == 0);
    List<Transaction> mostRecentActions = transactions.take(2).toList();
    return mostRecentActions;
  }

  bool? isDefaultWalelt;

  static const String base = "assets/img/transactions/va/";
  Map<String, String> icons = {
    "transfert": "${base}TA.png",
    "cashout": "${base}RA.png",
    "cashouta": "${base}ATM.png",
    "cashin": "${base}CI.png",
    "genotp": "${base}OTP1.png",
    "paiement": "${base}STEG.png",
    "reclam": "${base}RECLAM.png",
    "virem": "${base}VIREM.png",
    "vireminter": "${base}virem-inter.png",
    "viremintra": "${base}virem-intra.png",

    "pc": "${base}PC.png",
    SONEDE: "${base}SONEDE.png",
    STEG: "${base}STEG.png",
    CNTE: "${base}CNTE.png",
    STA: "${base}STA.png",
    TOPNET: "${base}TOPNET.png",
  };

  Future<List<Transaction>?> getTransByUser(
    String? don,
    String? ben,
    HttpClientWrapper httpClientWrapper,
  ) async {
    try {
      if (don == null || ben == null)
        return Future.error('Num de Tél non fournie');

      final response = await httpClientWrapper.getUrl(
        'http://${backendServer}:8081/transaction/transOtpAndReclams?don=' +
            don +
            '&ben=' +
            ben,
      );

      List<dynamic> transactions;
      if (response.statusCode <= 206 && response.contentLength! > 0) {
        // transactions = jsonDecode(response.body);
        transactions = jsonDecode(utf8.decode(response.bodyBytes));

        List<Transaction> transs = transactions
            .map<Transaction>((t) => Transaction.fromJson(t))
            .toList();

        return transs;
      } else if (response.statusCode <= 206) {
        return null;
      } else {
        return Future.error('Pb de connection');
      }
    } catch (ex) {
      return Future.error('Pb de connection');
    }
  }

  void transList(BuildContext context) {
    currentLg = AppLocalization.of().locale.languageCode;

    final authProvider = Provider.of<AuthProvider>(context, listen: false);

    // super.initState();
    String dateFormat = DEFAULT_DATE_FORMAT;
    currentDateTimeFormat = 'key_current_date_time_format'.tr;

    currentFormatter = intl.DateFormat(currentDateTimeFormat, DEFAULT_LOCALE);

    WidgetsBinding.instance.addPostFrameCallback((timeStamp) async {
      loadLocals();
      String? phone = "sdfsf";
      transactions = await getTransByUser(
        phone,
        phone,
        authProvider.httpClientWrapper,
      );

      currentDateTimeFormat = 'key_current_date_time_format'.tr;
      defaultDateTimeFormat = 'key_default_date_time_format'.tr;
      currentDateTimeFormatOnlyDate = 'key_current_date_format'.tr;

      //  currentDateTimeFormat =
      //     'key_current_date_time_format'.tr;
      // defaultDateTimeFormat =
      //    'key_default_date_time_format'.tr;
      // currentDateTimeFormatOnlyDate =
      //  'key_current_date_format'.tr;
      final MONTANT_LG = 'key_montant'.tr;

      OTP_LG = 'key_otp'.tr;
      final BENEF_LG = 'key_beneficiaire'.tr;
      PPR_LG = 'key_code'.tr;

      FACTURIER_LG = "key_label_facturier".tr;
      REF_LG = "key_reference".tr;

      //if (EXPIRE_LG==null)
      EXPIRE_LG = 'key_expire'.tr;
      //if (NON_INDIQUE_LG==null)
      NON_INDIQUE_LG = 'key_non_indique'.tr;
      CREDIT_LG = 'key_credit'.tr;
      DEBIT_LG = 'key_debit'.tr;
      ONUS_LG = 'key_onus'.tr;
      OFFUS_LG = 'key_offus'.tr;
      operation_LG = 'key_operations'.tr;
      canal_LG = 'key_canal'.tr;
      partieversante_LG = 'key_partieversante_lg'.tr;
      moimeme_LG = 'key_moimeme_lg'.tr;
      INFOLIBRE_LG = "key_label_commercant".tr;

      par_defaut = 'key_par_defaut'.tr;

      // defaultFormatter = intl.DateFormat(defaultDateTimeFormat,'fr');
      // currentFormatter = intl.DateFormat(currentDateTimeFormat, 'fr');
      // currentFormatterOnlyDate =
      //     intl.DateFormat(currentDateTimeFormatOnlyDate, 'fr');

      defaultFormatter = intl.DateFormat(dateFormat, DEFAULT_LOCALE);
      // currentFormatter = intl.DateFormat(currentDateTimeFormat, 'fr');
      // currentFormatterOnlyDate =
      //     intl.DateFormat(currentDateTimeFormatOnlyDate, 'fr');

      transactions = await pickedTransactions(
        transactions ?? [],
        defaultFormatter!,
      );

      if (transactions != null && (transactions?.isNotEmpty)!) {
        List<dynamic> institutions = [];

        String? icon;
        bool? bOnUs;
        bool? bgenOTP;
        bool? bOTPutilse;

        String? strExpirationOTP;
        int? remainingSeconds;
        bool? montantemis;
        bool? onusoffus;

        operationsLabels = loadOpLabels_LG();
        canalLabels = loadCanalLabels_LG();
        Map opLabesl = reverseMap(operationsLabels);
        int? deviseNbreDec;
        double soldeApres;
        double soldeAvant;
        dynamic compteEx = authProvider.compteValue;
        if (compteEx != null) deviseNbreDec = 3;

        num deviseMillimeCnt = pow(10, 3);
        transactions!.removeWhere((e) => e?.codeOperation == "OTP utilise");
        //transactions![index].codeOperation

        _allItems = List.generate(transactions!.length, (index) {
          bgenOTP = false;
          montantemis = true;
          onusoffus = true;
          bOTPutilse = null;

          double montant = (transactions![index].montant)! / deviseMillimeCnt;
          double tva = (transactions![index].tva)! / deviseMillimeCnt;
          double commHT = (transactions![index].commHT)! / deviseMillimeCnt;

          if (transactions![index].telDonneur == phone)
            montantemis = true;
          else
            montantemis = false;
          if (montantemis!) {
            soldeApres = (transactions![index].soldeApres)! / deviseMillimeCnt;
            soldeAvant = (transactions![index].soldeAvant)! / deviseMillimeCnt;
          } else {
            soldeApres =
                (transactions![index].soldeBeneficiaireApres)! /
                deviseMillimeCnt;
            soldeAvant =
                (transactions![index].soldeBeneficiaireAvant)! /
                deviseMillimeCnt;
          }

          List<Map<String, String>> infos = [];
          List<String?> params = [];
          switch (transactions![index].codeOperation) {
            case "Virement":
              if (transactions![index].institutionBenificiaire ==
                  transactions![index].institutionEmetteur)
                icon = icons["viremintra"];
              else
                icon = icons["vireminter"];
              break;
            case "Paiement Marchand":
              icon = icons["pc"];

              bOnUs = false;
              infos.add({
                "$PPR_LG: ": "${transactions![index].paymentReference}",
              });
              final merchantName = EMVCoFields.getValueForHeader(
                transactions![index].qrCode ?? "",
                "59",
              );

              infos.add({"$INFOLIBRE_LG: ": "${merchantName}"});
              //  infos.add({"$PPR_LG: ": "${transactions![index].paymentReference   }"});
              //  infos.add({"$FACTURIER_LG: ": "${facturierCodeToDsg[ transactions![index].facturierCode ]!["dsg"]   }"});
              //  infos.add({"$REF_LG: ": "${ transactions![index].transFacturierCritereValue }"});

              break;
            case "Paiement":
              //icon = icons["paiement"];
              icon = icons[transactions![index].telBeneficiaire];
              infos.add({
                "$PPR_LG: ": "${transactions![index].paymentReference}",
              });
              infos.add({
                "$FACTURIER_LG: ":
                    "${facturierCodeToDsg[transactions![index].facturierCode]!["dsg"]}",
              });
              infos.add({
                "$REF_LG: ":
                    "${transactions![index].transFacturierCritereValue}",
              });

              params.add(transactions![index].transFacturierCritereValue);
              params.add(transactions![index].transTypeOpRef);

              bOnUs = false;

              break;

            case "OTP utilise":
              //   icon = icons["genotp"];
              //   bgenOTP = false;
              //   bOnUs = true;
              //   bOTPutilse=true;
              //   if (montantNul(montant.toStringAsFixed(deviseNbreDec ?? 3)))
              //     infos.add(
              //         // {"Montant: ": "${transactions![index].montant}"} );
              //         {"Montant: ": "non indiqué"});
              //   else
              //     infos.add(
              //         // {"Montant: ": "${transactions![index].montant}"} );
              //         {
              //           "Montant: ":
              //               " ${montant.toStringAsFixed(deviseNbreDec ?? 3)} ${myStore!.deviseCodeAlpha}"
              //         });
              //   if (transactions![index].otp != null)
              //     infos.add({"OTP: ": "${transactions![index].otp}"});
              //   DateTime? dateExpirationOTP = defaultFormatter
              //       ?.parse((transactions?[index].transJetonEmisExpireDate)!);
              //   // remainingSeconds= DateTime.now().difference(dateExpirationOTP).inSeconds  ;
              //   // remainingSeconds= dateExpirationOTP.difference(  DateTime.now().toUtc().add(Duration(hours:1))).inSeconds  ;
              //   // remainingSeconds = dateExpirationOTP
              //   //     ?.add(Duration(hours: 1))
              //   //     .difference(DateTime.now().toUtc())
              //   //     .inSeconds;
              //   if (dateExpirationOTP != null)
              //     strExpirationOTP =
              //         currentFormatter?.format(dateExpirationOTP);
              break;

            case "Generation OTP":
              icon = icons["genotp"];
              bgenOTP = true;
              bOnUs = true;

              // infos.add(
              //     {"Bénéficiaire: ": "${transactions![index].telDonneur}"});

              if (montantNul(montant.toStringAsFixed(deviseNbreDec ?? 3))) {
                infos.add(
                  // {"Montant: ": "${transactions![index].montant}"} );
                  {"$MONTANT_LG ": "$NON_INDIQUE_LG"},
                );
              } else {
                infos.add(
                  // {"Montant: ": "${transactions![index].montant}"} );
                  {
                    "$MONTANT_LG ":
                        " ${montant.toStringAsFixed(deviseNbreDec ?? 3)} $deviseCodeAlpha",
                  },
                );
              }

              if (transactions![index].otp != null) {
                infos.add({"$OTP_LG: ": "${transactions![index].otp}"});
              }

              DateTime? dateExpirationOTP = defaultFormatter?.parse(
                (transactions?[index].transJetonEmisExpireDate)!,
              );

              // remainingSeconds= DateTime.now().difference(dateExpirationOTP).inSeconds  ;
              // remainingSeconds= dateExpirationOTP.difference(  DateTime.now().toUtc().add(Duration(hours:1))).inSeconds  ;
              remainingSeconds = dateExpirationOTP
                  ?.add(Duration(hours: 1))
                  .difference(DateTime.now().toUtc())
                  .inSeconds;
              if (remainingSeconds! > 0) bOTPutilse = false;

              if (dateExpirationOTP != null) {
                strExpirationOTP = currentFormatter?.format(dateExpirationOTP);
              }

              break;

            case "Cash out":
              bOnUs = true;

              icon = icons["cashout"];
              infos.add({"$BENEF_LG: ": "${transactions![index].telDonneur}"});

              if (transactions![index].otp != null) {
                infos.add({"$OTP_LG: ": "${transactions![index].otp}"});
              }

              break;

            case "Cash out ATM":
              bOnUs = true;

              icon = icons["cashouta"];
              infos.add({
                "Donneur d'ordre: ": "${transactions![index].telDonneur}",
              });

              if (transactions![index].otp != null)
                infos.add({"$OTP_LG: ": "${transactions![index].otp}"});

              break;
            case "Transfert de Fonds":
              icon = icons["transfert"];
              //infos.add({"": "${canalLabels[transactions![index].canal]}"}); institutionBenificiaire
              //institutionEmetteur

              infos.add({
                "$PPR_LG: ": "${transactions![index].paymentReference}",
              });

              if (montantemis!) {
                String? instBen, instDo;
                // instBen = myStore?.institutions?[
                //     transactions![index].institutionBenificiaire];
                // instDo = myStore
                //     ?.institutions?[transactions![index].institutionEmetteur];

                if (instBen == null) {
                  instBen = "";
                  bOnUs = false;
                } else if (instBen != null &&
                    instDo != null &&
                    instBen == instDo) {
                  instBen = "";
                  bOnUs = true;
                } else {
                  bOnUs = false;
                }
                infos.add({
                  "$BENEF_LG: ":
                      "${(transactions![index].telBeneficiaire)}      $instBen",
                });
              } else {
                infos.add({
                  "Donneur d'ordre: ": "${transactions![index].telDonneur}",
                });
              }
              // infos ["Institution"]=transactions![index].institutionBenificiaire!;
              // infos ["Bénéficiaire"]=transactions![index].nomBeneficiaire!;
              // infos ["Infos"]=transactions![index].transInfoLibre!;

              break;
            case "Cash in":
              icon = icons["cashin"];
              bOnUs = true;

              montantemis = false;
              String? noPieceMoiMeme =
                  compteEx['personnePTitu']['ppNoPieceIdentite'];

              bool mmeme = false;
              String? noPiecePartVers = transactions![index].transDoPassIdent;
              if (noPiecePartVers != null &&
                  noPieceMoiMeme != null &&
                  noPiecePartVers.contains(noPieceMoiMeme))
                mmeme = true;

              List<String> idsTab = [];
              String id = "";
              if (mmeme) {
                id = moimeme_LG ?? "";
                idsTab.add(id);
              } else {
                if (transactions![index].transDoPassTypeIdent != null) {
                  // id = id +" " +
                  String codePiece =
                      transactions![index].transDoPassTypeIdent ?? "";
                  ((rtl ?? false) && codePiece == "CIN")
                      ? idsTab.add("ب.ت.و")
                      : idsTab.add(codePiece);
                }
                if (transactions![index].transDoPassIdent != null)
                  //     id = id + " " +
                  idsTab.add(transactions![index].transDoPassIdent ?? " ");

                if (transactions![index].transDoPassNomPrenom != null)
                  //id = id +" - " +
                  idsTab.add(transactions![index].transDoPassNomPrenom ?? "");
              }
              if (rtl ?? false)
                infos.add({
                  (partieversante_LG ?? "") + ": ": "${idsTab.join(" ")}",
                });
              else
                infos.add({
                  (partieversante_LG ?? "") + ": ": "${idsTab.join(" ")}",
                });

              // if (transactions![index].otp != null)
              //  infos.add({"Partie versante :: ": "${transactions![index].}"});
              break;
          }
          String strMontant = _formatter!.formatDouble(montant);
          String strCommHT = _formatter!.formatDouble(commHT);
          String strTva = _formatter!.formatDouble(tva);
          String strSoldeApres = _formatter!.formatDouble(soldeApres);
          String strSoldeAvant = _formatter!.formatDouble(soldeAvant);
          String? strPaymentDatetime;

          DateTime? paymentDatetime;
          // if (transactions![index].paymentDatetime != ""){
          //   // paymentDatetime = defaultFormatter
          //   //                   ?.parse((transactions?[index].paymentDatetime)!);
          //   // if (paymentDatetime!=null)
          //   strPaymentDatetime =transactions?[index].paymentDatetime;
          //                     //  currentFormatter?.format(paymentDatetime);

          // }
          //
          //
          // if (transactions![index].paymentDatetime != ""){
          //   paymentDatetime = defaultFormatter
          //                     ?.parse((transactions?[index].paymentDatetime)!);
          //   if (paymentDatetime!=null)
          //   strPaymentDatetime =
          //                       currentFormatter?.format(paymentDatetime);

          // }

          paymentDatetime = parseCustomDate(
            (transactions?[index].paymentDatetime)!,
            "dd-MM-yyyy HH:mm",
          );
          if (paymentDatetime != null)
            strPaymentDatetime =
                currentFormatter?.format(paymentDatetime) ?? "";

          return {
            "id": index,
            "codeOp": transactions![index].codeOp,

            "icon": icon,
            "title": "${opLabesl[transactions![index].codeOperation]}",
            "date":
                "${strPaymentDatetime != null ? strPaymentDatetime : strExpirationOTP}",
            "canal": canalLabels[transactions![index].canal],
            "infos": infos,
            "params": params,
            // "telDon":"${transactions![index].telDonneur}",
            // "telBen":"${transactions![index].telBeneficiaire}",

            // List.generate(2,//fieldsToShow[transactions![index].codeOperation]!.length,
            //           (j) => {"canal ${transactions![index].canal}": "g"}), //[{"key":"value"}],

            //"montant": "${transactions![index].montant}",
            "montant":
                //   "${montant.toStringAsFixed(deviseNbreDec ?? 3)} ${myStore!.deviseCodeAlpha}",
                //"${(rtl ?? false)? (myStore!.deviseCodeAlpha??'')+''+ strMontant: strMontant + (myStore!.deviseCodeAlpha??'' )   }",
                "$strMontant ${deviseCodeAlpha}".toString(),
            "emis": montantemis,
            "commHT":
                //"${commHT.toStringAsFixed(deviseNbreDec ?? 3)} ${myStore!.deviseCodeAlpha}",
                "${commHT > 0 ? '$strCommHT ${deviseCodeAlpha}' : null}",

            "tva":
                // "$strTva ${myStore!.deviseCodeAlpha}",
                "${tva > 0 ? '$strTva ${deviseCodeAlpha}' : null}",

            "desc": "${transactions![index].transInfoLibre}",
            // "refTrans": "${transactions![index].transReference}",
            "soldeAvant": "$strSoldeAvant ${deviseCodeAlpha}",
            "soldeApres": "$strSoldeApres ${deviseCodeAlpha}",

            //"soldeApres":"${transactions![index].soldeApres}",
            "bOnUs": bOnUs,
            "status": "status",
            "counterDown": remainingSeconds ?? 0,
            "bgenOTP": bgenOTP,
            "bOTPutilse": bOTPutilse,
          };
        });

        // if (_allItems != null) _items = _allItems!;
        //return _allItems ?? [];
      }
    });
  }
}
