import 'dart:async';
import 'dart:math';

import 'package:flutter/material.dart';

import '../../../core/app_export.dart';
import '../../../core/utils/transaction_utils.dart';
import '../../../core/providers/transaction_provider.dart';
import '../../../core/repositories/reclamation_repository.dart';
import '../../../models/reclam.dart';
import '../../../features/transactions/common/recu/recu_model.dart';
import '../../../features/account_dashboard_screen/models/transaction_item_model.dart';
import '../widgets/reclamation_details_dialog.dart';

/// Provider for the transactions list screen
/// Manages loading and displaying all transactions with filtering
class TransactionsListProvider extends ChangeNotifier {
  List<TransactionItemModel> _allTransactionItems = [];
  List<TransactionItemModel> _filteredTransactionItems = [];
  late AuthProvider _authProvider;
  bool _isLoading = false;
  String? _errorMessage;

  // Reclamations
  List<Reclam> _reclamations = [];
  bool _isLoadingReclamations = false;

  // Filter state
  bool _showFilter = false;
  bool _filterIsActivated = false;

  // Date range filter
  String _selectedDateFilter = ''; // 'today', 'week', 'custom'
  DateTime? _selectedStartDate;
  DateTime? _selectedEndDate;

  // Type filter (unified: credit, debit, onus, offus)
  List<String> _selectedTypes = [];

  // Channel filter (for future use - would need canal field in TransactionItemModel)
  List<String> _selectedChannels = [];

  // Operation type filter
  List<String> _selectedOperations = [];

  // Sorting state
  bool _sortAscending = false;

  // Getters
  bool get isLoading => _isLoading;
  String? get errorMessage => _errorMessage;
  List<TransactionItemModel>? get transactionItems =>
      _filteredTransactionItems.isEmpty && !_isLoading
      ? null
      : _filteredTransactionItems;

  // Filter getters
  bool get showFilter => _showFilter;
  bool get filterIsActivated => _filterIsActivated;
  String get selectedDateFilter => _selectedDateFilter;
  DateTime? get selectedStartDate => _selectedStartDate;
  DateTime? get selectedEndDate => _selectedEndDate;
  List<String> get selectedTypes => _selectedTypes;
  List<String> get selectedChannels => _selectedChannels;
  List<String> get selectedOperations => _selectedOperations;

  // Sorting getters
  bool get sortAscending => _sortAscending;
  int get transactionCount => _filteredTransactionItems.length;

  // Reclamation getters
  List<Reclam> get reclamations => _reclamations;
  bool get isLoadingReclamations => _isLoadingReclamations;
  bool get hasReclamations => _reclamations.isNotEmpty;

  /// Initialize the provider with AuthProvider
  void initialize(BuildContext context) {
    _authProvider = context.read<AuthProvider>();
    loadAllTransactions();
    loadReclamations();
  }

  /// Load all reclamations for the current user
  Future<void> loadReclamations() async {
    if (_isLoadingReclamations) return;

    _isLoadingReclamations = true;
    notifyListeners();

    try {
      final phone = _authProvider.currentPhoneNumber;
      if (phone == null || phone.isEmpty) {
        _isLoadingReclamations = false;
        notifyListeners();
        return;
      }

      // Use ReclamationRepository to fetch reclamations
      final repository = ReclamationRepository();
      _reclamations = await repository.getReclamationsByTel(phone);

      _isLoadingReclamations = false;
      notifyListeners();
    } catch (e) {
      print('Error loading reclamations: $e');
      _isLoadingReclamations = false;
      notifyListeners();
    }
  }

  /// Load all transactions from the API
  Future<void> loadAllTransactions() async {
    if (_isLoading) return;

    _isLoading = true;
    _errorMessage = null;
    _allTransactionItems = [];
    _filteredTransactionItems = [];
    notifyListeners();

    try {
      final phone = _authProvider.currentPhoneNumber;
      if (phone == null || phone.isEmpty) {
        _isLoading = false;
        notifyListeners();
        return;
      }

      final transactions = await _authProvider.getRecentTransactions(phone);
      if (transactions == null || transactions.isEmpty) {
        _isLoading = false;
        notifyListeners();
        return;
      }

      // Sort by date (most recent first)
      transactions.sort((a, b) {
        final dateA = TransactionUtils.parseDate(a.paymentDatetime ?? '');
        final dateB = TransactionUtils.parseDate(b.paymentDatetime ?? '');
        return dateB.compareTo(dateA);
      });

      // Transform ALL transactions to TransactionItemModel
      _allTransactionItems = transactions.map((trans) {
        return TransactionUtils.transformToItem(
          trans,
          _authProvider.userAccount,
          phone,
        );
      }).toList();

      // Apply current filters
      _applyFilters();

      _isLoading = false;
      notifyListeners();
    } catch (e) {
      print('Error loading all transactions: $e');
      _errorMessage = 'Erreur lors du chargement des transactions';
      _isLoading = false;
      notifyListeners();
    }
  }

  /// Toggle filter panel visibility
  void toggleFilter() {
    _showFilter = !_showFilter;
    notifyListeners();
  }

  /// Set date filter
  void setDateFilter(String filter, {DateTime? startDate, DateTime? endDate}) {
    _selectedDateFilter = filter;

    // Calculate start and end dates based on filter type
    final now = DateTime.now();
    if (filter == 'today') {
      // Today: from start of today to end of today
      _selectedStartDate = DateTime(now.year, now.month, now.day);
      _selectedEndDate = DateTime(now.year, now.month, now.day, 23, 59, 59);
    } else if (filter == 'week') {
      // This week: from start of week (Monday) to end of week (Sunday)
      final monday = now.subtract(Duration(days: now.weekday - 1));
      _selectedStartDate = DateTime(monday.year, monday.month, monday.day);
      final sunday = now.add(Duration(days: 7 - now.weekday));
      _selectedEndDate = DateTime(
        sunday.year,
        sunday.month,
        sunday.day,
        23,
        59,
        59,
      );
    } else if (filter == 'custom' && startDate != null && endDate != null) {
      // Custom range
      _selectedStartDate = startDate;
      _selectedEndDate = endDate;
    } else if (filter.isEmpty) {
      // Clear filter
      _selectedStartDate = null;
      _selectedEndDate = null;
    }

    // Apply filters after setting dates
    _applyFilters();
  }

  /// Toggle type filter (credit, debit, onus, offus)
  void toggleType(String type) {
    if (_selectedTypes.contains(type)) {
      _selectedTypes.remove(type);
    } else {
      _selectedTypes.add(type);
    }
    notifyListeners();
  }

  /// Set selected types
  void setSelectedTypes(List<String> types) {
    _selectedTypes = types;
    notifyListeners();
  }

  /// Set selected channels
  void setSelectedChannels(List<String> channels) {
    _selectedChannels = channels;
    notifyListeners();
  }

  /// Set selected operations
  void setSelectedOperations(List<String> operations) {
    _selectedOperations = operations;
    notifyListeners();
  }

  /// Apply filters to the transaction list
  void _applyFilters() {
    _filteredTransactionItems = List.from(_allTransactionItems);

    _filterIsActivated = false;

    // Apply Type filter (credit, debit, onus, offus)
    if (_selectedTypes.isNotEmpty) {
      _filterIsActivated = true;
      _filteredTransactionItems = _filteredTransactionItems.where((item) {
        // Check Credit/Debit
        final creditMatch =
            _selectedTypes.contains('credit') && item.isPositive == true;
        final debitMatch =
            _selectedTypes.contains('debit') && item.isPositive == false;

        // Check ONUS/OFFUS
        final selectedOnus = _selectedTypes.contains('onus');
        final selectedOffus = _selectedTypes.contains('offus');

        // For ONUS/OFFUS: only filter if selected, otherwise include all
        final onusMatch = selectedOnus && item.isOnUs == true;
        final offusMatch = selectedOffus && item.isOnUs == false;

        // If no ONUS/OFFUS filter is selected, include all items regardless of ONUS/OFFUS
        // If ONUS/OFFUS filter IS selected, only include matching items
        final noOnusOffusFilter = !selectedOnus && !selectedOffus;

        // Combine: credit OR debit must match (if either is selected)
        // AND ONUS/OFFUS must match (if selected)
        final hasCreditDebitSelection =
            _selectedTypes.contains('credit') ||
            _selectedTypes.contains('debit');
        final creditDebitMatch =
            !hasCreditDebitSelection || creditMatch || debitMatch;

        final onusOffusMatch = noOnusOffusFilter || onusMatch || offusMatch;

        return creditDebitMatch && onusOffusMatch;
      }).toList();
    }

    // Apply date range filter
    if (_selectedStartDate != null) {
      _filterIsActivated = true;
      _filteredTransactionItems = _filteredTransactionItems.where((item) {
        // Use the dateTime field for filtering (DateTime object)
        final itemDate = item.dateTime ?? DateTime.now();
        final startDate = DateTime(
          _selectedStartDate!.year,
          _selectedStartDate!.month,
          _selectedStartDate!.day,
        );
        final endDate = _selectedEndDate != null
            ? DateTime(
                _selectedEndDate!.year,
                _selectedEndDate!.month,
                _selectedEndDate!.day,
                23,
                59,
                59,
              )
            : DateTime.now();

        return !itemDate.isBefore(startDate) && !itemDate.isAfter(endDate);
      }).toList();
    }

    // Apply operation type filter
    if (_selectedOperations.isNotEmpty) {
      _filterIsActivated = true;
      _filteredTransactionItems = _filteredTransactionItems
          .where(
            (item) => _selectedOperations.any((op) {
              // Check if operation matches type (case-insensitive contains)
              final typeMatch =
                  item.type?.toLowerCase().contains(op.toLowerCase()) == true;
              // Also check typeOpCode for special cases like reclamation
              final typeOpCodeMatch =
                  item.typeOpCode?.toLowerCase() == op.toLowerCase();
              // For 'reclam' filter, also check typeOpCode == 'RECLAM'
              final reclamMatch =
                  op.toLowerCase() == 'reclam' &&
                  item.typeOpCode?.toUpperCase() == 'RECLAM';
              return typeMatch || typeOpCodeMatch || reclamMatch;
            }),
          )
          .toList();
    }

    // Apply canal filter
    if (_selectedChannels.isNotEmpty) {
      _filterIsActivated = true;
      _filteredTransactionItems = _filteredTransactionItems
          .where(
            (item) => _selectedChannels.any(
              (channel) =>
                  item.canal?.toLowerCase().contains(channel.toLowerCase()) ==
                  true,
            ),
          )
          .toList();
    }

    // Apply sorting
    _applySorting();

    notifyListeners();
  }

  /// Apply filters and close filter panel
  void applyFilters() {
    _showFilter = false;
    _applyFilters();
  }

  /// Reset all filters
  void resetFilters() {
    _selectedDateFilter = '';
    _selectedStartDate = null;
    _selectedEndDate = null;
    _selectedTypes = [];
    _selectedChannels = [];
    _selectedOperations = [];
    _filterIsActivated = false;
    _filteredTransactionItems = List.from(_allTransactionItems);
    _applySorting();
    notifyListeners();
  }

  /// Toggle sort order between ascending and descending
  void toggleSortOrder() {
    _sortAscending = !_sortAscending;
    _applySorting();
    notifyListeners();
  }

  /// Apply sorting to filtered items
  void _applySorting() {
    _filteredTransactionItems.sort((a, b) {
      final dateA = a.dateTime ?? DateTime.now();
      final dateB = b.dateTime ?? DateTime.now();
      return _sortAscending ? dateA.compareTo(dateB) : dateB.compareTo(dateA);
    });
  }

  /// Retry loading transactions
  void retry() {
    loadAllTransactions();
  }

  /// Handle transaction item tap - navigate to receipt screen
  void onTransactionItemTap(TransactionItemModel transactionItem) async {
    debugPrint('Transaction tapped: ${transactionItem.id}');

    ReceiptModel receiptModel;

    if (transactionItem.transaction != null) {
      // Full transaction available - use it directly
      receiptModel = _createReceiptModel(transactionItem.transaction!);

      // Navigate directly to receipt screen
      NavigatorService.pushNamed(
        AppRoutes.receiptScreen,
        arguments: receiptModel,
      );
    } else {
      // Transaction is null - try to fetch from API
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
          // Successfully fetched - create receipt model
          receiptModel = _createReceiptModel(fetchedTransaction);
        } else {
          // Failed to fetch - use limited data
          receiptModel = _createReceiptModelFromItem(
            transactionItem,
            isDataComplete: false,
          );
        }
      } catch (e) {
        // Dismiss loading dialog on error
        _dismissLoadingDialog();

        // Error fetching - use limited data
        print('Error fetching transaction: $e');
        receiptModel = _createReceiptModelFromItem(
          transactionItem,
          isDataComplete: false,
        );
      }

      // Navigate to receipt screen
      NavigatorService.pushNamed(
        AppRoutes.receiptScreen,
        arguments: receiptModel,
      );
    }

    notifyListeners();
  }

  /// Find a reclamation by transaction reference
  Reclam? _findReclamationByTransactionRef(String? transactionRef) {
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
  Reclam? getReclamationByTransactionRef(String? transactionRef) {
    return _findReclamationByTransactionRef(transactionRef);
  }

  /// Get reclamation by its number (for reclamation items in the list)
  Reclam? getReclamationByReclamNo(String? reclamNo) {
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

  /// Check if transaction has a reclamation
  bool hasReclamation(String? transactionRef) {
    return _findReclamationByTransactionRef(transactionRef) != null;
  }

  /// Show reclamation details dialog
  void _showReclamationDetailsDialog(Reclam reclamation) {
    final context = NavigatorService.navigatorKey.currentContext;
    if (context != null) {
      ReclamationDetailsDialog.show(context, reclamation);
    }
    notifyListeners();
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

  /// Create ReceiptModel from Transaction
  ReceiptModel _createReceiptModel(dynamic trans) {
    debugPrint('=== BALANCE DEBUG ===');
    debugPrint('soldeAvant raw: ${trans.soldeAvant}');
    debugPrint('soldeApres raw: ${trans.soldeApres}');
    debugPrint('soldeBeneficiaireAvant raw: ${trans.soldeBeneficiaireAvant}');
    debugPrint('soldeBeneficiaireApres raw: ${trans.soldeBeneficiaireApres}');
    debugPrint('deviseNbrDec: ${_authProvider.userAccount?['deviseNbrDec']}');
    debugPrint('telDonneur: ${trans.telDonneur}');
    debugPrint('userTel: ${_authProvider.currentPhoneNumber}');
    debugPrint(
      'isIncoming: ${trans.telDonneur != _authProvider.currentPhoneNumber}',
    );
    final deviseNbrDec = _authProvider.userAccount?['deviseNbrDec'] ?? 3;
    final deviseMillimeCnt = pow(10, deviseNbrDec).toInt();
    final userTel = _authProvider.currentPhoneNumber ?? '';

    // Parse payment datetime
    final timestamp = TransactionUtils.parseDate(trans.paymentDatetime ?? '');

    // Convert amounts from millimes to display format
    final amount = (trans.montant ?? 0) / deviseMillimeCnt;
    final commission = (trans.commHT ?? 0) / deviseMillimeCnt;
    final tva = (trans.tva ?? 0) / deviseMillimeCnt;
    final total = amount + commission + tva;

    // Determine if this is an incoming transfer (money received)
    final isIncoming = trans.telDonneur != userTel;

    // Use appropriate balance based on incoming/outgoing
    // For incoming: use beneficiary balance (soldeBeneficiaireAvant/Apres)
    // For outgoing: use sender balance (soldeAvant/Apres)
    final double initialBalance;
    final double newBalance;

    if (isIncoming) {
      newBalance = (trans.soldeBeneficiaireApres ?? 0) / deviseMillimeCnt;
      final rawAvant = trans.soldeBeneficiaireAvant ?? 0;
      initialBalance = rawAvant > 0
          ? rawAvant / deviseMillimeCnt
          : newBalance -
                amount; // beneficiary received `amount`, no fees on their side
    } else {
      newBalance = (trans.soldeApres ?? 0) / deviseMillimeCnt;
      final rawAvant = trans.soldeAvant ?? 0;
      initialBalance = rawAvant > 0
          ? rawAvant / deviseMillimeCnt
          : newBalance + amount + commission + tva;
    }

    // Determine beneficiary name
    // For OTP and Cash Out transactions, show the donor phone
    final isOTP = trans.codeOperation == 'Generation OTP';
    final isCashOut =
        trans.codeOperation == 'Cash out' ||
        trans.codeOperation == 'Cash out ATM';
    final isCashIn = trans.codeOperation == 'Cash in';
    final String beneficiary;
    final String authorizationCode;
    final String otp;

    if (isOTP) {
      // For OTP, use donor phone as beneficiary
      beneficiary = trans.telDonneur ?? '';
      // For OTP, the authorization code is the OTP itself
      authorizationCode = trans.otp ?? '';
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
    } else {
      // For all other transactions
      beneficiary = isIncoming
          ? trans.nomBeneficiaire ?? trans.telDonneur ?? ''
          : trans.telBeneficiaire ?? '';
      authorizationCode = trans.paymentReference ?? trans.transReference ?? '';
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
      showReclamationButton: !isOTP,
      transactionRef: trans.transReference,
      typeOpCode: trans.codeOp,
      transactionId: trans.transId,
      isDataComplete: true,
      isIncomingTransfer: isIncoming,
      isOTP: isOTP,
      isCashOut: isCashOut,
      isCashIn: isCashIn,
      otp: trans.otp ?? '',
    );
  }

  /// Create ReceiptModel from TransactionItemModel when full Transaction is not available
  ReceiptModel _createReceiptModelFromItem(
    TransactionItemModel item, {
    bool isDataComplete = true,
  }) {
    // Parse amount from the formatted string
    double amount = 0;
    if (item.amount != null && item.amount!.isNotEmpty) {
      final amountStr = item.amount!
          .replaceAll(RegExp(r'[^0-9.,]'), '')
          .replaceAll(',', '.');
      final parsed = double.tryParse(amountStr);
      if (parsed != null) {
        amount = parsed;
      }
    }

    // Parse date
    DateTime timestamp = DateTime.now();
    if (item.date != null && item.date!.isNotEmpty) {
      try {
        timestamp = item.dateTime ?? DateTime.now();
      } catch (e) {
        timestamp = DateTime.now();
      }
    }

    const commission = 0.0;
    const tva = 0.0;
    final total = amount;
    const initialBalance = 0.0;
    const newBalance = 0.0;

    // Check if this is an OTP or Cash Out transaction
    final isOTP = item.bgenOTP ?? false;
    final isCashOut = item.type == 'Cash out' || item.type == 'Cash out ATM';
    final isCashIn = item.type == 'Cash in';

    // For OTP and Cash Out transactions, use telDonneur as beneficiary
    final String beneficiary;
    final String authorizationCode;

    if (isOTP) {
      beneficiary = item.telDonneur ?? '';
      authorizationCode = item.transactionRef ?? '';
    } else if (isCashOut) {
      beneficiary = item.telDonneur ?? '';
      authorizationCode = item.transactionRef ?? '';
    } else if (isCashIn) {
      // For Cash In, use name or telDonneur as beneficiary (the person who sent the money)
      beneficiary = item.name?.isNotEmpty == true
          ? item.name!
          : (item.telDonneur ?? '');
      authorizationCode = item.transactionRef ?? '';
    } else {
      beneficiary = item.name ?? '';
      authorizationCode = item.transactionRef ?? '';
    }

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
      showReclamationButton: isDataComplete && !isOTP,
      transactionRef: item.transactionRef,
      typeOpCode: item.typeOpCode,
      transactionId: item.id != null ? int.tryParse(item.id!) : null,
      isDataComplete: isDataComplete,
      isOTP: item.bgenOTP ?? false,
      isCashOut: isCashOut,
      isCashIn: isCashIn,
    );
  }

  /// Refresh transactions (pull-to-refresh)
  Future<void> refresh() async {
    await loadAllTransactions();
  }

  /// Refresh both transactions and reclamations
  /// Used when returning to the transactions list after submitting a reclamation
  Future<void> refreshWithReclamations() async {
    // Reload both transactions and reclamations to reflect any changes
    await loadAllTransactions();
    await loadReclamations();
  }
}
