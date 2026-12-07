import 'dart:async';
import 'dart:convert';
import 'dart:typed_data';
import 'package:flutter/material.dart';
import 'package:millime/core/build_info.dart';
import 'package:millime/core/repository/auth_repository.dart';
import 'package:millime/core/services/token_service.dart';
import 'package:millime/core/utils/http_client_wrapper.dart';
import 'package:millime/core/utils/navigator_service.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';
import 'package:millime/models/devise.dart';
import 'package:millime/models/docInY.dart';
import 'package:millime/models/transaction.dart';
import 'package:millime/models/virem.dart';
import 'package:millime/models/viremPerm.dart';
import 'package:millime/routes/app_routes.dart';
import 'package:millime/features/transactions/paiement/constants.dart';

/// Authentication Provider for state management using Provider pattern
class AuthProvider extends ChangeNotifier {
  final AuthRepository _authRepository = AuthRepository.instance;
  final TokenService _tokenService = TokenService();

  late HttpClientWrapper httpClientWrapper;

  // Authentication state
  bool _isAuthenticated = false;
  bool _isLoading = false;
  bool _isRefreshingToken = false; // Token refresh loading state
  String? _errorMessage;
  String? _currentPhoneNumber;
  String? _currentPassword;
  String? _currentPin;
  dynamic _userAccount;
  String? _authMethod; // 'password' or 'pin'

  // Token management
  Timer? _tokenRefreshTimer;
  static const int _tokenCheckIntervalMinutes = 5;

  // Avatar change tracking - static flag for cross-provider communication
  static bool avatarChanged = false;

  // Devise/Currency state
  Devise? _currentDevise;
  List<Devise>? _availableDevises;

  // Payment-enabled currencies table (keyed by language code)
  final Map<String, Devise> _paymentDevisesByLanguage =
      {}; // languageCode -> Devise variant

  // Getters
  bool get isAuthenticated => _isAuthenticated;
  bool get isLoading => _isLoading;
  bool get isRefreshingToken => _isRefreshingToken;
  String? get errorMessage => _errorMessage;
  String? get currentPhoneNumber => _currentPhoneNumber;
  String? get currentPassword => _currentPassword;
  String? get currentPin => _currentPin;
  dynamic get userAccount => _userAccount;
  String? get authMethod => _authMethod;
  AuthRepository get authRepository => _authRepository;

  // Devise getters
  Devise? get currentDevise => _currentDevise;
  List<Devise>? get availableDevises => _availableDevises;

  /// Build payment-enabled currencies table from available devises
  /// TWO-STEP PROCESS:
  /// Step 1: Find the FIRST devise with deviseBoolPai == true. If not found, halt with error.
  /// Step 2: Filter all devises with the same deviseCodeAlpha as the first found devise.
  /// This ensures only ONE currency group is payment-enabled (based on the first payment-enabled currency found).
  void _buildPaymentEnabledDevisesTable() {
    // _paymentEnabledDevisesByCode = {};

    if (_availableDevises == null) return;

    // STEP 1: Find the FIRST devise with deviseBoolPai == true
    Devise? firstPaymentEnabledDevise;
    for (final devise in _availableDevises!) {
      if (devise.deviseBoolPai == true) {
        firstPaymentEnabledDevise = devise;
        debugPrint(
          'AuthProvider: First payment-enabled devise found: ${devise.deviseCodeAlpha} (${devise.deviseLangue})',
        );
        break; // Stop at first occurrence
      }
    }

    // If no payment-enabled currency found, halt
    if (firstPaymentEnabledDevise == null) {
      debugPrint(
        'AuthProvider ERROR: No payment-enabled currency found (deviseBoolPai == true)',
      );
      _errorMessage = 'Aucune devise de paiement disponible';
      return;
    }

    // STEP 2: Filter all devises with the same deviseCodeAlpha as the first found devise
    final targetCode = firstPaymentEnabledDevise.deviseCodeNum;
    if (targetCode == null || targetCode.isEmpty) {
      debugPrint(
        'AuthProvider ERROR: First payment-enabled devise has no code',
      );
      _errorMessage = 'Devise de paiement invalide';
      return;
    }

    for (final devise in _availableDevises!) {
      // Only include currencies with matching deviseCodeAlpha
      if (devise.deviseCodeNum == targetCode) {
        // Add to grouped list (all language variants of the same currency)

        _paymentDevisesByLanguage.putIfAbsent(
          devise.deviseLangue ?? '',
          () => devise,
        );

        // // Set primary (first found or French if available)
        // if (!_paymentEnabledDevisesByCode.containsKey(targetCode)) {
        //   _paymentEnabledDevisesByCode[targetCode] = devise;
        // } else if (devise.deviseLangue == 'fr') {
        //   // Prefer French version as primary
        //   _paymentEnabledDevisesByCode[targetCode] = devise;
        // }
      }
    }
  }

  /// Update devise when language changes
  /// Finds the currency variant matching the new language
  /// Sets error message if no suitable currency found (NO FALLBACK)
  void updateDeviseForLanguage(String languageCode) {
    if (_currentDevise == null) {
      _errorMessage = 'Aucune devise sélectionnée';
      debugPrint('AuthProvider ERROR: No current devise selected');
      return;
    }

    // ERROR if language not in payment-enabled table
    if (!_paymentDevisesByLanguage.containsKey(languageCode)) {
      _errorMessage = 'La devise n\'est pas activée pour les paiements';
      debugPrint(
        'AuthProvider ERROR: Currency is not payment-enabled for language: $languageCode',
      );
      return;
    }

    // Find language-matching variant - REQUIRED, NO FALLBACK
    final languageMatch = _paymentDevisesByLanguage[languageCode]!;

    // Update
    _currentDevise = languageMatch;

    // Update userAccount
    if (_userAccount != null) {
      _userAccount['deviseCodeAlpha'] = languageMatch.deviseCodeAlpha;
      _userAccount['deviseNbrDec'] = languageMatch.deviseNbrDec;
    }

    debugPrint(
      'AuthProvider: Devise updated on language change to: ${languageMatch.deviseCodeAlpha} (${languageMatch.deviseLangue})',
    );
    notifyListeners();
  }

  /// Initialize authentication provider
  Future<void> initialize(String backendServer) async {
    _authRepository.initialize(backendServer);
    httpClientWrapper = HttpClientWrapper();
    await _tokenService.init();
    _checkAuthStatus();
    _initializeTokenRefresh();
  }

  /// Initialize automatic token refresh
  void _initializeTokenRefresh() {
    _startTokenRefreshTimer();
  }

  /// Start periodic token refresh timer
  void _startTokenRefreshTimer() {
    _stopTokenRefreshTimer();

    if (_isAuthenticated) {
      _tokenRefreshTimer = Timer.periodic(
        Duration(minutes: _tokenCheckIntervalMinutes),
        (timer) {
          _checkAndRefreshToken();
        },
      );
    }
  }

  /// Public method to start token refresh timer
  void startTokenRefreshTimer() {
    _startTokenRefreshTimer();
  }

  dynamic compte;

  /// Public getter for compte
  dynamic get compteValue => compte;
  Future<dynamic> getCompteByTelGestionPlus(String tel) async {
    //dynamic compte;
    try {
      final response = await httpClientWrapper.getUrl(
        'http://$backendServer${BackendServerConstants.developmentPort}/compte/telgestplus/$tel/',
      );

      if (response.statusCode <= 206 && response.contentLength! > 0) {
        compte = jsonDecode(response.body);
        clearError();

        return compte;
      } else if (response.statusCode == 422) {
        return Future.error(response);
      }

      return null;
    } catch (e) {
      return null;
    }
  }

  Future<DocInY?> fetchDocInYByNoPieceIdentite(
    String numPiece,
    String codePiece,
    String typePersonne,
    String codeDocinX,
  ) async {
    final response = await httpClientWrapper.getUrl(
      'http://${backendServer}${BackendServerConstants.developmentPort}/docInY/byNoPieceIdentite/$numPiece/$codePiece/$typePersonne/$codeDocinX',
    );
    DocInY? dociny;

    if (response.statusCode == 200 && response.contentLength! > 0) {
      dociny = DocInY.fromJson(jsonDecode(response.body));
    } else {
      dociny = null;
    }

    return dociny;
  }

  /// Evaluate transfer transaction to get commissions and validation
  Future<dynamic> evaluerTransfererFond(Transaction transaction) async {
    try {
      final response = await httpClientWrapper.postUrl(
        'http://$backendServer${BackendServerConstants.developmentPort}/transfererFond/evaluate',
        headers: {'Content-Type': 'application/json; charset=UTF-8'},
        body: <String, dynamic>{
          'telDonneur': transaction.telDonneur?.toString() ?? '',
          'telBeneficiaire': transaction.telBeneficiaire?.toString() ?? '',
          'institutionBenificiaire':
              transaction.institutionBenificiaire?.toString() ?? '',
          'institutionEmetteur':
              transaction.institutionEmetteur?.toString() ?? '',
          'codeOperation': transaction.codeOperation?.toString() ?? 'VIREM',
          'montant': transaction.montant?.toString() ?? '0',
          'tva': transaction.tva?.toString() ?? '0',
          'commHT': transaction.commHT?.toString() ?? '0',
          'transInfoLibre': transaction.transInfoLibre?.toString() ?? '',
          'canal': transaction.canal?.toString() ?? '00',
        },
        useFormUrlEncoded: false,
      );

      if (response.statusCode <= 206 && response.contentLength! > 0) {
        return Transaction.fromJson(jsonDecode(response.body));
      } else {
        return response.bodyBytes;
      }
    } catch (e) {
      return null;
    }
  }

  /// Pay merchant (paiement commercant) - process QR code payment
  Future<dynamic> payerCommercant(Transaction tr) async {
    try {
      final response = await httpClientWrapper.postUrl(
        'http://$backendServer/transfererFond/process',
        headers: {'Content-Type': 'application/json; charset=UTF-8'},
        body: <String, dynamic>{
          'telDonneur': tr.telDonneur?.toString() ?? '',
          'telBeneficiaire': tr.telBeneficiaire?.toString() ?? '',
          'institutionBenificiaire': tr.institutionBenificiaire.toString(),
          'institutionEmetteur': tr.institutionEmetteur.toString(),
          'montant': tr.montant.toString(),
          'tva': tr.tva.toString(),
          'commHT': tr.commHT.toString(),
          'codeOperation': tr.codeOperation.toString(),
          'transInfoLibre': tr.transInfoLibre.toString(),
          'canal': tr.canal.toString(),
          'qrCode': tr.qrCode.toString(),
        },
        useFormUrlEncoded: false,
      );

      if (response.statusCode <= 206 && response.contentLength! > 0) {
        return Transaction.fromJson(jsonDecode(response.body));
      } else {
        return response.bodyBytes;
      }
    } catch (e) {
      return null;
    }
  }

  /// Create a virement (ordinary or scheduled)
  Future<dynamic> createVirem(Virem virem, String doRib) async {
    try {
      final url =
          'http://$backendServer${BackendServerConstants.developmentPort}/virem/create';

      Map<String, dynamic> mapVirem = virem.toJson();
      mapVirem.addAll({'viremDoRib': doRib, 'viremCanal': CODE_CANAL_MOBIL});

      final response = await httpClientWrapper.postUrl(
        url,
        headers: {'Content-Type': 'application/json'},
        body: mapVirem,
        useFormUrlEncoded: false,
      );

      if (response.statusCode == 201 || response.statusCode == 200) {
        final jsonResponse = jsonDecode(response.body);
        return Virem.fromJson(jsonResponse);
      } else {
        return null;
      }
    } catch (e) {
      return null;
    }
  }

  /// Fetch recent transactions for the user
  Future<List<Transaction>?> getRecentTransactions(String phone) async {
    try {
      if (phone.isEmpty) {
        return null;
      }

      final response = await httpClientWrapper.getUrl(
        'http://$backendServer${BackendServerConstants.developmentPort}/transaction/transOtpAndReclams?don=$phone&ben=$phone',
      );

      if (response.statusCode <= 206 && response.contentLength! > 0) {
        final transactions = jsonDecode(utf8.decode(response.bodyBytes));
        List<Transaction> transList = (transactions as List)
            .map((t) => Transaction.fromJson(t))
            .toList();

        return transList;
      }
      return null;
    } catch (e) {
      debugPrint('Error fetching transactions: $e');
      return null;
    }
  }

  /// Create a permanent virement
  Future<dynamic> createViremPerm(ViremPerm viremPerm, String doRib) async {
    try {
      final url =
          'http://$backendServer${BackendServerConstants.developmentPort}/virem/perm/create';

      Map<String, dynamic> mapVirem = viremPerm.toJson();
      mapVirem.addAll({
        'viremPermDoRib': doRib,
        'viremPermCanal': CODE_CANAL_MOBIL,
      });

      final response = await httpClientWrapper.postUrl(
        url,
        headers: {'Content-Type': 'application/json'},
        body: mapVirem,
        useFormUrlEncoded: false,
      );

      if (response.statusCode == 201 || response.statusCode == 200) {
        final jsonResponse = jsonDecode(response.body);
        return Virem.fromJson(jsonResponse);
      } else {
        return null;
      }
    } catch (e) {
      return null;
    }
  }

  /// Check and refresh token if needed
  Future<void> _checkAndRefreshToken() async {
    if (!_isAuthenticated || _isRefreshingToken) {
      return;
    }

    try {
      final shouldRefresh = await _authRepository.shouldRefreshToken();
      if (shouldRefresh) {
        debugPrint('Token needs refresh - attempting refresh...');
        await _performTokenRefresh();
      }
    } catch (e) {
      debugPrint('Token refresh check error: $e');
    }
  }

  /// Perform token refresh with error handling
  Future<bool> _performTokenRefresh() async {
    if (_isRefreshingToken) {
      return false; // Already refreshing
    }

    try {
      _isRefreshingToken = true;
      notifyListeners();

      final success = await _authRepository.refreshAccessToken();

      if (success) {
        debugPrint('Token refreshed successfully in AuthProvider');
        _errorMessage = null;
      } else {
        debugPrint('Token refresh failed - logging out user');
        _errorMessage = 'Session expirée, veuillez vous reconnecter';

        // Logout user after a delay to show error message
        Future.delayed(Duration(seconds: 2), () {
          logout();
        });
      }

      return success;
    } catch (e) {
      debugPrint('Token refresh error in AuthProvider: $e');
      _errorMessage = 'Erreur de rafraîchissement de session';
      return false;
    } finally {
      _isRefreshingToken = false;
      notifyListeners();
    }
  }

  /// Stop token refresh timer
  void _stopTokenRefreshTimer() {
    _tokenRefreshTimer?.cancel();
    _tokenRefreshTimer = null;
  }

  /// Check current authentication status
  void _checkAuthStatus() {
    _isAuthenticated = _authRepository.isAuthenticated;
    notifyListeners();
  }

  /// Set error message
  void _setError(String? error) {
    _errorMessage = error;
    notifyListeners();
  }

  /// Set loading state
  void _setLoading(bool loading) {
    _isLoading = loading;
    notifyListeners();
  }

  /// Public method to set authenticated state
  void setAuthenticated(bool authenticated) {
    _isAuthenticated = authenticated;
    notifyListeners();
  }

  /// Public method to set current phone number
  void setCurrentPhoneNumber(String? phoneNumber) {
    _currentPhoneNumber = phoneNumber;
    notifyListeners();
  }

  /// Public method to set current password
  void setCurrentPassword(String? password) {
    _currentPassword = password;
    notifyListeners();
  }

  /// Public method to set current PIN
  void setCurrentPin(String? pin) {
    _currentPin = pin;
    notifyListeners();
  }

  /// Public method to set user account
  void setUserAccount(dynamic account) {
    _userAccount = account;
    notifyListeners();
  }

  /// Public method to set auth method
  void setAuthMethod(String? method) {
    _authMethod = method;
    notifyListeners();
  }

  /// Clear error message
  void clearError() {
    _errorMessage = null;
    notifyListeners();
  }

  /// Login with phone number and password
  Future<int> loginWithPassword(
    BuildContext context,
    String phoneNumber,
    String password, {
    String? authMethod,
    String? pin,
  }) async {
    try {
      _setLoading(true);
      clearError();

      // Validate input
      if (phoneNumber.isEmpty || password.isEmpty) {
        _setError('Veuillez remplir tous les champs');
        return 0;
      }

      if (phoneNumber.length < 8) {
        _setError('Numéro de téléphone invalide');
        return 0;
      }

      // Perform login
      final result = await _authRepository.login(
        context,
        phoneNumber,
        password,
      );

      if (result != null) {
        _isAuthenticated = true;
        _currentPhoneNumber = phoneNumber;
        _currentPassword = password;

        if (authMethod != null) {
          _currentPin = pin;
          _authMethod = authMethod;
        }

        // IMPORTANT: initialize tokens first
        if (result['access_token'] != null && result['refresh_token'] != null) {
          await _tokenService.initialize(
            result['access_token'],
            result['refresh_token'],
            result['expires_in'] ?? 3600,
          );
        }

        // Now the authenticated client can actually call protected endpoints
        _userAccount = await _authRepository.getAccountByPhoneNumber(
          phoneNumber,
        );
        notifyListeners();

        debugPrint('[AuthProvider] userAccount after login = $_userAccount');

        // Fetch and initialize currency after login
        await getDevises();
        if (_availableDevises != null) {
          final languageCode = AppLocalization.of().locale.languageCode;
          selectPaymentDevise(languageCode);
        }

        _startTokenRefreshTimer();
        _setLoading(false);
        notifyListeners();
        return 1;
      } else {
        _setError('Échec de la connexion');
        return 0;
      }
    } catch (e) {
      _setLoading(false);
      if (e is AuthException) {
        if (e.code == 'NEED_EMAIL_VERIFICATION') {
          // First login detected - store phone number and redirect to password update screen
          _currentPhoneNumber = phoneNumber;
          _setError('Première connexion - mise à jour du mot de passe requise');
          // Navigate to password update screen after a brief delay, passing phone number
          Future.delayed(Duration(milliseconds: 500), () {
            NavigatorService.pushNamed(
              AppRoutes.passwordUpdateScreen,
              arguments: {'phoneNumber': phoneNumber},
            );
          });
          return 3; // Special code for first login requiring password update
        }
        _setError(e.message);
      } else {
        _setError('Erreur de connexion');
      }
      return 0;
    }
  }

  /// Login with phone number and PIN
  Future<bool> loginWithPin(
    BuildContext context,
    String phoneNumber,
    String pin,
  ) async {
    try {
      _setLoading(true);
      clearError();

      // Validate input
      if (phoneNumber.isEmpty || pin.isEmpty) {
        _setError('Veuillez remplir tous les champs');
        return false;
      }

      if (phoneNumber.length < 8) {
        _setError('Numéro de téléphone invalide');
        return false;
      }

      if (pin.length != 6) {
        _setError('Le code PIN doit contenir 6 chiffres');
        return false;
      }

      // Perform login with PIN
      final result = await _authRepository.loginWithPin(
        context,
        phoneNumber,
        pin,
      );

      if (result != null) {
        _isAuthenticated = true;
        _currentPhoneNumber = phoneNumber;
        _currentPin = pin;
        _authMethod = 'pin';

        // IMPORTANT: initialize tokens first
        if (result['access_token'] != null && result['refresh_token'] != null) {
          await _tokenService.initialize(
            result['access_token'],
            result['refresh_token'],
            result['expires_in'] ?? 3600,
          );
        }

        // Now the authenticated client can actually call protected endpoints
        _userAccount = await _authRepository.getAccountByPhoneNumber(
          phoneNumber,
        );
        notifyListeners();

        debugPrint(
          '[AuthProvider] userAccount after pin login = $_userAccount',
        );

        // Fetch and initialize currency after login
        await getDevises();
        if (_availableDevises != null) {
          final languageCode = AppLocalization.of().locale.languageCode;
          selectPaymentDevise(languageCode);
        }

        _startTokenRefreshTimer();
        _setLoading(false);
        notifyListeners();
        return true;
      } else {
        _setError('Échec de la connexion avec PIN');
        return false;
      }
    } catch (e) {
      _setLoading(false);
      if (e is AuthException) {
        if (e.code == 'FIRST_LOGIN') {
          // First login detected - store phone number and redirect to password update screen
          _currentPhoneNumber = phoneNumber;
          _setError('Première connexion - mise à jour du mot de passe requise');
          // Navigate to password update screen after a brief delay, passing phone number
          Future.delayed(Duration(milliseconds: 500), () {
            NavigatorService.pushNamed(
              AppRoutes.passwordUpdateScreen,
              arguments: {'phoneNumber': phoneNumber},
            );
          });
          return false;
        }
        _setError(e.message);
      } else {
        _setError('Erreur de connexion avec PIN');
      }
      return false;
    }
  }

  /// Logout user
  void logout() {
    _authRepository.logout();
    _tokenService.clear();

    _isAuthenticated = false;
    _currentPhoneNumber = null;
    _currentPassword = null;
    _currentPin = null;
    _userAccount = null;
    _authMethod = null;
    _errorMessage = null;
    _isRefreshingToken = false;

    _currentDevise = null;
    _availableDevises = null;
    _paymentDevisesByLanguage.clear();

    _stopTokenRefreshTimer();

    notifyListeners();
    NavigatorService.pushNamedAndRemoveUntil(AppRoutes.loginScreen);
  }

  /// Update password
  Future<bool> updatePassword(
    String oldPassword,
    String newPassword,
    String confirmPassword, {
    bool isFirstLogin = false,
    String? phoneNumber,
  }) async {
    try {
      _setLoading(true);
      clearError();

      // Validate input
      if (newPassword.isEmpty || confirmPassword.isEmpty) {
        _setError('Veuillez remplir tous les champs');
        _setLoading(false);
        return false;
      }

      if (newPassword != confirmPassword) {
        _setError('Les mots de passe ne correspondent pas');
        _setLoading(false);
        return false;
      }

      if (newPassword.length < 6) {
        _setError('Le mot de passe doit contenir au moins 6 caractères');
        _setLoading(false);
        return false;
      }

      // Use provided phone number for first login, otherwise use stored one
      final String phoneToUse = isFirstLogin
          ? (phoneNumber ?? _currentPhoneNumber ?? '')
          : (_currentPhoneNumber ?? '');

      if (phoneToUse.isEmpty) {
        _setError('Numéro de téléphone non disponible');
        _setLoading(false);
        return false;
      }

      // Update password
      final success = await _authRepository.updatePassword(
        phoneToUse,
        oldPassword,
        newPassword,
      );

      if (success) {
        _currentPassword = newPassword;
        _isAuthenticated = true;
        _setLoading(false);
        notifyListeners();
        return true;
      } else {
        _setError('Échec de la mise à jour du mot de passe');
        _setLoading(false);
        return false;
      }
    } catch (e) {
      _setLoading(false);
      if (e is AuthException) {
        _setError(e.message);
      } else {
        _setError('Erreur lors de la mise à jour du mot de passe');
      }
      return false;
    }
  }

  /// Update password and PIN
  Future<bool> updatePasswordAndPin(
    String oldPassword,
    String newPassword,
    String confirmPassword,
    String pin,
  ) async {
    try {
      _setLoading(true);
      clearError();

      // Validate input
      if (oldPassword.isEmpty ||
          newPassword.isEmpty ||
          confirmPassword.isEmpty ||
          pin.isEmpty) {
        _setError('Veuillez remplir tous les champs');
        return false;
      }

      if (newPassword != confirmPassword) {
        _setError('Les mots de passe ne correspondent pas');
        return false;
      }

      if (newPassword.length < 6) {
        _setError('Le mot de passe doit contenir au moins 6 caractères');
        return false;
      }

      if (pin.length != 6) {
        _setError('Le code PIN doit contenir 6 chiffres');
        return false;
      }

      // Update password and PIN
      final success = await _authRepository.updatePasswordAndPin(
        _currentPhoneNumber!,
        oldPassword,
        newPassword,
        pin,
      );

      if (success) {
        _currentPassword = newPassword;
        _currentPin = pin;
        _setLoading(false);
        notifyListeners();
        return true;
      } else {
        _setError('Échec de la mise à jour');
        return false;
      }
    } catch (e) {
      _setLoading(false);
      if (e is AuthException) {
        _setError(e.message);
      } else {
        _setError('Erreur lors de la mise à jour');
      }
      return false;
    }
  }

  /// Send OTP for password reset
  Future<bool> sendOtpForPasswordReset(String phoneNumber) async {
    try {
      _setLoading(true);
      clearError();

      if (phoneNumber.isEmpty || phoneNumber.length < 8) {
        _setError('Numéro de téléphone invalide');
        return false;
      }

      final success = await _authRepository.sendOtpForPasswordReset(
        phoneNumber,
      );

      _setLoading(false);

      if (!success) {
        _setError('Échec de l\'envoi du code OTP');
      }

      return success;
    } catch (e) {
      _setLoading(false);
      _setError('Erreur lors de l\'envoi du code OTP');
      return false;
    }
  }

  /// Verify OTP and reset password
  Future<bool> verifyOtpAndResetPassword(
    String phoneNumber,
    String otp,
    String newPassword,
    String confirmPassword,
  ) async {
    try {
      _setLoading(true);
      clearError();

      // Validate input
      if (phoneNumber.isEmpty ||
          otp.isEmpty ||
          newPassword.isEmpty ||
          confirmPassword.isEmpty) {
        _setError('Veuillez remplir tous les champs');
        return false;
      }

      if (newPassword != confirmPassword) {
        _setError('Les mots de passe ne correspondent pas');
        return false;
      }

      if (newPassword.length < 6) {
        _setError('Le mot de passe doit contenir au moins 6 caractères');
        return false;
      }

      final success = await _authRepository.verifyOtpAndResetPassword(
        phoneNumber,
        otp,
        newPassword,
      );

      _setLoading(false);

      if (success) {
        // Navigate to login screen after successful password reset
        NavigatorService.pushNamed(AppRoutes.loginScreen);
        return true;
      } else {
        _setError('Code OTP incorrect ou expiré');
        return false;
      }
    } catch (e) {
      _setLoading(false);
      _setError('Erreur lors de la réinitialisation du mot de passe');
      return false;
    }
  }

  /// Check if user has PIN authentication available
  bool get hasPinAuth {
    return _userAccount != null && _userAccount["pin"] != null;
  }

  /// Get authentication methods available for user
  List<String> get availableAuthMethods {
    List<String> methods = [];

    if (hasPinAuth) {
      methods.add('pin');
    }

    // Password is always available if user is authenticated
    if (_isAuthenticated) {
      methods.add('password');
    }

    return methods;
  }

  /// Get devise code alpha from user account
  String get deviseCodeAlpha {
    // First try from currentDevise (selected payment currency)
    if (_currentDevise?.deviseCodeAlpha != null) {
      debugPrint(
        'AuthProvider: Using devise from currentDevise: ${_currentDevise!.deviseCodeAlpha}',
      );
      return _currentDevise!.deviseCodeAlpha!;
    }
    // Fallback to userAccount
    final devise = _userAccount?['deviseCodeAlpha'] ?? 'TND';
    debugPrint('AuthProvider: Using devise from userAccount: $devise');
    return devise;
  }

  /// Get devise decimal places from user account
  int get deviseNbrDec {
    // First try from currentDevise (selected payment currency)
    if (_currentDevise?.deviseNbrDec != null) {
      return _currentDevise!.deviseNbrDec!;
    }
    // Fallback to userAccount
    return _userAccount?['deviseNbrDec'] ?? 3;
  }

  /// Get deviseBoolPai flag - only available from currentDevise
  bool? get deviseBoolPai {
    return _currentDevise?.deviseBoolPai;
  }

  /// Fetch available currencies from backend
  Future<List<Devise>?> getDevises() async {
    try {
      final response = await httpClientWrapper.getUrl(
        'http://$backendServer${BackendServerConstants.developmentPort}/devise/',
      );

      if (response.statusCode <= 206 && response.contentLength! > 0) {
        final List<dynamic> jsonList = jsonDecode(
          utf8.decode(response.bodyBytes),
        );
        _availableDevises = jsonList
            .map((json) => Devise.fromJson(json))
            .toList();

        // Build payment-enabled table after fetching devises
        _buildPaymentEnabledDevisesTable();

        return _availableDevises;
      }
      return null;
    } catch (e) {
      debugPrint('Error fetching devises: $e');
      return null;
    }
  }

  /// Select payment currency based on language and deviseBoolPai flag
  /// NO FALLBACK - sets error message if no suitable currency found
  void selectPaymentDevise(String languageCode) {
    if (_availableDevises == null || _availableDevises!.isEmpty) {
      _errorMessage = 'Aucune devise disponible depuis le serveur';
      debugPrint('AuthProvider ERROR: No currencies available from backend');
      return;
    }

    // Build table first
    _buildPaymentEnabledDevisesTable();

    // Find language-matching variant - REQUIRED, NO FALLBACK
    final languageMatch = _paymentDevisesByLanguage[languageCode];
    if (languageMatch == null) {
      _errorMessage =
          'Aucune devise de paiement trouvée pour la langue: $languageCode';
      debugPrint(
        'AuthProvider ERROR: No payment-enabled currency found for language: $languageCode',
      );
      return;
    }

    _currentDevise = languageMatch;

    debugPrint(
      'AuthProvider: Selected devise: ${_currentDevise?.deviseCodeAlpha}, Language: $languageCode',
    );

    notifyListeners();
  }

  /// Fetch DocInY documents by RIB
  Future<List<DocInY>> fetchDocInYByRib(String rib) async {
    try {
      final response = await httpClientWrapper.getUrl(
        'http://${backendServer}${BackendServerConstants.developmentPort}/docInY/compte/$rib',
      );

      if (response.statusCode == 200 && response.contentLength! > 0) {
        final List<dynamic> jsonList = jsonDecode(response.body);
        return jsonList.map((json) => DocInY.fromJson(json)).toList();
      }
      return [];
    } catch (e) {
      debugPrint('Error fetching DocInY by RIB: $e');
      return [];
    }
  }

  /// Switch authentication method
  void switchAuthMethod(String method) {
    if (availableAuthMethods.contains(method)) {
      _authMethod = method;
      notifyListeners();
    }
  }

  /// Navigate to home screen after successful authentication
  void navigateToHome(BuildContext context) {
    NavigatorService.pushNamedAndRemoveUntil(AppRoutes.accountDashboardScreen);
  }

  /// Navigate to account recovery screen
  void navigateToAccountRecovery(BuildContext context) {
    NavigatorService.pushNamed(AppRoutes.accountRecoveryScreen);
  }

  /// Navigate to registration screen
  void navigateToRegistration(BuildContext context) {
    NavigatorService.pushNamed(AppRoutes.termsConditionsScreenV2);
  }

  // ===== TOKEN MANAGEMENT METHODS =====

  /// Manually refresh token
  Future<bool> refreshToken() async {
    if (!_isAuthenticated) {
      _setError('Non authentifié');
      return false;
    }

    return await _performTokenRefresh();
  }

  /// Check token status
  Future<Map<String, dynamic>> getTokenStatus() async {
    return await _authRepository.getTokenStatus();
  }

  /// Check if session is still valid
  Future<bool> checkSessionValidity() async {
    try {
      final isValid = await _authRepository.isSessionValid();
      if (!isValid) {
        _isAuthenticated = false;
        notifyListeners();
      }
      return isValid;
    } catch (e) {
      debugPrint('Session validity check error: $e');
      return false;
    }
  }

  /// Handle app resume - check and refresh token
  Future<void> onAppResume() async {
    if (!_isAuthenticated) {
      return;
    }

    try {
      // Check if token needs refresh when app resumes
      final shouldRefresh = await _authRepository.shouldRefreshToken();
      if (shouldRefresh) {
        await _performTokenRefresh();
      }
    } catch (e) {
      debugPrint('App resume token check error: $e');
    }
  }

  /// Handle token refresh failure
  void handleTokenRefreshFailure() {
    _errorMessage = 'Session expirée, veuillez vous reconnecter';
    _authRepository.handleTokenRefreshFailure();

    // Logout after showing error message
    Future.delayed(Duration(seconds: 3), () {
      logout();
    });

    notifyListeners();
  }

  /// Get token information for debugging
  Future<Map<String, dynamic>?> getTokenInfo() async {
    return await _authRepository.getTokenInfo();
  }

  /// Validate current token
  Future<bool> validateCurrentToken() async {
    return await _authRepository.isTokenValid();
  }

  /// Get valid access token
  Future<String?> getValidAccessToken() async {
    return await _tokenService.getAccessToken();
  }

  @override
  void dispose() {
    _stopTokenRefreshTimer();
    super.dispose();
  }

  void setErrorMessage(String? err) {
    _errorMessage = err;
  }

  Future<Uint8List?> getRIB(String telGestion, BuildContext context) async {
    String? codeLang;
    codeLang = AppLocalization.of().locale.languageCode;

    final url =
        'http://$backendServer${BackendServerConstants.developmentPort}/compte/doc/rib/$telGestion/$codeLang';

    // Add Accept header for PDF
    final response = await httpClientWrapper.getUrl(
      url,
      headers: {'Accept': 'application/pdf'},
    );

    if (response.statusCode <= 206 && response.contentLength! > 0) {
      return response.bodyBytes;
    }
    return null;
  }

  Future<Uint8List?> getReleve(String telGestion, BuildContext context) async {
    String? codeLang;
    codeLang = AppLocalization.of().locale.languageCode;

    final url =
        'http://$backendServer${BackendServerConstants.developmentPort}/compte/doc/releve/$telGestion/$codeLang';

    // Add Accept header for PDF
    final response = await httpClientWrapper.getUrl(
      url,
      headers: {'Accept': 'application/pdf'},
    );

    if (response.statusCode <= 206 && response.contentLength! > 0) {
      // String p = "/storage/emulated/0/Download";
      // File file = File(p + '/' + 'rib.pdf');
      // Uint8List bytes = base64.decode((doc?.docInYImageScan).toString());
      ///  File f = await file.writeAsBytes(response.bodyBytes, flush: true);
      //  print(f.path);

      return response.bodyBytes;
    }
    return null;
  }

  Future<void> refreshAccount() async {
    final phone = _currentPhoneNumber;
    if (phone == null || phone.isEmpty) {
      debugPrint('Cannot refresh account - phone number is null or empty');
      return;
    }
    try {
      final freshAccount = await _authRepository.getAccountByPhoneNumber(phone);
      if (freshAccount != null) {
        _userAccount = freshAccount;
        notifyListeners();
      }
    } catch (e) {
      debugPrint('[AuthProvider] refreshAccount error: $e');
    }
  }

  /// Fetches the two-row Solde / Sortie indicator summary for the given phone.
  /// Response shape from backend:
  ///   [ {code, label, plafond, solde}, ... ]
  /// `Possible = plafond - solde` is computed by the caller (UI), not the server.
  Future<List<Map<String, dynamic>>> getIndicateursSummary(
    String telGestion,
  ) async {
    final url =
        'http://$backendServer${BackendServerConstants.developmentPort}/indicCompteY/summary/$telGestion';
    try {
      final response = await httpClientWrapper.getUrl(url);
      if (response.statusCode >= 200 && response.statusCode < 300) {
        final decoded = jsonDecode(response.body);
        if (decoded is List) {
          return decoded
              .whereType<Map>()
              .map((e) => Map<String, dynamic>.from(e))
              .toList();
        }
      }
    } catch (e) {
      debugPrint('[AuthProvider] getIndicateursSummary error: $e');
    }
    return <Map<String, dynamic>>[];
  }
}
