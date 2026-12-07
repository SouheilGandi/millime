// ignore_for_file: must_be_immutable

class FavoriModel {
  FavoriModel({
    this.favoriId,
    this.favoriNom,
    this.favoriReference,
    this.facturierCritere,
    this.selectedCritereDsg,
  }) {
    favoriId = favoriId ?? 0;
    favoriNom = favoriNom ?? '';
    favoriReference = favoriReference ?? '';
    facturierCritere = facturierCritere ?? FacturierCritereModel();
  }

  int? favoriId;
  String? favoriNom;
  String? favoriReference;
  FacturierCritereModel? facturierCritere;
  String? selectedCritereDsg;

  factory FavoriModel.fromJson(Map<String, dynamic> json) {
    return FavoriModel(
      favoriId: json['favoriId'],
      favoriNom: json['favoriNom'],
      favoriReference: json['favoriReference'],
      facturierCritere: json['facturierCritere'] != null
          ? FacturierCritereModel.fromJson(json['facturierCritere'])
          : null,
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'favoriId': favoriId,
      'favoriNom': favoriNom,
      'favoriReference': favoriReference,
      'facturierCritere': facturierCritere?.toJson(),
    };
  }
}

class FacturierCritereModel {
  FacturierCritereModel({
    this.facturierCritereId,
    this.facturierCritereBoolDefaut,
    this.facturierCritereBoolFavori,
    this.facturier,
    this.critere,
  }) {
    facturierCritereId = facturierCritereId ?? 0;
    facturierCritereBoolDefaut = facturierCritereBoolDefaut ?? '';
    facturierCritereBoolFavori = facturierCritereBoolFavori ?? '';
    facturier = facturier ?? FacturierModel();
    critere = critere ?? CritereModel();
  }

  int? facturierCritereId;
  String? facturierCritereBoolDefaut;
  String? facturierCritereBoolFavori;
  FacturierModel? facturier;
  CritereModel? critere;

  factory FacturierCritereModel.fromJson(Map<String, dynamic> json) {
    return FacturierCritereModel(
      facturierCritereId: json['facturierCritereId'],
      facturierCritereBoolDefaut: json['facturierCritereBoolDefaut'],
      facturierCritereBoolFavori: json['facturierCritereBoolFavori'],
      facturier: json['facturier'] != null
          ? FacturierModel.fromJson(json['facturier'])
          : null,
      critere: json['critere'] != null
          ? CritereModel.fromJson(json['critere'])
          : null,
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'facturierCritereId': facturierCritereId,
      'facturierCritereBoolDefaut': facturierCritereBoolDefaut,
      'facturierCritereBoolFavori': facturierCritereBoolFavori,
      'facturier': facturier?.toJson(),
      'critere': critere?.toJson(),
    };
  }
}

class FacturierModel {
  FacturierModel({
    this.facturierId,
    this.facturierAgregateurCode,
    this.facturierInsFinCode,
    this.facturierDsg,
    this.facturierInfoLibre,
    this.agregateur,
  }) {
    facturierId = facturierId ?? 0;
    facturierAgregateurCode = facturierAgregateurCode ?? '';
    facturierInsFinCode = facturierInsFinCode ?? '';
    facturierDsg = facturierDsg ?? '';
    facturierInfoLibre = facturierInfoLibre ?? '';
    agregateur = agregateur ?? AgregateurModel();
  }

  int? facturierId;
  String? facturierAgregateurCode;
  String? facturierInsFinCode;
  String? facturierDsg;
  String? facturierInfoLibre;
  AgregateurModel? agregateur;

  factory FacturierModel.fromJson(Map<String, dynamic> json) {
    return FacturierModel(
      facturierId: json['facturierId'],
      facturierAgregateurCode: json['facturierAgregateurCode'],
      facturierInsFinCode: json['facturierInsFinCode'],
      facturierDsg: json['facturierDsg'],
      facturierInfoLibre: json['facturierInfoLibre'],
      agregateur: json['agregateur'] != null
          ? AgregateurModel.fromJson(json['agregateur'])
          : null,
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'facturierId': facturierId,
      'facturierAgregateurCode': facturierAgregateurCode,
      'facturierInsFinCode': facturierInsFinCode,
      'facturierDsg': facturierDsg,
      'facturierInfoLibre': facturierInfoLibre,
      'agregateur': agregateur?.toJson(),
    };
  }
}

class CritereModel {
  CritereModel({
    this.critereId,
    this.critereCode,
    this.critereDsg,
    this.critereInfoLibre,
  }) {
    critereId = critereId ?? 0;
    critereCode = critereCode ?? '';
    critereDsg = critereDsg ?? '';
    critereInfoLibre = critereInfoLibre ?? '';
  }

  int? critereId;
  String? critereCode;
  String? critereDsg;
  String? critereInfoLibre;

  factory CritereModel.fromJson(Map<String, dynamic> json) {
    return CritereModel(
      critereId: json['critereId'],
      critereCode: json['critereCode'],
      critereDsg: json['critereDsg'],
      critereInfoLibre: json['critereInfoLibre'],
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'critereId': critereId,
      'critereCode': critereCode,
      'critereDsg': critereDsg,
      'critereInfoLibre': critereInfoLibre,
    };
  }
}

class AgregateurModel {
  AgregateurModel({
    this.agregateurId,
    this.agregateurCode,
    this.agregateurDsg,
  }) {
    agregateurId = agregateurId ?? 0;
    agregateurCode = agregateurCode ?? '';
    agregateurDsg = agregateurDsg ?? '';
  }

  int? agregateurId;
  String? agregateurCode;
  String? agregateurDsg;

  factory AgregateurModel.fromJson(Map<String, dynamic> json) {
    return AgregateurModel(
      agregateurId: json['agregateurId'],
      agregateurCode: json['agregateurCode'],
      agregateurDsg: json['agregateurDsg'],
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'agregateurId': agregateurId,
      'agregateurCode': agregateurCode,
      'agregateurDsg': agregateurDsg,
    };
  }
}
