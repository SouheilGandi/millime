class InsFin {
  late int? insFinId;
  late String? sysAction;
  late String? sysAdresseIp;
  late DateTime? sysDate;
  late String? sysUser;
  late String? insFinAdresse;
  late bool? insFinBoolCompMobile;
  late bool? insFinBoolCompMonetique;
  late bool? insFinBoolCompSibtel;
  late bool? insFinBoolMillimePay;
  late String? insFinCodeNum;
  late String? insFinCodeAlpha;
  late String? insFinDsg;
  late String? insFinNoTel;
  late int? statutUniteOrgIdFk;
  late int? typeInsFinIdFk;

  InsFin({
    this.insFinId,
    this.sysAction,
    this.sysAdresseIp,
    this.sysDate,
    this.sysUser,
    this.insFinAdresse,
    this.insFinBoolCompMobile,
    this.insFinBoolCompMonetique,
    this.insFinBoolCompSibtel,
    this.insFinBoolMillimePay,
    this.insFinCodeNum,
    this.insFinCodeAlpha,
    this.insFinDsg,
    this.insFinNoTel,
    this.statutUniteOrgIdFk,
    this.typeInsFinIdFk,
  });

  // fromJson factory constructor
  factory InsFin.fromJson(Map<String, dynamic> json) {
    return InsFin(
      insFinId: json['insFinId'],
      sysAction: json['sysAction'],
      sysAdresseIp: json['sysAdresseIp'],
      sysDate: json['sysDate'] != null ? DateTime.parse(json['sysDate']) : null,
      sysUser: json['sysUser'],
      insFinAdresse: json['insFinAdresse'],
      insFinBoolCompMobile: json['insFinBoolCompMobile'] ,
      insFinBoolCompMonetique: json['insFinBoolCompMonetique'] ,
      insFinBoolCompSibtel: json['insFinBoolCompSibtel'],
      insFinBoolMillimePay: json['insFinBoolMillimePay'],
      insFinCodeNum: json['insFinCode'],
      insFinCodeAlpha: json['insFinCodeAlpha'],
      insFinDsg: json['insFinDsg'],
      insFinNoTel: json['insFinNoTel'],
      statutUniteOrgIdFk: json['statutUniteOrgIdFk'],
      typeInsFinIdFk: json['typeInsFinIdFk'],
    );
  }

  // toJson method
  Map<String, dynamic> toJson() {
    return {
      'insFinId': insFinId,
      'sysAction': sysAction,
      'sysAdresseIp': sysAdresseIp,
      'sysDate': sysDate?.toIso8601String(),
      'sysUser': sysUser,
      'insFinAdresse': insFinAdresse,
      'insFinBoolCompMobile': insFinBoolCompMobile == true ? 1 : 0,
      'insFinBoolCompMonetique': insFinBoolCompMonetique == true ? 1 : 0,
      'insFinBoolCompSibtel': insFinBoolCompSibtel == true ? 1 : 0,
      'insFinBoolMillimePay': insFinBoolMillimePay == true ? 1 : 0,
      'insFinCode': insFinCodeNum,
      'insFinCodeAlpha': insFinCodeAlpha,
      'insFinDsg': insFinDsg,
      'insFinNoTel': insFinNoTel,
      'statutUniteOrgIdFk': statutUniteOrgIdFk,
      'typeInsFinIdFk': typeInsFinIdFk,
    };
  }
}
