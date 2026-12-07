class DemandeOuvCompteTmp {
  late int? demandeOuvCompteTmpId;
  String? demandeOuvCompteTmpInitiateur;

  DateTime? demandeOuvCompteTmpEmisDate;
  DateTime? demandeOuvCompteTmpStatutDate;

  // String demandeOuvCompteTmpInfoLibre;
  String? statutdemandeOuvCompteTmp;
  // String uniteGestion;
  String? niveauCompte;
  // String modeOuvCompte;

  // personnep?: string;
  // personnem?: string;

  // profileF?: any;
  // profileD?: any;
  // profileG?: any;
  // cinR?: any;
  // cinV?: any;

  // demandeOuvDoc?:DemandeOuvDoc[];

  // profileFFileName?: string;
  // profileDFileName?: string;
  // profileGFileName?: string;
  // cinRFileName?: string;
  // cinVFileName?: string;

  String? typePersonne;
  String? typePiece;
  String? numPiece;
  String? ppNomFr;
  String? ppPrenomFr;
  String? ppDateNaissance;

  String? telMobile;
  String? motDepasse;
  String? telMobileRecup;
  String? mailRecup;

  DemandeOuvCompteTmp(
      {this.demandeOuvCompteTmpId, //1
      this.motDepasse, //2
      this.demandeOuvCompteTmpInitiateur, //3
      this.demandeOuvCompteTmpEmisDate, //4
      this.demandeOuvCompteTmpStatutDate, //5
      this.statutdemandeOuvCompteTmp, //6
      this.telMobile, //7
      this.telMobileRecup, //8
      this.mailRecup, //9
      this.niveauCompte, //10
      this.typePersonne, //1
      this.typePiece, //2
      this.numPiece, //3
      this.ppNomFr, //4
      this.ppPrenomFr, //5
      this.ppDateNaissance //6
      });

  factory DemandeOuvCompteTmp.fromJson(Map<String, dynamic> json) {
    return DemandeOuvCompteTmp(
      demandeOuvCompteTmpId: json['demandeOuvCompteTmpId'], //1
      motDepasse: json['motDepasse'], //2
      demandeOuvCompteTmpInitiateur: json['demandeOuvCompteTmpInitiateur'], //3
      demandeOuvCompteTmpEmisDate: DateTime.now(), //json['demandeOuvCompteTmpEmisDate'],     //4
      demandeOuvCompteTmpStatutDate: DateTime.now(), // json['demandeOuvCompteTmpStatutDate'],  //5
      statutdemandeOuvCompteTmp: json['statutdemandeOuvCompteTmp'], //6
      telMobile: json['telMobile'], //7
      telMobileRecup: json['telMobileRecup'], //8
      mailRecup: json['mailRecup'], //9
      niveauCompte: json['niveauCompte'], //10
      typePersonne: json['typePersonne'], //11
      typePiece: json['typePiece'], //12
      numPiece: json['numPiece'], //13
      ppNomFr: json['ppNomFr'], //14
      ppPrenomFr: json['ppPrenomFr'], //15
      ppDateNaissance: json['ppDateNaissance'], //16
    );
  }
}
