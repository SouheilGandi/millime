// lib/profile/fiche_client/provider/fiche_client_provider.dart
// Fiche Client Provider - State management for client information display

import 'dart:typed_data';

import 'package:flutter/material.dart';
import 'package:flutter/foundation.dart' show debugPrint;
import 'package:millime/core/app_export.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';
import 'package:millime/models/docInY.dart';

class FicheClientProvider extends ChangeNotifier {
  // Auth provider reference
  AuthProvider? _authProvider;

  // Account data
  dynamic _compte;
  dynamic get compte => _compte;

  // Documents
  List<DocInY> _docinys = [];
  List<DocInY> get docinys => _docinys;

  // Scenario and person type
  String _senario = "";
  String get senario => _senario;

  String _pppm = "";
  String get pppm => _pppm;

  // Expansion panel states
  bool _isExpandedTitu = false;
  bool get isExpandedTitu => _isExpandedTitu;

  bool _isExpandedMand = false;
  bool get isExpandedMand => _isExpandedMand;

  bool _isExpandedCompte = false;
  bool get isExpandedCompte => _isExpandedCompte;

  // Loading state for initial load
  bool _isLoading = false;
  bool get isLoading => _isLoading;

  // Loading state for documents
  bool _isDocumentsLoading = false;
  bool get isDocumentsLoading => _isDocumentsLoading;

  // Error message
  String? _errorMessage;
  String? get errorMessage => _errorMessage;

  // RTL support
  bool _isRTL = false;
  bool get isRTL => _isRTL;

  // Current language
  String? _currentLanguage;
  String? get currentLanguage => _currentLanguage;

  // Initialize provider
  Future<void> initialize(BuildContext context) async {
    // Set loading to true initially
    setLoading(true);

    _authProvider = Provider.of<AuthProvider>(context, listen: false);

    // Detect RTL
    try {
      _isRTL = AppLocalization.of().locale.languageCode == 'ar';
    } catch (e) {
      _isRTL = false;
    }

    // Get current language
    try {
      _currentLanguage = AppLocalization.of().locale.languageCode;
    } catch (e) {
      _currentLanguage = 'fr';
    }

    // Load data
    await _loadData();
  }

  /// Load account data
  Future<void> _loadData() async {
    debugPrint('_loadData called');
    if (_authProvider == null) {
      debugPrint('_authProvider is null');
      return;
    }

    _compte = _authProvider!.userAccount;
    debugPrint('Compte: $_compte');
    if (_compte == null) {
      debugPrint('_compte is null');
      return;
    }

    // Determine scenario and person type - this is synchronous and fast
    _populateMandtituPppm(_compte);

    // Set loading to false immediately after account data is loaded
    // Documents will load in the background
    setLoading(false);

    // Fetch documents in the background without blocking the UI
    _fetchDocuments();
  }

  /// Determine scenario and person type
  void _populateMandtituPppm(dynamic compte) {
    if (compte['personnePTitu'] != null &&
        compte['personnePMand'] != null &&
        compte['personnePTitu']["ppId"] == compte['personnePMand']["ppId"]) {
      _pppm = "pp";
      _senario = "1";
    } else if (compte['personnePTitu'] != null &&
        compte['personnePMand'] != null &&
        compte['personnePTitu']["ppId"] != null &&
        compte['personnePMand']["ppId"] != null) {
      _pppm = "pp";
      _senario = "2";
    } else if (compte['personneMTitu'] != null &&
        compte['personnePMand'] != null &&
        compte['personneMTitu']["pmId"] != null &&
        compte['personnePMand']["ppId"] != null) {
      _pppm = "pm";
      _senario = "3";
    }

    notifyListeners();
  }

  /// Fetch documents by RIB
  Future<void> _fetchDocuments() async {
    if (_compte == null) return;

    final rib = _compte['compteRib'];
    debugPrint('Fetching documents for RIB: $rib');
    if (rib == null) return;

    try {
      // Set documents loading state
      _isDocumentsLoading = true;
      notifyListeners();

      _docinys = await _authProvider!.fetchDocInYByRib(rib);
      debugPrint('Fetched ${_docinys.length} documents');
    } catch (e) {
      setError('Failed to load documents: $e');
    } finally {
      _isDocumentsLoading = false;
      notifyListeners();
    }
  }

  /// Toggle expansion panel states
  void toggleTitulaire() {
    _isExpandedTitu = !_isExpandedTitu;
    notifyListeners();
  }

  void toggleMandataire() {
    _isExpandedMand = !_isExpandedMand;
    notifyListeners();
  }

  void toggleCompte() {
    _isExpandedCompte = !_isExpandedCompte;
    notifyListeners();
  }

  /// Get filtered documents for titulaire
  List<DocInY> get docinyTitu {
    return _docinys
        .where(
          (doc) =>
              (_pppm == "pp") ? doc.ppIdTitu != null : doc.pmIdTitu != null,
        )
        .toList();
  }

  /// Get filtered documents for mandataire
  List<DocInY> get docinyMand {
    return _docinys.where((doc) => doc.ppIdMand != null).toList();
  }

  /// Get wallet number
  String? get walletNo {
    return _compte?['wallet']?['walletNo'];
  }

  /// Get wallet phone gestion
  String? get walletNoTelGestion {
    return _compte?['wallet']?['walletNoTelGestion'];
  }

  /// Get wallet phone secours
  String? get walletGesNoTelSecours {
    return _compte?['wallet']?['walletGesNoTelSecours'];
  }

  /// Get wallet email gestion
  String? get walletEmailGestion {
    return _compte?['wallet']?['walletEmailGestion'];
  }

  /// Get wallet email secours
  String? get walletEmailSecours {
    return _compte?['wallet']?['walletEmailSecours'];
  }

  /// Get compte RIB
  String? get compteRib {
    return _compte?['compteRib'];
  }

  /// Get niveau compte code
  String? get niveauCompteCode {
    return _compte?['niveauCompte']?['niveauCompteCode'];
  }

  /// Get compte statut
  String? get compteStatutDsg {
    return _compte?['statutCompte']?['statutCompteDsg'];
  }

  /// Get wallet type
  String? get walletTypeDsg {
    return _compte?['wallet']?['typeWallet']?['typeWalletDsg'];
  }

  /// Get wallet statut
  String? get walletStatutDsg {
    return _compte?['wallet']?['statutWallet']?['statutWalletDsg'];
  }

  /// Get devise code
  String? get deviseCode {
    try {
      return _authProvider?.deviseCodeAlpha ?? 'TND';
    } catch (e) {
      return 'TND';
    }
  }

  /// Get personnePTitu data
  Map<String, String> get personnePTitu {
    final personne = _compte?['personnePTitu'];
    if (personne == null) return {};

    final piece = personne['pieceIdentite'] ?? {};
    final pieceCode = piece['pieceIdentiteCode'] ?? '';
    final pieceNo = personne['ppNoPieceIdentite'] ?? '';

    return {
      //'key_type_et_piece'.tr: '$pieceCode $pieceNo',
      'key_nom_prenom'.tr:
          '${personne['ppNom'] ?? ''} ${personne['ppPrenom'] ?? ''}',
      //'key_date_naissance'.tr: personne['ppDatenaissance'] ?? '',
      // 'key_adresse'.tr: personne['ppAdresse'] ?? '',
      'key_tel'.tr: walletNoTelGestion ?? '',
    };
  }

  /// Get personneMTitu data (morale)
  Map<String, String> get personneMTitu {
    final personne = _compte?['personneMTitu'];
    if (personne == null) return {};

    final piece = personne['pieceIdentite'] ?? {};
    final pieceCode = piece['pieceIdentiteCode'] ?? '';
    final pieceNo = personne['pmNoPieceIdentite'] ?? '';

    return {
      'key_type_et_piece': '$pieceCode $pieceNo',
      'key_raison_soc2': personne['pmRaisonSociale'] ?? '',
      'key_date_creation2': personne['pmDateCreation'] ?? '',
      'key_adresse': personne['pmAdresse'] ?? '',
      'key_tel': walletNoTelGestion ?? '',
    };
  }

  /// Get personnePMand data (mandataire)
  Map<String, String> get personnePMand {
    final personne = _compte?['personnePMand'];
    if (personne == null) return {};

    final piece = personne['pieceIdentite'] ?? {};
    final pieceCode = piece['pieceIdentiteCode'] ?? '';
    final pieceNo = personne['ppNoPieceIdentite'] ?? '';

    return {
      // 'key_type_et_piece'.tr: '$pieceCode $pieceNo',
      'key_nom_prenom'.tr:
          '${personne['ppNom'] ?? ''} ${personne['ppPrenom'] ?? ''}',
      // 'key_date_naissance'.tr: personne['ppDatenaissance'] ?? '',
      //'key_adresse'.tr: personne['ppAdresse'] ?? '',
      'key_tel'.tr: walletNoTelGestion ?? '',
    };
  }

  /// Set loading state
  void setLoading(bool loading) {
    _isLoading = loading;
    notifyListeners();
  }

  /// Set error message
  void setError(String? error) {
    _errorMessage = error;
    notifyListeners();
  }

  /// Refresh documents
  Future<void> refreshDocuments() async {
    await _fetchDocuments();
  }

  /// Clear error
  void clearError() {
    _errorMessage = null;
    notifyListeners();
  }

  @override
  void dispose() {
    _authProvider = null;
    super.dispose();
  }
}
