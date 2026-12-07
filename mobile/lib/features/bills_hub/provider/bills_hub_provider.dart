import 'dart:convert';

import 'package:flutter/material.dart';
import 'package:millime/core/build_info.dart';

import '../../../core/app_export.dart';
import '../../favorites_screen/models/favori_model.dart';

/// Static facturier catalog used by both tabs.
class FacturierEntry {
  final String code; // backend agregateur code (e.g. "701")
  final String titleKey; // translation key
  final String iconAsset;

  const FacturierEntry({
    required this.code,
    required this.titleKey,
    required this.iconAsset,
  });
}

// Note: iconAsset is populated lazily at runtime via ImageConstant inside the
// screen. We keep this catalog purely declarative — the screen looks up the
// asset by code so we don't have to import ImageConstant here.
const List<FacturierEntry> kFacturierCatalog = [
  FacturierEntry(code: '701', titleKey: 'key_facture_steg', iconAsset: 'steg'),
  FacturierEntry(
    code: '502',
    titleKey: 'key_factur_sonede',
    iconAsset: 'sonede',
  ),
  FacturierEntry(
    code: '600',
    titleKey: 'key_facture_topnet',
    iconAsset: 'wifi',
  ),
  FacturierEntry(
    code: '003',
    titleKey: 'key_services_autoroute',
    iconAsset: 'autoroute',
  ),
  FacturierEntry(
    code: '004',
    titleKey: 'key_services_scolarite',
    iconAsset: 'school',
  ),
];

/// Resolve a facturier's icon asset path from its [FacturierEntry.iconAsset]
/// short name. Centralized here so widgets don't have to switch on the code.
String facturierIconPath(String shortName) {
  switch (shortName) {
    case 'steg':
      return ImageConstant.imgSteg;
    case 'sonede':
      return ImageConstant.imgSonede;
    case 'wifi':
      return ImageConstant.imgWifi;
    case 'autoroute':
      return ImageConstant.imgAutoroute;
    case 'school':
      return ImageConstant.imgSchool;
    default:
      return ImageConstant.imgSteg;
  }
}

/// Provider for the merged Bills Hub screen.
///
/// Tab 1 ("Mes factures") shows favorites aggregated across every facturier
/// in [kFacturierCatalog]. Tab 2 ("Nouveau paiement") shows the same catalog
/// for one-off payments. The provider also handles add/delete/edit of
/// favorites and lazy-loads critères when needed by the add sheet.
class BillsHubProvider extends ChangeNotifier {
  HttpClientWrapper? _http;
  String _rib = '';

  bool _isLoading = false;
  String? _errorMessage;
  List<FavoriModel> _favoris = [];

  /// criteres cache: facturierCode -> filtered list of facturierCritere rows
  final Map<String, List<dynamic>> _criteresCache = {};

  bool get isLoading => _isLoading;
  String? get errorMessage => _errorMessage;
  List<FavoriModel> get favoris => _favoris;
  List<FacturierEntry> get facturiers => kFacturierCatalog;

  Future<void> initialize(BuildContext context) async {
    final auth = context.read<AuthProvider>();
    _http = auth.httpClientWrapper;
    _rib = auth.compteValue?['compteRib'] ?? auth.userAccount?['compteRib'] ?? '';
    await loadAllFavoris();
  }

  Future<void> loadAllFavoris() async {
    if (_http == null || _rib.isEmpty) {
      _favoris = [];
      _isLoading = false;
      notifyListeners();
      return;
    }

    _isLoading = true;
    _errorMessage = null;
    notifyListeners();

    try {
      final results = await Future.wait(
        kFacturierCatalog.map((f) => _loadFavorisForFacturier(f.code)),
      );

      final all = <FavoriModel>[];
      for (final list in results) {
        all.addAll(list);
      }

      // Enrich each favori with its critère description (cached when possible).
      for (final favori in all) {
        final code =
            favori.facturierCritere?.facturier?.facturierAgregateurCode ?? '';
        if (code.isEmpty) continue;
        final criteres = await _getCriteres(code);
        final critereId = favori.facturierCritere?.facturierCritereId;
        if (critereId == null) continue;
        final match = criteres.firstWhere(
          (c) => c['facturierCritereId'] == critereId,
          orElse: () => null,
        );
        if (match != null) {
          favori.selectedCritereDsg =
              match['critere']?['critereDsg'] as String? ?? '';
        }
      }

      _favoris = all;
    } catch (e) {
      debugPrint('BillsHub: error loading favoris: $e');
      _errorMessage = 'Erreur de chargement des favoris';
    } finally {
      _isLoading = false;
      notifyListeners();
    }
  }

  Future<List<FavoriModel>> _loadFavorisForFacturier(String facturierCode) async {
    if (_http == null || _rib.isEmpty) return [];
    final uri = Uri.http(
      '$backendServer${BackendServerConstants.developmentPort}',
      '/favori/byrib',
      {'rib': _rib, 'facturier': facturierCode},
    );
    final response = await _http!.getUrl(uri.toString());
    if (response.statusCode != 200) return [];
    final body = response.body.isNotEmpty
        ? response.body
        : utf8.decode(response.bodyBytes);
    if (body.isEmpty) return [];
    final List<dynamic> json = jsonDecode(body);
    return json.map((j) => FavoriModel.fromJson(j)).toList();
  }

  /// Fetch critères for a facturier (cached on first call).
  Future<List<dynamic>> _getCriteres(String facturierCode) async {
    if (_criteresCache.containsKey(facturierCode)) {
      return _criteresCache[facturierCode]!;
    }
    if (_http == null) return [];
    try {
      final response = await _http!.getUrl(
        'http://$backendServer${BackendServerConstants.developmentPort}/facturierCritere/',
      );
      if (response.statusCode > 206) return [];
      final body = response.body.isNotEmpty
          ? response.body
          : utf8.decode(response.bodyBytes);
      final List<dynamic> all = jsonDecode(body);
      final filtered = all
          .where((e) => e['facturier']['facturierAgregateurCode'] == facturierCode)
          .toList();
      _criteresCache[facturierCode] = filtered;
      return filtered;
    } catch (e) {
      debugPrint('BillsHub: error loading critères for $facturierCode: $e');
      return [];
    }
  }

  /// Public accessor used by the add sheet.
  Future<List<dynamic>> getCriteresForFacturier(String facturierCode) =>
      _getCriteres(facturierCode);

  /// Add a new favori. Returns true on success.
  Future<bool> addFavori({
    required int critereId,
    required String name,
    required String reference,
  }) async {
    if (_http == null || _rib.isEmpty) return false;
    try {
      final response = await _http!.postUrl(
        'http://$backendServer${BackendServerConstants.developmentPort}/favori/create',
        headers: {'Content-Type': 'application/json; charset=UTF-8'},
        body: <String, dynamic>{
          'favoriNom': name,
          'favoriReference': reference,
          'facturierCritere': {'facturierCritereId': critereId},
          'compte': {'compteRib': _rib},
        },
      );
      if (response.statusCode > 206) return false;
      // Reload from scratch — backend returns favoris for the just-used facturier
      // only, so a full refresh is simpler and keeps the list in sync.
      await loadAllFavoris();
      return true;
    } catch (e) {
      debugPrint('BillsHub: error adding favori: $e');
      return false;
    }
  }

  Future<bool> deleteFavori(int favoriId) async {
    if (_http == null) return false;
    try {
      final response = await _http!.deleteUrl(
        'http://$backendServer${BackendServerConstants.developmentPort}/favori/$favoriId',
        headers: {'Content-Type': 'application/json; charset=UTF-8'},
      );
      if (response.statusCode > 206) return false;
      _favoris.removeWhere((f) => f.favoriId == favoriId);
      notifyListeners();
      return true;
    } catch (e) {
      debugPrint('BillsHub: error deleting favori: $e');
      return false;
    }
  }

  /// Tap a favori → go to paiement screen with everything pre-filled.
  void onFavoriTapped(FavoriModel favori) {
    final facturierCode =
        favori.facturierCritere?.facturier?.facturierAgregateurCode ?? '';
    final critereCode = favori.facturierCritere?.critere?.critereCode ?? '';
    final reference = favori.favoriReference ?? '';
    if (facturierCode.isEmpty) return;
    NavigatorService.pushNamed(
      AppRoutes.paiementScreen,
      arguments: {
        'facturier': facturierCode,
        'critere': critereCode,
        'reference': reference,
      },
    );
  }

  /// Tap a facturier on the "new payment" tab → open paiement form.
  void onFacturierTapped(String facturierCode) {
    NavigatorService.pushNamed(
      AppRoutes.paiementScreen,
      arguments: {'facturier': facturierCode},
    );
  }

  /// Resolve a facturier code to its catalog entry (or null).
  FacturierEntry? findFacturierByCode(String code) {
    for (final f in kFacturierCatalog) {
      if (f.code == code) return f;
    }
    return null;
  }
}
