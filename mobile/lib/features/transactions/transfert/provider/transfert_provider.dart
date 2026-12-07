import 'package:flutter/material.dart';
import 'dart:math';
import 'package:millime/core/utils/navigator_service.dart';
import 'package:millime/features/account_dashboard_screen/provider/account_dashboard_provider.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';
import 'package:millime/routes/app_routes.dart';
import 'package:millime/features/transactions/common/confirmation/confirmation_dialog.dart';
import 'package:millime/features/transactions/common/recu/recu_model.dart';
import 'package:millime/features/transactions/transfert/model/transfert_model.dart';
import 'package:millime/features/transactions/transfert/model/service_provider_model.dart';
import 'package:millime/features/transactions/common/transfer_exceptions.dart';
import 'package:millime/services/interfaces/transaction_service.dart';
import 'package:millime/core/provider/auth_provider.dart';
import 'package:provider/provider.dart';

class TransferProvider extends ChangeNotifier {
  final TransferModel _transfer = TransferModel();
  final TransactionService _transactionService;
  AuthProvider? _authProvider;

  // Liste fictive d'établissements
  // final List<String> establishments = ['Banque Centrale', 'Poste Tunisienne', 'Banque de Tunisie'];

  // State variables

  bool _isProcessing = false;
  String? _errorMessage;
  double _currentBalance = 200.0;
  List<ServiceProvider> _serviceProviders = [];
  Map<String, String> mapOfServiceProviders = {};
  TransferModel get transfer => _transfer;
  bool get isProcessing => _isProcessing;
  String? get errorMessage => _errorMessage;
  double get currentBalance => _currentBalance;
  List<ServiceProvider> get serviceProviders => _serviceProviders;

  TransferProvider(this._transactionService);

  /// Get devise code alpha from AuthProvider
  String get deviseCodeAlpha {
    return _authProvider?.deviseCodeAlpha ?? 'TND';
  }

  /// Get number of decimal places from AuthProvider
  int get deviseNbrDec {
    return _authProvider?.deviseNbrDec ?? 3;
  }

  //dispose and cancel async calls if the screen closes
  bool _disposed = false;
  bool _isCancelled = false;

  void _saveNotify() {
    if (!_disposed) {
      notifyListeners();
    }
  }

  @override
  void dispose() {
    _disposed = true;
    _isCancelled = true; // tell all the async ops to bail out
    super.dispose();
  }

  void _checkCancelled() {
    if (_isCancelled) throw Exception('TransferProvider was disposed');
  }

  void updateMobile(String value) {
    _transfer.mobile = value;
    _saveNotify();
  }

  void updateEstablishment(String? value) {
    _transfer.establishment = value;
    _saveNotify();
  }

  void updateAmount(double value) {
    // Convert dinar amount to millimes for internal storage
    _transfer.amount = (value * 1000).roundToDouble();
    _saveNotify();
  }

  void updateDescription(String value) {
    _transfer.description = value;
    _saveNotify();
  }

  // Initialize provider with data
  Future<void> initialize(BuildContext context) async {
    try {
      // Get current user phone from auth provider
      _authProvider = context.read<AuthProvider>();
      final userPhone = _authProvider?.currentPhoneNumber;

      if (userPhone != null) {
        _transfer.senderPhone = userPhone;

        // Get current balance
        _currentBalance = await _transactionService.getAccountBalance(
          userPhone,
        );
        _checkCancelled();

        // Get service providers
        _serviceProviders = await _transactionService.getServiceProviders();
        _checkCancelled();

        mapOfServiceProviders = ServiceProvider.transformProvidersToMap(
          _serviceProviders,
        );

        _saveNotify();
      } else {
        _errorMessage = 'Numéro de téléphone de l\'expéditeur non disponible';
        _saveNotify();
      }
    } catch (e) {
      if (_isCancelled) return;
      _errorMessage = 'Failed to initialize transfer: $e';
      debugPrint('DEBUG: TransferProvider.initialize - error: $e');
      _saveNotify();
    }
  }

  // Validate transfer input with comprehensive error handling
  bool validateTransferInput() {
    try {
      // Check required fields
      if (_transfer.mobile.isEmpty) {
        throw InvalidBeneficiaryException('Numéro de téléphone vide');
      }

      // Validate phone number format
      if (_transfer.mobile.length != 8) {
        throw InvalidBeneficiaryException(_transfer.mobile);
      }

      // Check if phone starts with valid Tunisian mobile prefixes
      if (!_transfer.mobile.startsWith(RegExp(r'^[24579]'))) {
        throw InvalidBeneficiaryException(_transfer.mobile);
      }

      // Check if beneficiary is the same as sender (self-transfer)
      if (_transfer.senderPhone == _transfer.mobile) {
        throw SelfTransferException();
      }

      // Ensure we have sender phone
      if (_transfer.senderPhone == null || _transfer.senderPhone!.isEmpty) {
        throw TransferException(
          'SENDER_NOT_AUTHENTICATED',
          'Expéditeur non authentifié',
        );
      }

      // Validate amount (in millimes)
      if (_transfer.amount <= 0) {
        throw InvalidAmountException(
          _transfer.amount / 1000,
        ); // Convert to dinars for error message
      }

      // Check transaction limits (example: 5000 TND = 5,000,000 millimes limit)
      const transactionLimit = 5000000.0; // 5000 TND in millimes
      if (_transfer.amount > transactionLimit) {
        throw TransactionLimitException(
          transactionLimit / 1000,
          _transfer.amount / 1000,
        ); // Convert to dinars for display
      }

      // Check balance (both in millimes)
      if (_transfer.amount > _currentBalance * 1000) {
        throw InsufficientBalanceException(
          _currentBalance,
          _transfer.amount / 1000,
        ); // Convert amount to dinars for display
      }

      _errorMessage = null;
      _saveNotify();
      return true;
    } on TransferException catch (e) {
      _errorMessage = e.userFriendlyMessage;
      _saveNotify();
      return false;
    } catch (e) {
      _errorMessage = 'Erreur de validation: $e';
      _saveNotify();
      return false;
    }
  }

  // Calculate commissions based on transaction details with error handling
  Future<Map<String, dynamic>> calculateCommissions() async {
    try {
      // Validate amount before calculation
      if (_transfer.amount <= 0) {
        throw InvalidAmountException(_transfer.amount);
      }

      // Ensure we have sender phone
      final senderPhone = _transfer.senderPhone;
      if (senderPhone == null || senderPhone.isEmpty) {
        throw TransferException(
          'SENDER_NOT_AUTHENTICATED',
          'Expéditeur non authentifié',
        );
      }

      // Create a transaction for evaluation
      final evaluationTransfer = _transfer.copyWith(
        senderPhone: senderPhone, // Use actual phone number
        beneficiaryPhone: _transfer.mobile,
        institutionBeneficiary: _transfer.establishment,
        institutionSender: 'MILLIME',
        operationCode: 'TRANFOND',
        amount: _transfer.amount,
      );

      _checkCancelled();
      final result = await _transactionService.evaluateTransfer(
        evaluationTransfer,
      );
      _checkCancelled();

      if (result is TransferModel) {
        return {
          'commissionHT': result.commissionHT,
          'tva': result.tva,
          'totalCommission': result.commissionHT + result.tva,
          'totalAmount': result.totalAmount,
        };
      } else if (result is String) {
        // Handle error response from API
        throw TransferNetworkException(result);
      } else {
        // Use fallback calculation if API fails
        return _transactionService.calculateCommissionFallback(
          _transfer.amount,
          _transfer.establishment,
        );
      }
    } on TransferException {
      rethrow;
    } catch (e) {
      rethrow;
    }
  }

  // Check if transaction is ONUS (same institution)
  bool isOnusTransaction(String etabBen) {
    return etabBen == 'MILLIME';
  }

  // Process the transfer transaction with comprehensive error handling
  Future<void> processTransfer(BuildContext context, String password) async {
    try {
      // Validate input first
      if (!validateTransferInput()) {
        return;
      }

      _isProcessing = true;
      _saveNotify();

      // Ensure we have sender phone
      final senderPhone = _transfer.senderPhone;
      if (senderPhone == null || senderPhone.isEmpty) {
        throw TransferException(
          'SENDER_NOT_AUTHENTICATED',
          'Expéditeur non authentifié',
        );
      }

      // Calculate commissions
      final commissions = await calculateCommissions();
      _checkCancelled();

      final totalAmount =
          _transfer.amount + commissions['commissionHT'] + commissions['tva'];

      // Create final transaction model
      final transaction = _transfer.copyWith(
        senderPhone: senderPhone, // Use actual phone number
        beneficiaryPhone: _transfer.mobile,
        institutionBeneficiary: _transfer.establishment,
        institutionSender: 'MILLIME',
        operationCode: 'TRANFOND',
        amount: _transfer.amount,
        commissionHT: commissions['commissionHT'],
        tva: commissions['tva'],
        totalAmount: totalAmount,
        senderBalanceBefore: _currentBalance,
        senderBalanceAfter: _currentBalance - totalAmount,
        description: _transfer.description,
        canal: '00',
      );

      // Process the transaction
      final result = await _transactionService.processTransfer(
        transaction,
        password,
      );
      _checkCancelled();

      if (result is TransferModel) {
        // Transaction successful - update balance (convert from millimes to dinars)
        _currentBalance = (result.senderBalanceAfter) / 1000;
        // Refresh the home dashboard immediately
        final dashboardContext = NavigatorService.navigatorKey.currentContext;
        if (dashboardContext != null && dashboardContext.mounted) {
          await dashboardContext.read<AccountDashboardProvider>().refresh();
        }
        // Create receipt and navigate to receipt screen (convert all millimes to dinars)
        final receipt = ReceiptModel(
          title: 'TRANFOND'.tr,
          timestamp: DateTime.now(),
          authorizationCode: result.paymentReference ?? '',
          beneficiary: result.beneficiaryPhone ?? '',
          invoiceReference: result.transactionReference ?? '',
          amount: result.amount / 1000, // Convert millimes to dinars
          commission: result.commissionHT / 1000, // Convert millimes to dinars
          tva: result.tva / 1000, // Convert millimes to dinars
          total:
              (result.amount + result.commissionHT + result.tva) /
              1000, // Convert millimes to dinars
          initialBalance: result.senderBalanceBefore > 0
              ? result.senderBalanceBefore / 1000
              : (result.senderBalanceAfter +
                        result.amount +
                        result.commissionHT +
                        result.tva) /
                    1000,
          newBalance:
              (result.senderBalanceAfter) / 1000, // Convert millimes to dinars
          description: result.description.isNotEmpty
              ? result.description
              : 'key_transfert_fonds'.tr,
        );

        // Navigate to receipt screen instead of dashboard
        NavigatorService.popAndPushNamed(
          AppRoutes.receiptScreen,
          arguments: receipt,
        );
      } else if (result is String) {
        // Handle error response
        throw TransferNetworkException(result);
      } else {
        throw TransactionProcessingException(
          'UNKNOWN',
          'Réponse de transaction invalide',
        );
      }
    } on TransferException catch (e) {
      if (_isCancelled) return;
      _errorMessage = e.userFriendlyMessage;
      _saveNotify();
      if (!context.mounted) {
        return;
      }
      // Show error dialog for critical errors
      if (e.code == 'INSUFFICIENT_BALANCE' ||
          e.code == 'TRANSACTION_LIMIT_EXCEEDED') {
        _showErrorDialog(context, e);
      }
    } catch (e) {
      if (_isCancelled) return;
      _errorMessage = 'Erreur lors du traitement: $e';
      _saveNotify();
    } finally {
      _isProcessing = false;
      _saveNotify();
    }
  }

  // Show error dialog for critical transfer errors
  void _showErrorDialog(BuildContext context, TransferException exception) {
    showDialog(
      context: context,
      barrierDismissible: false,
      builder: (context) => AlertDialog(
        title: Text(exception.errorTitle),
        content: Text(exception.userFriendlyMessage),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context),
            child: Text('key_ok'.tr),
          ),
        ],
      ),
    );
  }

  // Reset error state
  void clearError() {
    _errorMessage = null;
    _saveNotify();
  }

  // Check if beneficiary is the same as sender (self-transfer)
  bool isSelfTransfer() {
    return _transfer.senderPhone == _transfer.mobile;
  }

  // Format amount with proper decimal places
  String formatAmount(double amount) {
    return amount.toStringAsFixed(3).replaceAll('.', ',');
  }

  // Method to be called from the screen's validate button
  Future<void> validateAndProcessTransfer(BuildContext context) async {
    try {
      // Validate input first
      if (!validateTransferInput()) {
        return;
      }

      // Calculate commissions
      final commissions = await calculateCommissions();
      final totalAmount =
          _transfer.amount + commissions['commissionHT'] + commissions['tva'];

      // Final balance check
      if (totalAmount > _currentBalance) {
        throw InsufficientBalanceException(_currentBalance, totalAmount);
      }

      String etabBen = mapOfServiceProviders[_transfer.establishment] ?? '';
      // Check if transaction is ONUS
      final isOnus = isOnusTransaction(etabBen);
      if (!context.mounted) {
        return;
      }
      final authProvider = context.read<AuthProvider>();

      // Show confirmation dialog instead of password verification dialog
      await showDialog(
        context: context,
        barrierDismissible: false,
        builder: (context) => ConfirmationDialog(
          title: 'key_transfert_fonds'.tr,
          labelConfirmButton: 'key_confirmer'.tr,
          authMethod: authProvider.authMethod ?? 'password',
          details: {
            'key_solde avant'.tr:
                '${(_currentBalance / pow(10, deviseNbrDec)).toStringAsFixed(deviseNbrDec)} $deviseCodeAlpha',
            ' ': ' ',
            'key_operations'.tr: 'key_transfert_fonds'.tr,
            'amount'.tr:
                '${(_transfer.amount / pow(10, deviseNbrDec)).toStringAsFixed(deviseNbrDec)} $deviseCodeAlpha',
            'key_res_hist_commHT'.tr:
                '${(commissions['commissionHT'] / pow(10, deviseNbrDec)).toStringAsFixed(deviseNbrDec)} $deviseCodeAlpha',
            'key_tva'.tr:
                '${(commissions['tva'] / pow(10, deviseNbrDec)).toStringAsFixed(deviseNbrDec)} $deviseCodeAlpha',
            'key_beneficiaire'.tr: '${_transfer.mobile}  $etabBen',
          },
          description: _transfer
              .description, // 'Transfert de fonds vers ${_transfer.mobile}',
          isOnus: isOnus,
          onCancel: () => Navigator.pop(context),
          onConfirm: (pinPass, setError) async {
            debugPrint('Auth method: ${authProvider.authMethod}');
            debugPrint('Current PIN: ${authProvider.currentPin}');
            debugPrint('Current Password: ${authProvider.currentPassword}');
            debugPrint('Entered: $pinPass');

            // Check if user has PIN authentication available
            bool hasPinAuth = authProvider.hasPinAuth;
            debugPrint('Has PIN auth: $hasPinAuth');

            // Determine the actual authentication method
            String actualAuthMethod = authProvider.authMethod ?? 'password';

            // If authMethod is null or password, but user has PIN auth, try PIN first
            if ((actualAuthMethod == 'password') && hasPinAuth) {
              actualAuthMethod = 'pin';
            }

            if (actualAuthMethod == 'pin') {
              if (authProvider.currentPin != pinPass) {
                _errorMessage = 'key_pin_incorrect'.tr;
                setError(_errorMessage);
                _saveNotify();
                return;
              }
            } else if (actualAuthMethod == 'password') {
              if (authProvider.currentPassword != pinPass) {
                _errorMessage = 'key_mdp_incor'.tr;
                setError(_errorMessage);
                _saveNotify();
                return;
              }
            } else {
              _errorMessage = 'Méthode d\'authentification inconnue';
              setError(_errorMessage);
              _saveNotify();
              return;
            }

            // Process the transfer with the provided PIN

            Navigator.pop(context, true);
            await processTransfer(context, pinPass);
          },
        ),
      );
    } on TransferException catch (e) {
      _errorMessage = e.userFriendlyMessage;
      _saveNotify();

      // Show error dialog for critical errors
      if (!context.mounted) {
        return;
      }
      _showErrorDialog(context, e);
    } catch (e) {
      _errorMessage = 'Erreur lors de la validation: $e';
      _saveNotify();
    }
  }

  // Method to handle password verification and transaction processing
  Future<void> processTransferWithPassword(
    BuildContext context,
    String password,
  ) async {
    await processTransfer(context, password);
  }
}
