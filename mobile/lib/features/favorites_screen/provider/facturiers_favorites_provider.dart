import 'dart:convert';
import 'package:flutter/material.dart';
import 'package:millime/core/build_info.dart';
import 'package:millime/features/favorites_screen/models/favori_model.dart';
import '../../../core/app_export.dart';
import '../models/facturiers_favorites_model.dart';

class FacturiersFavoritesProvider extends ChangeNotifier {
  FacturiersFavoritesModel model = FacturiersFavoritesModel();
  HttpClientWrapper? httpClientWrapper;

  Future<void> initialize(BuildContext context, String facturierCode) async {
    final authProvider = context.read<AuthProvider>();
    httpClientWrapper = authProvider.httpClientWrapper;

    model.facturierCode = facturierCode;

    await _loadCriteres(context, facturierCode);
    notifyListeners();

    if (context.mounted) {
      await _loadFavoris(context);
      notifyListeners();
    }
  }

  Future<void> _loadCriteres(BuildContext context, String facturierCode) async {
    try {
      final response = await httpClientWrapper!.getUrl(
        'http://$backendServer${BackendServerConstants.developmentPort}/facturierCritere/',
      );

      if (response.statusCode <= 206) {
        final body = response.body.isNotEmpty
            ? response.body
            : utf8.decode(response.bodyBytes);

        final List<dynamic> listeCriteres = jsonDecode(body);
        final filtrelisteCriteres = listeCriteres
            .where(
              (e) => e['facturier']['facturierAgregateurCode'] == facturierCode,
            )
            .toList();

        model.criteresFacturier = filtrelisteCriteres;

        if (filtrelisteCriteres.isNotEmpty) {
          model.facturierDsg =
              filtrelisteCriteres[0]["facturier"]['facturierDsg'];

          final defaultCritere = filtrelisteCriteres.firstWhere(
            (ele) => ele["facturierCritereBoolDefaut"] == "O",
            orElse: () => filtrelisteCriteres[0],
          );
          model.selectedCritereDsg = defaultCritere["critere"]['critereDsg'];
          model.bDisableCriteres = filtrelisteCriteres.length == 1;
        }
      }
    } catch (e) {
      debugPrint('Error loading criteres: $e');
    }
  }

  Future<void> _loadFavoris(BuildContext context) async {
    final authProvider = context.read<AuthProvider>();
    final rib = authProvider.compteValue?["compteRib"] ?? '';
    final facturierCode = model.facturierCode ?? '';

    if (rib.isEmpty || facturierCode.isEmpty) {
      model.favoris = [];
      return;
    }

    try {
      var queryParameters = {'rib': rib, 'facturier': facturierCode};
      var uri = Uri.http(
        '$backendServer${BackendServerConstants.developmentPort}',
        '/favori/byrib',
        queryParameters,
      );
      var response = await httpClientWrapper!.getUrl(uri.toString());

      if (response.statusCode == 200) {
        final body = response.body.isNotEmpty
            ? response.body
            : utf8.decode(response.bodyBytes);

        final List<dynamic> favs = jsonDecode(body);

        model.favoris = favs
            .map((jsonObject) => FavoriModel.fromJson(jsonObject))
            .toList();

        _enrichFavorisWithCritere();
      } else {
        model.favoris = [];
      }
    } catch (e) {
      debugPrint('Error loading favoris: $e');
      model.favoris = [];
    }
  }

  void _enrichFavorisWithCritere() {
    final criteres = model.criteresFacturier ?? [];
    if (criteres.isEmpty) return;

    model.favoris = model.favoris?.map((favori) {
      final critereId = favori.facturierCritere?.facturierCritereId;
      if (critereId != null) {
        final dynamic match = criteres.firstWhere(
          (c) => c['facturierCritereId'] == critereId,
          orElse: () => null,
        );
        favori.selectedCritereDsg =
            match?['critere']?['critereDsg'] as String? ?? '';
      }
      return favori;
    }).toList();
  }

  Future<void> addFavori(
    BuildContext context,
    String nomFav,
    String ref,
    int critereId,
  ) async {
    final authProvider = context.read<AuthProvider>();
    final rib = authProvider.compteValue?["compteRib"] ?? '';

    if (rib.isEmpty) {
      _showError(context, 'Erreur:RIB non disponible');
      return;
    }

    try {
      final response = await httpClientWrapper!.postUrl(
        'http://$backendServer${BackendServerConstants.developmentPort}/favori/create',
        headers: <String, String>{
          'Content-Type': 'application/json; charset=UTF-8',
        },
        body: <String, dynamic>{
          'favoriNom': nomFav,
          'favoriReference': ref,
          'facturierCritere': {'facturierCritereId': critereId},
          'compte': {'compteRib': rib},
        },
      );

      if (response.statusCode <= 206) {
        final List<dynamic> favs = jsonDecode(utf8.decode(response.bodyBytes));
        model.favoris = favs
            .map((jsonObject) => FavoriModel.fromJson(jsonObject))
            .toList();
        _enrichFavorisWithCritere();
        notifyListeners();
        if (context.mounted) {
          _showSuccess(context, 'Favori ajouté avec succès');
        }
      } else {
        if (context.mounted) {
          _showError(context, "Erreur lors de l'ajout du favori");
        }
      }
    } catch (e) {
      debugPrint('Error adding favori: $e');
      if (context.mounted) {
        _showError(context, "Erreur lors de l'ajout du favori");
      }
    }
  }

  Future<void> deleteFavori(BuildContext context, int favoriId) async {
    try {
      final response = await httpClientWrapper!.deleteUrl(
        'http://$backendServer${BackendServerConstants.developmentPort}/favori/$favoriId',
        headers: <String, String>{
          'Content-Type': 'application/json; charset=UTF-8',
        },
      );

      if (response.statusCode <= 206) {
        final List<dynamic> favs = jsonDecode(utf8.decode(response.bodyBytes));
        model.favoris = favs
            .map((jsonObject) => FavoriModel.fromJson(jsonObject))
            .toList();
        _enrichFavorisWithCritere();
        notifyListeners();
      } else {
        if (context.mounted) {
          _showError(context, 'Erreur lors de la suppression du favori');
        }
      }
    } catch (e) {
      debugPrint('Error deleting favori: $e');
      if (context.mounted) {
        _showError(context, 'Erreur lors de la suppression du favori');
      }
    }
  }

  void onFavoriteTapped(FavoriModel favori, BuildContext context) {
    final facturierCode =
        favori.facturierCritere?.facturier?.facturierAgregateurCode ?? '';
    final critereCode = favori.facturierCritere?.critere?.critereCode ?? '';
    final reference = favori.favoriReference ?? '';

    if (facturierCode.isNotEmpty) {
      NavigatorService.pushNamed(
        AppRoutes.paiementScreen,
        arguments: {
          "facturier": facturierCode,
          "critere": critereCode,
          "reference": reference,
        },
      );
    }
  }

  void _showError(BuildContext context, String message) {
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(content: Text(message), backgroundColor: appTheme.errorColor),
    );
  }

  void _showSuccess(BuildContext context, String message) {
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(content: Text(message), backgroundColor: appTheme.successColor),
    );
  }

  String? getFacturierDsg() => model.facturierDsg;
  String? getSelectedCritereDsg() => model.selectedCritereDsg;
  bool getDisableCriteres() => model.bDisableCriteres ?? false;
  List<dynamic>? getCriteresFacturier() => model.criteresFacturier;
}
