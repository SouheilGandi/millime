// lib/profile/update_password/provider/profile_update_password_provider.dart
// Profile Update Password Provider - For changing password while logged in

import 'package:flutter/material.dart';
import 'package:millime/core/app_export.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';

class ProfileUpdatePasswordProvider extends ChangeNotifier {
  AuthProvider? _authProvider;

  // Form validation state
  bool _isLoading = false;
  String? _errorMessage;
  String? _oldPasswordError;
  String? _newPasswordError;
  String? _confirmPasswordError;
  bool _obscureOldPassword = true;
  bool _obscureNewPassword = true;
  bool _obscureConfirmPassword = true;

  // Password validation state
  bool _hasMinLength = false;
  bool _hasUpperCase = false;
  bool _hasLowerCase = false;
  bool _hasNumber = false;
  bool _hasSpecialChar = false;

  // Button state
  bool _bDisableSubmitBtn = true;

  // Getters
  bool get isLoading => _isLoading;
  String? get errorMessage => _errorMessage;
  String? get oldPasswordError => _oldPasswordError;
  String? get newPasswordError => _newPasswordError;
  String? get confirmPasswordError => _confirmPasswordError;
  bool get obscureOldPassword => _obscureOldPassword;
  bool get obscureNewPassword => _obscureNewPassword;
  bool get obscureConfirmPassword => _obscureConfirmPassword;
  bool get hasMinLength => _hasMinLength;
  bool get hasUpperCase => _hasUpperCase;
  bool get hasLowerCase => _hasLowerCase;
  bool get hasNumber => _hasNumber;
  bool get hasSpecialChar => _hasSpecialChar;
  bool get isFormValid =>
      _hasMinLength && _hasUpperCase && _hasLowerCase && _hasNumber;
  bool get bDisableSubmitBtn => _bDisableSubmitBtn;

  /// Initialize provider with context
  void initialize(BuildContext context) {
    _authProvider = Provider.of<AuthProvider>(context, listen: false);
    notifyListeners();
  }

  /// Toggle old password visibility
  void toggleOldPasswordVisibility() {
    _obscureOldPassword = !_obscureOldPassword;
    notifyListeners();
  }

  /// Toggle new password visibility
  void toggleNewPasswordVisibility() {
    _obscureNewPassword = !_obscureNewPassword;
    notifyListeners();
  }

  /// Toggle confirm password visibility
  void toggleConfirmPasswordVisibility() {
    _obscureConfirmPassword = !_obscureConfirmPassword;
    notifyListeners();
  }

  /// Update old password
  void updateOldPassword(
    String password, {
    String? confirmPassword,
    String? newPassword,
  }) {
    _oldPasswordError = password.isEmpty ? 'err_champ_requis'.tr : null;
    _updateButtonState(
      confirmPassword: confirmPassword,
      newPassword: newPassword,
    );
    notifyListeners();
  }

  /// Update new password and validate
  void updateNewPassword(
    String password, {
    String? confirmPassword,
    String? oldPassword,
  }) {
    _validatePassword(password, confirmPassword: confirmPassword);
    _updateButtonState(
      confirmPassword: confirmPassword,
      oldPassword: oldPassword,
    );
    notifyListeners();
  }

  /// Update confirm password and validate
  void updateConfirmPassword(
    String password, {
    String? newPassword,
    String? oldPassword,
  }) {
    _validateConfirmPassword(password, newPassword);
    _updateButtonState(
      confirmPassword: password,
      oldPassword: oldPassword,
      newPassword: newPassword,
    );
    notifyListeners();
  }

  /// Validate password against requirements
  void _validatePassword(String password, {String? confirmPassword}) {
    if (password.isEmpty) {
      _newPasswordError = null;
      _resetPasswordRequirements();
      return;
    }

    _hasMinLength = password.length >= 8;
    _hasUpperCase = password.contains(RegExp(r'[A-Z]'));
    _hasLowerCase = password.contains(RegExp(r'[a-z]'));
    _hasNumber = password.contains(RegExp(r'[0-9]'));
    _hasSpecialChar = password.contains(RegExp(r'[!@#$%^&*(),.?":{}|<>]'));

    if (!_hasMinLength) {
      _newPasswordError = 'mdp_8_char_min'.tr;
    } else if (!_hasUpperCase) {
      _newPasswordError = 'mdp_1_char_maj'.tr;
    } else if (!_hasLowerCase) {
      _newPasswordError = 'mdp_1_char_min'.tr;
    } else if (!_hasNumber) {
      _newPasswordError = 'mdp_1_chiffre'.tr;
    } else {
      _newPasswordError = null;
    }
  }

  /// Validate confirm password
  void _validateConfirmPassword(String confirmPassword, String? newPassword) {
    if (confirmPassword.isEmpty) {
      _confirmPasswordError = null;
      return;
    }

    if (newPassword != null && confirmPassword != newPassword) {
      _confirmPasswordError = 'err_mot_passe_non_conforme'.tr;
    } else {
      _confirmPasswordError = null;
    }
  }

  /// Reset password requirements
  void _resetPasswordRequirements() {
    _hasMinLength = false;
    _hasUpperCase = false;
    _hasLowerCase = false;
    _hasNumber = false;
    _hasSpecialChar = false;
  }

  /// Update button state based on form validation
  void _updateButtonState({
    String? oldPassword,
    String? newPassword,
    String? confirmPassword,
  }) {
    // Button is enabled only when:
    // 1. Old password is not empty
    // 2. New password meets all requirements
    // 3. Confirm password matches new password

    final isOldPasswordValid = oldPassword != null && oldPassword.isNotEmpty;
    final isNewPasswordValid =
        _hasMinLength && _hasUpperCase && _hasLowerCase && _hasNumber;
    final isConfirmValid =
        confirmPassword != null &&
        confirmPassword.isNotEmpty &&
        confirmPassword == newPassword;

    _bDisableSubmitBtn =
        !(isOldPasswordValid && isNewPasswordValid && isConfirmValid);
  }

  /// Update button state from form validation
  void updateButtonState({
    required String oldPassword,
    required String newPassword,
    required String confirmPassword,
  }) {
    _updateButtonState(
      oldPassword: oldPassword,
      newPassword: newPassword,
      confirmPassword: confirmPassword,
    );
    notifyListeners();
  }

  /// Clear error messages
  void clearErrors() {
    _errorMessage = null;
    _oldPasswordError = null;
    _newPasswordError = null;
    _confirmPasswordError = null;
    notifyListeners();
  }

  /// Submit password change
  Future<bool> submitPassword(
    BuildContext context, {
    required String oldPassword,
    required String newPassword,
    required String confirmPassword,
  }) async {
    // Validate all fields
    if (oldPassword.isEmpty) {
      _oldPasswordError = 'err_champ_requis'.tr;
      notifyListeners();
      return false;
    }

    if (newPassword.isEmpty) {
      _newPasswordError = 'err_champ_requis'.tr;
      notifyListeners();
      return false;
    }

    if (confirmPassword.isEmpty) {
      _confirmPasswordError = 'err_champ_requis'.tr;
      notifyListeners();
      return false;
    }

    if (!_hasMinLength || !_hasUpperCase || !_hasLowerCase || !_hasNumber) {
      _errorMessage = 'Le mot de passe ne respecte pas les exigences';
      notifyListeners();
      return false;
    }

    if (newPassword != confirmPassword) {
      _confirmPasswordError = 'err_mot_passe_non_conforme'.tr;
      notifyListeners();
      return false;
    }

    try {
      _isLoading = true;
      _errorMessage = null;
      notifyListeners();

      // Use AuthProvider to update password (requires authenticated session)
      final success = await _authProvider!.updatePassword(
        oldPassword,
        newPassword,
        confirmPassword,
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
        _errorMessage =
            _authProvider!.errorMessage ??
            'Échec de la mise à jour du mot de passe';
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
        title: Text('key_succes'.tr),
        content: Text('msg_mdp_mis_jour'.tr),
        actions: [
          TextButton(
            onPressed: () {
              Navigator.of(context).pop();
              Navigator.of(context).pop(); // Go back to profile
            },
            child: Text('key_ok'.tr),
          ),
        ],
      ),
    );
  }

  /// Navigate back to profile
  void navigateBack(BuildContext context) {
    Navigator.of(context).pop();
  }

  @override
  void dispose() {
    _authProvider = null;
    super.dispose();
  }
}
