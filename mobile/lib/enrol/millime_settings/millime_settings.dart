import 'package:flutter/material.dart';
import 'package:millime/theme/provider/dashboard_theme_provider.dart';
import '../../core/app_export.dart';
import '../../core/build_info.dart';
import '../../core/utils/translation_constants.dart';

import '../../providers/app_language_provider.dart';
import '../../providers/backend_server_provider.dart';
import '../../localizationMillime/localization/app_localization.dart';
import '../../features/transactions/paiement/constants.dart';

// --- Le fichier principal, par exemple, settings_screen.dart ---

class MillimeSettings extends StatefulWidget {
  const MillimeSettings({super.key});

  static Widget builder(BuildContext context) {
    return const MillimeSettings();
  }

  @override
  State<MillimeSettings> createState() => _MillimeSettingsState();
}

class _MillimeSettingsState extends State<MillimeSettings> {
  bool _isLanguageMenuExpanded = false;

  @override
  Widget build(BuildContext context) {
    // Determine RTL based on current language
    final isRTL = Localizations.localeOf(context).languageCode == 'ar';

    return Consumer<DashboardThemeProvider>(
      builder: (context, themeProvider, _) {
        return Consumer<AppLanguageProvider>(
          builder: (context, appLanguageProvider, child) {
            return Directionality(
              textDirection: isRTL ? TextDirection.rtl : TextDirection.ltr,
              child: Stack(
                children: [
                  // Background overlay with gradient
                  GestureDetector(
                    onTap: () => Navigator.of(context).pop(),
                    child: Container(
                      decoration: BoxDecoration(
                        gradient: LinearGradient(
                          begin: Alignment.topCenter,
                          end: Alignment.bottomCenter,
                          colors: [
                            Color(0xFF6BA8B8).withAlpha(204),
                            Color(0xFF9BC4CC).withAlpha(153),
                            appTheme.whiteCustom.withAlpha(77),
                          ],
                        ),
                      ),
                    ),
                  ),
                  // Settings panel
                  Positioned(
                    top: 30,
                    left: isRTL ? null : 0,
                    right: isRTL ? 0 : null,
                    child: Container(
                      width: 289,
                      height: 768,
                      decoration: BoxDecoration(
                        color: appTheme.white_A700,
                        borderRadius: BorderRadiusDirectional.only(
                          topStart: Radius.circular(15),
                          topEnd: Radius.circular(15),
                          bottomStart: Radius.circular(15),
                          bottomEnd: Radius.circular(15),
                        ),
                      ),
                      child: Column(
                        children: [
                          // La AppBar customisée
                          Container(
                            height: 150.0,
                            color: appTheme
                                .primaryColor, // La couleur de fond de l'en-tête
                            padding: const EdgeInsets.only(
                              top: 40.0,
                              left: 16.0,
                              bottom: 20.0,
                            ),
                            alignment: Alignment.center,
                            child: Row(
                              children: [
                                launcherIconPreview(
                                  ImageConstant.imgMillimeLogoTrans,
                                ),
                                SizedBox(width: 12.h),
                                Column(
                                  crossAxisAlignment: CrossAxisAlignment.start,
                                  mainAxisAlignment: MainAxisAlignment.center,
                                  children: [
                                    Text(
                                      'Millime',
                                      style: TextStyle(
                                        color: Colors.white,
                                        fontSize: 17,
                                        fontWeight: FontWeight.bold,
                                      ),
                                    ),
                                    SizedBox(height: 4),
                                    Text(
                                      'V1.0.10 · 2025-11-03',
                                      style: TextStyle(
                                        color: Colors.white70,
                                        fontSize: 13,
                                      ),
                                    ),
                                  ],
                                ),
                              ],
                            ),
                          ),

                          // Le corps de la page (la liste des options)
                          Expanded(
                            child: ListView(
                              padding: const EdgeInsets.symmetric(
                                vertical: 10.0,
                              ),
                              children: [
                                // 1. FAQ
                                CustomSettingsTile(
                                  icon: ImageConstant.imgFaq,
                                  title: 'key_faq'.tr,
                                  subtitle: 'key_questions_frequentes'.tr,
                                  showChevron: false,
                                  onTap: () {
                                    //Navigator.pop(context);
                                    _showFaqDialog(context);
                                  },
                                ),

                                // 2. Assistance
                                CustomSettingsTile(
                                  icon: ImageConstant.imgAssistance,
                                  title: 'key_assistance'.tr,
                                  subtitle: 'key_support_client'.tr,
                                  showChevron: false,
                                  onTap: () {
                                    Navigator.pop(context);
                                    _showAssistanceDialog(context);
                                  },
                                ),

                                // 3. À propos
                                CustomSettingsTile(
                                  icon: ImageConstant.imgApropos,
                                  title: 'key_apropos'.tr,
                                  subtitle: 'key_a_propos_de_app'.tr,
                                  showChevron: false,
                                  onTap: () {
                                    Navigator.pop(context);
                                    _showAboutDialog(context);
                                  },
                                ),

                                // 4. Langue (avec sous-menu collapsible)
                                _buildCollapsibleLanguageTile(
                                  context,
                                  appLanguageProvider,
                                ),

                                // 5. Mode (avec Switch) - utilise DashboardThemeProvider
                                // AFTER — bypass CustomSettingsTile entirely for this one item
                                Consumer<DashboardThemeProvider>(
                                  builder: (context, themeProvider, child) {
                                    return ListTile(
                                      leading: Container(
                                        width: 42,
                                        height: 40,
                                        decoration: BoxDecoration(
                                          borderRadius: BorderRadius.circular(
                                            15,
                                          ),
                                          color: appTheme.overlayDark,
                                        ),
                                        child: Center(
                                          child: CustomImageView(
                                            imagePath: themeProvider.isDarkMode
                                                ? ImageConstant.imgDark
                                                : ImageConstant.imgLight,
                                            height: 24,
                                            width: 24,
                                            color: appTheme.primaryColor,
                                          ),
                                        ),
                                      ),
                                      title: Text(
                                        'key_mode'.tr,
                                        style: TextStyle(
                                          fontWeight: FontWeight.w500,
                                          fontSize: 16.0,
                                          color: appTheme.black_900,
                                        ),
                                      ),
                                      subtitle: Text(
                                        themeProvider.isDarkMode
                                            ? 'key_mode_nuit'.tr
                                            : 'key_mode_jour'.tr,
                                        style: TextStyle(
                                          color: appTheme.onSurfaceVariant,
                                        ),
                                      ),
                                      trailing: Switch(
                                        value: themeProvider.isDarkMode,
                                        onChanged: (value) {
                                          themeProvider.setDarkMode(value);
                                          NavigatorService.pushNamedAndRemoveUntil(
                                            AppRoutes.loginPassPinScreen,
                                          );
                                        },
                                        activeThumbColor: appTheme.primaryColor,
                                      ),
                                    );
                                  },
                                ),

                                // 6. Serveur Backend
                                _buildBackendServerTile(context),
                              ],
                            ),
                          ),
                        ],
                      ),
                    ),
                  ),
                ],
              ),
            );
          },
        );
      },
    );
  }

  Widget launcherIconPreview(String assetPath) {
    return Container(
      width: 45, // Adjust size as needed
      height: 45,
      decoration: BoxDecoration(
        color: Colors.white,
        // Use 22.5% of the size for an iOS-like rounded corner
        borderRadius: BorderRadius.circular(10),
        boxShadow: [
          BoxShadow(
            color: Colors.black.withValues(alpha: 0.1),
            blurRadius: 5,
            offset: const Offset(0, 4),
          ),
        ],
      ),
      // Padding ensures your logo stays in the "Safe Zone"
      padding: EdgeInsets.all(10),
      child: Image.asset(assetPath, fit: BoxFit.contain),
    );
  }

  /// Build backend server configuration tile
  Widget _buildBackendServerTile(BuildContext context) {
    return Consumer<BackendServerProvider>(
      builder: (context, backendServerProvider, child) {
        return ListTile(
          leading: Container(
            width: 42,
            height: 40,
            decoration: BoxDecoration(
              borderRadius: BorderRadius.circular(15),
              color: appTheme.overlayDark,
            ),
            child: Center(
              child: Icon(Icons.dns, color: appTheme.primaryColor, size: 24),
            ),
          ),
          title: Text(
            'key_serveur_backend'.tr,
            style: TextStyle(
              fontWeight: FontWeight.w500,
              fontSize: 16.0,
              color: appTheme.black_900,
            ),
          ),
          trailing: const Icon(Icons.chevron_right, color: Colors.black45),
          onTap: () {
            _showBackendServerDialog(context, backendServerProvider);
          },
        );
      },
    );
  }

  /// Show backend server configuration dialog
  void _showBackendServerDialog(
    BuildContext context,
    BackendServerProvider provider,
  ) {
    // Use global backendServer as primary source (since that's what auth uses)
    // Fall back to provider's URL if global is not set
    final String currentUrl = backendServer.isNotEmpty
        ? backendServer
        : provider.backendUrl;
    final TextEditingController urlController = TextEditingController(
      text: currentUrl,
    );

    showDialog(
      context: context,
      builder: (context) {
        return AlertDialog(
          title: Text(
            'Configuration Serveur Backend',
            style: TextStyle(color: appTheme.black_900),
          ),
          content: SingleChildScrollView(
            child: Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                // Server URL only - using fixed ports (8080 for auth, 8081 for API)
                const Text(
                  'Adresse du serveur (IP ou hostname):',
                  style: TextStyle(fontWeight: FontWeight.bold),
                ),
                const SizedBox(height: 8),
                // Server URL
                TextFormField(
                  style: TextStyle(color: appTheme.black_900),
                  controller: urlController,
                  decoration: const InputDecoration(
                    labelText: 'Adresse IP ou hostname',
                    // hintText: 'Ex: 10.0.2.2',
                    border: OutlineInputBorder(),
                  ),
                ),
                const SizedBox(height: 16),
              ],
            ),
          ),
          actions: [
            TextButton(
              onPressed: () {
                Navigator.of(context).pop();
              },
              child: const Text('Annuler'),
            ),
            ElevatedButton(
              onPressed: () async {
                final url = urlController.text.trim();

                if (url.isNotEmpty) {
                  // Use fixed port 8081 for API
                  await provider.setBackendServer(url, port: 8081);
                  if (!context.mounted) {
                    return;
                  }

                  ScaffoldMessenger.of(context).showSnackBar(
                    SnackBar(
                      content: Text(
                        'Serveur backend mis à jour: ${provider.backendUrl}',
                      ),
                      backgroundColor: appTheme.successColor,
                    ),
                  );
                }
                if (!context.mounted) {
                  return;
                }

                Navigator.of(context).pop();
              },
              child: const Text('Enregistrer'),
            ),
          ],
        );
      },
    );
  }

  /// Get current language display name
  String _getCurrentLanguageName() {
    // Use the appLanguageProvider to get the current language display name
    return context.read<AppLanguageProvider>().currentLanguageDisplayName;
  }

  /// Build collapsible language tile with submenu
  Widget _buildCollapsibleLanguageTile(
    BuildContext context,
    AppLanguageProvider appLanguageProvider,
  ) {
    return Column(
      children: [
        // Main Language Menu Item
        ListTile(
          leading: Container(
            width: 42,
            height: 40,
            decoration: BoxDecoration(
              borderRadius: BorderRadius.circular(15),
              color: appTheme.overlayDark,
            ),
            child: Center(
              child: CustomImageView(
                imagePath: ImageConstant.imgLangue,
                height: 24,
                width: 24,
                color: appTheme.primaryColor,
              ),
            ),
          ),
          title: Text(
            'key_langue'.tr,
            style: TextStyle(
              fontWeight: FontWeight.w500,
              fontSize: 16.0,
              color: appTheme.black_900,
            ),
          ),
          subtitle: Text(
            _getCurrentLanguageName(),
            style: TextStyle(color: appTheme.blue_gray_700),
          ),
          trailing: AnimatedRotation(
            turns: _isLanguageMenuExpanded ? 0.5 : 0.0,
            duration: const Duration(milliseconds: 200),
            child: const Icon(Icons.keyboard_arrow_down, color: Colors.black45),
          ),
          onTap: () {
            setState(() {
              _isLanguageMenuExpanded = !_isLanguageMenuExpanded;
            });
          },
        ),

        // Animated Language Options Submenu
        AnimatedContainer(
          duration: const Duration(milliseconds: 300),
          curve: Curves.easeInOut,
          height: _isLanguageMenuExpanded ? null : 0,
          child: ClipRect(
            child: Offstage(
              offstage: !_isLanguageMenuExpanded,
              child: Column(
                children: [
                  const Divider(height: 1),
                  Padding(
                    padding: const EdgeInsets.symmetric(horizontal: 16.0),
                    child: Column(
                      children: [
                        const SizedBox(height: 8),
                        _buildLanguageOption(
                          context,
                          languageCode: 'fr',
                          languageName: 'Français',
                          languageNameAr: 'الفرنسية',
                          languageNameEn: 'French',
                          isSelected:
                              appLanguageProvider.currentLanguage == 'fr',
                          flag: "🇫🇷",
                          onTap: () => _changeLanguage(context, 'fr'),
                        ),
                        const SizedBox(height: 4),
                        _buildLanguageOption(
                          context,
                          languageCode: 'en',
                          languageName: 'English',
                          languageNameAr: 'الإنجليزية',
                          languageNameEn: 'English',
                          isSelected:
                              appLanguageProvider.currentLanguage == 'en',
                          flag: "🇬🇧",
                          onTap: () => _changeLanguage(context, 'en'),
                        ),
                        const SizedBox(height: 4),
                        _buildLanguageOption(
                          context,
                          languageCode: 'ar',
                          languageName: 'العربية',
                          languageNameAr: 'العربية',
                          languageNameEn: 'Arabic',
                          isSelected:
                              appLanguageProvider.currentLanguage == 'ar',
                          flag: "🇹🇳",
                          onTap: () => _changeLanguage(context, 'ar'),
                        ),
                        const SizedBox(height: 8),
                      ],
                    ),
                  ),
                ],
              ),
            ),
          ),
        ),
      ],
    );
  }

  /// Build language option for submenu
  Widget _buildLanguageOption(
    BuildContext context, {
    required String languageCode,
    required String languageName,
    required String languageNameAr,
    required String languageNameEn,
    required bool isSelected,
    required String flag,
    required VoidCallback onTap,
  }) {
    return GestureDetector(
      onTap: onTap,
      child: Container(
        width: double.maxFinite,
        padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 8),
        decoration: BoxDecoration(
          color: isSelected
              ? appTheme.primaryColor.withValues(alpha: 0.1)
              : null,
          borderRadius: BorderRadius.circular(8),
          border: Border.all(
            color: isSelected ? appTheme.primaryColor : Colors.transparent,
            width: 1,
          ),
        ),
        child: Row(
          children: [
            Container(
              padding: const EdgeInsets.all(6),
              decoration: BoxDecoration(
                color: isSelected
                    ? appTheme.primaryColor
                    : appTheme.onSurfaceVariant.withValues(alpha: 0.1),
                borderRadius: BorderRadius.circular(6),
              ),
              child: Text(flag),
            ),
            const SizedBox(width: 12),
            Expanded(
              child: Text(
                _getLanguageDisplayName(
                  languageCode,
                  languageNameAr,
                  languageNameEn,
                ),
                style: TextStyle(
                  fontSize: 14,
                  fontWeight: FontWeight.w500,
                  color: isSelected ? appTheme.black_900 : appTheme.onSurface,
                ),
              ),
            ),
            if (isSelected)
              Icon(Icons.check_circle, color: appTheme.primaryColor, size: 20)
            else
              Icon(
                Icons.radio_button_unchecked,
                color: appTheme.onSurfaceVariant,
                size: 20,
              ),
          ],
        ),
      ),
    );
  }

  /// Get language display name based on current app language
  String _getLanguageDisplayName(
    String languageCode,
    String languageNameAr,
    String languageNameEn,
  ) {
    switch (AppTranslations.currentLanguage) {
      case 'en':
        return languageNameEn;
      case 'ar':
        return languageNameAr;
      default: // French
        return languageCode == 'fr' ? 'Français' : languageNameEn;
    }
  }

  /// Change language and show confirmation dialog
  void _changeLanguage(BuildContext context, String languageCode) {
    final appLanguageProvider = Provider.of<AppLanguageProvider>(
      context,
      listen: false,
    );
    appLanguageProvider.setLanguage(languageCode);

    setState(() {
      NavigatorService.pushNamedAndRemoveUntil(AppRoutes.loginPassPinScreen);
    });
  }

  /// Show FAQ dialog - navigates to accordion document screen
  void _showFaqDialog(BuildContext context) {
    // Get current language BEFORE popping - context will be invalid after pop
    final lang = Provider.of<AppLanguageProvider>(
      context,
      listen: false,
    ).currentLanguage;

    // Navigator.pop(context);

    NavigatorService.pushNamed(
      AppRoutes.accordionDocumentScreen,
      arguments: {
        'documentIndex': FAQINDEX,
        'lang': lang,
        'showApproval': false,
      },
    );
  }

  /// Show Assistance dialog
  void _showAssistanceDialog(BuildContext context) {
    showDialog(
      context: context,
      builder: (BuildContext context) {
        return AlertDialog(
          backgroundColor: appTheme.surfaceColor,
          icon: Image.asset(
            ImageConstant.imgMillimeLogo,
            width: 70,
            height: 70,
          ),
          title: Text(
            'key_assistance',
            style: TextStyle(color: appTheme.onSurface),
          ),
          content: Text(
            'msg_assistance'.tr,
            style: TextStyle(
              fontSize: 12,
              color: appTheme.onSurfaceVariant,
              height: 1.4,
            ),
          ),
          actions: <Widget>[
            TextButton(
              onPressed: () {
                Navigator.of(context).pop();
              },
              child: Text(
                'key_fermer'.tr,
                style: TextStyle(color: appTheme.primaryColor),
              ),
            ),
          ],
        );
      },
    );
  }

  /// Show About dialog
  void _showAboutDialog(BuildContext context) {
    String aboutMessage = "msg_apropos".tr;
    if (aboutMessage.contains('{{0}}')) {
      aboutMessage = aboutMessage.replaceAll('{{0}}', 'v1.0.10');
    }

    showDialog(
      context: context,
      builder: (BuildContext context) {
        return AlertDialog(
          backgroundColor: appTheme.surfaceColor,
          icon: Image.asset(
            ImageConstant.imgMillimeLogo,
            width: 70,
            height: 70,
          ),
          title: Text(
            'key_apropos'.tr,
            style: TextStyle(color: appTheme.onSurface),
          ),
          content: SingleChildScrollView(
            child: Text(
              aboutMessage,
              style: TextStyle(
                fontSize: 12,
                color: appTheme.onSurfaceVariant,
                height: 1.4,
              ),
            ),
          ),
          actions: <Widget>[
            TextButton(
              onPressed: () {
                Navigator.of(context).pop();
              },
              child: Text(
                'key_fermer'.tr,
                style: TextStyle(color: appTheme.primaryColor),
              ),
            ),
          ],
        );
      },
    );
  }
}

// --- Widget pour un élément de la liste (ListTile customisé) ---
class CustomSettingsTile extends StatelessWidget {
  final dynamic icon;
  final String title;
  final String subtitle;
  final bool showChevron;
  final bool isToggle;
  final bool initialToggleValue;
  final VoidCallback? onTap;
  final ValueChanged<bool>? onToggleChanged;
  final Color? color;

  const CustomSettingsTile({
    super.key,
    required this.icon,
    required this.title,
    required this.subtitle,
    this.showChevron = true,
    this.isToggle = false,
    this.initialToggleValue = false,
    this.onTap,
    this.onToggleChanged,
    this.color,
  });

  @override
  Widget build(BuildContext context) {
    // Get theme provider for colors

    // Si c'est un toggle, on utilise un StatefulWidget pour gérer l'état du switch
    if (isToggle) {
      return _ToggleSettingsTile(
        icon: icon,
        title: title,
        subtitle: subtitle,
        initialValue: initialToggleValue,
        onToggleChanged: onToggleChanged,
        color: color,
      );
    }

    // Sinon, on retourne un ListTile normal
    return ListTile(
      leading: Container(
        width: 42,
        height: 40,
        decoration: BoxDecoration(
          borderRadius: BorderRadius.circular(15),
          color: appTheme.overlayDark,
        ),
        child: Center(
          child: icon is IconData
              ? Icon(icon as IconData, color: color ?? appTheme.primaryColor)
              : CustomImageView(
                  imagePath: icon as String,
                  height: 24,
                  width: 24,
                  color: color ?? appTheme.primaryColor,
                ),
        ),
      ),
      title: Text(
        title,
        style: TextStyle(
          fontWeight: FontWeight.w500,
          fontSize: 16.0,
          color: appTheme.black_900,
        ),
      ),
      subtitle: Text(
        subtitle,
        style: TextStyle(color: appTheme.onSurfaceVariant),
      ),
      trailing: showChevron
          ? Icon(Icons.chevron_right, color: appTheme.onSurfaceVariant)
          : null,
      onTap: onTap, // Déclenche une action au clic
    );
  }
}

// --- Widget spécial pour le switch (pour gérer son propre état) ---
class _ToggleSettingsTile extends StatefulWidget {
  final dynamic icon;
  final String title;
  final String subtitle;
  final bool initialValue;
  final ValueChanged<bool>? onToggleChanged;
  final Color? color;

  const _ToggleSettingsTile({
    required this.icon,
    required this.title,
    required this.subtitle,
    required this.initialValue,
    this.onToggleChanged,
    this.color,
  });

  @override
  State<_ToggleSettingsTile> createState() => _ToggleSettingsTileState();
}

class _ToggleSettingsTileState extends State<_ToggleSettingsTile> {
  late bool _isOn;

  @override
  void initState() {
    super.initState();
    _isOn = widget.initialValue;
  }

  @override
  Widget build(BuildContext context) {
    return ListTile(
      leading: Container(
        width: 42,
        height: 40,
        decoration: BoxDecoration(
          borderRadius: BorderRadius.circular(15),
          color: appTheme.overlayDark,
        ),
        child: Center(
          child: widget.icon is IconData
              ? Icon(
                  widget.icon as IconData,
                  color: widget.color ?? appTheme.primaryColor,
                )
              : CustomImageView(
                  imagePath: widget.icon as String,
                  height: 24,
                  width: 24,
                  color: widget.color ?? appTheme.primaryColor,
                ),
        ),
      ),
      title: Text(
        widget.title,
        style: TextStyle(
          fontWeight: FontWeight.w500,
          fontSize: 16.0,
          color: appTheme.black_900,
        ),
      ),
      subtitle: Text(
        widget.subtitle,
        style: TextStyle(color: appTheme.onSurfaceVariant),
      ),
      trailing: Switch(
        value: _isOn,
        onChanged: (bool newValue) {
          setState(() {
            _isOn = newValue;
          });
          // Call the callback if provided
          widget.onToggleChanged?.call(newValue);
        },
        activeThumbColor: const Color(0xFF4DB6AC),
      ),
      onTap: () {
        setState(() {
          _isOn = !_isOn;
        });
        // Call the callback if provided
        widget.onToggleChanged?.call(_isOn);
      },
    );
  }
}
