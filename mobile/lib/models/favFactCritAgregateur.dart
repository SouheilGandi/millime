class Favori {
  final int favoriId;
  final String favoriNom;
  final String favoriReference;
  final FacturierCritere facturierCritere;

  Favori({
    required this.favoriId,
    required this.favoriNom,
    required this.favoriReference,
    required this.facturierCritere,
  });

  factory Favori.fromJson(Map<String, dynamic> json) {
    return Favori(
      favoriId: json['favoriId'],
      favoriNom: json['favoriNom'],
      favoriReference: json['favoriReference'],
      facturierCritere: FacturierCritere.fromJson(json['facturierCritere']),
    );
  }
}

class Facturier {
  final int facturierId;
  final String facturierAgregateurCode;
  final String facturierInsFinCode;
  final String facturierDsg;
  final String facturierInfoLibre;
  final Agregateur agregateur;

  Facturier({
    required this.facturierId,
    required this.facturierAgregateurCode,
    required this.facturierInsFinCode,
    required this.facturierDsg,
    required this.facturierInfoLibre,
    required this.agregateur,
  });

  factory Facturier.fromJson(Map<String, dynamic> json) {
    return Facturier(
      facturierId: json['facturierId'],
      facturierAgregateurCode: json['facturierAgregateurCode'],
      facturierInsFinCode: json['facturierInsFinCode'],
      facturierDsg: json['facturierDsg'],
      facturierInfoLibre: json['facturierInfoLibre'],
      agregateur: Agregateur.fromJson(json['agregateur']),
    );
  }
}

class Critere {
  final int critereId;
  final String critereCode;
  final String critereDsg;
  final String critereInfoLibre;

  Critere({
    required this.critereId,
    required this.critereCode,
    required this.critereDsg,
    required this.critereInfoLibre,
  });

  factory Critere.fromJson(Map<String, dynamic> json) {
    return Critere(
      critereId: json['critereId'],
      critereCode: json['critereCode'],
      critereDsg: json['critereDsg'],
      critereInfoLibre: json['critereInfoLibre'],
    );
  }
}

class FacturierCritere {
  final int facturierCritereId;
  final String facturierCritereBoolDefaut;
  final String facturierCritereBoolFavori;
  final Facturier facturier;
  final Critere critere;

  FacturierCritere({
    required this.facturierCritereId,
    required this.facturierCritereBoolDefaut,
    required this.facturierCritereBoolFavori,
    required this.facturier,
    required this.critere,
  });

  factory FacturierCritere.fromJson(Map<String, dynamic> json) {
    return FacturierCritere(
      facturierCritereId: json['facturierCritereId'],
      facturierCritereBoolDefaut: json['facturierCritereBoolDefaut'],
      facturierCritereBoolFavori: json['facturierCritereBoolFavori'],
      facturier: Facturier.fromJson(json['facturier']),
      critere: Critere.fromJson(json['critere']),
    );
  }
}

class Agregateur {
  final int agregateurId;
  final String agregateurCode;
  final String agregateurDsg;

  Agregateur({
    required this.agregateurId,
    required this.agregateurCode,
    required this.agregateurDsg,
  });

  factory Agregateur.fromJson(Map<String, dynamic> json) {
    return Agregateur(
      agregateurId: json['agregateurId'],
      agregateurCode: json['agregateurCode'],
      agregateurDsg: json['agregateurDsg'],
    );
  }
}

