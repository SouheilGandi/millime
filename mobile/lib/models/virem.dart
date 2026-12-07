
import 'dart:convert';

class Virem {
  late int? viremId;

  String? statutViremIdFk;
  String? statutViremCode;
  String? viremPermIdFk;
  String? viremPermNo;
  String? viremNo;
  String? switchPaiCode;
  String? typeOpCode;
  String? typeOpSwitchPaiCode;
  DateTime? viremEmisDate;
  String? insFinDoCodeNum;
  String? viremDoRib;
  String? viremDoNom;
  String? insFinBenCodeNum;
  String? viremBenRib;
  String? viremBenNom;
  double? viremMont;
  String? deviseCodeNum;
  String? viremLibelle;
  DateTime? viremEcheance;
  DateTime? viremClearingDate;
  DateTime? viremRejetDate;
  String? motifRejetCode;
  String? sysUser;
  String? sysAction;
  String? sysAdresseIp;
  DateTime? sysDate;

  Virem({
    this.viremId,
    // this.statutViremIdFk,
    this.statutViremCode,
    // this.viremPermIdFk,
    this.viremPermNo,
    this.viremNo,
    this.switchPaiCode,
    this.typeOpCode,
    this.typeOpSwitchPaiCode,
    this.viremEmisDate,
    this.insFinDoCodeNum,
    this.viremDoRib,
    this.viremDoNom,
    this.insFinBenCodeNum,
    this.viremBenRib,
    this.viremBenNom,
    this.viremMont,
    this.deviseCodeNum,
    this.viremLibelle,
    this.viremEcheance,
    this.viremClearingDate,
    this.viremRejetDate,
    this.motifRejetCode,
    this.sysUser,
    this.sysAction,
    this.sysAdresseIp,
    this.sysDate,
  });

  factory Virem.fromJson(Map<String, dynamic> json) {
    return Virem(
      viremId: json['viremId'], //1

      // statutViremIdFk: json['statutViremIdFk'],
      statutViremCode: json['statutViremCode'],
      // viremPermIdFk: json['viremPermIdFk'],
      viremPermNo: json['viremPermNo'],
      viremNo: json['viremNo'],
      switchPaiCode: json['switchPaiCode'],
      typeOpCode: json['typeOpCode'],
      typeOpSwitchPaiCode: json['typeOpSwitchPaiCode'],
      viremEmisDate: json['viremEmisDate'] != null ? DateTime.parse(json['viremEmisDate']) : null,
      insFinDoCodeNum: json['insFinDoCodeNum'],
      viremDoRib: json['viremDoRib'],
      viremDoNom: json['viremDoNom'],
      insFinBenCodeNum: json['insFinBenCodeNum'],
      viremBenRib: json['viremBenRib'],
      viremBenNom: json['viremBenNom'],
      viremMont: json['viremMont'],
      deviseCodeNum: json['deviseCodeNum'],
      viremLibelle: json['viremLibelle'],
      viremEcheance: json['viremEcheance'] != null ? DateTime.parse(json['viremEcheance']) : null,
      viremClearingDate: json['viremClearingDate'] != null ? DateTime.parse(json['viremClearingDate']) : null,
      viremRejetDate: json['viremRejetDate'] != null ? DateTime.parse(json['viremRejetDate']) : null,
      motifRejetCode: json['motifRejetCode'],
      sysUser: json['sysUser'],
      sysAction: json['sysAction'],
      sysAdresseIp: json['sysAdresseIp'],
      sysDate: json['sysDate'] != null ? DateTime.parse(json['sysDate']) : null,
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'statutViremIdFk': statutViremIdFk,
      'statutViremCode': statutViremCode,
      'viremPermIdFk': viremPermIdFk,
      'viremPermNo': viremPermNo,
      'viremNo': viremNo,
      'switchPaiCode': switchPaiCode,
      'typeOpCode': typeOpCode,
      'typeOpSwitchPaiCode': typeOpSwitchPaiCode,
      // Send date as ISO string without timezone for backend compatibility
      'viremEmisDate': viremEmisDate?.toIso8601String(),
      'insFinDoCodeNum': insFinDoCodeNum,
      'viremDoRib': viremDoRib,
      'viremDoNom': viremDoNom,
      'insFinBenCodeNum': insFinBenCodeNum,
      'viremBenRib': viremBenRib,
      'viremBenNom': viremBenNom,
      'viremMont': viremMont,
      'deviseCodeNum': deviseCodeNum,
      'viremLibelle': viremLibelle,
      // Send date as yyyy-MM-dd format for backend compatibility
      'viremEcheance':  _formatDateForBackend(viremEcheance),
      'viremClearingDate':  _formatDateForBackend(viremClearingDate),
      'viremRejetDate': viremRejetDate?.toIso8601String(),
      'motifRejetCode': motifRejetCode,
      'sysUser': sysUser,
      'sysAction': sysAction,
      'sysAdresseIp': sysAdresseIp,
      'sysDate': sysDate?.toIso8601String(),
    };
  }

  /// Format date as yyyy-MM-dd for backend compatibility
  static String? _formatDateForBackend(DateTime? date) {
    if (date == null) {
      return null;
    }
    print('DEBUG: Formatting date for backend: $date');
    print('DEBUG: Formatting date for backend: ${date.year}-${date.month.toString().padLeft(2, '0')}-${date.day.toString().padLeft(2, '0')}');

    return '${date.year}-${date.month.toString().padLeft(2, '0')}-${date.day.toString().padLeft(2, '0')}T00:00:00.000+01:00';
  }
}
