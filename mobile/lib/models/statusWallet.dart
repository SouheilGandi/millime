class StatutWallet {
  String? statutWalletCode;
  String? statutWalletDsg;
  // designationProfessionAr?: string;
  late int? statutWalletId;

  StatutWallet({
    this.statutWalletId, //1
    this.statutWalletCode, //2
    this.statutWalletDsg, //3
  });

  factory StatutWallet.fromJson(Map<String, dynamic> json) {
    return StatutWallet(
      statutWalletId: json['statutWalletId'], //1
      statutWalletCode: json['statutWalletCode'], //2
      statutWalletDsg: json['statutWalletDsg'], //3
    );
  }
}
