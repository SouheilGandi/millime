class PieceIdentite {
  late int? pieceIdentiteId;

  String? pieceIdentiteCode;

  String? pieceIdentiteDsg;

  String? pieceIdentiteTaille;

  bool? pieceIdentiteBoolPpTun;

  bool? pieceIdentiteBoolPpEtr;

  bool? pieceIdentiteBoolPpRes;

  bool? pieceIdentiteBoolPpNonRes;

  bool? pieceIdentiteBoolPmTun;

  PieceIdentite({
    this.pieceIdentiteId, //1
    this.pieceIdentiteCode, //2
    this.pieceIdentiteDsg, //3
    this.pieceIdentiteTaille, //4
    this.pieceIdentiteBoolPpTun,
    this.pieceIdentiteBoolPpEtr,
    this.pieceIdentiteBoolPpRes,
    this.pieceIdentiteBoolPpNonRes,
    this.pieceIdentiteBoolPmTun,
  });

  factory PieceIdentite.fromJson(Map<String, dynamic> json) {
    return PieceIdentite(
      pieceIdentiteId: json['pieceIdentiteId'], //1
      pieceIdentiteCode: json['pieceIdentiteCode'], //1.
      pieceIdentiteDsg: json['pieceIdentiteDsg'], //1.
      pieceIdentiteTaille: json['pieceIdentiteTaille'], //1.
      pieceIdentiteBoolPpTun: json['pieceIdentiteBoolPpTun'], //1.
      pieceIdentiteBoolPpEtr: json['pieceIdentiteBoolPpEtr'], //1.
      pieceIdentiteBoolPpRes: json['pieceIdentiteBoolPpRes'], //1.
      pieceIdentiteBoolPpNonRes: json['pieceIdentiteBoolPpNonRes'], //1.
      pieceIdentiteBoolPmTun: json['pieceIdentiteBoolPmTun'], //1.
    );
  }
}
