// lib/profile/infos/provider/infos_screen_provider.dart
// Infos Screen Provider - State management for profile info editing

import 'dart:convert';
import 'dart:io';
import 'dart:typed_data';
import 'package:flutter/material.dart';
import 'package:millime/core/app_export.dart';
import 'package:millime/core/build_info.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';
import 'package:millime/models/docInY.dart';
import 'package:path_provider/path_provider.dart';
import 'package:provider/provider.dart';

class InfosScreenProvider extends ChangeNotifier {
  // Auth provider reference
  AuthProvider? _authProvider;

  // Loading state
  bool _isLoading = false;
  bool get isLoading => _isLoading;

  bool _inProcess = false;
  bool get inProcess => _inProcess;

  // Form state - default to false (button enabled) to allow form submission
  bool _bDisableStepNext = true;
  bool get bDisableStepNext => _bDisableStepNext;

  // Track if form has changes
  bool bHasChanges = false;

  // Store original values to detect changes
  String? _originalTelGestion;
  String? _originalTelSecours;
  String? _originalEmailGestion;
  String? _originalEmailRecup;
  String? _originalAdresse;

  void updateFormChanged(
    String telGestion,
    String telSecours,
    String emailGestion,
    String emailRecup,
    String adresse,
  ) {
    // Check if any value has changed from original
    bHasChanges =
        telGestion != _originalTelGestion ||
        telSecours != _originalTelSecours ||
        emailGestion != _originalEmailGestion ||
        emailRecup != _originalEmailRecup ||
        adresse != _originalAdresse;
    notifyListeners();
  }

  void setOriginalValues({
    String? telGestion,
    String? telSecours,
    String? emailGestion,
    String? emailRecup,
    String? adresse,
  }) {
    _originalTelGestion = telGestion;
    _originalTelSecours = telSecours;
    _originalEmailGestion = emailGestion;
    _originalEmailRecup = emailRecup;
    _originalAdresse = adresse;
  }

  /// Update button state based on form validation and data changes
  /// Button is enabled only when form is valid AND data has changed
  void updateButtonState({
    required bool isFormValid,
    required String telGestion,
    required String telSecours,
    required String emailGestion,
    required String emailRecup,
    required String adresse,
  }) {
    // Check if any value has changed from original
    bHasChanges =
        telGestion != _originalTelGestion ||
        telSecours != _originalTelSecours ||
        emailGestion != _originalEmailGestion ||
        emailRecup != _originalEmailRecup ||
        adresse != _originalAdresse;

    // Button is disabled if form is invalid OR no changes
    // Button is enabled only when form is valid AND has changes
    _bDisableStepNext = !isFormValid || !bHasChanges;
    notifyListeners();
  }

  // User data fields
  String? _numPiece;
  String? _selectedValueTypePiece;
  String? _ppNomfr;
  String? _pmRaisonSociale;
  String? _ppAdresse;
  String? _dateNaissance;
  String? _telgestion;
  String? _telsecours;
  String? _emailgestion;
  String? _emailrecup;

  // Getters for user data
  String? get numPiece => _numPiece;
  String? get selectedValueTypePiece => _selectedValueTypePiece;
  String? get ppNomfr => _ppNomfr;
  String? get pmRaisonSociale => _pmRaisonSociale;
  String? get ppAdresse => _ppAdresse;
  String? get dateNaissance => _dateNaissance;
  String? get telgestion => _telgestion;
  String? get telsecours => _telsecours;
  String? get emailgestion => _emailgestion;
  String? get emailrecup => _emailrecup;

  // Account type flags
  bool _bmorale = false;
  bool get bmorale => _bmorale;

  bool _bPreuveAdresse = false;
  bool get bPreuveAdresse => _bPreuveAdresse;

  // Read-only flags
  bool _breadonlyAdr = true;
  bool get breadonlyAdr => _breadonlyAdr;

  bool _breadonlytelGest = true;
  bool get breadonlytelGest => _breadonlytelGest;

  bool _breadonlytelSec = true;
  bool get breadonlytelSec => _breadonlytelSec;

  bool _breadonlyEmailGest = true;
  bool get breadonlyEmailGest => _breadonlyEmailGest;

  bool _breadonlyEmailSec = true;
  bool get breadonlyEmailSec => _breadonlyEmailSec;

  // Document handling
  List<String> _tituimages = [];
  List<String> get tituimages => _tituimages;

  Uint8List? _bytesSelfieUtilisateur;
  Uint8List? get bytesSelfieUtilisateur => _bytesSelfieUtilisateur;

  List<String> _docManquants = ['ADRESSE'];
  List<String> get docManquants => _docManquants;

  Map<String, bool> _enableDocButton = {};
  Map<String, bool> get enableDocButton => _enableDocButton;

  // Document pieces list
  List<DropdownMenuItem<String>> _piecesitems = [];
  List<DropdownMenuItem<String>> get piecesitems => _piecesitems;

  // RTL support
  bool _isRTL = false;
  bool get isRTL => _isRTL;

  // Current language and date format
  String? _currentLanguage;
  String? get currentLanguage => _currentLanguage;

  String? _currentDateFormat;
  String? get currentDateFormat => _currentDateFormat;

  // Initialization flag
  bool _init = false;
  bool get init => _init;

  // Error message
  String? _errorMessage;
  String? get errorMessage => _errorMessage;

  // Form key
  final GlobalKey<FormState> formKey = GlobalKey<FormState>();

  // Setters for form fields
  void setNumPiece(String? value) {
    _numPiece = value;
    notifyListeners();
  }

  void setSelectedValueTypePiece(String? value) {
    _selectedValueTypePiece = value;
    notifyListeners();
  }

  void setPpNomfr(String? value) {
    _ppNomfr = value;
    notifyListeners();
  }

  void setPmRaisonSociale(String? value) {
    _pmRaisonSociale = value;
    notifyListeners();
  }

  void setPpAdresse(String? value) {
    _ppAdresse = value;
    notifyListeners();
  }

  void setDateNaissance(String? value) {
    _dateNaissance = value;
    notifyListeners();
  }

  void setTelgestion(String? value) {
    _telgestion = value;
    notifyListeners();
  }

  void setTelsecours(String? value) {
    _telsecours = value;
    notifyListeners();
  }

  void setEmailgestion(String? value) {
    _emailgestion = value;
    notifyListeners();
  }

  void setEmailrecup(String? value) {
    _emailrecup = value;
    notifyListeners();
  }

  // Toggle read-only states
  void toggleAdrReadOnly() {
    _breadonlyAdr = !_breadonlyAdr;
    // Enable button when user starts editing
    if (!_breadonlyAdr) {
      _bDisableStepNext = false;
    }
    notifyListeners();
  }

  void resetAdrReadOnly() {
    if (!_breadonlyAdr) {
      _breadonlyAdr = true;
      notifyListeners();
    }
  }

  void toggleTelGestReadOnly() {
    _breadonlytelGest = !_breadonlytelGest;
    // Enable button when user starts editing
    if (!_breadonlytelGest) {
      _bDisableStepNext = false;
    }
    notifyListeners();
  }

  void resetTelGestReadOnly() {
    if (!_breadonlytelGest) {
      _breadonlytelGest = true;
      notifyListeners();
    }
  }

  void toggleTelSecReadOnly() {
    _breadonlytelSec = !_breadonlytelSec;
    // Enable button when user starts editing
    if (!_breadonlytelSec) {
      _bDisableStepNext = false;
    }
    notifyListeners();
  }

  void resetTelSecReadOnly() {
    if (!_breadonlytelSec) {
      _breadonlytelSec = true;
      notifyListeners();
    }
  }

  void toggleEmailGestReadOnly() {
    _breadonlyEmailGest = !_breadonlyEmailGest;
    // Enable button when user starts editing
    if (!_breadonlyEmailGest) {
      _bDisableStepNext = false;
    }
    notifyListeners();
  }

  void resetEmailGestReadOnly() {
    if (!_breadonlyEmailGest) {
      _breadonlyEmailGest = true;
      notifyListeners();
    }
  }

  void toggleEmailSecReadOnly() {
    _breadonlyEmailSec = !_breadonlyEmailSec;
    // Enable button when user starts editing
    if (!_breadonlyEmailSec) {
      _bDisableStepNext = false;
    }
    notifyListeners();
  }

  void resetEmailSecReadOnly() {
    if (!_breadonlyEmailSec) {
      _breadonlyEmailSec = true;
      notifyListeners();
    }
  }

  // Set loading state
  void setLoading(bool loading) {
    _isLoading = loading;
    notifyListeners();
  }

  void setInProcess(bool inProcess) {
    _inProcess = inProcess;
    notifyListeners();
  }

  // Set disable step next
  void setDisableStepNext(bool disable) {
    _bDisableStepNext = disable;
    notifyListeners();
  }

  // Enable button when user starts editing
  void enableButton() {
    _bDisableStepNext = false;
    notifyListeners();
  }

  // Update selfie image
  void updateSelfieImage(Uint8List? bytes) {
    _bytesSelfieUtilisateur = bytes;
    notifyListeners();
  }

  /// Save profile image locally
  /// This allows the dashboard to display the updated profile image
  Future<void> saveProfileImageLocally() async {
    if (_bytesSelfieUtilisateur == null || _bytesSelfieUtilisateur!.isEmpty) {
      return;
    }

    try {
      // Get the CIN from the user's account
      String? cin;
      if (_authProvider != null) {
        final account = _authProvider!.userAccount;
        if (account != null) {
          // Try to get CIN from different sources based on account type
          final personnePTitu = account['personnePTitu'];
          if (personnePTitu != null) {
            cin = personnePTitu['ppNoPieceIdentite'];
          }
          if (cin == null || cin.isEmpty) {
            final personnePMand = account['personnePMand'];
            if (personnePMand != null) {
              cin = personnePMand['ppNoPieceIdentite'];
            }
          }
        }
      }

      if (cin == null || cin.isEmpty) {
        return;
      }

      // Save to local file
      final directory = await getApplicationDocumentsDirectory();
      final avatarPath = '${directory.path}/avatar_$cin.png';
      final avatarFile = File(avatarPath);
      await avatarFile.writeAsBytes(_bytesSelfieUtilisateur!);

      debugPrint('Profile image saved locally: $avatarPath');
    } catch (e) {
      debugPrint('Error saving profile image locally: $e');
    }
  }

  // Add image to list
  void addImage(String imagePath, int index) {
    if (index < _tituimages.length) {
      _tituimages[index] = imagePath;
    } else {
      while (_tituimages.length < index) {
        _tituimages.add('');
      }
      _tituimages.add(imagePath);
    }
    notifyListeners();
  }

  // Set init flag
  void setInit(bool value) {
    _init = value;
    notifyListeners();
  }

  // Clear error
  void clearError() {
    _errorMessage = null;
    notifyListeners();
  }

  // Set error message
  void setError(String? error) {
    _errorMessage = error;
    notifyListeners();
  }

  /// Initialize provider with context
  void initialize(BuildContext context, {bool? isRTL}) {
    _authProvider = Provider.of<AuthProvider>(context, listen: false);

    // Detect RTL from AppLocalization if not explicitly provided
    if (isRTL != null) {
      _isRTL = isRTL;
    } else {
      try {
        _isRTL = AppLocalization.of().locale.languageCode == 'ar';
      } catch (e) {
        _isRTL = false;
      }
    }

    // Get current language and date format
    try {
      _currentLanguage = AppLocalization.of().locale.languageCode;
    } catch (e) {
      _currentLanguage = 'fr';
    }

    _loadUserData();
  }

  /// Load user data from AuthProvider
  void _loadUserData() {
    if (_authProvider == null) return;

    final account = _authProvider!.userAccount;
    if (account == null) {
      _init = true;
      notifyListeners();
      return;
    }

    // Load piece identity info - try different paths based on account type
    // The structure is: personne['pieceIdentite']['pieceIdentiteCode'] and ['ppNoPieceIdentite']
    // First check mandataire
    final personnePMand = account['personnePMand'];
    if (personnePMand != null) {
      final pieceIdentite = personnePMand['pieceIdentite'];
      if (pieceIdentite != null) {
        _selectedValueTypePiece = pieceIdentite['pieceIdentiteCode'] ?? '';
      }
      _numPiece = personnePMand['ppNoPieceIdentite'] ?? '';
    }

    // If not in mandataire, try titulaire
    if (_numPiece == null || _numPiece!.isEmpty) {
      final personnePTitu = account['personnePTitu'];
      if (personnePTitu != null) {
        final pieceIdentite = personnePTitu['pieceIdentite'];
        if (pieceIdentite != null) {
          _selectedValueTypePiece = pieceIdentite['pieceIdentiteCode'] ?? '';
        }
        _numPiece = personnePTitu['ppNoPieceIdentite'] ?? '';
      }
    }

    // Check if morale (personne morale)
    if (account['personneMTitu'] != null) {
      _bmorale = true;
      _pmRaisonSociale = account['personneMTitu']['pmRaisonSociale'] ?? '';
    } else {
      _bmorale = false;
      _ppNomfr =
          '${account['personnePTitu']?['ppNom'] ?? ''} ${account['personnePTitu']?['ppPrenom'] ?? ''}';

      // Load address from personnePTitu for physical person
      if (_ppAdresse == null || _ppAdresse!.isEmpty) {
        _ppAdresse = account['personnePTitu']?['ppAdresse'] ?? '';
      }
    }

    // Load address from personnePMand if not set yet (for mandataire)
    if (_ppAdresse == null || _ppAdresse!.isEmpty) {
      _ppAdresse = account['personnePMand']?['ppAdresse'] ?? '';
    }

    // Load wallet data
    final wallet = account['wallet'];
    if (wallet != null) {
      _telgestion = wallet['walletNoTelGestion'] ?? '';
      _telsecours = wallet['walletGesNoTelSecours'] ?? '';
      _emailgestion = wallet['walletEmailGestion'] ?? '';
      _emailrecup = wallet['walletEmailSecours'] ?? '';
    }

    // Check account level
    final niveauCompte = account['niveauCompte'];
    if (niveauCompte != null) {
      String niveauCode = niveauCompte['niveauCompteCode'] ?? '';
      if (niveauCode.length > 1) {
        int? intNiveauCompte = int.tryParse(niveauCode[1]);
        _bPreuveAdresse = (intNiveauCompte ?? 1) > 1;
      }
    }

    // Initialize document button states
    for (var e in _docManquants) {
      _enableDocButton[e] = true;
    }

    _init = true;

    setOriginalValues(
      telGestion: _telgestion,
      telSecours: _telsecours,
      emailGestion: _emailgestion,
      emailRecup: _emailrecup,
      adresse: _ppAdresse,
    );

    _bDisableStepNext = true;
    bHasChanges = false;
    notifyListeners();
  }

  /// Get user account data (alias for compatibility)
  dynamic get compteEx => _authProvider?.userAccount;

  /// Get current phone number
  String get phoneNo => _authProvider?.currentPhoneNumber ?? '';

  /// Get wallet email gestion
  String get walletEmailGestion {
    final account = _authProvider?.userAccount;
    return account?['wallet']?['walletEmailGestion'] ?? '';
  }

  /// Check if align right (RTL)
  bool get alignRight => _isRTL;

  /// Load identity document types from API
  Future<void> chargerListePiece(bool isPhysique) async {
    if (_authProvider == null) return;

    try {
      final baseUrl = _authProvider!.httpClientWrapper.getBackendUrl();
      final response = await _authProvider!.httpClientWrapper.getUrl(
        '$baseUrl/pieceIdentite/',
      );

      if (response.statusCode == 200 && response.contentLength! > 0) {
        final List<dynamic> data = jsonDecode(utf8.decode(response.bodyBytes));
        _piecesitems = data.map((item) {
          return DropdownMenuItem<String>(
            value: item['pieceIdentiteCode'] as String,
            child: Text(item['pieceIdentiteCode'] as String),
          );
        }).toList();
        notifyListeners();
      }
    } catch (e) {
      setError('Failed to load document types: $e');
      // Fallback to default items on error
      _piecesitems = [
        const DropdownMenuItem(value: 'CIN', child: Text('CIN')),
        const DropdownMenuItem(value: 'Passeport', child: Text('Passeport')),
        const DropdownMenuItem(
          value: 'Permis',
          child: Text('Permis de conduire'),
        ),
      ];
      notifyListeners();
    }
  }

  /// Update personal information via API
  Future<Map<String, dynamic>?> updateInfosPersoV2({
    required String oldTelGestion,
    required String telGestion,
    required String telSecours,
    required String emailGestion,
    required String emailrecup,
    required String tituAdresse,
  }) async {
    if (_authProvider == null) return null;

    setLoading(true);
    clearError();

    try {
      final baseUrl =
          'http://${backendServer}${BackendServerConstants.developmentPort}'; //_authProvider!.httpClientWrapper.getBackendUrl();
      final response = await _authProvider!.httpClientWrapper.postUrl(
        '$baseUrl/compte/persoInfos',
        body: {
          'oldTelGestion': oldTelGestion,
          'telGestion': telGestion,
          'telSecours': telSecours,
          'emailGestion': emailGestion,
          'emailrecup': emailrecup,
          'tituAdresse': tituAdresse,
        },
      );

      if (response.statusCode <= 206 && response.contentLength! > 0) {
        final result = jsonDecode(utf8.decode(response.bodyBytes));

        // Update local data from response
        _telgestion = result['telGestion'] ?? telGestion;
        _telsecours = result['telSecours'] ?? telSecours;
        _emailgestion = result['emailGestion'] ?? emailGestion;
        _emailrecup = result['emailrecup'] ?? emailrecup;
        _ppAdresse = result['tituAdresse'] ?? tituAdresse;

        // Update AuthProvider userAccount wallet data
        final account = _authProvider!.userAccount;
        if (account != null && account['wallet'] != null) {
          account['wallet']['walletNoTelGestion'] = _telgestion;
          account['wallet']['walletGesNoTelSecours'] = _telsecours;
          account['wallet']['walletEmailGestion'] = _emailgestion;
          account['wallet']['walletEmailSecours'] = _emailrecup;
        }

        setLoading(false);
        notifyListeners();
        return result;
      } else {
        setLoading(false);
        setError('Failed to update information');
        notifyListeners();
        return null;
      }
    } catch (e) {
      setLoading(false);
      setError('Failed to update information: $e');
      notifyListeners();
      return null;
    }
  }

  /// Fetch document by piece identity
  Future<DocInY?> fetchDocInYByNoPieceIdentite(
    String numPiece,
    String codePiece,
    String typePersonne,
    String codeDocinX,
  ) async {
    if (_authProvider == null) return null;

    try {
      return await _authProvider!.fetchDocInYByNoPieceIdentite(
        numPiece,
        codePiece,
        typePersonne,
        codeDocinX,
      );
    } catch (e) {
      setError('Failed to fetch document: $e');
      return null;
    }
  }

  /// Validate email format
  bool validEmailFormat(String value) {
    return RegExp(
      r"^[a-zA-Z0-9.!#$%&'*+/=?^_`{|}~-]+@[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,253}[a-zA-Z0-9])?(?:\.[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,253}[a-zA-Z0-9])?)*$",
    ).hasMatch(value);
  }

  /// Validate phone number
  bool validatePhoneNumber(String value) {
    if (value.isEmpty) return false;
    if (value.length != 8) return false;
    if (value == '00000000') return false;
    return true;
  }

  @override
  void dispose() {
    _authProvider = null;
    super.dispose();
  }
}
