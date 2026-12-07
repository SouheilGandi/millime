import 'package:flutter/material.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';

import '../../core/app_export.dart';
import '../../core/utils/transaction_utils.dart';
import 'provider/transactions_list_provider.dart';
import '../../features/account_dashboard_screen/models/transaction_item_model.dart';
import 'widgets/scrollable_chips_row.dart';
import 'widgets/type_filter_chips.dart';
import 'widgets/reclamation_details_dialog.dart';

/// Full-screen transactions list screen
/// Displays all transactions when user clicks "Voir plus" from dashboard
/// Includes filter functionality inspired by trans_history.dart
class TransactionsListScreen extends StatefulWidget {
  const TransactionsListScreen({super.key});

  static Widget builder(BuildContext context) {
    return ChangeNotifierProvider<TransactionsListProvider>(
      create: (context) => TransactionsListProvider(),
      child: TransactionsListScreen(),
    );
  }

  @override
  State<TransactionsListScreen> createState() => _TransactionsListScreenState();
}

class _TransactionsListScreenState extends State<TransactionsListScreen> {
  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addPostFrameCallback((_) {
      context.read<TransactionsListProvider>().initialize(context);
    });
  }

  /// Handle returning from receipt screen where reclamation was submitted
  /// This uses PopScope to detect when user returns to this screen
  void _onPopInvoked() {
    // Refresh both transactions and reclamations when returning to this screen
    // This ensures the transaction list reflects any new reclamation that was submitted
    WidgetsBinding.instance.addPostFrameCallback((_) {
      if (mounted) {
        final provider = context.read<TransactionsListProvider>();
        provider.refreshWithReclamations();
      }
    });
  }

  @override
  Widget build(BuildContext context) {
    return PopScope(
      canPop: true,
      onPopInvokedWithResult: (bool didPop, Object? result) {
        if (didPop) {
          // Refresh when returning to this screen from a child screen (like receipt)
          _onPopInvoked();
        }
      },
      child: Scaffold(
        backgroundColor: appTheme.gray_50_01,
        appBar: _buildAppBar(context),
        body: Consumer<TransactionsListProvider>(
          builder: (context, provider, child) {
            if (provider.isLoading) {
              return _buildLoadingState();
            }

            if (provider.errorMessage != null) {
              return _buildErrorState(provider.errorMessage!, provider.retry);
            }

            if (provider.transactionItems == null ||
                provider.transactionItems!.isEmpty) {
              return _buildEmptyState();
            }

            return _buildBody(provider);
          },
        ),
      ),
    );
  }

  Widget _buildBody(TransactionsListProvider provider) {
    return Stack(
      children: [
        // Transaction list
        _buildTransactionsList(provider),

        // Filter indicator
        if (provider.filterIsActivated)
          Positioned(
            top: 8.h,
            right: 60.h,
            child: Container(
              padding: EdgeInsets.symmetric(horizontal: 8.h, vertical: 4.h),
              decoration: BoxDecoration(
                color: appTheme.primaryColor.withOpacity(0.1),
                borderRadius: BorderRadius.circular(4.h),
              ),
              child: Text(
                'Filtré',
                style: TextStyleHelper.instance.label10MediumInter.copyWith(
                  color: appTheme.primaryColor,
                ),
              ),
            ),
          ),
      ],
    );
  }

  PreferredSizeWidget _buildAppBar(BuildContext context) {
    final provider = context.watch<TransactionsListProvider>();

    return AppBar(
      backgroundColor: appTheme.gray_50_01,
      elevation: 0,
      leading: IconButton(
        icon: CustomImageView(
          imagePath: ImageConstant.imgArrowLeft,
          height: 12.h,
          width: 6.h,
          fit: BoxFit.contain,
          color: appTheme.black_900,
        ),
        onPressed: () {
          NavigatorService.goBack();
        },
      ),
      title: Row(
        children: [
          Text(
            'key_historique'.tr,
            style: TextStyleHelper.instance.title18SemiBoldSyne.copyWith(
              letterSpacing: 2,
            ),
          ),
          if (provider.filterIsActivated) ...[
            SizedBox(width: 8.h),
            Container(
              width: 8.h,
              height: 8.h,
              decoration: BoxDecoration(
                color: appTheme.primaryColor,
                shape: BoxShape.circle,
              ),
            ),
          ],
        ],
      ),
      actions: [
        IconButton(
          icon: Icon(Icons.tune, color: appTheme.primaryColor, size: 24.h),
          onPressed: () {
            provider.toggleFilter();
          },
        ),
        SizedBox(width: 8.h),
      ],
    );
  }

  Widget _buildLoadingState() {
    return Center(
      child: CircularProgressIndicator(color: appTheme.primaryColor),
    );
  }

  Widget _buildErrorState(String errorMessage, VoidCallback onRetry) {
    return Center(
      child: Column(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          Icon(Icons.error_outline, size: 64.h, color: appTheme.errorColor),
          SizedBox(height: 16.h),
          Text(
            errorMessage,
            style: TextStyleHelper.instance.body14RegularSyne.copyWith(
              color: appTheme.gray_600,
            ),
            textAlign: TextAlign.center,
          ),
          SizedBox(height: 24.h),
          ElevatedButton(
            onPressed: onRetry,
            style: ElevatedButton.styleFrom(
              backgroundColor: appTheme.primaryColor,
              padding: EdgeInsets.symmetric(horizontal: 32.h, vertical: 12.h),
            ),
            child: Text(
              'Réessayer',
              style: TextStyleHelper.instance.body14MediumManrope.copyWith(
                color: appTheme.white_A700,
              ),
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildEmptyState() {
    return Center(
      child: Column(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          Icon(Icons.receipt_long, size: 64.h, color: appTheme.gray_400),
          SizedBox(height: 16.h),
          Text(
            'Aucune transaction',
            style: TextStyleHelper.instance.body14RegularSyne.copyWith(
              color: appTheme.gray_600,
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildTransactionsList(TransactionsListProvider provider) {
    return RefreshIndicator(
      onRefresh: provider.refresh,
      color: appTheme.primaryColor,
      child: Column(
        children: [
          // Filter panel
          if (provider.showFilter) _buildFilterPanel(provider),

          // Count and sort header
          Container(
            padding: EdgeInsets.symmetric(horizontal: 16.h, vertical: 8.h),
            child: Row(
              mainAxisAlignment: MainAxisAlignment.spaceBetween,
              children: [
                Text(
                  '${provider.transactionCount} trouvée${provider.transactionCount != 1 ? 's' : ''}',
                  style: TextStyleHelper.instance.body14MediumManrope.copyWith(
                    color: appTheme.gray_600,
                  ),
                ),
                Row(
                  children: [
                    Text(
                      provider.sortAscending ? 'Du + ancien' : 'Du + récent',
                      style: TextStyleHelper.instance.label10MediumInter
                          .copyWith(color: appTheme.primaryColor),
                    ),
                    IconButton(
                      icon: Icon(
                        provider.sortAscending
                            ? Icons.arrow_upward
                            : Icons.arrow_downward,
                        color: appTheme.primaryColor,
                        size: 18.h,
                      ),
                      onPressed: () => provider.toggleSortOrder(),
                      tooltip: provider.sortAscending
                          ? 'Trier du plus récent au plus ancien'
                          : 'Trier du plus ancien au plus récent',
                      padding: EdgeInsets.zero,
                      constraints: BoxConstraints(),
                    ),
                  ],
                ),
              ],
            ),
          ),

          // Transaction list
          Expanded(
            child: ListView.separated(
              padding: EdgeInsets.all(16.h),
              itemCount: provider.transactionItems?.length ?? 0,
              separatorBuilder: (context, index) {
                return SizedBox(height: 12.h);
              },
              itemBuilder: (context, index) {
                final transactionItem = provider.transactionItems![index];
                return _buildTransactionItem(transactionItem, provider, index);
              },
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildFilterPanel(TransactionsListProvider provider) {
    return Container(
      padding: EdgeInsets.all(16.h),
      decoration: BoxDecoration(
        color: appTheme.white_A700,
        borderRadius: BorderRadius.only(
          bottomLeft: Radius.circular(12.h),
          bottomRight: Radius.circular(12.h),
        ),
        boxShadow: [
          BoxShadow(
            color: appTheme.cyan_50_19,
            offset: Offset(0, 2),
            blurRadius: 10,
          ),
        ],
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          // Type filter (Credit, Debit, ONUS, OFFUS)
          Text(
            'key_type_filter'.tr,
            style: TextStyleHelper.instance.body14MediumManrope.copyWith(
              color: appTheme.onBackground,
            ),
          ),
          SizedBox(height: 8.h),
          TypeFilterChips(provider: provider),
          SizedBox(height: 16.h),

          // Date filter
          Text(
            'key_periode_filter'.tr,
            style: TextStyleHelper.instance.body14MediumManrope.copyWith(
              color: appTheme.onBackground,
            ),
          ),
          SizedBox(height: 8.h),
          SingleChildScrollView(
            scrollDirection: Axis.horizontal,
            child: Row(
              children: [
                _buildDateFilterChip(provider, 'key_today'.tr, 'today'),
                SizedBox(width: 8.h),
                _buildDateFilterChip(provider, 'key_week'.tr, 'week'),
                SizedBox(width: 8.h),
                _buildCustomDateFilterChip(provider),
              ],
            ),
          ),
          // Show selected date range when custom filter is active
          if (provider.selectedDateFilter == 'custom' &&
              provider.selectedStartDate != null &&
              provider.selectedEndDate != null) ...[
            SizedBox(height: 8.h),
            Container(
              padding: EdgeInsets.all(12.h),
              decoration: BoxDecoration(
                color: appTheme.primaryColor.withOpacity(0.1),
                borderRadius: BorderRadius.circular(8.h),
              ),
              child: Row(
                children: [
                  Icon(
                    Icons.date_range,
                    size: 16.h,
                    color: appTheme.primaryColor,
                  ),
                  SizedBox(width: 8.h),
                  Expanded(
                    child: Text(
                      '${TransactionUtils.formatDate(provider.selectedStartDate!)} - ${TransactionUtils.formatDate(provider.selectedEndDate!)}',
                      style: TextStyleHelper.instance.body12RegularManrope
                          .copyWith(color: appTheme.primaryColor),
                    ),
                  ),
                  GestureDetector(
                    onTap: () => provider.setDateFilter(''),
                    child: Icon(
                      Icons.close,
                      size: 16.h,
                      color: appTheme.primaryColor,
                    ),
                  ),
                ],
              ),
            ),
          ],
          SizedBox(height: 16.h),

          // Operation type filter
          Text(
            'key_typeOp'.tr,
            style: TextStyleHelper.instance.body14MediumManrope.copyWith(
              color: appTheme.onBackground,
            ),
          ),
          SizedBox(height: 8.h),
          ScrollableChipsRow(
            provider: provider,
            chips: [
              _buildOperationFilterChip(provider, 'Cash out', 'cash out'),
              _buildOperationFilterChip(provider, 'Cash in', 'cash in'),
              _buildOperationFilterChip(provider, 'Virement', 'virement'),
              _buildOperationFilterChip(provider, 'Paiement', 'paiement'),
              _buildOperationFilterChip(provider, 'Transfert', 'transfert'),
              _buildOperationFilterChip(provider, 'Gen. OTP', 'gen. otp'),
              _buildOperationFilterChip(provider, 'Réclamation', 'reclam'),
            ],
            showOverflowIndicator: true,
          ),
          SizedBox(height: 16.h),

          // Canal filter
          Text(
            'key_canal'.tr,
            style: TextStyleHelper.instance.body14MediumManrope.copyWith(
              color: appTheme.onBackground,
            ),
          ),
          SizedBox(height: 8.h),
          ScrollableChipsRow(
            provider: provider,
            chips: [
              _buildCanalFilterChip(provider, 'Mobile', 'mobile'),
              _buildCanalFilterChip(provider, 'Agence', 'agence'),
              _buildCanalFilterChip(provider, 'Agent', 'agent'),
              _buildCanalFilterChip(provider, 'ATM', 'atm'),
            ],
            showOverflowIndicator: false,
          ),
          SizedBox(height: 16.h),

          // Action buttons
          Row(
            children: [
              Expanded(
                child: OutlinedButton(
                  onPressed: () {
                    provider.resetFilters();
                  },
                  style: OutlinedButton.styleFrom(
                    side: BorderSide(color: appTheme.primaryColor),
                    padding: EdgeInsets.symmetric(vertical: 12.h),
                  ),
                  child: Text(
                    'key_reint'.tr,
                    style: TextStyleHelper.instance.body14MediumManrope
                        .copyWith(color: appTheme.primaryColor),
                  ),
                ),
              ),
              SizedBox(width: 12.h),
              Expanded(
                child: ElevatedButton(
                  onPressed: () {
                    provider.applyFilters();
                  },
                  style: ElevatedButton.styleFrom(
                    backgroundColor: appTheme.primaryColor,
                    padding: EdgeInsets.symmetric(vertical: 12.h),
                  ),
                  child: Text(
                    'key_appliq'.tr,
                    style: TextStyleHelper.instance.body14MediumManrope
                        .copyWith(color: appTheme.white_A700),
                  ),
                ),
              ),
            ],
          ),
        ],
      ),
    );
  }

  Widget _buildDateFilterChip(
    TransactionsListProvider provider,
    String label,
    String value,
  ) {
    final isSelected = provider.selectedDateFilter == value;
    return FilterChip(
      label: Text(
        label,
        style: TextStyleHelper.instance.body14MediumManrope.copyWith(
          color: isSelected ? appTheme.white_A700 : appTheme.primaryColor,
        ),
      ),
      selected: isSelected,
      selectedColor: appTheme.primaryColor,
      backgroundColor: Colors.transparent,
      side: BorderSide(color: appTheme.primaryColor),
      onSelected: (selected) {
        if (selected) {
          provider.setDateFilter(value);
        } else {
          provider.setDateFilter('');
        }
      },
    );
  }

  Widget _buildCustomDateFilterChip(TransactionsListProvider provider) {
    final isSelected = provider.selectedDateFilter == 'custom';
    return FilterChip(
      label: Row(
        mainAxisSize: MainAxisSize.min,
        children: [
          Icon(
            Icons.calendar_today,
            size: 14.h,
            color: isSelected ? appTheme.white_A700 : appTheme.primaryColor,
          ),
          SizedBox(width: 4.h),
          Text(
            'Personnalisé',
            style: TextStyleHelper.instance.body14MediumManrope.copyWith(
              color: isSelected ? appTheme.white_A700 : appTheme.primaryColor,
            ),
          ),
        ],
      ),
      selected: isSelected,
      selectedColor: appTheme.primaryColor,
      backgroundColor: Colors.transparent,
      side: BorderSide(color: appTheme.primaryColor),
      onSelected: (selected) async {
        if (selected) {
          // Show date range picker
          final DateTimeRange? picked = await showDateRangePicker(
            context: context,
            firstDate: DateTime(2020),
            lastDate: DateTime.now(),
            initialDateRange:
                provider.selectedStartDate != null &&
                    provider.selectedEndDate != null
                ? DateTimeRange(
                    start: provider.selectedStartDate!,
                    end: provider.selectedEndDate!,
                  )
                : DateTimeRange(
                    start: DateTime.now().subtract(Duration(days: 30)),
                    end: DateTime.now(),
                  ),
            builder: (context, child) {
              return Theme(
                data: Theme.of(context).copyWith(
                  colorScheme: ColorScheme.light(
                    primary: appTheme.primaryColor,
                    onPrimary: appTheme.white_A700,
                    surface: appTheme.white_A700,
                    onSurface: appTheme.onBackground,
                  ),
                ),
                child: child!,
              );
            },
          );

          if (picked != null) {
            provider.setDateFilter(
              'custom',
              startDate: picked.start,
              endDate: picked.end,
            );
          } else {
            // If user cancels, deselect the chip
            provider.setDateFilter('');
          }
        }
      },
    );
  }

  Widget _buildOperationFilterChip(
    TransactionsListProvider provider,
    String label,
    String value,
  ) {
    final isSelected = provider.selectedOperations.contains(value);
    return FilterChip(
      label: Text(
        label,
        style: TextStyleHelper.instance.label11MediumInter.copyWith(
          color: isSelected ? appTheme.white_A700 : appTheme.primaryColor,
        ),
      ),
      selected: isSelected,
      selectedColor: appTheme.primaryColor,
      backgroundColor: Colors.transparent,
      side: BorderSide(color: appTheme.primaryColor),
      onSelected: (selected) {
        final currentOps = List<String>.from(provider.selectedOperations);
        if (selected) {
          currentOps.add(value);
        } else {
          currentOps.remove(value);
        }
        provider.setSelectedOperations(currentOps);
      },
    );
  }

  Widget _buildCanalFilterChip(
    TransactionsListProvider provider,
    String label,
    String value,
  ) {
    final isSelected = provider.selectedChannels.contains(value);
    return FilterChip(
      label: Text(
        label,
        style: TextStyleHelper.instance.label11MediumInter.copyWith(
          color: isSelected ? appTheme.white_A700 : appTheme.primaryColor,
        ),
      ),
      selected: isSelected,
      selectedColor: appTheme.primaryColor,
      backgroundColor: Colors.transparent,
      side: BorderSide(color: appTheme.primaryColor),
      onSelected: (selected) {
        final currentChannels = List<String>.from(provider.selectedChannels);
        if (selected) {
          currentChannels.add(value);
        } else {
          currentChannels.remove(value);
        }
        provider.setSelectedChannels(currentChannels);
      },
    );
  }

  Widget _buildTransactionItem(
    TransactionItemModel transactionItem,
    TransactionsListProvider provider,
    int index,
  ) {
    return Container(
      padding: EdgeInsets.all(16.h),
      decoration: BoxDecoration(
        color: appTheme.white_A700,
        borderRadius: BorderRadius.circular(12.h),
        boxShadow: [
          BoxShadow(
            color: appTheme.cyan_50_19,
            offset: Offset(2, 4),
            blurRadius: 50,
          ),
        ],
      ),
      child: _buildTransactionRow(transactionItem, provider),
    );
  }

  Widget _buildTransactionRow(
    TransactionItemModel transactionItem,
    TransactionsListProvider provider,
  ) {
    // Check if this transaction has a reclamation
    final reclamation = provider.getReclamationByTransactionRef(
      transactionItem.transactionRef,
    );

    final hasReclamation =
        reclamation != null && transactionItem.typeOpCode != 'RECLAM';

    return GestureDetector(
      onTap: () {
        // Check if this is a reclamation item (typeOpCode == 'RECLAM')
        if (transactionItem.typeOpCode == 'RECLAM') {
          // Show reclamation details for reclamation items
          // First try to find by transactionRef, then by name (reclamation number)
          var reclamation = provider.getReclamationByTransactionRef(
            transactionItem.transactionRef,
          );
          reclamation ??= provider.getReclamationByReclamNo(
            transactionItem.name,
          );

          if (reclamation != null) {
            ReclamationDetailsDialog.show(context, reclamation);
          }
        } else {
          // Show receipt for all transactions (claimed or not)
          provider.onTransactionItemTap(transactionItem);
        }
      },
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          // Left column: Icon + Operation Code
          SizedBox(
            width: 80.h,
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.center,
              mainAxisSize: MainAxisSize.min,
              children: [
                // Show reclamation icon above icon for claimed transactions
                if (transactionItem.canal?.isNotEmpty ??
                    false || transactionItem.isOnUs != null)
                  Container(
                    padding: EdgeInsets.symmetric(
                      horizontal: 4.h,
                      vertical: 2.h,
                    ),
                    margin: EdgeInsets.only(bottom: 4.h),
                    child: FittedBox(
                      fit: BoxFit.scaleDown,
                      child: Text(
                        _getCanalBadgeText(transactionItem),
                        style: TextStyleHelper.instance.label10MediumInter
                            .copyWith(
                              color: appTheme.primaryColor,
                              fontWeight: FontWeight.w300,
                            ),
                      ),
                    ),
                  ),
                if (hasReclamation)
                  Container(
                    margin: EdgeInsets.only(bottom: 4.h),
                    child: Icon(
                      Icons.report_problem_outlined,
                      size: 14.h,
                      color: appTheme.errorColor,
                    ),
                  ),
                // Show canal + ONUS/OFFUS for all non-RECLAM transactions (with or without reclamation)
                // if (!hasReclamation && transactionItem.typeOpCode != 'RECLAM')

                // Show reclamation badge for RECLAM type transactions
                if (transactionItem.typeOpCode == 'RECLAM')
                  Container(
                    padding: EdgeInsets.symmetric(
                      horizontal: 4.h,
                      vertical: 2.h,
                    ),
                    margin: EdgeInsets.only(bottom: 4.h),
                    decoration: BoxDecoration(
                      color: appTheme.primaryColor.withOpacity(0.1),
                      borderRadius: BorderRadius.circular(4.h),
                    ),
                    child: Text(
                      'key_op_reclam'.tr,
                      style: TextStyleHelper.instance.label10MediumInter
                          .copyWith(
                            color: appTheme.primaryColor,
                            fontWeight: FontWeight.w600,
                          ),
                    ),
                  ),
                CustomImageView(
                  imagePath: transactionItem.icon ?? '',
                  height: 20.h,
                  width: 50.h,
                ),
                SizedBox(height: 8.h),
                if (transactionItem.typeOpCode != 'RECLAM')
                  Container(
                    padding: EdgeInsets.only(right: 2.h, top: 1.h),
                    decoration: BoxDecoration(
                      color: (transactionItem.isPositive ?? false)
                          ? appTheme.cyan_100
                          : appTheme.deep_orange_100,
                      borderRadius: BorderRadius.circular(4.h),
                    ),
                    child: Text(
                      transactionItem.type ?? '',
                      style: TextStyleHelper.instance.label6MediumInter
                          .copyWith(
                            fontSize: 9.fSize,
                            color: (transactionItem.isPositive ?? false)
                                ? Color(0xFF2B6F71)
                                : appTheme.pink_900,
                          ),
                      overflow: TextOverflow.ellipsis,
                    ),
                  ),
              ],
            ),
          ),
          SizedBox(width: 18.h),

          // Middle column: Name + Info + Date/Time + Reclamation Info
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              mainAxisSize: MainAxisSize.min,
              children: [
                // Show reclamation info for RECLAM typeOpCode
                if (transactionItem.typeOpCode == 'RECLAM') ...[
                  // First line: Date - Time
                  Text(
                    '${TransactionUtils.formatDate(reclamation?.reclamEmisDate ?? DateTime.now())} - ${TransactionUtils.formatTime(reclamation?.reclamEmisDate ?? DateTime.now())}',
                    style: TextStyleHelper.instance.label10MediumInter.copyWith(
                      color: appTheme.gray_500,
                    ),
                  ),
                  SizedBox(height: 4.h),
                  // Second line: "Réclamation" label + reclamation number on same line
                  // RichText(
                  //   text: TextSpan(
                  //     text: 'key_op_reclam'.tr,
                  //     style: TextStyleHelper.instance.body12SemiBoldInter.copyWith(
                  //       color: appTheme.gray_600,
                  //     ),
                  //  children: [
                  Text(
                    reclamation?.reclamNo ?? '',
                    style: TextStyleHelper.instance.body12SemiBoldInter
                        .copyWith(
                          color: appTheme.black_900,
                          fontSize: 10.fSize,
                          //    ),
                          //   ),
                          //   ],
                        ),
                    overflow: TextOverflow.ellipsis,
                  ),
                ] else ...[
                  SizedBox(height: 2.h),
                  // First show date - time
                  Row(
                    children: [
                      Text(
                        transactionItem.date ?? '',
                        style: TextStyleHelper.instance.label11MediumInter,
                      ),
                      if (transactionItem.time?.isNotEmpty ?? false) ...[
                        SizedBox(width: 4.h),
                        Text(
                          '-',
                          style: TextStyleHelper.instance.label11MediumInter,
                        ),
                        SizedBox(width: 4.h),
                        Text(
                          transactionItem.time ?? '',
                          style: TextStyleHelper.instance.label10MediumInter,
                        ),
                      ],
                    ],
                  ),
                  SizedBox(height: 4.h),
                  // Show beneficiary info in a separate column (before amount)
                  _buildBeneficiaryColumn(transactionItem),
                ],
              ],
            ),
          ),
          // Right column: Amount (only show for non-RECLAM transactions)
          if (transactionItem.typeOpCode != 'RECLAM') ...[
            SizedBox(
              width: 70.h,
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.end,
                mainAxisSize: MainAxisSize.min,
                children: [
                  if (transactionItem.bgenOTP != true)
                    Text(
                      transactionItem.amount ?? '',
                      style: TextStyleHelper.instance.body12SemiBoldInter
                          .copyWith(
                            fontSize: 9.fSize,
                            color: (transactionItem.isPositive ?? false)
                                ? Color(0xFF39AE99)
                                : appTheme.red_A700,
                          ),
                      overflow: TextOverflow.ellipsis,
                    ),
                  if (_showOTPCountdown(transactionItem))
                    _buildOTPCountdown(transactionItem)
                  else if (transactionItem.bgenOTP == true &&
                      (transactionItem.counterDown ?? 0) <= 0)
                    Container(
                      margin: EdgeInsets.only(top: 2.h),
                      padding: EdgeInsets.symmetric(
                        horizontal: 6.h,
                        vertical: 1.h,
                      ),
                      decoration: BoxDecoration(
                        color: appTheme.errorColor.withOpacity(0.1),
                        borderRadius: BorderRadius.circular(4.h),
                      ),
                      child: Text(
                        'Expiré',
                        style: TextStyleHelper.instance.label10MediumInter
                            .copyWith(
                              fontSize: 9.fSize,
                              color: appTheme.errorColor,
                              fontWeight: FontWeight.w600,
                            ),
                      ),
                    ),
                ],
              ),
            ),
          ] else ...[
            SizedBox(
              width: 70.h,
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.end,
                mainAxisSize: MainAxisSize.min,
                children: [_buildReclamationStatus(reclamation)],
              ),
            ),
          ],
        ],
      ),
    );
  }

  /// Build reclamation status widget with color coding
  Widget _buildReclamationStatus(dynamic reclamation) {
    // Check if reclamation is null
    if (reclamation == null) {
      return const SizedBox.shrink();
    }

    // Check if reclamation has been treated (reclamReponseDate is not null)
    final isTreated = reclamation.reclamReponseDate != null;
    final statusColor = isTreated ? Color(0xFF39AE99) : appTheme.errorColor;
    final statusText = isTreated
        ? 'key_reclam_deja_traite'.tr
        : 'key_reclam_traitement_en_cours'.tr;

    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Container(
          padding: EdgeInsets.symmetric(horizontal: 6.h, vertical: 2.h),
          // decoration: BoxDecoration(
          //   color: statusColor.withOpacity(0.1),
          //   borderRadius: BorderRadius.circular(4.h),
          // ),
          child: Text(
            statusText,
            style: TextStyleHelper.instance.label10MediumInter.copyWith(
              color: statusColor,
              fontWeight: FontWeight.w600,
              fontSize: 9.fSize,
            ),
          ),
        ),
        // Show reclamation date if available
        if (reclamation.reclamEmisDate != null) ...[
          SizedBox(height: 4.h),
          // Text(
          //   '${'key_reclam_date_du'.tr} ${reclamation.reclamEmisDate.day.toString().padLeft(2, '0')}/${reclamation.reclamEmisDate.month.toString().padLeft(2, '0')}/${reclamation.reclamEmisDate.year}',
          //   style: TextStyleHelper.instance.label10MediumInter.copyWith(
          //     color: appTheme.gray_500,
          //   ),
          // ),
        ],
      ],
    );
  }

  bool _showOTPCountdown(TransactionItemModel item) {
    return item.bgenOTP == true && (item.counterDown ?? 0) > 0;
  }

  Widget _buildMiddleColumnInfo(TransactionItemModel item) {
    final type = item.type?.toLowerCase() ?? '';

    if (type.contains('otp') || item.bgenOTP == true) {
      return _buildOTPInfo(item);
    }

    if (type.contains('virement')) {
      return _buildBeneficiaryRIB(item);
    }

    if (type.contains('transfert') || type.contains('fond')) {
      return _buildBeneficiaryInfo(item);
    }

    if (item.infos != null && item.infos!.isNotEmpty) {
      return _buildBeneficiaryInfo(item);
    }

    return const SizedBox.shrink();
  }

  /// Build beneficiary as a separate column after date
  Widget _buildBeneficiaryColumn(TransactionItemModel item) {
    final type = item.type?.toLowerCase() ?? '';
    print(type);
    print(item.toString());
    // For Cash Out, show telDonneur (the beneficiary)
    if (type.contains('cash out')) {
      if (item.telDonneur != null && item.telDonneur!.isNotEmpty) {
        return Text(
          item.telDonneur!,
          style: TextStyleHelper.instance.label10MediumInter.copyWith(
            color: appTheme.gray_600,
          ),
          overflow: TextOverflow.ellipsis,
        );
      }
    }

    // First, show telBeneficiaire if available (for outgoing transactions)
    if (item.telBeneficiaire != null && item.telBeneficiaire!.isNotEmpty) {
      return Text(
        item.telBeneficiaire!,
        style: TextStyleHelper.instance.label10MediumInter.copyWith(
          color: appTheme.gray_600,
        ),
        overflow: TextOverflow.ellipsis,
      );
    }

    // Then try to show name field as beneficiary
    if (item.name != null && item.name!.isNotEmpty) {
      return Text(
        item.name!,
        style: TextStyleHelper.instance.label10MediumInter.copyWith(
          color: appTheme.gray_600,
        ),
        overflow: TextOverflow.ellipsis,
      );
    }

    // For OTP, show OTP info in this column
    if (type.contains('otp') || item.bgenOTP == true) {
      return _buildOTPInfo(item);
    }

    // For virement, show RIB
    if (type.contains('virement')) {
      return _buildBeneficiaryRIB(item);
    }

    // For transfert or payment, show beneficiary info
    if (type.contains('transfert') ||
        type.contains('fond') ||
        type.contains('paiement')) {
      return _buildBeneficiaryInfo(item);
    }

    // For cashin, show the name or telDonneur/telBeneficiaire from infos
    if (type.contains('cash')) {
      return _buildBeneficiaryInfo(item);
    }

    // For other transactions with infos, show the first info
    if (item.infos != null && item.infos!.isNotEmpty) {
      return _buildBeneficiaryInfo(item);
    }

    return const SizedBox.shrink();
  }

  Widget _buildOTPInfo(TransactionItemModel item) {
    if (item.infos != null && item.infos!.isNotEmpty) {
      final List<String> items = [];
      for (var info in item.infos!) {
        final label = info['label'] ?? '';
        final value = info['value'] ?? '';
        if (label.isNotEmpty && value.isNotEmpty) {
          items.add('$label $value');
        }
      }
      if (items.isNotEmpty) {
        return Text(
          items.join(' '),
          style: TextStyleHelper.instance.label10MediumInter.copyWith(
            color: appTheme.gray_600,
          ),
          overflow: TextOverflow.ellipsis,
        );
      }
    }
    return const SizedBox.shrink();
  }

  Widget _buildBeneficiaryRIB(TransactionItemModel item) {
    final rib = item.ribBeneficiaire;
    if (rib != null && rib.isNotEmpty) {
      return Text(
        rib,
        style: TextStyleHelper.instance.label10MediumInter.copyWith(
          color: appTheme.gray_600,
        ),
        overflow: TextOverflow.ellipsis,
      );
    }
    return const SizedBox.shrink();
  }

  Widget _buildBeneficiaryInfo(TransactionItemModel item) {
    if (item.infos == null || item.infos!.isEmpty) {
      return const SizedBox.shrink();
    }
    final firstInfo = item.infos!.first;
    String? beneficiaryKey;

    for (var key in firstInfo.keys) {
      print(firstInfo[key]);

      if (key.toLowerCase().contains('benef') ||
          key.toLowerCase().contains('bénéf') ||
          key.toLowerCase().contains('donneur') ||
          key.toLowerCase().contains('partieversante')) {
        beneficiaryKey = key;
        break;
      }
    }

    if (beneficiaryKey != null) {
      return Text(
        firstInfo[beneficiaryKey] ?? '',
        style: TextStyleHelper.instance.label10MediumInter.copyWith(
          color: appTheme.gray_600,
        ),
        overflow: TextOverflow.ellipsis,
      );
    }
    return const SizedBox.shrink();
  }

  Widget _buildOTPCountdown(TransactionItemModel item) {
    final isExpired = (item.counterDown ?? 0) <= 0;
    final countdownText = isExpired
        ? 'Expiré'
        : '${((item.counterDown ?? 0) ~/ 60).toString().padLeft(2, '0')}:${((item.counterDown ?? 0) % 60).toString().padLeft(2, '0')}';

    return Container(
      margin: EdgeInsets.only(top: 2.h),
      padding: EdgeInsets.symmetric(horizontal: 6.h, vertical: 1.h),
      decoration: BoxDecoration(
        color: isExpired
            ? appTheme.errorColor.withOpacity(0.1)
            : (item.counterDown ?? 0) < 30
            ? appTheme.errorColor.withOpacity(0.1)
            : appTheme.primaryColor.withOpacity(0.1),
        borderRadius: BorderRadius.circular(4.h),
      ),
      child: Row(
        mainAxisSize: MainAxisSize.min,
        children: [
          Icon(
            isExpired ? Icons.timer_off_outlined : Icons.timer_outlined,
            size: 10.h,
            color: isExpired
                ? appTheme.errorColor
                : (item.counterDown ?? 0) < 30
                ? appTheme.errorColor
                : appTheme.primaryColor,
          ),
          SizedBox(width: 2.h),
          Text(
            countdownText,
            style: TextStyleHelper.instance.label10MediumInter.copyWith(
              fontSize: 9.fSize,
              color: isExpired
                  ? appTheme.errorColor
                  : (item.counterDown ?? 0) < 30
                  ? appTheme.errorColor
                  : appTheme.primaryColor,
            ),
          ),
        ],
      ),
    );
  }

  /// Get combined canal badge text (ONUS/OFFUS + canal)
  String _getCanalBadgeText(TransactionItemModel item) {
    final List<String> parts = [];
    // Add canal if available
    if (item.canal?.isNotEmpty ?? false) {
      parts.add(item.canal ?? '');
    }
    // Add ONUS/OFFUS if available
    if (item.isOnUs != null) {
      parts.add((item.isOnUs ?? false) ? 'ONUS' : 'OFFUS');
    }

    return parts.join(' - ');
  }

  /// Show list of reclamations
  void _showReclamationsList(
    BuildContext context,
    TransactionsListProvider provider,
  ) {
    showModalBottomSheet(
      context: context,
      isScrollControlled: true,
      backgroundColor: Colors.transparent,
      builder: (context) => _buildReclamationsListSheet(context, provider),
    );
  }

  /// Build the reclamations list bottom sheet
  Widget _buildReclamationsListSheet(
    BuildContext context,
    TransactionsListProvider provider,
  ) {
    return Container(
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
                  style: TextStyleHelper.instance.title18SemiBoldSyne.copyWith(
                    color: appTheme.onBackground,
                  ),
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
              itemCount: provider.reclamations.length,
              separatorBuilder: (context, index) => SizedBox(height: 12.h),
              itemBuilder: (context, index) {
                final reclamation = provider.reclamations[index];
                return _buildReclamationItem(context, reclamation);
              },
            ),
          ),
          SizedBox(height: 16.h),
        ],
      ),
    );
  }

  /// Build a single reclamation item
  Widget _buildReclamationItem(BuildContext context, dynamic reclamation) {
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
                    reclamation.reclamNo ?? 'key_op_reclam'.tr,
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
                      'Du ${TransactionUtils.formatDate(reclamation.reclamEmisDate!)}',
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
}
