class StatutUnitOrg {
  late int? statutUniteOrgId;
  late String? sysAction;
  late String? sysAdresseIp;
  late DateTime? sysDate;
  late String? sysUser;
  late bool? statutUniteOrgBoolAgence;
  late bool? statutUniteOrgBoolInsFin;
  late bool? statutUniteOrgBoolUniteGestion;
  late String? statutUniteOrgCode;
  late String? statutUniteOrgDsg;

  StatutUnitOrg({
    this.statutUniteOrgId,
    this.sysAction,
    this.sysAdresseIp,
    this.sysDate,
    this.sysUser,
    this.statutUniteOrgBoolAgence,
    this.statutUniteOrgBoolInsFin,
    this.statutUniteOrgBoolUniteGestion,
    this.statutUniteOrgCode,
    this.statutUniteOrgDsg,
  });

  // fromJson factory constructor
  factory StatutUnitOrg.fromJson(Map<String, dynamic> json) {
    return StatutUnitOrg(
      statutUniteOrgId: json['statutUniteOrgId'],
      sysAction: json['sysAction'],
      sysAdresseIp: json['sysAdresseIp'],
      sysDate: json['sysDate'] != null ? DateTime.parse(json['sysDate']) : null,
      sysUser: json['sysUser'],
      statutUniteOrgBoolAgence: json['statutUniteOrgBoolAgence'] == 1,
      statutUniteOrgBoolInsFin: json['statutUniteOrgBoolInsFin'] == 1,
      statutUniteOrgBoolUniteGestion: json['statutUniteOrgBoolUniteGestion'] == 1,
      statutUniteOrgCode: json['statutUniteOrgCode'],
      statutUniteOrgDsg: json['statutUniteOrgDsg'],
    );
  }

  // toJson method
  Map<String, dynamic> toJson() {
    return {
      'statutUniteOrgId': statutUniteOrgId,
      'sysAction': sysAction,
      'sysAdresseIp': sysAdresseIp,
      'sysDate': sysDate?.toIso8601String(),
      'sysUser': sysUser,
      'statutUniteOrgBoolAgence': statutUniteOrgBoolAgence == true ? 1 : 0,
      'statutUniteOrgBoolInsFin': statutUniteOrgBoolInsFin == true ? 1 : 0,
      'statutUniteOrgBoolUniteGestion': statutUniteOrgBoolUniteGestion == true ? 1 : 0,
      'statutUniteOrgCode': statutUniteOrgCode,
      'statutUniteOrgDsg': statutUniteOrgDsg,
    };
  }
}
