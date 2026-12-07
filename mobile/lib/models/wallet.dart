import 'package:millime/models/statusWallet.dart';

class Wallet {
  late int? walletId;
  String? walletNo;
  bool? walletBoolDefaut;
  DateTime? walletCreationDate;
  StatutWallet? statutWallet;
  String? walletNoTelGestion;
  String? walletEmailGestion;
  String? walletGesNoTelSecours;
  String? walletEmailSecours;

  Wallet(
      {this.walletId, //1
      this.walletNo, //2
      this.walletBoolDefaut, //3
      this.walletCreationDate, //4
      this.statutWallet,
      this.walletNoTelGestion,
      this.walletEmailGestion,
      this.walletGesNoTelSecours,
      this.walletEmailSecours});

  factory Wallet.fromJson(Map<String, dynamic> json) {
    return Wallet(
        walletId: json['walletId'], //1
        walletNo: json['walletNo'], //2
        walletBoolDefaut: json['walletBoolDefaut'],
        walletCreationDate: (json['walletCreationDate'] == null) ? null : DateTime.parse(json['walletCreationDate']),
        statutWallet: StatutWallet.fromJson(json['statutWallet']),
        walletNoTelGestion      : json['walletNoTelGestion'],
        walletEmailGestion      : json['walletEmailGestion'],
        walletGesNoTelSecours   : json['walletGesNoTelSecours'],
        walletEmailSecours      : json['walletEmailSecours']);
  }

    Map<String, dynamic> toMap() => <String, dynamic>{
      'walletId': walletId, 
      'walletNoTelGestion': walletNoTelGestion,
      'walletEmailGestion': walletEmailGestion,
      'walletGesNoTelSecours': walletGesNoTelSecours,
      'walletEmailSecours': walletEmailSecours,

    };
}
