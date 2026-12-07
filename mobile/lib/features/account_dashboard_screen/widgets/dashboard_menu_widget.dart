import 'package:flutter/material.dart';
import 'package:millime/core/app_export.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';
import 'package:millime/theme/provider/dashboard_theme_provider.dart';
import '../models/dashboard_menu_model.dart';
import '../../../enrol/pdf_viewer_screen/pdf_viewer_screen.dart';
import '../../../enrol/transactions_list_screen/widgets/reclamation_details_dialog.dart';
import '../../../core/repositories/reclamation_repository.dart';
import '../../../models/reclam.dart';

/// Dashboard menu widget that displays a modal bottom sheet with menu items
class DashboardMenuWidget extends StatelessWidget {
  const DashboardMenuWidget({super.key});

  @override
  Widget build(BuildContext context) {
    return Container(
      decoration: BoxDecoration(
        color: appTheme.surfaceColor,
        borderRadius: const BorderRadius.only(
          topLeft: Radius.circular(20),
          topRight: Radius.circular(20),
        ),
        boxShadow: [
          BoxShadow(
            color: appTheme.black_900.withValues(alpha: .1),
            blurRadius: 10,
            offset: const Offset(0, -2),
          ),
        ],
      ),
      child: Column(
        mainAxisSize: MainAxisSize.min,
        children: [
          // Handle bar
          Container(
            margin: const EdgeInsets.only(top: 12, bottom: 8),
            width: 40,
            height: 4,
            decoration: BoxDecoration(
              color: appTheme.gray_300,
              borderRadius: BorderRadius.circular(2),
            ),
          ),
          // Menu title
          Padding(
            padding: const EdgeInsets.symmetric(horizontal: 20, vertical: 10),
            child: Row(
              mainAxisAlignment: MainAxisAlignment.spaceBetween,
              children: [
                Text(
                  'key_menu'.tr,
                  style: TextStyle(
                    fontSize: 20,
                    fontWeight: FontWeight.bold,
                    color: appTheme.black_900,
                  ),
                ),
                IconButton(
                  onPressed: () => Navigator.pop(context),
                  icon: Icon(Icons.close, color: appTheme.onSurfaceVariant),
                ),
              ],
            ),
          ),
          Divider(color: appTheme.gray_200, height: 1),
          // Menu content
          Flexible(
            child: ConstrainedBox(
              constraints: BoxConstraints(
                maxHeight: MediaQuery.of(context).size.height * 0.7 - 100,
              ),
              child: _buildMenuContent(context),
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildMenuContent(BuildContext context) {
    final menuItems = _getMenuItems();
    return ListView.builder(
      padding: EdgeInsets.zero,
      shrinkWrap: true,
      itemCount: menuItems.length, //+ 1,
      itemBuilder: (context, index) {
        // if (index == menuItems.length) { ///menu mode nuit/jour
        //   // Add theme toggle at the end
        //   return _buildThemeToggleItem(context);
        // }
        return _buildMenuItem(context, menuItems[index], 0);
      },
    );
  }

  Widget _buildThemeToggleItem(BuildContext context) {
    return Container(
      decoration: BoxDecoration(
        color: appTheme.surfaceColor,
        border: Border(
          bottom: BorderSide(color: appTheme.gray_200, width: 0.5),
        ),
      ),
      child: ListTile(
        leading: Icon(Icons.palette, color: appTheme.onSurfaceVariant),
        title: Text(
          'key_theme_settings'.tr,
          style: TextStyle(color: appTheme.black_900, fontSize: 16),
        ),
        trailing: Consumer<DashboardThemeProvider>(
          builder: (context, themeProvider, _) {
            return Switch(
              value: themeProvider.isDarkMode,
              onChanged: (value) => themeProvider.setDarkMode(value),
              activeThumbColor: appTheme.primaryColor,
            );
          },
        ),
      ),
    );
  }

  List<DashboardMenuItem> _getMenuItems() {
    return [
      // Transactions
      DashboardMenuItem(
        titleKey: 'lbl_transactions',
        icon: Icons.swap_horizontal_circle,
        children: [
          DashboardMenuItem(
            titleKey: 'key_historique',
            icon: Icons.history,
            route: AppRoutes.transactionsListScreen,
          ),
          DashboardMenuItem(
            titleKey: 'key_transfert_inst',
            icon: Icons.send,
            route: AppRoutes.transferScreen,
          ),
          DashboardMenuItem(
            titleKey: 'key_genr_otp',
            icon: Icons.lock,
            route: AppRoutes.cashoutScreen,
          ),
          // Bill payments submenu
          DashboardMenuItem(
            titleKey: 'key_pay_fact_servi',
            icon: Icons.receipt,
            children: [
              const DashboardMenuItem(
                titleKey: 'key_facture_steg',
                icon: Icons.bolt,
                action: 'steg',
              ),
              const DashboardMenuItem(
                titleKey: 'key_factur_sonede',
                icon: Icons.water_drop,
                action: 'sonede',
              ),
              const DashboardMenuItem(
                titleKey: 'key_facture_topnet',
                icon: Icons.wifi,
                action: 'topnet',
              ),
              const DashboardMenuItem(
                titleKey: 'key_services_autoroute',
                icon: Icons.directions_car,
                action: 'sta',
              ),
              const DashboardMenuItem(
                titleKey: 'key_services_scolarite',
                icon: Icons.school,
                action: 'cnte',
              ),
            ],
          ),
          const DashboardMenuItem(
            titleKey: 'paiecomm',
            icon: Icons.store,
            route: AppRoutes.merchantQrScannerScreen,
          ),
          const DashboardMenuItem(
            titleKey: 'key_charge_tel',
            icon: Icons.phone_android,
            action: 'recharge',
          ),
          const DashboardMenuItem(
            titleKey: 'key_alim_par_carte',
            icon: Icons.credit_card,
            action: 'carte',
          ),
          const DashboardMenuItem(
            titleKey: 'key_virem_24',
            icon: Icons.hourglass_bottom,
            route: AppRoutes.virementScreen,
          ),
        ],
      ),
      // Reclamation
      const DashboardMenuItem(
        titleKey: 'key_reclamation',
        icon: Icons.report_problem,
        action: 'reclamation',
      ),
      // Designation par defaut
      const DashboardMenuItem(
        titleKey: 'key_desg_par_defaut',
        icon: Icons.wallet,
        route: AppRoutes.walletSetupConfirmationScreen,
      ),
      // Gestion Profil
      DashboardMenuItem(
        titleKey: 'key_gestion_profil',
        icon: Icons.person,
        children: [
          DashboardMenuItem(
            titleKey: 'key_mon_profile',
            icon: Icons.person_outline,
            route: AppRoutes.infosScreen,
            requiresAuth: true,
          ),
          DashboardMenuItem(
            titleKey: 'key_Fiche Client',
            icon: Icons.folder_shared,
            route: AppRoutes.ficheClientScreen,
            requiresAuth: true,
          ),
          DashboardMenuItem(
            titleKey: 'key_changer_mdp',
            icon: Icons.lock_reset,
            route: AppRoutes.profileUpdatePasswordScreen,
            requiresAuth: true,
          ),
          DashboardMenuItem(
            titleKey: 'key_gestion_pin',
            icon: Icons.pin,
            route: AppRoutes.gestionPinScreen,
            requiresAuth: true,
          ),
        ],
      ),
      // Releve
      const DashboardMenuItem(
        titleKey: 'key_releve',
        icon: Icons.account_balance_wallet,
        action: 'rib',
      ),
      // Extrait compte
      const DashboardMenuItem(
        titleKey: 'key_extrait_compte',
        icon: Icons.receipt_long,
        action: 'extrait',
      ),
      // Relevés
      const DashboardMenuItem(
        titleKey: 'key_releves',
        icon: Icons.description,
        action: 'releves',
      ),
      // Autres fonctions web
      DashboardMenuItem(
        titleKey: 'key_autres_fct_web',
        icon: Icons.web,
        children: const [
          DashboardMenuItem(
            titleKey: 'key_enrolement',
            icon: Icons.app_registration,
            action: 'web_enrolement',
          ),
          DashboardMenuItem(
            titleKey: 'key_op_cash_in',
            icon: Icons.attach_money,
            action: 'web_cash_in',
          ),
          DashboardMenuItem(
            titleKey: 'key_cashout_autre',
            icon: Icons.money_off,
            action: 'web_cash_out',
          ),
          DashboardMenuItem(
            titleKey: 'key_somme_mise_dispo',
            icon: Icons.price_check,
            action: 'web_somme',
          ),
          DashboardMenuItem(
            titleKey: 'key_domi_prel',
            icon: Icons.home,
            action: 'web_domi',
          ),
          DashboardMenuItem(
            titleKey: 'key_virem_24',
            icon: Icons.schedule,
            action: 'web_virement',
          ),
        ],
      ),
      // Divers
      DashboardMenuItem(
        titleKey: 'key_divers',
        icon: Icons.more_horiz,
        children: const [
          DashboardMenuItem(
            titleKey: 'key_condition_ge',
            icon: Icons.gavel,
            action: 'cgu',
          ),
          DashboardMenuItem(
            titleKey: 'pol_de_conf',
            icon: Icons.security,
            action: 'pc',
          ),
          DashboardMenuItem(
            titleKey: 'key_faq',
            icon: Icons.help_outline,
            action: 'faq',
          ),
          DashboardMenuItem(
            titleKey: 'key_assistance',
            icon: Icons.support,
            action: 'assistance',
          ),
          DashboardMenuItem(
            titleKey: 'key_apropos',
            icon: Icons.info,
            action: 'apropos',
          ),
        ],
      ),
      // Theme settings
      const DashboardMenuItem(
        titleKey: 'key_theme_settings',
        icon: Icons.palette,
        // route: AppRoutes.millimeSettingsScreen,
      ),
      // Quitter
      DashboardMenuItem(
        titleKey: 'key_quitter',
        icon: Icons.exit_to_app,
        action: 'logout',
      ),
    ];
  }

  Widget _buildMenuItem(
    BuildContext context,
    DashboardMenuItem item,
    int level,
  ) {
    final padding = 20.0 * level;

    if (item.hasChildren) {
      return Theme(
        data: Theme.of(context).copyWith(
          dividerColor: appTheme.transparentCustom,
          expansionTileTheme: ExpansionTileThemeData(
            backgroundColor: appTheme.surfaceColor,
            collapsedBackgroundColor: appTheme.surfaceColor,
            iconColor: appTheme.onSurfaceVariant,
            collapsedIconColor: appTheme.onSurfaceVariant,
            textColor: appTheme.onBackground,
            collapsedTextColor: appTheme.onBackground,
          ),
        ),
        child: ExpansionTile(
          leading: Icon(item.icon, color: appTheme.onSurfaceVariant),
          title: Padding(
            padding: EdgeInsets.only(left: padding),
            child: Text(
              item.titleKey.tr,
              style: TextStyle(
                color: appTheme.black_900,
                fontSize: 16,
                fontWeight: FontWeight.w500,
              ),
            ),
          ),
          children: item.children!
              .map((child) => _buildMenuItem(context, child, level + 1))
              .toList(),
        ),
      );
    } else {
      return Container(
        decoration: BoxDecoration(
          color: appTheme.surfaceColor,
          border: Border(
            bottom: BorderSide(color: appTheme.gray_200, width: 0.5),
          ),
        ),
        child: ListTile(
          leading: Icon(item.icon, color: appTheme.onSurfaceVariant),
          title: Padding(
            padding: EdgeInsets.only(left: padding),
            child: Text(
              item.titleKey.tr,
              style: TextStyle(color: appTheme.black_900, fontSize: 16),
            ),
          ),
          trailing: Icon(
            Icons.arrow_forward_ios,
            size: 16,
            color: appTheme.onSurfaceVariant,
          ),
          onTap: () => _handleMenuItemTap(context, item),
        ),
      );
    }
  }

  void _handleMenuItemTap(BuildContext context, DashboardMenuItem item) {
    // Get valid context from navigator service before any navigation
    final validContext = NavigatorService.navigatorKey.currentContext;

    // Close the bottom sheet first for all actions
    Navigator.pop(context);

    // Handle navigation or action using valid context
    if (item.route != null) {
      NavigatorService.pushNamed(item.route!);
    } else if (item.action != null && validContext != null) {
      _handleAction(validContext, item.action!);
    }
  }

  void _handleAction(BuildContext context, String action) {
    switch (action) {
      case 'logout':
        // Show confirmation dialog before logout
        _showLogoutConfirmationDialog(context);
        break;
      case 'steg':
      case 'sonede':
      case 'topnet':
      case 'sta':
      case 'cnte':
        // Navigate to the unified bills hub (favorites + new payment)
        NavigatorService.pushNamed(AppRoutes.billsHubScreen);
        break;
      case 'recharge':
        // Phone recharge - not implemented yet
        _showNotImplementedDialog(context);
        break;
      case 'carte':
        // Card wallet loading - not implemented yet
        _showNotImplementedDialog(context);
        break;
      case 'reclamation':
        // Show reclamations list directly
        _showReclamationsList(context);
        break;
      case 'rib':
        // Show RIB - download and display PDF
        _showRibPdf(context);
        break;
      case 'extrait':
      case 'releves':
        // Account statement - download and display PDF
        _showRelevePdf(context);
        break;
      case 'cgu':
        NavigatorService.pushNamed(AppRoutes.termsConditionsScreen);
        break;
      case 'faq':
        NavigatorService.pushNamed(AppRoutes.accordionDocumentScreen);
        break;
      case 'assistance':
        _showAssistanceDialog(context);
        break;
      case 'apropos':
        _showAboutDialog(context);
        break;
      case 'pc':
        // Privacy policy
        NavigatorService.pushNamed(AppRoutes.termsConditionsScreen);
        break;
      default:
        _showNotImplementedDialog(context);
    }
  }

  /// Show RIB PDF
  Future<void> _showRibPdf(BuildContext context) async {
    try {
      final navigatorContext = NavigatorService.navigatorKey.currentContext;
      if (navigatorContext == null) {
        _showErrorDialog(context, 'Erreur de navigation');
        return;
      }

      // Get auth provider from the root navigator context
      final authProvider = Provider.of<AuthProvider>(
        navigatorContext,
        listen: false,
      );
      final telGestion = authProvider.currentPhoneNumber;

      if (telGestion == null || telGestion.isEmpty) {
        _showErrorDialog(context, 'Numéro de téléphone non disponible');
        return;
      }

      final pdfBytes = await authProvider.getRIB(telGestion, navigatorContext);

      if (pdfBytes != null && pdfBytes.isNotEmpty) {
        // Show PDF directly using PdfViewerScreen without print options
        Navigator.push(
          navigatorContext,
          MaterialPageRoute(
            builder: (context) =>
                PdfViewerScreen(pdfContent: pdfBytes, title: 'RIB'),
          ),
        );
      } else {
        _showErrorDialog(context, 'Impossible de charger le RIB');
      }
    } catch (e) {
      _showErrorDialog(context, 'Erreur lors du chargement du RIB: $e');
    }
  }

  /// Show Relevé PDF
  Future<void> _showRelevePdf(BuildContext context) async {
    try {
      final navigatorContext = NavigatorService.navigatorKey.currentContext;
      if (navigatorContext == null) {
        _showErrorDialog(context, 'Erreur de navigation');
        return;
      }

      // Get auth provider from the root navigator context
      final authProvider = Provider.of<AuthProvider>(
        navigatorContext,
        listen: false,
      );
      final telGestion = authProvider.currentPhoneNumber;

      if (telGestion == null || telGestion.isEmpty) {
        _showErrorDialog(context, 'Numéro de téléphone non disponible');
        return;
      }

      final pdfBytes = await authProvider.getReleve(
        telGestion,
        navigatorContext,
      );

      if (pdfBytes != null && pdfBytes.isNotEmpty) {
        // Show PDF directly using PdfViewerScreen without print options
        Navigator.push(
          navigatorContext,
          MaterialPageRoute(
            builder: (context) =>
                PdfViewerScreen(pdfContent: pdfBytes, title: 'Relevé'),
          ),
        );
      } else {
        _showErrorDialog(context, 'Impossible de charger le Relevé');
      }
    } catch (e) {
      _showErrorDialog(context, 'Erreur lors du chargement du Relevé: $e');
    }
  }

  /// Show loading dialog
  void _showLoadingDialog(BuildContext context, String message) {
    showDialog(
      context: context,
      barrierDismissible: false,
      builder: (context) => AlertDialog(
        content: Row(
          children: [
            CircularProgressIndicator(color: appTheme.primaryColor),
            SizedBox(width: 20),
            Text(message),
          ],
        ),
      ),
    );
  }

  /// Show error dialog
  void _showErrorDialog(BuildContext context, String message) {
    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        title: Text('Erreur'),
        content: Text(message),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context),
            child: Text('OK'),
          ),
        ],
      ),
    );
  }

  void _showNotImplementedDialog(BuildContext context) {
    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        title: Text('Information'),
        content: Text('Cette fonctionnalité sera disponible bientôt.'),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context),
            child: Text('OK'),
          ),
        ],
      ),
    );
  }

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
            "key_assistance".tr,
            style: TextStyle(color: appTheme.onSurface),
          ),
          content: Text(
            "msg_assistance".tr,
            style: TextStyle(fontSize: 14, color: appTheme.onSurfaceVariant),
          ),
          actions: <Widget>[
            TextButton(
              onPressed: () {
                Navigator.of(context).pop();
              },
              child: Text(
                "key_fermer".tr,
                style: TextStyle(color: appTheme.primaryColor),
              ),
            ),
          ],
        );
      },
    );
  }

  void _showAboutDialog(BuildContext context) {
    // Format the about message with version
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
            "key_apropos".tr,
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
                "key_fermer".tr,
                style: TextStyle(color: appTheme.primaryColor),
              ),
            ),
          ],
        );
      },
    );
  }

  /// Show logout confirmation dialog
  void _showLogoutConfirmationDialog(BuildContext context) {
    showDialog(
      context: context,
      builder: (BuildContext dialogContext) {
        return AlertDialog(
          backgroundColor: appTheme.surfaceColor,
          title: Text(
            'key_quitter'.tr,
            style: TextStyle(color: appTheme.onSurface),
          ),
          content: Text(
            'logout_confirm'.tr,
            style: TextStyle(color: appTheme.onSurfaceVariant),
          ),
          actions: <Widget>[
            TextButton(
              onPressed: () {
                Navigator.of(dialogContext).pop();
              },
              child: Text(
                'key_annuler'.tr,
                style: TextStyle(color: appTheme.primaryColor),
              ),
            ),
            ElevatedButton(
              style: ElevatedButton.styleFrom(
                backgroundColor: appTheme.primaryColor,
                foregroundColor: Colors.white,
              ),
              onPressed: () {
                Navigator.of(dialogContext).pop();
                // Perform logout
                context.read<AuthProvider>().logout();
                // Navigate to login screen
                NavigatorService.pushNamedAndRemoveUntil(
                  AppRoutes.loginPassPinScreen,
                  routePredicate: false,
                );
              },
              child: Text(
                'key_quitter'.tr,
                style: const TextStyle(color: Colors.white),
              ),
            ),
          ],
        );
      },
    );
  }

  /// Show reclamations list bottom sheet
  void _showReclamationsList(BuildContext context) async {
    // Show loading dialog
    showDialog(
      context: context,
      barrierDismissible: false,
      builder: (dialogContext) => Center(
        child: Container(
          padding: const EdgeInsets.all(20),
          decoration: BoxDecoration(
            color: Colors.white,
            borderRadius: BorderRadius.circular(10),
          ),
          child: CircularProgressIndicator(color: appTheme.primaryColor),
        ),
      ),
    );

    try {
      // Get the phone number
      final authProvider = Provider.of<AuthProvider>(context, listen: false);
      final phone = authProvider.currentPhoneNumber;

      if (phone == null || phone.isEmpty) {
        // Close loading dialog
        if (Navigator.canPop(context)) {
          Navigator.pop(context);
        }
        _showErrorDialog(context, 'Numéro de téléphone non disponible');
        return;
      }

      // Fetch reclamations
      final repository = ReclamationRepository();
      final reclamations = await repository.getReclamationsByTel(phone);

      // Close loading dialog
      if (Navigator.canPop(context)) {
        Navigator.pop(context);
      }

      if (reclamations.isEmpty) {
        _showErrorDialog(context, 'Aucune réclamation trouvée');
        return;
      }

      // Show reclamations list bottom sheet
      if (context.mounted) {
        _buildReclamationsListSheet(context, reclamations);
      }
    } catch (e) {
      // Close loading dialog
      if (Navigator.canPop(context)) {
        Navigator.pop(context);
      }
      _showErrorDialog(
        context,
        'Erreur lors du chargement des réclamations: $e',
      );
    }
  }

  /// Build the reclamations list bottom sheet
  void _buildReclamationsListSheet(
    BuildContext context,
    List<Reclam> reclamations,
  ) {
    showModalBottomSheet(
      context: context,
      isScrollControlled: true,
      backgroundColor: Colors.transparent,
      builder: (context) => Container(
        constraints: BoxConstraints(
          maxHeight: MediaQuery.of(context).size.height * 0.7,
        ),
        decoration: const BoxDecoration(
          color: Colors.white,
          borderRadius: BorderRadius.vertical(top: Radius.circular(20)),
        ),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            // Handle bar
            Container(
              margin: EdgeInsets.only(top: 12.h),
              width: 40.h,
              height: 4.h,
              decoration: BoxDecoration(
                color: appTheme.gray_300,
                borderRadius: BorderRadius.circular(2.h),
              ),
            ),
            // Title
            Padding(
              padding: EdgeInsets.all(16.h),
              child: Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [
                  Text(
                    'Mes réclamations',
                    style: TextStyleHelper.instance.title18SemiBoldSyne
                        .copyWith(color: appTheme.onBackground),
                  ),
                  IconButton(
                    onPressed: () => Navigator.pop(context),
                    icon: Icon(Icons.close, color: appTheme.gray_600),
                  ),
                ],
              ),
            ),
            // Reclamations list
            Flexible(
              child: ListView.separated(
                shrinkWrap: true,
                padding: EdgeInsets.symmetric(horizontal: 16.h, vertical: 8.h),
                itemCount: reclamations.length,
                separatorBuilder: (context, index) => SizedBox(height: 12.h),
                itemBuilder: (context, index) {
                  final reclamation = reclamations[index];
                  return _buildReclamationItem(context, reclamation);
                },
              ),
            ),
            SizedBox(height: 16.h),
          ],
        ),
      ),
    );
  }

  /// Build a single reclamation item
  Widget _buildReclamationItem(BuildContext context, Reclam reclamation) {
    return GestureDetector(
      onTap: () {
        Navigator.pop(context);
        ReclamationDetailsDialog.show(context, reclamation);
      },
      child: Container(
        padding: EdgeInsets.all(16.h),
        decoration: BoxDecoration(
          color: appTheme.white_A700,
          borderRadius: BorderRadius.circular(12.h),
          border: Border.all(color: appTheme.gray_200),
        ),
        child: Row(
          children: [
            Container(
              padding: EdgeInsets.all(8.h),
              decoration: BoxDecoration(
                color: appTheme.primaryColor.withOpacity(0.1),
                borderRadius: BorderRadius.circular(8.h),
              ),
              child: Icon(
                Icons.report_problem_outlined,
                color: appTheme.primaryColor,
                size: 20.h,
              ),
            ),
            SizedBox(width: 12.h),
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    reclamation.reclamNo ?? 'Réclamation',
                    style: TextStyle(
                      fontSize: 14.fSize,
                      fontWeight: FontWeight.w600,
                      color: appTheme.onBackground,
                    ),
                  ),
                  SizedBox(height: 4.h),
                  Text(
                    reclamation.transRef ?? '',
                    style: TextStyle(
                      fontSize: 12.fSize,
                      color: appTheme.gray_600,
                    ),
                  ),
                  if (reclamation.reclamEmisDate != null) ...[
                    SizedBox(height: 4.h),
                    Text(
                      'Du ${reclamation.reclamEmisDate!.day.toString().padLeft(2, '0')}/${reclamation.reclamEmisDate!.month.toString().padLeft(2, '0')}/${reclamation.reclamEmisDate!.year}',
                      style: TextStyle(
                        fontSize: 11.fSize,
                        color: appTheme.gray_500,
                      ),
                    ),
                  ],
                ],
              ),
            ),
            Icon(Icons.chevron_right, color: appTheme.gray_400, size: 20.h),
          ],
        ),
      ),
    );
  }

  /// Show the dashboard menu as a modal bottom sheet
  static void show(BuildContext context) {
    showModalBottomSheet(
      isScrollControlled: true,
      context: context,
      backgroundColor: Colors.transparent,
      builder: (context) => const DashboardMenuWidget(),
    );
  }
}
