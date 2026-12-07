// ignore_for_file: must_be_immutable

import 'favori_model.dart';

class FacturiersFavoritesModel {
  List<FavoriModel>? favoris;
  List<dynamic>? criteresFacturier;
  String? facturierCode;
  String? facturierDsg;
  String? selectedCritereDsg;
  bool? bDisableCriteres;

  FacturiersFavoritesModel({
    this.favoris,
    this.criteresFacturier,
    this.facturierCode,
    this.facturierDsg,
    this.selectedCritereDsg,
    this.bDisableCriteres,
  }) {
    favoris ??= [];
    criteresFacturier ??= [];
    facturierCode ??= '';
    facturierDsg ??= '';
    selectedCritereDsg ??= '';
    bDisableCriteres ??= false;
  }
}
