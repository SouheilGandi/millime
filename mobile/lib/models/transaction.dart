class Transaction {
  late int? transId;
  late String? telDonneur;
  late String? telBeneficiaire;
  late String? institutionBenificiaire;
  late String? institutionEmetteur;

  late String? codeOperation;
  late String? codeOp;

  late double? montant;
  late double? tva;
  late double? commHT;
  late String? transInfoLibre;
  late String? paymentReference;
  late String? nomBeneficiaire;
  late String? prenomBeneficiaire;
  late String? canal;
  late String? paymentDatetime;
  late String? otp;
  late String? transDoPassIdent;
  late String? transDoPassTypeIdent;
  late String? transDoPassNomPrenom;

  late String? transBenPassIdent;
  late String? transBenPassTypeIdent;
  late String? transBenPassNomPrenom;

  late double? soldeBeneficiaireApres;
  late double? soldeApres;

  late double? soldeBeneficiaireAvant;
  late double? soldeAvant;

  late String? transReference;
  late String? transJetonEmisExpireDate;

  late String? facturierCode;
  late String? critereCode;
  late String? transFacturierCritereValue;
  late int? transAgregateurId;

  late String? qrCode;
  late String? transTypeOpRef;
  late String? ribBeneficiaire;

  // OTP related fields
  late bool? bOTPutilse;
  late List<String?>? params;
  late String? otpExpireDelaiCommun;

  Transaction({
    this.ribBeneficiaire,
    this.facturierCode,
    this.critereCode,
    this.transFacturierCritereValue,
    this.transAgregateurId,

    this.transId,
    this.telDonneur,
    this.telBeneficiaire,

    this.institutionBenificiaire,
    this.institutionEmetteur,
    this.codeOp,
    this.codeOperation,
    this.montant,
    this.tva,
    this.commHT,
    this.transInfoLibre,
    this.paymentReference,
    this.nomBeneficiaire,
    this.prenomBeneficiaire,
    this.canal,
    this.paymentDatetime,
    this.otp,
    this.transDoPassIdent,
    this.transDoPassTypeIdent,
    this.transDoPassNomPrenom,

    this.transBenPassIdent,
    this.transBenPassTypeIdent,
    this.transBenPassNomPrenom,
    this.soldeBeneficiaireApres,
    this.soldeApres,
    this.soldeBeneficiaireAvant,
    this.soldeAvant,
    this.transReference,
    this.transJetonEmisExpireDate,
    this.qrCode,
    this.transTypeOpRef,

    // OTP related fields
    this.bOTPutilse,
    this.params,
    this.otpExpireDelaiCommun,
  });

  factory Transaction.fromJson(Map<String, dynamic> json) {
    return Transaction(
      ribBeneficiaire: json["ribBeneficiaire"],
      qrCode: json["qrCode"],

      facturierCode: json["facturierCode"],
      critereCode: json["critereCode"],
      transFacturierCritereValue: json["transFacturierCritereValue"],
      transAgregateurId: json["transAgregateurId"],

      transId: json["transId"],
      telDonneur: json['telDonneur'], //1
      telBeneficiaire: json['telBeneficiaire'], //1
      institutionBenificiaire: json['institutionBenificiaire'],
      institutionEmetteur: json['institutionEmetteur'],

      codeOperation: json['codeOperation'],
      codeOp: json['codeOp'],

      montant: (json['montant'] as num?)?.toDouble(),
      tva: (json['tva'] as num?)?.toDouble(),
      commHT: (json['commHT'] as num?)?.toDouble(),

      transInfoLibre: json['transInfoLibre'],
      paymentReference: json['paymentReference'],
      nomBeneficiaire: json['nomBeneficiaire'],
      prenomBeneficiaire: json['prenomBeneficiaire'],
      canal: json['canal'],
      paymentDatetime: json['paymentDatetime'],
      otp: json['transOTP'],
      transDoPassIdent: json['transDoPassIdent'],
      transDoPassNomPrenom: json['transDoPassNomPrenom'],
      transDoPassTypeIdent: json['transDoPassTypeIdent'],

      soldeBeneficiaireApres: (json['soldeBeneficiaireApres'] as num?)
          ?.toDouble(),
      soldeApres: (json['soldeApres'] as num?)?.toDouble(),
      soldeBeneficiaireAvant: (json['soldeBeneficiaireAvant'] as num?)
          ?.toDouble(),
      soldeAvant: (json['soldeAvant'] as num?)?.toDouble(),
      transReference: json['transReference'],
      transJetonEmisExpireDate: json['transJetonEmisExpireDate'],
      transTypeOpRef: json['transTypeOpRef'],
      transBenPassIdent: json['transBenPassIdent'],
      transBenPassTypeIdent: json['transBenPassTypeIdent'],
      transBenPassNomPrenom: json['transBenPassNomPrenom'],

      // OTP related fields
      bOTPutilse: json['bOTPutilse'],
      params: (json['params'] as List?)?.cast<String?>(),
      otpExpireDelaiCommun: json['otpExpireDelaiCommun'],
    );
  }

  Map<String, dynamic> toMap() => <String, dynamic>{
    'facturierCode': facturierCode,
    'critereCode': critereCode,
    'transFacturierCritereValue': transFacturierCritereValue,
    'transAgregateurId': transAgregateurId,
    'transTypeOpRef': transTypeOpRef,
    'transId': transId,
    'telDonneur': telDonneur,
    'telBeneficiaire': telBeneficiaire,
    'institutionBenificiaire': institutionBenificiaire,
    'institutionEmetteur': institutionEmetteur,
    'codeOperation': codeOperation,
    'montant': montant,
    'tva': tva,
    'commHT': commHT,
    'transInfoLibre': transInfoLibre,
    'canal': canal,
  };

  Map<String, dynamic> _TransactionToJson(Transaction instance) =>
      <String, dynamic>{
        'transId': instance.transId,
        'telDonneur': instance.telDonneur,
        'telBeneficiaire': instance.telBeneficiaire,
        'institutionBenificiaire': instance.institutionBenificiaire,
      };

  Transaction copyWith({
    String? telDonneur,
    String? telBeneficiaire,
    String? institutionBenificiaire,
    String? institutionEmetteur,
    String? codeOperation,
    double? montant,
    double? tva,
    double? commHT,
    String? transInfoLibre,
    String? paymentReference,
    String? nomBeneficiaire,
    String? prenomBeneficiaire,
    String? canal,
    String? paymentDatetime,
    String? otp,
    String? transDoPassIdent,
    String? transDoPassTypeIdent,
    String? transDoPassNomPrenom,
    double? soldeBeneficiaireApres,
    double? soldeApres,
    double? soldeBeneficiaireAvant,
    double? soldeAvant,
    String? transReference,
    String? transJetonEmisExpireDate,
    // OTP related fields
    bool? bOTPutilse,
    List<String?>? params,
    String? otpExpireDelaiCommun,
  }) {
    return Transaction(
      telDonneur: telDonneur ?? this.telDonneur,
      telBeneficiaire: telBeneficiaire ?? this.telBeneficiaire,
      institutionBenificiaire:
          institutionBenificiaire ?? this.institutionBenificiaire,
      institutionEmetteur: institutionEmetteur ?? this.institutionEmetteur,
      codeOperation: codeOperation ?? this.codeOperation,
      montant: montant ?? this.montant,
      tva: tva ?? this.tva,
      commHT: commHT ?? this.commHT,
      transInfoLibre: transInfoLibre ?? this.transInfoLibre,
      paymentReference: paymentReference ?? this.paymentReference,
      nomBeneficiaire: nomBeneficiaire ?? this.nomBeneficiaire,
      prenomBeneficiaire: prenomBeneficiaire ?? this.prenomBeneficiaire,
      canal: canal ?? this.canal,
      paymentDatetime: paymentDatetime ?? this.paymentDatetime,
      otp: otp ?? this.otp,
      transDoPassIdent: transDoPassIdent ?? this.transDoPassIdent,
      transDoPassTypeIdent: transDoPassTypeIdent ?? this.transDoPassTypeIdent,
      transDoPassNomPrenom: transDoPassNomPrenom ?? this.transDoPassNomPrenom,
      soldeBeneficiaireApres:
          soldeBeneficiaireApres ?? this.soldeBeneficiaireApres,
      soldeApres: soldeApres ?? this.soldeApres,
      soldeBeneficiaireAvant:
          soldeBeneficiaireAvant ?? this.soldeBeneficiaireAvant,
      soldeAvant: soldeAvant ?? this.soldeAvant,
      transReference: transReference ?? this.transReference,
      transJetonEmisExpireDate:
          transJetonEmisExpireDate ?? this.transJetonEmisExpireDate,
      // OTP related fields
      bOTPutilse: bOTPutilse ?? this.bOTPutilse,
      params: params ?? this.params,
      otpExpireDelaiCommun: otpExpireDelaiCommun ?? this.otpExpireDelaiCommun,
    );
  }
}
