

import 'package:intl/intl.dart' as intl;
import 'package:millime/models/transaction.dart';
import 'package:millime/models/typeReclam.dart';
import 'package:millime/models/wallet.dart';

class Reclam {
  late int? reclamId;
  late TypeReclam? typeReclam;
  late Transaction? trans;
  late Wallet? wallet;


  // late int? typeReclamId;
  // late int? transId;
  late String?   transRef;
  late String?        reclamNo;
  //late String?        reclamCanal;

  late String?        reclamDeclarant;
  late DateTime?      reclamEmisDate;
  late String?        reclamTexte;

  late String?        reclamReponseTexte;
  late DateTime?      reclamReponseDate;
  late String?        reclamRepondant;

  Reclam({

    this.reclamId, 
    this.typeReclam, 
    this.trans,
    this.transRef,
    this.wallet,
    this.reclamDeclarant,
    this.reclamTexte,
    this.reclamNo,
    this.reclamEmisDate,
    this.reclamReponseTexte,
    this.reclamReponseDate,
    this.reclamRepondant,

  });

  factory Reclam.fromJson(Map<String, dynamic> json) {
    return Reclam(
        reclamId: json['reclamId'], 
       // typeReclam:json['typeReclam'], 
       // trans:json['trans'],
      typeReclam: TypeReclam.fromJson(json['typeReclam']),
      trans: Transaction.fromJson(json['trans']),
      wallet: Wallet.fromJson(json['wallet']),


        reclamDeclarant:json['reclamDeclarant'],
        reclamTexte:json['reclamTexte'],
        reclamNo:json['reclamNo'],
         transRef:json['transRef'],
       // reclamCanal:json['reclamCanal'],
        reclamEmisDate: (json['reclamEmisDate'] == null) ? null : DateTime.parse(json['reclamEmisDate']),
        reclamReponseTexte:json['reclamReponseTexte'],
        reclamReponseDate: (json['reclamReponseDate'] == null) ? null : DateTime.parse(json['reclamReponseDate']),
        reclamRepondant:json['reclamRepondant'],
    );
  }

  Map<String, dynamic> toMap(intl.DateFormat? formatter) {

    return {
        'reclamId': reclamId, 
        'typeReclam':typeReclam?.toMap(), 
        'trans':trans?.toMap(),
        'wallet':wallet?.toMap(),
'transRef':transRef,
        'reclamDeclarant':reclamDeclarant,
        'reclamTexte':reclamTexte,
        'reclamNo':reclamNo,
       // 'reclamCanal':reclamCanal,
        'reclamEmisDate': reclamEmisDate?.toIso8601String(),
        'reclamReponseTexte':reclamReponseTexte,
        'reclamReponseDate': null,
        'reclamRepondant':reclamRepondant,

    };
  }
}

// zReclamId
// xTypeReclamIdFk
// xUniteGestionIdFk
// yAgentPaiIdFk
// yWalletIdFk
// zTransIdFk
// zTransRef

// zReclamDeclarant
// zReclamDescription
// zReclamNo
// zReclamCanal
// zReclamEffetDate
// zReclamReponseTexte
// zReclamReponseDate

// sysUser
// sysAction
// sysAdresseIp
// sysDate
