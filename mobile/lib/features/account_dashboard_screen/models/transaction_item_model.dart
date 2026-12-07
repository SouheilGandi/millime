/// This class is used for transaction items in the transactions section.

import 'package:millime/models/transaction.dart';


class TransactionItemModel {
  TransactionItemModel({
    this.type,
    this.name,
    this.amount,
    this.date,
    this.time,
    this.dateTime,
    this.icon,
    this.isPositive,
    this.id,
    this.ribBeneficiaire,
    this.telBeneficiaire,
    this.telDonneur,
    this.canal,
    // OTP related fields
    this.counterDown,
    this.bgenOTP,
    this.bOTPutilse,
    // ONUS/OFFUS field
    this.isOnUs,
    // Additional info fields
    this.infos,
    this.params,
    // Full transaction for detail view (used for reclamation)
    this.transaction,
    this.transactionRef,
    this.typeOpCode,
    // Reclamation emission date for RECLAM type transactions
    this.reclamEmisDate,
    // Reclamation status
    this.hasReclamation = false,
    // Reclamation details
    this.reclamNo,
    this.reclamReponseDate,
  }) {
    type = type ?? "";
    name = name ?? "";
    amount = amount ?? "";
    date = date ?? "";
    time = time ?? "";
    dateTime = dateTime ?? DateTime.now();
    icon = icon ?? "";
    isPositive = isPositive ?? false;
    id = id ?? "";
    ribBeneficiaire = ribBeneficiaire ?? "";
    telBeneficiaire = telBeneficiaire ?? "";
    telDonneur = telDonneur ?? "";
    canal = canal ?? "";
    counterDown = counterDown ?? 0;
    bgenOTP = bgenOTP ?? false;
    bOTPutilse = bOTPutilse ?? false;
    isOnUs = isOnUs ?? null;
    infos = infos ?? [];
    params = params ?? [];
    reclamEmisDate = reclamEmisDate ?? null;
    hasReclamation = false;
    reclamNo = reclamNo ?? null;
    reclamReponseDate = reclamReponseDate ?? null;
  }

  String? type;
  String? name;
  String? amount;
  String? date;
  String? time;
  DateTime? dateTime;
  String? icon;
  bool? isPositive;
  String? id;
  String? ribBeneficiaire;
  String? telBeneficiaire;
  String? telDonneur;
  String? canal;  // Canal field for filtering (Mobile, Agence, Agent, ATM)
  
  // OTP related fields
  int? counterDown;    // Remaining seconds for OTP countdown
  bool? bgenOTP;       // Is OTP generation transaction
  bool? bOTPutilse;    // Is OTP used (expired)
  
  // ONUS/OFFUS field
  bool? isOnUs;        // true = ONUS (same bank), false = OFFUS (different bank), null = not applicable
  
  // Additional info fields - dynamic info based on transaction type
  List<Map<String, String>>? infos;  // Key-value pairs of additional info
  List<String?>? params;              // Additional parameters
  
  // Full transaction for detail view (used for reclamation)
  Transaction? transaction;           // Full transaction object
  String? transactionRef;              // Transaction reference
  String? typeOpCode;                 // Operation code for reclamation mapping
  
  // Reclamation emission date for RECLAM type transactions
  DateTime? reclamEmisDate;           // Reclamation emission date
  
  // Reclamation status - true if this transaction has an active reclamation
  bool hasReclamation;
  
  // Reclamation details
  String? reclamNo;                    // Reclamation number
  DateTime? reclamReponseDate;        // Reclamation response date (if treated)


  @override  String toString() {
    return 'TransactionItemModel(type: $type, name: $name, amount: $amount, date: $date, time: $time, icon: $icon, isPositive: $isPositive, id: $id, ribBeneficiaire: $ribBeneficiaire), canal: $canal, counterDown: $counterDown, bgenOTP: $bgenOTP, bOTPutilse: $bOTPutilse, isOnUs: $isOnUs, infos: $infos, params: $params, transactionRef: $transactionRef, typeOpCode: $typeOpCode), transaction: ${transaction != null ? 'Transaction(amount:${transaction?.montant})' : 'null'}';
  }
}
