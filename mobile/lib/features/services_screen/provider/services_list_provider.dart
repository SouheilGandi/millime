import 'package:flutter/material.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';

import '../../../core/app_export.dart';

import '../models/services_list_model.dart';

class ServicesListProvider extends ChangeNotifier {
  ServicesListModel servicesListModel = ServicesListModel();
  bool _isMerchant = false;

  // Demo flag for testing merchant functionality - set to true to simulate merchant user
  static const bool merchantDemo = true;

  bool get isMerchant => _isMerchant;

  void initialize(BuildContext context) {
    _checkMerchantStatus(context);
    _initializeServiceItems();
    notifyListeners();
  }

  /// Check if user is a merchant (Personne Morale with pmMatriculeFiscal)
  /// If merchantDemo is true, user is treated as merchant for testing
  void _checkMerchantStatus(BuildContext context) {
    // If demo mode is enabled, always treat as merchant
    if (merchantDemo) {
      _isMerchant = true;
      return;
    }

    try {
      final authProvider = context.read<AuthProvider>();
      final userAccount = authProvider.userAccount;

      if (userAccount != null) {
        final personneMTitu = userAccount['personneMTitu'];
        _isMerchant =
            personneMTitu != null &&
            personneMTitu['pmMatriculeFiscal'] != null &&
            personneMTitu['pmMatriculeFiscal'].toString().isNotEmpty;
      } else {
        _isMerchant = false;
      }
    } catch (e) {
      _isMerchant = false;
    }
  }

  void _initializeServiceItems() {
    // QR Code services:
    // For merchants: show both "Mon QR" (generator) and "Scanner" (scanner)
    // For non-merchants: show only "Scanner" (scanner)

    servicesListModel.serviceItems = [
      ServiceItemModel(
        id: 'transfer',
        title: 'TRANFOND'.tr,
        description: 'Envoyer de l\'argent',
        icon: ImageConstant.moneyTransfer,
        iconWidth: 70,
        iconHeight: 76,
      ),
      ServiceItemModel(
        id: 'retrait',
        title: 'key_retrait'.tr,
        description: 'Retirer de l\'argent',
        icon: ImageConstant.cashWidhdrawal,
        iconWidth: 66,
        iconHeight: 72,
      ),
      ServiceItemModel(
        id: 'recharge',
        title: 'key_recharche'.tr,
        description: 'Recharger votre compte',
        icon: ImageConstant.topUp,
        iconWidth: 80,
        iconHeight: 80,
      ),
      ServiceItemModel(
        id: 'carte_wallet',
        title: 'key_carteWallet'.tr,
        description: 'Gérer votre carte',
        icon2: Icons.credit_card,
        iconWidth: 64,
        iconHeight: 62,
      ),
      ServiceItemModel(
        id: 'factures',
        title: 'Factures',
        description: 'Payer vos factures',
        icon2: Icons.receipt_long_sharp,
        iconWidth: 66,
        iconHeight: 72,
      ),
    ];

    // Add QR Code entries based on merchant status
    if (_isMerchant) {
      // For merchants: show both options
      servicesListModel.serviceItems!.add(
        ServiceItemModel(
          id: 'qr_generate',
          title: 'Mon QR Code',
          description: 'Générer mon QR code',
          icon2: Icons.qr_code,
          iconWidth: 66,
          iconHeight: 72,
        ),
      );
      servicesListModel.serviceItems!.add(
        ServiceItemModel(
          id: 'qr_scan',
          title: 'Scanner QR',
          description: 'Scanner un QR code',
          icon2: Icons.qr_code_scanner,
          iconWidth: 66,
          iconHeight: 72,
        ),
      );
    } else {
      // For non-merchants: show only scanner
      servicesListModel.serviceItems!.add(
        ServiceItemModel(
          id: 'qr_scan',
          title: 'QR Code',
          description: 'Scanner un QR code',
          icon: ImageConstant.imgQrcode,
          iconWidth: 66,
          iconHeight: 72,
        ),
      );
    }

    // Add remaining services
    servicesListModel.serviceItems!.addAll([
      ServiceItemModel(
        id: 'paiement',
        title: 'Paiement',
        description: 'Payer un marchand',
        icon2: Icons.currency_exchange,
        iconWidth: 66,
        iconHeight: 72,
      ),
      ServiceItemModel(
        id: 'virement',
        title: 'Virement',
        description: 'Effectuer un virement',
        icon2: Icons.send_to_mobile_outlined,
        iconWidth: 66,
        iconHeight: 72,
      ),
      ServiceItemModel(
        id: 'prelevement',
        title: 'Prelevement',
        description: 'Effectuer un virement',
        icon: ImageConstant.prelevement,
        iconWidth: 66,
        iconHeight: 72,
      ),
    ]);
  }

  void onServiceTapped(String serviceId, BuildContext context) {
    // Navigate based on service type
    switch (serviceId) {
      case 'transfer':
        NavigatorService.pushNamed(AppRoutes.transferScreen);
        break;
      case 'retrait':
        NavigatorService.pushNamed(AppRoutes.cashoutScreen);
        break;
      case 'factures':
        NavigatorService.pushNamed(AppRoutes.billPaymentSelectionScreen);
        break;
      case 'qr_generate':
        // Merchant generates QR code to receive payments
        NavigatorService.pushNamed(AppRoutes.merchantQrGeneratorScreen);
        break;
      case 'qr_scan':
        // Scan QR code to pay merchants
        NavigatorService.pushNamed(AppRoutes.merchantQrScannerScreen);
        break;
      case 'virement':
        NavigatorService.pushNamed(AppRoutes.virementScreen);
        break;
      case 'paiement':
        NavigatorService.pushNamed(AppRoutes.paiementScreen);
        break;
      case 'prelevement':
        break;
      default:
        debugPrint('Selected service: $serviceId');
    }
    notifyListeners();
  }
}
