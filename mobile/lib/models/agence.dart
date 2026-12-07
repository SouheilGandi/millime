import 'package:millime/models/insFin.dart';
import 'package:millime/models/statutUniteOrg.dart';

class Agence {
  late int? agenceId;
  late String? sysAction;
  late String? sysAdresseIp;
  late DateTime? sysDate;
  late String? sysUser;
  late DateTime? agenceActDate;
  late String? agenceAdresse;
  late DateTime? agenceAgrDate;
  late DateTime? agenceCloDate;
  late String? agenceInsFinCode;
  late String? agenceRegulateurCode;
  late String? agenceDsg;
  late String? agenceTelNo;
  late InsFin? insFin;
  late StatutUnitOrg? statutUniteOrg;

  Agence({
    this.agenceId,
    this.sysAction,
    this.sysAdresseIp,
    this.sysDate,
    this.sysUser,
    this.agenceActDate,
    this.agenceAdresse,
    this.agenceAgrDate,
    this.agenceCloDate,
    this.agenceInsFinCode,
    this.agenceRegulateurCode,
    this.agenceDsg,
    this.agenceTelNo,
    this.insFin,
    this.statutUniteOrg,
  });

  // fromJson factory constructor
  factory Agence.fromJson(Map<String, dynamic> json) {
    return Agence(
      agenceId: json['agenceId'],
      sysAction: json['sysAction'],
      sysAdresseIp: json['sysAdresseIp'],
      sysDate: json['sysDate'] != null ? DateTime.parse(json['sysDate']) : null,
      sysUser: json['sysUser'],
      agenceActDate: json['agenceActDate'] != null ? DateTime.parse(json['agenceActDate']) : null,
      agenceAdresse: json['agenceAdresse'],
      agenceAgrDate: json['agenceAgrDate'] != null ? DateTime.parse(json['agenceAgrDate']) : null,
      agenceCloDate: json['agenceCloDate'] != null ? DateTime.parse(json['agenceCloDate']) : null,
      agenceInsFinCode: json['agenceCodeEtabPai'],
      agenceRegulateurCode: json['agenceCodeRegulateur'], 
      agenceDsg: json['agenceDsg'],
      agenceTelNo: json['agenceTelNo'],
      insFin: InsFin.fromJson( json['insFin'] ) ,
      statutUniteOrg:  StatutUnitOrg.fromJson (json['statut'] ),
    );
  }

  // toJson method
  Map<String, dynamic> toJson() {
    return {
      'agenceId': agenceId,
      'sysAction': sysAction,
      'sysAdresseIp': sysAdresseIp,
      'sysDate': sysDate?.toIso8601String(),
      'sysUser': sysUser,
      'agenceActDate': agenceActDate?.toIso8601String(),
      'agenceAdresse': agenceAdresse,
      'agenceAgrDate': agenceAgrDate?.toIso8601String(),
      'agenceCloDate': agenceCloDate?.toIso8601String(),
      'agenceInsFinCode': agenceInsFinCode,
      'agenceRegulateurCode': agenceRegulateurCode,
      'agenceDsg': agenceDsg,
      'agenceTelNo': agenceTelNo,

    };
  }
}
