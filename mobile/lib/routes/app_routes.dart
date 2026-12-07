import 'dart:typed_data';
import 'package:millime/enrol/pdf_viewer_screen/pdf_viewer_screen.dart';
import 'package:millime/enrol/transaction_detail_screen/transaction_detail_screen.dart';
import 'package:millime/enrol/transaction_detail_screen/models/transaction_detail_model.dart';
import 'package:millime/enrol/transaction_detail_screen/provider/transaction_detail_provider.dart';

import 'package:millime/features/auth/login_pass_pin_screen/login_pass_pin_screen.dart';
import 'package:millime/enrol/account_level_selection_screen/account_level_selection_screen.dart';
import 'package:millime/enrol/account_type_selection_screen/account_type_pers_selection_screen.dart';
import 'package:millime/features/bill_payment_selection_screen/bill_payment_selection_screen.dart';
import 'package:millime/features/bills_hub/screens/bills_hub_screen.dart';
import 'package:millime/features/favorites_screen/screens/facturiers_list_screen.dart';
import 'package:millime/features/favorites_screen/screens/facturiers_favorites_screen.dart';
import 'package:millime/features/profile/compte_wallet/presentation/screens/compte_wallet_screen.dart';
import 'package:millime/features/services_screen/services_list_screen.dart';
import 'package:millime/enrol/identity_verification_titu_pp_screen/identity_verification_screen.dart';
import 'package:millime/enrol/identity_verification_mand_screen/identity_verification_mand_screen.dart';
import 'package:millime/enrol/identity_verification_pm_screen/identity_verification_pm_screen.dart';

import 'package:millime/features/auth/password_update_screen/password_update_screen.dart';
import 'package:millime/enrol/otp_screen/otp_screen.dart';
import 'package:millime/enrol/wallet_setup_confirmation_screen/wallet_setup_confirmation_screen.dart';
import 'package:flutter/material.dart';
import 'package:millime/features/profile/profile_screen.dart';
import 'package:millime/features/profile/infos/infos_screen.dart';
import 'package:millime/features/profile/fiche_client/fiche_client_screen.dart';
import 'package:millime/features/profile/indicateurs/indicateurs_screen.dart';
import 'package:millime/features/profile/update_password/profile_update_password_screen.dart';
import 'package:millime/features/profile/gestion_pin/gestion_pin_screen.dart';
import 'package:millime/features/transactions/cashout/cashout_screen.dart';
import 'package:millime/features/transactions/cashout_otp/cashout_otp_screen.dart';
import 'package:millime/features/transactions/common/recu/recu_screen.dart';
import 'package:millime/features/transactions/common/recu/recu_model.dart';
import 'package:millime/features/transactions/paiement/invoice_selection_screen.dart';
import 'package:millime/features/transactions/virement/virement_screen.dart';
import 'package:millime/features/transactions/paiement/paiement_screen.dart';
import 'package:millime/features/transactions/merchant_pay/merchant_qr_scanner_screen.dart';
import 'package:millime/features/transactions/merchant_pay/merchant_qr_generator_screen.dart';
import 'package:provider/provider.dart';
import '../features/account_dashboard_screen/account_dashboard_screen.dart';
import '../enrol/accordion_document_screen/terms_conditions_screen.dart';
import '../enrol/accordion_document_screen/terms_conditions_screen_v2.dart';
import '../enrol/accordion_document_screen/accordion_document_wrapper_screen.dart';
import '../enrol/accordion_document_screen/provider/terms_conditions_provider.dart';
import '../enrol/personal_informations_screen/personal_informations_screen.dart';
import '../enrol/personal_informations_mand_screen/personal_informations_mand_screen.dart';
import '../enrol/pm_informations_screen/pm_informations_screen.dart';
import '../enrol/transactions_list_screen/transactions_list_screen.dart';
import '../features/notifications_list_screen/notifications_list_screen.dart';
import '../features/transactions/transfert/transfert_screen.dart';

import '../enrol/account_recovery_screen/account_recovery_screen.dart';
import '../enrol/millime_settings/millime_settings.dart';
import '../enrol/millime_settings/language_selection_screen.dart';
import '../enrol/assistance_screen/assistance_screen.dart';
import '../enrol/about_screen/about_screen.dart';

import '../enrol/fin_enrol/fin_enrol.dart';
import '../enrol/onboarding/on_boarding.dart';

import '../enrol/app_navigation_screen/app_navigation_screen.dart';

class AppRoutes {
  static const String cashoutOtpScreen = '/cashout_otp_screen';

  static const String identityVerificationScreen =
      '/identity_verification_screen';
  static const String identityVerificationMandScreen =
      '/identity_verification_mand_screen';
  static const String identityVerificationPmScreen =
      '/identity_verification_pm_screen';

  static const String accountTypeSelectionScreen =
      '/account_type_selection_screen';
  static const String accountLevelSelectionScreen =
      '/account_level_selection_screen';

  static const String otpScreen = '/otp_screen';

  // static const String accountOpeningPage = '/account_opening_screen';

  static const String accountDashboardScreen = '/account_dashboard_screen';

  static const String appNavigationScreen = '/app_navigation_screen';

  static const String facturiersListScreen = '/facturiers_list_screen';
  static const String facturiersFavoritesScreen =
      '/facturiers_favorites_screen';
  static const String servicesListScreen = '/services_list_screen';

  static const String billPaymentSelectionScreen =
      '/bill_payment_selection_screen';
  static const String billsHubScreen = '/bills_hub_screen';

  static const String transferScreen = '/transfer_screen';
  static const String cashoutScreen = '/cashout_screen';
  static const String walletSetupConfirmationScreen =
      '/wallet_setup_confirmation_screen';
  static const String termsConditionsScreen = '/terms_conditions_screen';
  static const String termsConditionsScreenV2 = '/terms_conditions_screen_v2';
  static const String accordionDocumentScreen = '/accordion_document_screen';
  static const String personalInformationsScreen =
      '/personal_informations_screen';
  static const String pmInformationsScreen = '/pm_informations_screen';

  static const String personalInformationsMandScreen =
      '/personal_informations_mand_screen';

  static const String accountRecoveryScreen = '/account_recovery_screen';
  static const String loginScreen = '/login_screen';
  static const String passwordUpdateScreen = '/password_update_screen';
  static const String finEnrolScreen = '/fin_enrol_screen';
  static const String millimeSettingsScreen = '/millime_settings_screen';
  static const String languageSelectionScreen = '/language_selection_screen';
  static const String transactionsListScreen = '/transactions_list_screen';
  static const String notificationsListScreen = '/notifs';
  static const String onboardingScreen = '/onboarding_screen';

  static const String loginPassPinScreen = '/login_pass_pin_screen';

  static const String initialRoute = '/';

  static String receiptScreen = '/receipt_screen';
  static const String invoiceSelectionScreen = '/invoice_selection_screen';
  static const String virementScreen = '/virement_screen';
  static const String paiementScreen = '/paiement_screen';
  static const String merchantQrScannerScreen = '/merchant_qr_scanner_screen';
  static const String merchantQrGeneratorScreen =
      '/merchant_qr_generator_screen';
  static const String transactionDetailScreen = '/transaction_detail_screen';

  static const String profileScreen = '/profile_screen';
  static const String infosScreen = '/infos_screen';
  static const String ficheClientScreen = '/fiche_client_screen';
  static const String profileUpdatePasswordScreen =
      '/profile_update_password_screen';
  static const String gestionPinScreen = '/gestion_pin_screen';
  static const String assistanceScreen = '/assistance_screen';
  static const String aboutScreen = '/about_screen';
  static const String pdfViewerScreen = '/pdf_viewer_screen';
  static const String compteWalletScreen = '/compte_wallet_screen';
  static const String indicateursScreen = '/indicateurs_screen';

  //account_dashboard_screen  account_opening_screen  app_navigation_screen  bill_payment_selection_screen  wallet_setup_confirmation_screen

  static Map<String, WidgetBuilder> get routes => {
    ///onTapScreenTitle: () => onTapDialogTitle(context,  WalletSetupConfirmationScreen.builder(context))
    compteWalletScreen: CompteWalletScreen.builder,
    indicateursScreen: IndicateursScreen.builder,
    profileScreen: ProfileScreen.builder,

    infosScreen: InfosScreen.builder,

    ficheClientScreen: FicheClientScreen.builder,

    profileUpdatePasswordScreen: ProfileUpdatePasswordScreen.builder,

    gestionPinScreen: GestionPinScreen.builder,

    cashoutOtpScreen: OtpWithdrawalScreen.builder,

    cashoutScreen: CashoutScreen.builder,
    loginPassPinScreen: LoginPassPinScreen.builder,
    loginScreen: LoginPassPinScreen.builder,

    accountTypeSelectionScreen: AccountTypePersSelectionScreen.builder,

    billPaymentSelectionScreen: BillPaymentSelectionScreen.builder,
    billsHubScreen: BillsHubScreen.builder,

    transferScreen: TransferScreen.builder,

    walletSetupConfirmationScreen: WalletSetupConfirmationScreen.builder,
    accountLevelSelectionScreen: AccountLevelSelectionScreen.builder,

    appNavigationScreen: AppNavigationScreen.builder,
    initialRoute: LoginPassPinScreen.builder,

    //initialRoute: IdentityVerificationScreen.builder,

    //initialRoute: AppNavigationScreen.builder,
    termsConditionsScreen: TermsConditionsScreen.builder,
    termsConditionsScreenV2: TermsConditionsScreenV2.builder,
    accordionDocumentScreen: AccordionDocumentWrapperScreen.builder,
    otpScreen: (context) => ChangeNotifierProvider<TermsConditionsProvider>(
      create: (context) => TermsConditionsProvider(),
      child: OtpVerificationPage.builder(context),
    ),

    personalInformationsScreen: PersonalInformationsScreen.builder,
    pmInformationsScreen: PmInformationsScreen.builder,
    personalInformationsMandScreen: PersonalInformationsMandScreen.builder,

    identityVerificationScreen: IdentityVerificationScreen.builder,
    identityVerificationMandScreen: IdentityVerificationMandScreen.builder,
    identityVerificationPmScreen: IdentityVerificationPmScreen.builder,

    accountRecoveryScreen: (context) => AccountRecoveryScreen(),
    passwordUpdateScreen: PasswordUpdateScreen.builder,
    finEnrolScreen: (context) => EnrollmentSuccessScreen(),
    millimeSettingsScreen: MillimeSettings.builder,
    languageSelectionScreen: LanguageSelectionScreen.builder,
    onboardingScreen: (context) => OnboardingScreen(),

    // accountOpeningPage: (context) => AccountOpeningPage(),
    accountDashboardScreen: AccountDashboardScreen.builder,
    receiptScreen: (context) {
      try {
        final args = ModalRoute.of(context)?.settings.arguments;
        debugPrint('ReceiptScreen route: args = $args');
        if (args is ReceiptModel) {
          return ReceiptPage(data: args);
        } else {
          debugPrint(
            'ReceiptScreen route: args is not ReceiptModel, got: ${args?.runtimeType}',
          );
          return const Scaffold(body: Center(child: Text('Invalid arguments')));
        }
      } catch (e, stack) {
        debugPrint('ReceiptScreen route error: $e');
        debugPrint('ReceiptScreen route stack: $stack');
        return Scaffold(body: Center(child: Text('Error: $e')));
      }
    },
    invoiceSelectionScreen: InvoiceSelectionScreen.builder,
    paiementScreen: PaiementScreen.builder,
    merchantQrScannerScreen: MerchantQrScannerScreen.builder,
    merchantQrGeneratorScreen: MerchantQrGeneratorScreen.builder,
    transactionDetailScreen: (context) {
      final detailModel =
          ModalRoute.of(context)!.settings.arguments as TransactionDetailModel;
      return TransactionDetailScreen.builder(context, detailModel);
    },
    virementScreen: VirementScreen.builder,
    facturiersListScreen: FacturiersListScreen.builder,
    facturiersFavoritesScreen: FacturiersFavoritesScreen.builder,
    servicesListScreen: ServicesListScreen.builder,
    transactionsListScreen: TransactionsListScreen.builder,
    notificationsListScreen: NotificationsListScreen.builder,
    assistanceScreen: AssistanceScreen.builder,
    aboutScreen: AboutScreen.builder,
    pdfViewerScreen: (context) {
      try {
        final args =
            ModalRoute.of(context)?.settings.arguments as Map<String, dynamic>?;
        if (args != null &&
            args['title'] != null &&
            args['pdfContent'] != null) {
          return PdfViewerScreen(
            title: args['title'] as String,
            pdfContent: args['pdfContent'] as Uint8List,
          );
        } else {
          return const Scaffold(body: Center(child: Text('Invalid arguments')));
        }
      } catch (e, stack) {
        debugPrint('PdfViewerScreen route error: $e');
        return Scaffold(body: Center(child: Text('Error: $e')));
      }
    },
  };
}
