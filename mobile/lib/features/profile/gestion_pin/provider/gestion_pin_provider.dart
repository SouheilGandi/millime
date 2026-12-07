// lib/profile/gestion_pin/provider/gestion_pin_provider.dart
// Gestion PIN Provider - For creating or updating user PIN

import 'package:flutter/material.dart';
import 'package:millime/core/app_export.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';

class GestionPinProvider extends ChangeNotifier {
  AuthProvider? _authProvider;

  // PIN length constant
  static const int kPinLength = 6;

  // Form state
  bool _isLoading = false;
  String? _errorMessage;
  String? _newPinError;
  String? _confirmPinError;
  bool _obscureNewPin = true;
  bool _obscureConfirmPin = true;

  // PIN values
  String _newPin = '';
  String _confirmPin = '';

  // Button state
  bool _bDisableSubmitBtn = true;

  // Check if user already has PIN
  bool _hasExistingPin = false;

  // Getters
  bool get isLoading => _isLoading;
  String? get errorMessage => _errorMessage;
  String? get newPinError => _newPinError;
  String? get confirmPinError => _confirmPinError;
  bool get obscureNewPin => _obscureNewPin;
  bool get obscureConfirmPin => _obscureConfirmPin;
  String get newPin => _newPin;
  String get confirmPin => _confirmPin;
  bool get bDisableSubmitBtn => _bDisableSubmitBtn;
  bool get hasExistingPin => _hasExistingPin;

  /// Initialize provider with context
  void initialize(BuildContext context) {
    _authProvider = Provider.of<AuthProvider>(context, listen: false);
    
    // Check if user already has PIN
    _hasExistingPin = _authProvider?.currentPin != null;
    
    notifyListeners();
  }

  /// Toggle new PIN visibility
  void toggleNewPinVisibility() {
    _obscureNewPin = !_obscureNewPin;
    notifyListeners();
  }

  /// Toggle confirm PIN visibility
  void toggleConfirmPinVisibility() {
    _obscureConfirmPin = !_obscureConfirmPin;
    notifyListeners();
  }

  /// Update new PIN
  void updateNewPin(String pin) {
    _newPin = pin;
    _validateNewPin();
    _updateButtonState();
    notifyListeners();
  }

  /// Update confirm PIN
  void updateConfirmPin(String pin) {
    _confirmPin = pin;
    _validateConfirmPin();
    _updateButtonState();
    notifyListeners();
  }

  /// Validate new PIN
  void _validateNewPin() {
    if (_newPin.isEmpty) {
      _newPinError = null;
      return;
    }

    if (_newPin.length != kPinLength) {
      _newPinError = 'Le code PIN doit contenir 6 chiffres';
      return;
    }

    // Check if PIN is all zeros (invalid)
    if (_newPin == '0' * kPinLength) {
      _newPinError = 'key_pin_error'.tr;
      return;
    }

    // Check if new PIN is same as current PIN (for update mode)
    if (_hasExistingPin && _newPin == _authProvider?.currentPin) {
      _newPinError = 'key_same_pin_digit'.tr;
      return;
    }

    _newPinError = null;
  }

  /// Validate confirm PIN
  void _validateConfirmPin() {
    if (_confirmPin.isEmpty) {
      _confirmPinError = null;
      return;
    }

    if (_confirmPin.length != kPinLength) {
      _confirmPinError = 'Le code PIN doit contenir 6 chiffres';
      return;
    }

    if (_newPin != _confirmPin) {
      _confirmPinError = 'key_not_the_same_pin_digit'.tr;
      return;
    }

    _confirmPinError = null;
  }

  /// Update button state
  void _updateButtonState() {
    // Button is enabled when:
    // 1. New PIN is 4 digits
    // 2. Confirm PIN is 4 digits
    // 3. New PIN matches confirm PIN
    // 4. New PIN is not same as current PIN (if updating)
    
    final isNewPinValid = _newPin.length == kPinLength && _newPin != '0' * kPinLength;
    final isConfirmPinValid = _confirmPin.length == kPinLength;
    final doPinsMatch = _newPin == _confirmPin;
    final isDifferentFromCurrent = !_hasExistingPin || (_newPin != _authProvider?.currentPin);

    _bDisableSubmitBtn = !(isNewPinValid && isConfirmPinValid && doPinsMatch && isDifferentFromCurrent);
  }

  /// Update button state from external calls
  void updateButtonState() {
    _updateButtonState();
    notifyListeners();
  }

  /// Clear error messages
  void clearErrors() {
    _errorMessage = null;
    _newPinError = null;
    _confirmPinError = null;
    notifyListeners();
  }

  /// Submit PIN update
  Future<bool> submitPin(BuildContext context) async {
    // Validate all fields
    if (_newPin.isEmpty) {
      _newPinError = 'err_champ_requis'.tr;
      notifyListeners();
      return false;
    }

    if (_confirmPin.isEmpty) {
      _confirmPinError = 'err_champ_requis'.tr;
      notifyListeners();
      return false;
    }

    if (_newPin.length != kPinLength) {
      _errorMessage = 'Le code PIN doit contenir 6 chiffres';
      notifyListeners();
      return false;
    }

    if (_newPin != _confirmPin) {
      _confirmPinError = 'key_not_the_same_pin_digit'.tr;
      notifyListeners();
      return false;
    }

    // Check if new PIN is same as current
    if (_hasExistingPin && _newPin == _authProvider?.currentPin) {
      _newPinError = 'key_same_pin_digit'.tr;
      notifyListeners();
      return false;
    }

    try {
      _isLoading = true;
      _errorMessage = null;
      notifyListeners();

      // Get current password from AuthProvider
      final currentPassword = _authProvider?.currentPassword;
      if (currentPassword == null || currentPassword.isEmpty) {
        _errorMessage = 'Mot de passe non disponible';
        _isLoading = false;
        notifyListeners();
        return false;
      }

      // Use current password and update PIN
      // The API requires: oldPassword, newPassword, confirmPassword, pin
      // For profile PIN management, we keep the same password
      final success = await _authProvider!.updatePasswordAndPin(
        currentPassword,  // oldPassword
        currentPassword,  // newPassword (keep same)
        currentPassword,  // confirmPassword (keep same)
        _newPin,          // new PIN
      );

      if (success) {
        _isLoading = false;
        notifyListeners();
        
        // Show success message and navigate back
        if (context.mounted) {
          _showSuccessDialog(context);
        }
        return true;
      } else {
        _errorMessage = _authProvider!.errorMessage ?? 'key_erreur_pin'.tr;
        _isLoading = false;
        notifyListeners();
        return false;
      }
    } catch (e) {
      _errorMessage = 'Erreur de connexion, veuillez réessayer';
      _isLoading = false;
      notifyListeners();
      return false;
    }
  }

  /// Show success dialog
  void _showSuccessDialog(BuildContext context) {
    showDialog(
      context: context,
      barrierDismissible: false,
      builder: (context) => AlertDialog(
        title: Text('lbl_f_licitations'.tr),
        content: Text('update_pin'.tr),
        actions: [
          TextButton(
            onPressed: () {
              Navigator.of(context).pop();
              Navigator.of(context).pop(); // Go back to profile
            },
            child: Text('key_fermer'.tr),
          ),
        ],
      ),
    );
  }

  /// Navigate back
  void navigateBack(BuildContext context) {
    Navigator.of(context).pop();
  }

  @override
  void dispose() {
    _authProvider = null;
    super.dispose();
  }
}
