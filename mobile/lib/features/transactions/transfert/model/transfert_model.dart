class TransferModel {
  // Basic transfer information
  String mobile;
  String? establishment;
  double amount;
  String description;

  // Transaction details
  String? transactionType;
  String? senderPhone;
  String? beneficiaryPhone;
  String? institutionBeneficiary;
  String? institutionSender;
  String? operationCode;
  String? paymentReference;
  String? transactionReference;
  int? transId; // Transaction ID for reclamation

  // Financial details
  double commissionHT;
  double tva;
  double totalAmount;
  double senderBalanceBefore;
  double senderBalanceAfter;
  double beneficiaryBalanceBefore;
  double beneficiaryBalanceAfter;

  // Additional transaction information
  String? beneficiaryName;
  String? beneficiarySurname;
  String? transactionInfo;
  String? canal;
  String? paymentDatetime;
  String? otp;
  String? transactionTypeOpRef;

  // Constructor with default values
  TransferModel({
    this.mobile = '',
    this.establishment,
    this.amount = 0.0,
    this.description = '',
    this.transactionType = 'TRANFOND',
    this.senderPhone,
    this.beneficiaryPhone,
    this.institutionBeneficiary,
    this.institutionSender = 'MILLIME',
    this.operationCode = 'TRANFOND',
    this.paymentReference,
    this.transactionReference,
    this.transId,
    this.commissionHT = 0.0,
    this.tva = 0.0,
    this.totalAmount = 0.0,
    this.senderBalanceBefore = 0.0,
    this.senderBalanceAfter = 0.0,
    this.beneficiaryBalanceBefore = 0.0,
    this.beneficiaryBalanceAfter = 0.0,
    this.beneficiaryName,
    this.beneficiarySurname,
    this.transactionInfo,
    this.canal = '00',
    this.paymentDatetime,
    this.otp,
    this.transactionTypeOpRef,
  });

  // Copy method for creating modified instances
  TransferModel copyWith({
    String? mobile,
    String? establishment,
    double? amount,
    String? description,
    String? transactionType,
    String? senderPhone,
    String? beneficiaryPhone,
    String? institutionBeneficiary,
    String? institutionSender,
    String? operationCode,
    String? paymentReference,
    String? transactionReference,
    int? transId,
    double? commissionHT,
    double? tva,
    double? totalAmount,
    double? senderBalanceBefore,
    double? senderBalanceAfter,
    double? beneficiaryBalanceBefore,
    double? beneficiaryBalanceAfter,
    String? beneficiaryName,
    String? beneficiarySurname,
    String? transactionInfo,
    String? canal,
    String? paymentDatetime,
    String? otp,
    String? transactionTypeOpRef,
  }) {
    return TransferModel(
      mobile: mobile ?? this.mobile,
      establishment: establishment ?? this.establishment,
      amount: amount ?? this.amount,
      description: description ?? this.description,
      transactionType: transactionType ?? this.transactionType,
      senderPhone: senderPhone ?? this.senderPhone,
      beneficiaryPhone: beneficiaryPhone ?? this.beneficiaryPhone,
      institutionBeneficiary: institutionBeneficiary ?? this.institutionBeneficiary,
      institutionSender: institutionSender ?? this.institutionSender,
      operationCode: operationCode ?? this.operationCode,
      paymentReference: paymentReference ?? this.paymentReference,
      transactionReference: transactionReference ?? this.transactionReference,
      transId: transId ?? this.transId,
      commissionHT: commissionHT ?? this.commissionHT,
      tva: tva ?? this.tva,
      totalAmount: totalAmount ?? this.totalAmount,
      senderBalanceBefore: senderBalanceBefore ?? this.senderBalanceBefore,
      senderBalanceAfter: senderBalanceAfter ?? this.senderBalanceAfter,
      beneficiaryBalanceBefore: beneficiaryBalanceBefore ?? this.beneficiaryBalanceBefore,
      beneficiaryBalanceAfter: beneficiaryBalanceAfter ?? this.beneficiaryBalanceAfter,
      beneficiaryName: beneficiaryName ?? this.beneficiaryName,
      beneficiarySurname: beneficiarySurname ?? this.beneficiarySurname,
      transactionInfo: transactionInfo ?? this.transactionInfo,
      canal: canal ?? this.canal,
      paymentDatetime: paymentDatetime ?? this.paymentDatetime,
      otp: otp ?? this.otp,
      transactionTypeOpRef: transactionTypeOpRef ?? this.transactionTypeOpRef,
    );
  }

  // Convert to map for API requests
  Map<String, dynamic> toMap() {
    return {
      'mobile': mobile,
      'establishment': establishment,
      'amount': amount,
      'description': description,
      'transactionType': transactionType,
      'senderPhone': senderPhone,
      'beneficiaryPhone': beneficiaryPhone,
      'institutionBeneficiary': institutionBeneficiary,
      'institutionSender': institutionSender,
      'operationCode': operationCode,
      'paymentReference': paymentReference,
      'transactionReference': transactionReference,
      'transId': transId,
      'commissionHT': commissionHT,
      'tva': tva,
      'totalAmount': totalAmount,
      'senderBalanceBefore': senderBalanceBefore,
      'senderBalanceAfter': senderBalanceAfter,
      'beneficiaryBalanceBefore': beneficiaryBalanceBefore,
      'beneficiaryBalanceAfter': beneficiaryBalanceAfter,
      'beneficiaryName': beneficiaryName,
      'beneficiarySurname': beneficiarySurname,
      'transactionInfo': transactionInfo,
      'canal': canal,
      'paymentDatetime': paymentDatetime,
      'otp': otp,
      'transactionTypeOpRef': transactionTypeOpRef,
    };
  }

  // Factory method to create from JSON
  factory TransferModel.fromJson(Map<String, dynamic> json) {
    print('Parsing TransferModel from JSON: $json');
    return TransferModel(
      mobile: json['telDonneur'] ?? '',
      establishment: json['establishment'],
      amount: (json['montant'] ?? 0.0).toDouble(),
      description: json['transInfoLibre'] ?? '',
      transactionType: json['transactionType'] ?? 'TRANFOND',
      senderPhone: json['senderPhone'],
      beneficiaryPhone: json['telBeneficiaire'],
      institutionBeneficiary: json['institutionBeneficiary'],
      institutionSender: json['institutionSender'] ?? 'MILLIME',
      operationCode: json['operationCode'] ?? 'TRANFOND',
      paymentReference: json['paymentReference'],
      transactionReference: json['transReference'],
      transId: json['transId'],
      commissionHT: (json['commHT'] ?? 0.0).toDouble(),
      tva: (json['tva'] ?? 0.0).toDouble(),
      totalAmount: (json['totalAmount'] ?? 0.0).toDouble(),
      senderBalanceBefore: (json['soldeAvant'] ?? 0.0).toDouble(),
      senderBalanceAfter: (json['soldeApres'] ?? 0.0).toDouble(),
      beneficiaryBalanceBefore: (json['beneficiaryBalanceBefore'] ?? 0.0).toDouble(),
      beneficiaryBalanceAfter: (json['beneficiaryBalanceAfter'] ?? 0.0).toDouble(),
      beneficiaryName: json['beneficiaryName'],
      beneficiarySurname: json['beneficiarySurname'],
      transactionInfo: json['transactionInfo'],
      canal: json['canal'] ?? '00',
      paymentDatetime: json['paymentDatetime'],
      otp: json['otp'],
      transactionTypeOpRef: json['transactionTypeOpRef'],
    );
  }
}
