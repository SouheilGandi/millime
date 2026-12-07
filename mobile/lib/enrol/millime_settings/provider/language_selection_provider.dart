import 'package:flutter/material.dart';
import '../../../core/app_export.dart';
import '../../../core/utils/translation_constants.dart';
import '../../../core/utils/navigator_service.dart';
import '../../../providers/app_language_provider.dart';
import '../language_selection_screen.dart';

// ignore_for_file: must_be_immutable
class LanguageSelectionProvider extends ChangeNotifier {
  bool _isLanguageMenuExpanded = false;

  LanguageSelectionProvider() {
    initialize();
  }

  bool get isLanguageMenuExpanded => _isLanguageMenuExpanded;

  void initialize() {
    // Provider initialization logic if needed
    notifyListeners();
  }

  void changeLanguage(String languageCode) {
    // Use the global AppLanguageProvider for language changes
    final appLanguageProvider = Provider.of<AppLanguageProvider>(
      NavigatorService.navigatorKey.currentContext!,
      listen: false,
    );
    
    appLanguageProvider.setLanguage(languageCode);
    
    // Update devise for new language after language change
    try {
      final authProvider = Provider.of<AuthProvider>(
        NavigatorService.navigatorKey.currentContext!,
        listen: false,
      );
      authProvider.updateDeviseForLanguage(languageCode);
      debugPrint('LanguageSelectionProvider: Language changed to $languageCode, devise updated to: ${authProvider.deviseCodeAlpha}');
    } catch (e) {
      debugPrint('LanguageSelectionProvider: Error updating devise on language change to $languageCode: $e');
    }
    
    notifyListeners();
    
    // Show confirmation dialog
    WidgetsBinding.instance.addPostFrameCallback((_) {
      if (NavigatorService.navigatorKey.currentContext != null) {
        _showLanguageChangedDialog(NavigatorService.navigatorKey.currentContext!, languageCode);
      }
    });
  }

  void _showLanguageChangedDialog(BuildContext context, String languageCode) {
    showDialog(
      context: context,
      barrierDismissible: true,
      builder: (dialogContext) => AlertDialog(
        shape: RoundedRectangleBorder(
          borderRadius: BorderRadius.circular(16.h),
        ),
        content: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Container(
              padding: EdgeInsets.all(16.h),
              decoration: BoxDecoration(
                color: appTheme.primaryColor.withValues(alpha: 0.1),
                shape: BoxShape.circle,
              ),
              child: Icon(
                Icons.check_circle,
                color: appTheme.primaryColor,
                size: 48.h,
              ),
            ),
            SizedBox(height: 16.h),
            Text(
              _getLanguageChangeTitle(languageCode),
              style: TextStyleHelper.instance.title16BoldManrope.copyWith(
                fontSize: 18.fSize,
                fontWeight: FontWeight.bold,
                color: appTheme.onSurface,
              ),
              textAlign: TextAlign.center,
            ),
            SizedBox(height: 8.h),
            Text(
              _getLanguageChangeMessage(languageCode),
              style: TextStyleHelper.instance.body12RegularManrope.copyWith(
                fontSize: 14.fSize,
                color: appTheme.onSurfaceVariant,
              ),
              textAlign: TextAlign.center,
            ),
          ],
        ),
        actions: [
          TextButton(
            onPressed: () {
              Navigator.of(dialogContext).pop();
            },
            child: Text(
              'OK',
              style: TextStyleHelper.instance.body15SemiBoldManrope.copyWith(
                color: appTheme.primaryColor,
                fontWeight: FontWeight.w600,
              ),
            ),
          ),
        ],
        actionsAlignment: MainAxisAlignment.center,
      ),
    );
    
    // Auto-dismiss after 2 seconds
    Future.delayed(Duration(seconds: 2), () {
      if (NavigatorService.navigatorKey.currentContext != null) {
        try {
          Navigator.of(NavigatorService.navigatorKey.currentContext!).pop();
        } catch (_) {
          // Dialog might already be closed
        }
      }
    });
  }

  String _getLanguageChangeTitle(String languageCode) {
    switch (languageCode) {
      case AppTranslations.english:
        return 'Language Changed';
      case AppTranslations.arabic:
        return 'تم تغيير اللغة';
      default: // French
        return 'Langue modifiée';
    }
  }

  String _getLanguageChangeMessage(String languageCode) {
    switch (languageCode) {
      case AppTranslations.english:
        return 'Language changed to English successfully';
      case AppTranslations.arabic:
        return 'تم تغيير اللغة إلى العربية بنجاح';
      default: // French
        return 'Langue changée en français avec succès';
    }
  }

  void toggleLanguageMenu() {
    _isLanguageMenuExpanded = !_isLanguageMenuExpanded;
    notifyListeners();
  }

  void expandLanguageMenu() {
    _isLanguageMenuExpanded = true;
    notifyListeners();
  }

  void collapseLanguageMenu() {
    _isLanguageMenuExpanded = false;
    notifyListeners();
  }

  @override
  void dispose() {
    super.dispose();
  }
}