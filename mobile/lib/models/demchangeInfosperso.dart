class DemChangeInfosPerso {
  late String? walletEmailSecours;
  late String? walletGesNoTelSecours;
  late String? walletEmailGestion;
  late String? walletNoTelGestion;
  late String? ppAdresse;
  late String? ppNoPieceIdentite;
  late String? pieceIdentiteCode;
  int? niveauCompte = -1;

  DemChangeInfosPerso(
      {this.walletEmailSecours, //1
      this.walletGesNoTelSecours, //2
      this.walletEmailGestion, //3
      this.walletNoTelGestion, //4
      this.ppAdresse, //2
      this.ppNoPieceIdentite, //3
      this.pieceIdentiteCode, //
      this.niveauCompte});

  factory DemChangeInfosPerso.fromJson(Map<String, dynamic> json) {
    return DemChangeInfosPerso(
      walletEmailSecours: json['walletEmailSecours'], //1
      walletGesNoTelSecours: json['walletGesNoTelSecours'], //2
      walletEmailGestion: json['walletEmailGestion'], //3
      walletNoTelGestion: json['walletNoTelGestion'], //4
      ppAdresse: json['ppAdresse'], //1
      ppNoPieceIdentite: json['ppNoPieceIdentite'], //2
      pieceIdentiteCode: json['pieceIdentiteCode'],
      niveauCompte: json['niveauCompte'],
    );
  }
}
