import 'dart:async';
import 'dart:io';

import 'dart:typed_data';
import 'dart:math';

import 'dart:convert';
import 'package:flutter/foundation.dart';
import 'package:flutter/material.dart';
import 'package:intl/intl.dart';
import 'package:millime/core/build_info.dart';
import 'package:path_provider/path_provider.dart';

import '../../../core/app_export.dart';
import '../../../core/utils/image_constant.dart';
import '../../../core/provider/auth_provider.dart';
import '../../../core/providers/transaction_provider.dart';
import '../../../core/repositories/reclamation_repository.dart';
import '../../../localizationMillime/localization/app_localization.dart';
import '../../../models/transaction.dart';
import '../../../models/reclam.dart' as reclamodel;
import '../../../models/notif.dart' as models;
import '../../transactions/paiement/constants.dart';
import '../../transactions/common/recu/recu_model.dart';
import '../../../widgets/bottom_app_bar/custom_bottom_app_bar.dart';
import '../models/account_dashboard_model.dart';
import '../models/service_item_model.dart';
import '../models/transaction_item_model.dart';
import '../widgets/dashboard_menu_widget.dart';
import '../../../enrol/transaction_detail_screen/models/transaction_detail_model.dart';

class AccountDashboardProvider extends ChangeNotifier {
  AccountDashboardModel accountDashboardModel = AccountDashboardModel();
  int selectedBottomBarIndex = 0;
  List<CustomBottomAppBarItem> bottomBarItems = [];
  late AuthProvider _authProvider;

  // Reclamations list for checking if transactions have reclamations
  List<reclamodel.Reclam> _reclamations = [];

  // Count of saved bills (favoris) — drives the bottom-bar "Factures" badge.
  int _favorisCount = 0;
  int get favorisCount => _favorisCount;

  void initialize(BuildContext context) async {
    _initializeServiceItems();
    _initializeBottomBarItems();
    _authProvider = context.read<AuthProvider>();
    await _authProvider.refreshAccount();
    _fetchAccountBalance();

    _fetchAccountBalance();
    _fetchRecentTransactions();
    _loadReclamations();
    _loadFavorisCount();
    _initAvatarAndBell();
    notifyListeners();
  }

  bool _isSyncing = false;

  Future<void> syncDashboard() async {
    if (_isSyncing) return;
    _isSyncing = true;

    try {
      await _authProvider.refreshAccount();
      _fetchAccountBalance();
      await _fetchRecentTransactions();
      await _loadReclamations();
      await _loadFavorisCount();
      notifyListeners();
    } finally {
      _isSyncing = false;
    }
  }

  /// Public hook so the dashboard can refresh the count after returning from
  /// the Bills Hub (e.g. user added/removed a favori).
  Future<void> refreshFavorisCount() => _loadFavorisCount();

  /// Count favoris across all known facturiers. Five parallel calls, kept
  /// intentionally simple — the backend's /favori/byrib requires the
  /// `facturier` query param.
  Future<void> _loadFavorisCount() async {
    try {
      final rib = _authProvider.compteValue?['compteRib'] ??
          _authProvider.userAccount?['compteRib'] ??
          '';
      if (rib.isEmpty) {
        _favorisCount = 0;
        notifyListeners();
        return;
      }

      const facturierCodes = ['701', '502', '600', '003', '004'];
      final counts = await Future.wait(
        facturierCodes.map((code) => _countFavorisFor(rib, code)),
      );
      _favorisCount = counts.fold<int>(0, (sum, n) => sum + n);
      notifyListeners();
    } catch (e) {
      debugPrint('Error loading favoris count: $e');
    }
  }

  Future<int> _countFavorisFor(String rib, String facturierCode) async {
    try {
      final uri = Uri.http(
        '$backendServer${BackendServerConstants.developmentPort}',
        '/favori/byrib',
        {'rib': rib, 'facturier': facturierCode},
      );
      final response = await _authProvider.httpClientWrapper.getUrl(
        uri.toString(),
      );
      if (response.statusCode != 200) return 0;
      final body = response.body.isNotEmpty
          ? response.body
          : utf8.decode(response.bodyBytes);
      if (body.isEmpty) return 0;
      final List<dynamic> json = jsonDecode(body);
      return json.length;
    } catch (_) {
      return 0;
    }
  }

  /// Load reclamations for the current user
  Future<void> _loadReclamations() async {
    try {
      final phone = _authProvider.currentPhoneNumber;
      if (phone == null || phone.isEmpty) {
        return;
      }

      final repository = ReclamationRepository();
      _reclamations = await repository.getReclamationsByTel(phone);
    } catch (e) {
      print('Error loading reclamations: $e');
    }
  }

  /// Check if a transaction has a reclamation
  bool _hasReclamation(String? transactionRef) {
    if (transactionRef == null || transactionRef.isEmpty) {
      return false;
    }

    for (final reclamation in _reclamations) {
      if (reclamation.transRef != null &&
          reclamation.transRef == transactionRef) {
        return true;
      }
    }
    return false;
  }

  /// Get reclamation by transaction reference
  /// Returns the reclamation object if found, null otherwise
  reclamodel.Reclam? _getReclamationByTransactionRef(String? transactionRef) {
    if (transactionRef == null || transactionRef.isEmpty) {
      return null;
    }

    for (final reclamation in _reclamations) {
      if (reclamation.transRef != null &&
          reclamation.transRef == transactionRef) {
        return reclamation;
      }
    }
    return null;
  }

  /// Get reclamation by transaction reference (public)
  /// Returns the reclamation object if found, null otherwise
  reclamodel.Reclam? getReclamationByTransactionRef(String? transactionRef) {
    return _getReclamationByTransactionRef(transactionRef);
  }

  /// Get reclamation by its number (for reclamation items in the list)
  /// Returns the reclamation object if found, null otherwise
  reclamodel.Reclam? getReclamationByReclamNo(String? reclamNo) {
    if (reclamNo == null || reclamNo.isEmpty) {
      return null;
    }

    for (final reclamation in _reclamations) {
      if (reclamation.reclamNo != null && reclamation.reclamNo == reclamNo) {
        return reclamation;
      }
    }
    return null;
  }

  void _fetchAccountBalance() {
    final userAccount = _authProvider.userAccount;

    debugPrint('[BALANCE DEBUG] userAccount = $userAccount');

    if (userAccount == null) {
      debugPrint('[BALANCE DEBUG] userAccount is null');
      accountDashboardModel.balance = 0.0;
      accountDashboardModel.currencyCode = "TND";
      accountDashboardModel.currencyDecimalPlaces = 3;
      accountDashboardModel.isBalanceHidden = false;
      notifyListeners();
      return;
    }

    try {
      final rawSolde = userAccount['compteSolde'];
      debugPrint('[BALANCE DEBUG] rawSolde = $rawSolde');
      debugPrint('[BALANCE DEBUG] rawSolde type = ${rawSolde.runtimeType}');

      final deviseNbrDec = _authProvider.deviseNbrDec;
      final deviseCodeAlpha = _authProvider.deviseCodeAlpha;

      final actualBalance = rawSolde / (pow(10, deviseNbrDec));

      debugPrint('[BALANCE DEBUG] deviseNbrDec = $deviseNbrDec');
      debugPrint('[BALANCE DEBUG] actualBalance = $actualBalance');

      accountDashboardModel.balance = actualBalance;
      accountDashboardModel.currencyCode = deviseCodeAlpha;
      accountDashboardModel.currencyDecimalPlaces = deviseNbrDec;
      accountDashboardModel.isBalanceHidden = false;
      notifyListeners();
    } catch (e, st) {
      debugPrint('[BALANCE DEBUG] Error calculating balance: $e');
      debugPrint('$st');

      accountDashboardModel.balance = 0.0;
      accountDashboardModel.currencyCode = "TND";
      accountDashboardModel.currencyDecimalPlaces = 3;
      accountDashboardModel.isBalanceHidden = false;
      notifyListeners();
    }
  }

  bool toggleBalanceVisibility() {
    accountDashboardModel.isBalanceHidden =
        !(accountDashboardModel.isBalanceHidden ?? false);
    notifyListeners();
    return accountDashboardModel.isBalanceHidden!;
  }

  Future<void> refresh() async {
    await syncDashboard();
  }

  /// Refresh avatar immediately
  Future<void> refreshAvatarImmediately() async {
    // Check if avatar was changed from Profile screen
    print(
      '[DEBUG] refreshAvatarImmediately called, avatarChanged=${AuthProvider.avatarChanged}',
    );
    if (AuthProvider.avatarChanged) {
      // Reset the flag
      AuthProvider.avatarChanged = false;
      print('[DEBUG] Avatar changed flag detected, will refresh avatar');
    }
    await _initAvatarAndBell();
  }

  /// Manually trigger refresh - can be called from other screens
  void requestRefresh() {
    refresh();
  }

  /// Refresh transactions from notification
  /// Called when a notification indicates backend changes
  /// Fetches ALL transactions from API instead of just adding one
  Future<void> refreshTransactions() async {
    await _fetchRecentTransactions();
  }

  Future<void> _initAvatarAndBell() async {
    try {
      print('[DEBUG] _initAvatarAndBell called');

      // Get documents directory (internal storage - always accessible)
      // Note: We use app internal storage (getApplicationDocumentsDirectory) which doesn't require storage permissions
      final directory = await getApplicationDocumentsDirectory();

      // Wait for user account data
      await Future.delayed(
        Duration(milliseconds: 500),
      ); // Wait for account to load

      if (_authProvider.userAccount != null) {
        // First try to load from phone-based avatar (used by ProfileProvider)
        // Now uses app internal storage (getApplicationDocumentsDirectory) instead of external storage
        final phoneNumber = _authProvider.currentPhoneNumber;
        print('[DEBUG] Phone number for avatar: $phoneNumber');
        if (phoneNumber != null && phoneNumber.isNotEmpty) {
          final phoneAvatarPath = '${directory.path}/${phoneNumber}_avatar.png';
          print('[DEBUG] Checking phone avatar at: $phoneAvatarPath');
          final phoneAvatarFile = File(phoneAvatarPath);

          if (await phoneAvatarFile.exists()) {
            print('[DEBUG] Phone avatar file exists, loading...');
            try {
              final bytes = await phoneAvatarFile.readAsBytes();
              accountDashboardModel.userAvatar = bytes;
              notifyListeners();
              print('[DEBUG] Phone avatar loaded successfully');
              return; // Found phone-based avatar, no need to check CIN-based
            } catch (e) {
              print('[DEBUG] Error reading phone avatar: $e');
            }
          } else {
            print('[DEBUG] Phone avatar file does NOT exist');
          }
        }

        // Then try CIN-based avatar (legacy location)
        final cin =
            _authProvider.userAccount['personnePMand']['ppNoPieceIdentite'];
        if (cin != null) {
          final avatarPath = '${directory.path}/avatar_$cin.png';
          final avatarFile = File(avatarPath);

          // Try loading from local storage
          if (await avatarFile.exists()) {
            try {
              final bytes = await avatarFile.readAsBytes();
              accountDashboardModel.userAvatar = bytes;
              notifyListeners();
            } catch (e) {
              // Error reading avatar
            }
          } else {
            // Fetch from API
            final doc = await _authProvider.fetchDocInYByNoPieceIdentite(
              cin,
              'TNCIN',
              'P',
              'SELFIE',
            );

            if (doc != null && doc.docInYImageScan != null) {
              final bytes = base64.decode(doc.docInYImageScan!);
              await avatarFile.writeAsBytes(bytes);
              accountDashboardModel.userAvatar = bytes;
              notifyListeners();
            }
          }
        }
      }

      // Initialize notifications
      await _refreshNotificationsBell();
    } catch (e) {
      debugPrint('Error initializing avatar and notifications: $e');
    }
  }

  Future<void> _refreshNotificationsBell() async {
    try {
      // TODO: Implement notifications fetching logic
      // For now, set a dummy value
      accountDashboardModel.unreadNotificationsCount = 3;
      notifyListeners();
    } catch (e) {
      print('Error refreshing notifications: $e');
    }
  }

  void _initializeServiceItems() {
    accountDashboardModel.serviceItems = [
      ServiceItemModel(
        icon: ImageConstant.moneyTransfer,
        title: 'key_trans'.tr,
        id: '31:204',
      ),
      ServiceItemModel(
        icon: ImageConstant.cashWidhdrawal,
        title: 'key_retrait'.tr,
        id: '31:199',
      ),
      ServiceItemModel(
        icon: ImageConstant.topUp,
        title: 'key_recharche'.tr,
        id: '31:209',
      ),
      ServiceItemModel(
        icon2: Icons.credit_card,
        title: 'key_carteWallet'.tr,
        id: '31_95_272_331_70_70',
      ),
      // "Factures" tile removed — now reachable via the bottom-bar "Factures" tab
      // (no duplicate access path).
      //todo add the titles to the tr files and use tr here instead of hardcoded strings
      ServiceItemModel(
        id: '31:211',
        title: 'key_monQrCode'.tr,
        icon2: Icons.qr_code,
      ),
      ServiceItemModel(
        id: '31:212',
        title: 'key_scannerQrCode'.tr,
        icon2: Icons.qr_code_scanner,
      ),
      ServiceItemModel(
        id: '31.213',
        title: 'key_op_paiement'.tr,
        icon2: Icons.currency_exchange,
      ),
      ServiceItemModel(
        id: '31:214',
        title: 'key_virem'.tr,
        icon2: Icons.send_to_mobile_outlined,
      ),
      ServiceItemModel(
        id: '31:215',
        title: 'Prelevement',
        icon: ImageConstant.prelevement,
      ),
    ];
  }

  void onServiceItemTap(ServiceItemModel serviceItem) {
    // Handle service item tap using ID instead of translated title
    // ID is consistent across languages: Transfer='31:204', Retrait='31:199'
    if (serviceItem.id == '31:204') {
      NavigatorService.pushNamed(AppRoutes.transferScreen);
    } else if (serviceItem.id == '31:199') {
      NavigatorService.pushNamed(AppRoutes.cashoutScreen);
    } else if (serviceItem.id == '31:209') {
      // Recharge - navigate to appropriate screen
    } else if (serviceItem.id == '31_95_272_331_70_70') {
      // Carte Wallet - navigate to appropriate screen
    } else if (serviceItem.id == '31:210') {
      NavigatorService.pushNamed(AppRoutes.billsHubScreen);
    } else if (serviceItem.id == '31:211') {
      NavigatorService.pushNamed(AppRoutes.merchantQrGeneratorScreen);
    } else if (serviceItem.id == '31:212') {
      NavigatorService.pushNamed(AppRoutes.merchantQrScannerScreen);
    } else if (serviceItem.id == '31.213') {
      NavigatorService.pushNamed(AppRoutes.paiementScreen);
    } else if (serviceItem.id == '31:214') {
      NavigatorService.pushNamed(AppRoutes.virementScreen);
    } else if (serviceItem.id == '31:215') {
      //todo navigation to the prelevement screen
    }
    //  NavigatorService.pushNamed(AppRoutes.billPaymentSelectionScreen);

    notifyListeners();
  }

  /// Fetch recent transactions from API and transform them
  Future<void> _fetchRecentTransactions() async {
    try {
      final phone = _authProvider.currentPhoneNumber;
      if (phone == null || phone.isEmpty) {
        _initializeEmptyTransactions();
        return;
      }

      final transactions = await _authProvider.getRecentTransactions(phone);
      if (transactions == null || transactions.isEmpty) {
        _initializeEmptyTransactions();
        return;
      }

      // Sort by date (most recent first) and take 2
      transactions.sort((a, b) {
        final dateA = _parseDate(a.paymentDatetime ?? '');
        final dateB = _parseDate(b.paymentDatetime ?? '');
        return dateB.compareTo(dateA);
      });

      final recentTrans = transactions.take(2).toList();

      // Transform to TransactionItemModel
      accountDashboardModel.transactionItems = recentTrans.map((trans) {
        return _transformToTransactionItem(trans);
      }).toList();

      notifyListeners();
    } catch (e) {
      _initializeEmptyTransactions();
    }
  }

  /// Transform Transaction model to TransactionItemModel
  TransactionItemModel _transformToTransactionItem(Transaction trans) {
    final deviseNbrDec = _authProvider.deviseNbrDec;
    final deviseCodeAlpha = _authProvider.deviseCodeAlpha;
    final userTel = _authProvider.currentPhoneNumber ?? '';

    // Determine if outgoing (negative) or incoming (positive)
    final isPositive = trans.telDonneur != userTel;

    // Calculate formatted amount
    final montant = (trans.montant ?? 0) / pow(10, deviseNbrDec);

    // Check if amount is null/zero using montantNul logic
    final montantStr = montant.toStringAsFixed(deviseNbrDec);
    final nonIndique = 'key_non_indique'.tr;
    final formattedAmount = _montantNul(montantStr)
        ? '$nonIndique'
        : '${isPositive ? '+' : '-'}${montant.toStringAsFixed(deviseNbrDec)} $deviseCodeAlpha';

    // Determine name based on transaction type
    String name;
    if (trans.codeOperation == 'Paiement') {
      // For Paiement transactions, use the facturier code to label mapping
      final facturierCode = trans.facturierCode ?? '';
      name =
          facturierCodeToLabel[trans.telBeneficiaire] ??
          trans.transInfoLibre ??
          '';
    } else {
      name = isPositive
          ? trans.nomBeneficiaire ?? trans.telDonneur ?? ''
          : trans.telBeneficiaire ?? '';
    }

    // Parse and format date
    final dateTime = _parseDate(trans.paymentDatetime ?? '');
    final dateStr = _formatDate(dateTime);
    final timeStr = _formatTime(dateTime);

    // Get icon based on operation type (with special handling for Virement)
    final icon = _getIconForOperation(
      trans.codeOperation ?? '',
      institutionBenificiaire: trans.institutionBenificiaire,
      institutionEmetteur: trans.institutionEmetteur,
      transaction: trans,
    );

    // OTP countdown calculation
    final counterDown = _calculateOTPCountdown(trans);
    final bgenOTP = trans.codeOperation == 'Generation OTP';
    final bOTPutilse = trans.bOTPutilse ?? false;

    // Additional info and params
    final infos = _buildTransactionInfos(trans);
    final params = trans.params;

    // Canal mapping from code to label
    final canalLabel = _mapCanalToLabel(trans.canal);

    // Determine ONUS/OFFUS based on institutions
    final isOnUs = _determineOnUs(trans);

    // Check if this transaction has a reclamation
    final hasReclamation = _hasReclamation(trans.transReference);

    // Get reclamation details if exists
    final reclamation = _getReclamationByTransactionRef(trans.transReference);
    final isReclamationTreated = reclamation?.reclamReponseDate != null;

    return TransactionItemModel(
      type: bgenOTP ? 'Gen. OTP' : trans.codeOperation ?? '',
      name: name,
      amount: formattedAmount,
      date: dateStr,
      time: timeStr,
      icon: icon,
      isPositive: isPositive,
      id: trans.transId?.toString() ?? '',
      ribBeneficiaire: trans.ribBeneficiaire ?? '',
      telBeneficiaire: trans.telBeneficiaire ?? '',
      telDonneur: trans.telDonneur ?? '',
      canal: canalLabel,
      isOnUs: isOnUs,
      hasReclamation: hasReclamation,
      // OTP related fields
      counterDown: counterDown,
      bgenOTP: bgenOTP,
      bOTPutilse: bOTPutilse,
      // Additional info fields
      infos: infos,
      params: params,
      // Full transaction for detail/reclamation
      transaction: trans,
      transactionRef: trans.transReference,
      typeOpCode: trans.codeOp,
      // Reclamation details
      reclamNo: reclamation?.reclamNo,
      reclamEmisDate: reclamation?.reclamEmisDate,
      reclamReponseDate: reclamation?.reclamReponseDate,
    );
  }

  /// Calculate remaining seconds for OTP countdown
  /// Returns 0 if not an OTP transaction or if OTP has expired
  int _calculateOTPCountdown(Transaction trans) {
    // Check if this is an OTP generation transaction
    if (trans.codeOperation != 'Generation OTP') {
      return 0;
    }

    // Check if OTP was already used
    if (trans.bOTPutilse == true) {
      return 0;
    }

    // Parse the OTP expiry minutes from otpExpireDelaiCommun
    // final otpExpireMinutesStr = trans.otpExpireDelaiCommun;
    // if (otpExpireMinutesStr != null && otpExpireMinutesStr.isNotEmpty) {
    //   // Parse the minutes value
    //   final otpExpireMinutes = int.tryParse(otpExpireMinutesStr);
    //   if (otpExpireMinutes != null && otpExpireMinutes > 0) {
    //     // Calculate remaining time based on paymentDatetime + OTP expiry minutes
    //     final dateTime = _parseDate(trans.paymentDatetime ?? '');
    //     final expiryTime = dateTime.add(Duration(minutes: otpExpireMinutes));
    //     final remaining = expiryTime.difference(DateTime.now());
    //     return remaining.inSeconds > 0 ? remaining.inSeconds : 0;
    //   }
    // }

    // // Fallback: use transJetonEmisExpireDate if available
    // final expiryDateStr = trans.transJetonEmisExpireDate;
    // if (expiryDateStr != null && expiryDateStr.isNotEmpty) {
    //   final expiryDateTime = _parseDate(expiryDateStr);
    //   const otpValidityDuration = Duration(minutes: 15);
    //   final expiryTime = expiryDateTime.add(otpValidityDuration);
    //   final remaining = expiryTime.difference(DateTime.now());
    //   return remaining.inSeconds > 0 ? remaining.inSeconds : 0;
    // }

    // Fallback: use paymentDatetime + 15 minutes (default)
    final dateTime = _parseDate(trans.paymentDatetime ?? '');
    const otpValidityDuration = Duration(minutes: 15);
    final expiryTime = dateTime.add(otpValidityDuration);
    final remaining = expiryTime.difference(DateTime.now());
    return remaining.inSeconds > 0 ? remaining.inSeconds : 0;
  }

  /// Build additional info for transaction display
  /// Returns a list of key-value pairs based on transaction type
  /// Following the pattern from trans_list.dart
  List<Map<String, String>> _buildTransactionInfos(Transaction trans) {
    final List<Map<String, String>> infos = [];
    final userTel = _authProvider.currentPhoneNumber ?? '';
    final montantemis = trans.telDonneur == userTel;

    // Helper for labels
    final benefLG = 'Bénéficiaire'.tr;
    final pprLG = 'Référence'.tr;
    final infoLibreLG = 'Infos'.tr;

    switch (trans.codeOperation) {
      case 'Virement':
        // Add institution info for transfers between different institutions
        if (trans.institutionBenificiaire != null &&
            trans.institutionBenificiaire!.isNotEmpty &&
            trans.institutionBenificiaire != trans.institutionEmetteur) {
          infos.add({
            'label': 'Émetteur',
            'value': trans.institutionEmetteur ?? '',
          });
          infos.add({
            'label': 'Bénéficiaire',
            'value': trans.institutionBenificiaire!,
          });
        }
        break;

      case 'Paiement Marchand':
        // Add merchant name from transInfoLibre only (no Référence)
        if (trans.transInfoLibre != null && trans.transInfoLibre!.isNotEmpty) {
          infos.add({'label': 'Commerçant', 'value': trans.transInfoLibre!});
        }
        break;

      case 'Paiement':
        // Don't show Référence for Paiement
        break;

      case 'Generation OTP':
        // For OTP transactions, amount is always "non indiqué" (shown as - or non Indiqué)
        // The amount info should NOT be added here to avoid duplication in display
        // Only add OTP if available
        if (trans.otp != null && trans.otp!.isNotEmpty) {
          infos.add({'label': 'OTP', 'value': trans.otp!});
        }
        break;

      case 'Cash out':
        // Add beneficiary (donneur)
        if (trans.telDonneur != null && trans.telDonneur!.isNotEmpty) {
          infos.add({'label': 'Bénéficiaire', 'value': trans.telDonneur!});
        }
        break;

      case 'Cash out ATM':
        // Add donneur d'ordre
        if (trans.telDonneur != null && trans.telDonneur!.isNotEmpty) {
          infos.add({'label': "Donneur d'ordre", 'value': trans.telDonneur!});
        }
        break;

      case 'Transfert de Fonds':
        // Add beneficiary or sender info (no Référence)
        // if (montantemis) {
        //   final value = trans.telBeneficiaire ?? '';
        //   if (value.isNotEmpty) {
        //     infos.add({
        //       'label': benefLG,
        //       'value': value,
        //     });
        //   }
        // } else {
        //   if (trans.telDonneur != null && trans.telDonneur!.isNotEmpty) {
        //     infos.add({
        //       'label': "Donneur d'ordre",
        //       'value': trans.telDonneur!,
        //     });
        //   }
        // }
        break;

      case 'Cash in':
        // Add partie versante info
        if (trans.transDoPassNomPrenom != null &&
            trans.transDoPassNomPrenom!.isNotEmpty) {
          final parts = [
            if (trans.transDoPassTypeIdent != null) trans.transDoPassTypeIdent!,
            if (trans.transDoPassIdent != null) trans.transDoPassIdent!,
            trans.transDoPassNomPrenom!,
          ].where((p) => p.isNotEmpty).join(' ');
          if (parts.isNotEmpty) {
            infos.add({'label': 'Partie versante', 'value': parts});
          }
        }
        break;

      default:
        // Add general reference if available
        if (trans.transReference != null && trans.transReference!.isNotEmpty) {
          infos.add({'label': 'Référence', 'value': trans.transReference!});
        }
    }

    return infos;
  }

  /// Get icon for operation type (using same icons as trans_list.dart)
  /// For Virement, differentiates between intra (same institution) and inter (different institution)
  String _getIconForOperation(
    String operation, {
    String? institutionBenificiaire,
    String? institutionEmetteur,
    Transaction? transaction,
  }) {
    // Special handling for Virement - differentiate intra vs inter
    String item = operation;
    if (operation == 'Virement' || operation == 'VIREM') {
      if (institutionBenificiaire == institutionEmetteur) {
        return ImageConstant.imgTransViremIntra;
      } else {
        return ImageConstant.imgTransViremInter;
      }
    }
    if (operation == 'Paiement') {
      item =
          facturierCodeToLabel[transaction?.telBeneficiaire ?? ''] ??
          'Paiement';
    }

    //

    final icons = {
      'Cash in': ImageConstant.imgTransCashin,
      'Cash out': ImageConstant.imgTransCashout,
      'Cash out ATM': ImageConstant.imgTransCashoutAtm,
      'Transfert de Fonds': ImageConstant.imgTransTransfert,
      'Paiement': ImageConstant.imgTransPaiement,
      'Paiement Marchand': ImageConstant.imgTransPc,
      'Generation OTP': ImageConstant.imgTransGenOtp,
      'Reclamation': ImageConstant.imgTransReclam,
      // Bill payment providers
      'SONEDE': ImageConstant.imgTransSonede,
      'STEG': ImageConstant.imgTransSteg,
      'CNTE': ImageConstant.imgTransCnte,
      'STA': ImageConstant.imgTransSta,
      'TOPNET': ImageConstant.imgTransTopnet,
    };
    return icons[item] ??
        ImageConstant.imgTransTransfert; // Default to transfer icon
  }

  /// Map canal code to human-readable label
  /// Following the pattern from trans_list.dart
  String _mapCanalToLabel(String? canal) {
    if (canal == null || canal.isEmpty) {
      return '';
    }

    final canalLabels = {
      '00': 'Mobile',
      '011': 'Agence',
      '012': 'Agent',
      '03': 'ATM',
    };

    return canalLabels[canal] ?? canal;
  }

  /// Determine if transaction is ONUS (same bank) or OFFUS (different bank)
  /// Based on institution comparison from trans_list.dart
  bool? _determineOnUs(Transaction trans) {
    // Only applicable for Virement and Transfert de Fonds
    final codeOp = trans.codeOperation;
    if (codeOp != 'Virement' && codeOp != 'Transfert de Fonds') {
      return null;
    }

    // If either institution is null/empty, can't determine
    if (trans.institutionBenificiaire == null ||
        trans.institutionBenificiaire!.isEmpty ||
        trans.institutionEmetteur == null ||
        trans.institutionEmetteur!.isEmpty) {
      return null;
    }

    // ONUS = same institution, OFFUS = different institution
    return trans.institutionBenificiaire == trans.institutionEmetteur;
  }

  /// Parse date string to DateTime
  DateTime _parseDate(String dateStr) {
    try {
      if (dateStr.isEmpty) return DateTime.now();
      final formats = [
        'dd-MM-yyyy HH:mm',
        'yyyy-MM-dd HH:mm:ss',
        'yyyy-MM-ddTHH:mm:ss',
      ];
      for (final format in formats) {
        try {
          return DateFormat(format, 'fr').parse(dateStr);
        } catch (_) {
          continue;
        }
      }
      return DateTime.now();
    } catch (e) {
      return DateTime.now();
    }
  }

  /// Check if amount is null/zero (matching trans_list.dart logic)
  /// Returns true if the amount string represents "non indiqué"
  bool _montantNul(String montant) {
    return '0'.allMatches(montant).length == 12 ||
        ('0'.allMatches(montant).length == 4 && montant.length == 5);
  }

  /// Format date for display (e.g., "8 oct 2025")
  String _formatDate(DateTime date) {
    return DateFormat('d MMM yyyy', 'fr').format(date);
  }

  /// Format time for display (e.g., "18:30", "18", or "30" for just minutes)
  String _formatTime(DateTime date) {
    final hour = date.hour;
    final minute = date.minute;

    if (hour == 0 && minute == 0) {
      return ''; // Don't show anything if both are 00
    }
    if (minute == 0) {
      return hour.toString().padLeft(2, '0'); // Only hours
    }
    return '${hour.toString().padLeft(2, '0')}:${minute.toString().padLeft(2, '0')}';
  }

  /// Initialize empty transaction list
  void _initializeEmptyTransactions() {
    accountDashboardModel.transactionItems = [];
    notifyListeners();
  }

  void _initializeBottomBarItems() {
    bottomBarItems = [
      CustomBottomAppBarItem(
        icon: ImageConstant.imgNavHome,
        title: 'key_home'.tr,
        routeName: '/home',
      ),
      CustomBottomAppBarItem(
        icon: ImageConstant.imgNavFavoris,
        title: 'key_factures'.tr,
        routeName: '/factures',
      ),

      CustomBottomAppBarItem(
        icon: ImageConstant.imgNavServices,
        title: 'key_services'.tr,
        routeName: '/services',
      ),
      CustomBottomAppBarItem(
        icon: ImageConstant.imgNavProfil,
        title: 'key_mon_profile'.tr,
        routeName: '/profil',
      ),
    ];
  }

  void onDefaultButtonPressed() {
    // Handle default button press
    NavigatorService.pushNamed(AppRoutes.walletSetupConfirmationScreen);
    notifyListeners();
  }

  void onSeeMoreServicesPressed() {
    // Navigate to services list screen
    NavigatorService.pushNamed(AppRoutes.servicesListScreen);
    notifyListeners();
  }

  void onScanQRCodePressed() {
    NavigatorService.pushNamed(AppRoutes.merchantQrScannerScreen);
    // Handle scan QR code press
    notifyListeners();
  }

  void onBillsServicesPressed() {
    // Handle bills & services press
    // Navigate to the unified bills hub (favorites + new payment)
    NavigatorService.pushNamed(AppRoutes.billsHubScreen);
    notifyListeners();
  }

  void onSeeMoreTransactionsPressed() {
    // Navigate to full transactions list screen
    NavigatorService.pushNamed(AppRoutes.transactionsListScreen);
    notifyListeners();
  }

  void onTransactionItemTap(TransactionItemModel transactionItem) async {
    // Navigate to receipt screen with reclamation button enabled
    ReceiptModel receiptModel;
    print(transactionItem.transaction);
    if (transactionItem.transaction != null) {
      // Full transaction available - use it directly
      receiptModel = _createReceiptModel(transactionItem.transaction!);

      // Navigate directly - no need for addPostFrameCallback
      NavigatorService.pushNamed(
        AppRoutes.receiptScreen,
        arguments: receiptModel,
      );
    } else {
      // Transaction is null (e.g., from notification) - try to fetch from API
      // Show loading dialog first
      _showLoadingDialog();

      try {
        // Fetch transaction by reference from backend
        final transactionProvider = TransactionProvider();
        final fetchedTransaction = await transactionProvider
            .getTransactionByReference(transactionItem.transactionRef ?? '');

        // Dismiss loading dialog
        _dismissLoadingDialog();

        if (fetchedTransaction != null) {
          // Successfully fetched - use _createReceiptModel to properly parse
          // the Transaction object with all field mappings
          receiptModel = _createReceiptModel(fetchedTransaction);
        } else {
          // Failed to fetch - use limited data with warning
          receiptModel = _createReceiptModelFromItem(
            transactionItem,
            isDataComplete: false,
          );
        }
      } catch (e) {
        // Dismiss loading dialog on error
        _dismissLoadingDialog();

        // Error fetching - use limited data with warning
        print('Error fetching transaction: $e');
        receiptModel = _createReceiptModelFromItem(
          transactionItem,
          isDataComplete: false,
        );
      }

      // Navigate after loading dialog is dismissed
      NavigatorService.pushNamed(
        AppRoutes.receiptScreen,
        arguments: receiptModel,
      );
    }
  }

  /// Show loading dialog while fetching transaction
  void _showLoadingDialog() {
    final context = NavigatorService.navigatorKey.currentContext;
    if (context != null) {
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
    }
  }

  /// Dismiss the loading dialog
  void _dismissLoadingDialog() {
    final context = NavigatorService.navigatorKey.currentContext;
    if (context != null) {
      try {
        Navigator.of(context).pop();
      } catch (e) {
        // Dialog might not be open, ignore error
      }
    }
  }

  // Loading state for fetching transaction from API
  bool _isFetchingTransaction = false;
  bool get isFetchingTransaction => _isFetchingTransaction;

  /// Create ReceiptModel from Transaction for receipt display
  /// Updated to match transactions_list_screen OTP handling
  ReceiptModel _createReceiptModel(Transaction trans) {
    final deviseNbrDec = _authProvider.deviseNbrDec;
    final deviseMillimeCnt = pow(10, deviseNbrDec).toInt();
    final userTel = _authProvider.currentPhoneNumber ?? '';

    // Parse payment datetime
    final timestamp = _parseDate(trans.paymentDatetime ?? '');

    // Convert amounts from millimes to display format (divide by deviseNbrDec)
    final amount = (trans.montant ?? 0) / deviseMillimeCnt;
    final commission = (trans.commHT ?? 0) / deviseMillimeCnt;
    final tva = (trans.tva ?? 0) / deviseMillimeCnt;
    final total = amount + commission + tva;

    // Determine if this is an incoming transfer (money received)
    final isIncoming = trans.telDonneur != userTel;

    final double initialBalance;
    final double newBalance;
    if (isIncoming) {
      newBalance = (trans.soldeBeneficiaireApres ?? 0) / deviseMillimeCnt;
      final rawAvant = trans.soldeBeneficiaireAvant ?? 0;
      initialBalance = rawAvant > 0
          ? rawAvant / deviseMillimeCnt
          : newBalance - amount;
    } else {
      newBalance = (trans.soldeApres ?? 0) / deviseMillimeCnt;
      final rawAvant = trans.soldeAvant ?? 0;
      initialBalance = rawAvant > 0
          ? rawAvant / deviseMillimeCnt
          : newBalance + amount + commission + tva;
    }

    // Determine if this is OTP, Cash Out, or Cash In transaction (matching transactions_list pattern)
    final isOTP = trans.codeOperation == 'Generation OTP';
    final isCashOut =
        trans.codeOperation == 'Cash out' ||
        trans.codeOperation == 'Cash out ATM';
    final isCashIn = trans.codeOperation == 'Cash in';

    // For OTP and Cash Out transactions, use telDonneur as beneficiary
    // For Cash In, use telBeneficiaire
    // For other transactions, use standard logic
    final String beneficiary;
    final String authorizationCode;
    final String otp;

    if (isOTP) {
      // For OTP, use donor phone as beneficiary
      beneficiary = trans.telDonneur ?? '';
      // For OTP, the authorization code is the OTP itself
      authorizationCode = trans.otp ?? '';
      otp = trans.otp ?? '';
    } else if (isCashOut) {
      // For Cash Out, use telDonneur as beneficiary (the person giving the cash)
      beneficiary = trans.telDonneur ?? '';
      // For Cash Out, show OTP if available, otherwise show payment reference
      authorizationCode = trans.paymentReference ?? trans.transReference ?? '';
      otp = trans.otp ?? trans.paymentReference ?? trans.transReference ?? '';
    } else if (isCashIn) {
      // For Cash In, use telDonneur as beneficiary (the person who sent the money)
      beneficiary = trans.telBeneficiaire ?? '';
      authorizationCode = trans.paymentReference ?? trans.transReference ?? '';
      otp = '';
    } else {
      // For all other transactions
      beneficiary = isIncoming
          ? trans.nomBeneficiaire ?? trans.telDonneur ?? ''
          : trans.telBeneficiaire ?? '';
      authorizationCode = trans.paymentReference ?? trans.transReference ?? '';
      otp = '';
    }

    return ReceiptModel(
      title: trans.codeOperation ?? 'Transaction',
      timestamp: timestamp,
      authorizationCode: authorizationCode,
      beneficiary: beneficiary,
      invoiceReference: trans.transReference ?? '',
      amount: amount,
      commission: commission,
      tva: tva,
      total: total,
      initialBalance: initialBalance,
      newBalance: newBalance,
      description: trans.transInfoLibre ?? '',
      showReclamationButton: !isOTP, // Disable reclamation for OTP transactions
      transactionRef: trans.transReference,
      typeOpCode: trans.codeOp,
      transactionId: trans.transId,
      isDataComplete: true,
      isIncomingTransfer: isIncoming,
      isOTP: isOTP,
      isCashOut: isCashOut,
      isCashIn: isCashIn,
      otp: otp,
    );
  }

  /// Create ReceiptModel from TransactionItemModel when full Transaction is not available
  /// Updated to match transactions_list_screen OTP handling
  ReceiptModel _createReceiptModelFromItem(
    TransactionItemModel item, {
    bool isDataComplete = true,
  }) {
    // Parse amount from the formatted string
    double amount = 0;
    if (item.amount != null && item.amount!.isNotEmpty) {
      // Extract numeric value from string like "-4.321 TND" or "+100.000 TND"
      final amountStr = item.amount!
          .replaceAll(RegExp(r'[^0-9.,]'), '')
          .replaceAll(',', '.');
      final parsed = double.tryParse(amountStr);
      if (parsed != null) {
        amount = parsed;
      }
    }

    // Parse date from the formatted string (e.g., "25 févr. 2026")
    DateTime timestamp = DateTime.now();
    if (item.date != null && item.date!.isNotEmpty) {
      try {
        timestamp = item.dateTime ?? DateTime.now();
        // Add time if available
        if (item.time != null && item.time!.isNotEmpty) {
          final timeParts = item.time!.split(':');
          if (timeParts.length >= 2) {
            timestamp = DateTime(
              timestamp.year,
              timestamp.month,
              timestamp.day,
              int.tryParse(timeParts[0]) ?? 0,
              int.tryParse(timeParts[1]) ?? 0,
            );
          }
        }
      } catch (e) {
        // Use current time if parsing fails
        timestamp = DateTime.now();
      }
    }

    // We don't have commission/TVA/balance info from notification - set to 0
    const commission = 0.0;
    const tva = 0.0;
    final total = amount;
    const initialBalance = 0.0;
    const newBalance = 0.0;

    // Check if this is an OTP or Cash Out transaction (matching transactions_list pattern)
    final isOTP = item.bgenOTP ?? false;
    final isCashOut = item.type == 'Cash out' || item.type == 'Cash out ATM';
    final isCashIn = item.type == 'Cash in';

    // For OTP and Cash Out transactions, use telDonneur as beneficiary
    // For other transactions, use item.name
    final String beneficiary;
    final String authorizationCode;

    if (isOTP) {
      beneficiary = item.telDonneur ?? '';
      authorizationCode = item.transactionRef ?? '';
    } else if (isCashOut) {
      beneficiary = item.telDonneur ?? '';
      authorizationCode = item.transactionRef ?? '';
    } else if (isCashIn) {
      // For Cash In, use name or telDonneur as beneficiary
      beneficiary = item.name?.isNotEmpty == true
          ? item.name!
          : (item.telDonneur ?? '');
      authorizationCode = item.transactionRef ?? '';
    } else {
      beneficiary = item.name ?? '';
      authorizationCode = item.transactionRef ?? '';
    }

    // Extract OTP value from infos if available
    String otpValue = '';
    if (item.infos != null && item.infos!.isNotEmpty) {
      for (var info in item.infos!) {
        if (info['label'] == 'OTP' &&
            info['value'] != null &&
            info['value']!.isNotEmpty) {
          otpValue = info['value']!;
          break;
        }
      }
    }

    // Use available data from TransactionItemModel
    // Disable reclamation when full transaction data is not available
    // Also disable reclamation for OTP transactions
    final bool canReclaim = isDataComplete && !isOTP;

    return ReceiptModel(
      title: item.type ?? 'Transaction',
      timestamp: timestamp,
      authorizationCode: authorizationCode,
      beneficiary: beneficiary,
      invoiceReference: item.transactionRef ?? '',
      amount: amount,
      commission: commission,
      tva: tva,
      total: total,
      initialBalance: initialBalance,
      newBalance: newBalance,
      description: '',
      showReclamationButton: canReclaim,
      transactionRef: item.transactionRef,
      typeOpCode: item.typeOpCode,
      transactionId: item.id != null ? int.tryParse(item.id!) : null,
      isDataComplete: isDataComplete,
      isOTP: isOTP,
      isCashOut: isCashOut,
      isCashIn: isCashIn,
      otp: otpValue,
    );
  }

  /// Create TransactionDetailModel from TransactionItemModel
  /// Used for navigating to transaction detail screen
  TransactionDetailModel createTransactionDetailModel(
    TransactionItemModel item,
  ) {
    if (item.transaction == null) {
      return TransactionDetailModel(
        transactionId: item.id ?? '',
        transactionRef: item.transactionRef ?? '',
        typeOperation: item.type,
        typeOpCode: item.typeOpCode,
        currency: 'TND',
        canReclaim: false,
      );
    }
    final trans = item.transaction!;
    return TransactionDetailModel(
      transactionId: trans.transId?.toString() ?? '',
      transactionRef: trans.transReference ?? '',
      typeOperation: trans.codeOperation,
      typeOpCode: trans.codeOp,
      amount: trans.montant,
      currency: 'TND',
      transactionDate: trans.paymentDatetime != null
          ? _parseDate(trans.paymentDatetime!)
          : null,
      beneficiaryName: trans.nomBeneficiaire,
      beneficiaryPhone: trans.telBeneficiaire,
      senderPhone: trans.telDonneur,
      status: 'Succès',
      canal: trans.canal,
      canReclaim: true, // Will be determined by detail screen based on deadline
    );
  }

  void onBottomBarItemTapped(int index) {
    print('[DEBUG] Bottom bar item tapped: index=$index');
    selectedBottomBarIndex = index;
    // Handle navigation based on index
    switch (index) {
      case 0: // Home
        // Already on home, do nothing
        break;
      case 1: // Favoris → unified bills hub
        NavigatorService.pushNamed(AppRoutes.billsHubScreen);
        break;
      case 2: // Services
        print('[DEBUG] Navigating to servicesListScreen');
        NavigatorService.pushNamed(AppRoutes.servicesListScreen);
        break;
      case 3: // Profil
        print('[DEBUG] Navigating to profileScreen');
        NavigatorService.pushNamed(AppRoutes.profileScreen);
        break;
    }
    notifyListeners();
  }

  void onFabTapped() {
    // Show the dashboard menu instead of logging out
    final context = NavigatorService.navigatorKey.currentContext;
    if (context != null) {
      DashboardMenuWidget.show(context);
    } else {
      print('[ERROR] Cannot show dashboard menu: Navigator context is null');
    }
  }

  /// Map operation type from notification to display type
  String _mapOperationType(String typeOperation) {
    switch (typeOperation) {
      case 'TRANFOND':
        return 'Transfert de Fonds';
      case 'VIREM':
        return 'Virement';
      case 'CASHIN':
        return 'Cash in';
      case 'CASH_OUT':
      case 'CASHOUT':
        return 'Cash out';
      case 'PAIEMENT':
        return 'Paiement';
      default:
        return typeOperation;
    }
  }

  /// Transform notification transaction data to TransactionItemModel
  /// Note: Amount from notification is in millimes, so divide by 1000
  /// Positive (green/+): user received money (beneficiary == user phone)
  /// Negative (red/-): user sent money
  TransactionItemModel _transformNotificationToTransactionItem(
    models.TransactionData data,
  ) {
    final deviseNbrDec = _authProvider.deviseNbrDec;
    final deviseCodeAlpha = _authProvider.deviseCodeAlpha;
    final userTel = _authProvider.currentPhoneNumber ?? '';

    // Determine if incoming or outgoing based on beneficiary
    // If beneficiary == userTel, user received money (positive/green)
    // If beneficiary != userTel, user sent money (negative/red)
    final isPositive = data.beneficiaire == userTel;

    // Convert from millimes to actual amount (divide by 1000)
    final amountInMillimes = data.amount ?? 0;
    final amount = amountInMillimes / 1000;
    final formattedAmount =
        '${isPositive ? '+' : '-'}${amount.toStringAsFixed(deviseNbrDec)} $deviseCodeAlpha';

    // Format date/time
    final dateTime = data.transactionDate ?? DateTime.now();
    final dateStr = DateFormat('d MMM yyyy', 'fr').format(dateTime);
    final timeStr =
        '${dateTime.hour.toString().padLeft(2, '0')}:${dateTime.minute.toString().padLeft(2, '0')}';

    return TransactionItemModel(
      type: _mapOperationType(data.typeOperation ?? ''),
      name: data.beneficiaire ?? '',
      amount: formattedAmount,
      date: dateStr,
      time: timeStr,
      icon: _getIconForOperation(data.typeOperation ?? ''),
      isPositive: isPositive,
      id: DateTime.now().millisecondsSinceEpoch.toString(),
      transactionRef: data.reference ?? '',
    );
  }

  /// Update balance from notification
  /// Called by NotificationProvider when a notification with transactionData arrives
  /// Note: Amount from notification is in millimes, so divide by 1000
  void updateBalance(double newBalance) {
    // Convert from millimes to actual amount (divide by 1000)
    final actualBalance = newBalance / 1000;
    accountDashboardModel.balance = actualBalance;
    notifyListeners();
  }

  /// Add new transaction from notification to the top of list
  /// Called by NotificationProvider when a notification with transactionData arrives
  void addRecentTransaction(models.TransactionData transactionData) {
    // Convert TransactionData to TransactionItemModel
    final newItem = _transformNotificationToTransactionItem(transactionData);

    // Insert at the beginning (most recent)
    accountDashboardModel.transactionItems ??= [];
    accountDashboardModel.transactionItems!.insert(0, newItem);

    // Keep only the 2 most recent transactions
    if (accountDashboardModel.transactionItems!.length > 2) {
      accountDashboardModel.transactionItems = accountDashboardModel
          .transactionItems!
          .take(2)
          .toList();
    }

    notifyListeners();
  }
}
