import 'dart:async';
import 'package:flutter/material.dart';

import '../../../core/app_export.dart';
import '../models/transaction_item_model.dart';

class TransactionItemWidget extends StatefulWidget {
  final TransactionItemModel transactionItem;
  final VoidCallback? onTap;

  const TransactionItemWidget({
    super.key,
    required this.transactionItem,
    this.onTap,
  });

  @override
  State<TransactionItemWidget> createState() => _TransactionItemWidgetState();
}

class _TransactionItemWidgetState extends State<TransactionItemWidget> {
  Timer? _timer;
  int _remainingSeconds = 0;

  @override
  void initState() {
    super.initState();
    _initializeCountdown();
  }

  @override
  void didUpdateWidget(TransactionItemWidget oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (oldWidget.transactionItem.counterDown !=
        widget.transactionItem.counterDown) {
      _initializeCountdown();
    }
  }

  void _initializeCountdown() {
    // Stop any existing timer
    _timer?.cancel();

    // Check if this is an OTP transaction with remaining time
    if (widget.transactionItem.bgenOTP == true &&
        widget.transactionItem.counterDown != null &&
        widget.transactionItem.counterDown! > 0) {
      _remainingSeconds = widget.transactionItem.counterDown!;
      _startCountdown();
    } else {
      _remainingSeconds = 0;
    }
  }

  void _startCountdown() {
    _timer = Timer.periodic(const Duration(seconds: 1), (timer) {
      if (_remainingSeconds > 0) {
        setState(() {
          _remainingSeconds--;
        });
      } else {
        timer.cancel();
      }
    });
  }

  @override
  void dispose() {
    _timer?.cancel();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return GestureDetector(
      onTap: () {
        widget.onTap?.call();
      },
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          SizedBox(
            width: 80.h,
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.center,
              mainAxisSize: MainAxisSize.min,
              children: [
                // Canal badge + ONUS/OFFUS (same as transactions_list_screen)
                if (widget.transactionItem.canal?.isNotEmpty ??
                    false || widget.transactionItem.isOnUs != null)
                  Container(
                    padding: EdgeInsets.symmetric(
                      horizontal: 4.h,
                      vertical: 2.h,
                    ),
                    margin: EdgeInsets.only(bottom: 4.h),
                    child: FittedBox(
                      fit: BoxFit.scaleDown,
                      child: Text(
                        _getCanalBadgeText(widget.transactionItem),
                        style: TextStyleHelper.instance.label10MediumInter
                            .copyWith(
                              color: appTheme.primaryColor,
                              fontWeight: FontWeight.w300,
                            ),
                      ),
                    ),
                  ),
                // Show reclamation warning icon for claimed transactions (but not for RECLAM type itself)
                if (widget.transactionItem.hasReclamation == true &&
                    widget.transactionItem.typeOpCode != 'RECLAM')
                  Container(
                    margin: EdgeInsets.only(bottom: 4.h),
                    child: Icon(
                      Icons.report_problem_outlined,
                      size: 14.h,
                      color: appTheme.errorColor,
                    ),
                  ),
                // Show RECLAM badge for RECLAM type transactions
                if (widget.transactionItem.typeOpCode == 'RECLAM')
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
                      'Réclamation',
                      style: TextStyleHelper.instance.label10MediumInter
                          .copyWith(
                            color: appTheme.primaryColor,
                            fontWeight: FontWeight.w600,
                          ),
                    ),
                  ),
                CustomImageView(
                  imagePath: widget.transactionItem.icon ?? '',
                  height: 20.h,
                  width: 50.h,
                ),
                SizedBox(height: 8.h),
                Container(
                  padding: EdgeInsets.only(right: 2.h, top: 1.h),
                  decoration: BoxDecoration(
                    color: (widget.transactionItem.isPositive ?? false)
                        ? Color(0xFFC5F9EF)
                        : appTheme.deep_orange_100,
                    borderRadius: BorderRadius.circular(4.h),
                  ),
                  child: Text(
                    widget.transactionItem.type ?? '',
                    style: TextStyleHelper.instance.label6MediumInter.copyWith(
                      fontSize: 9.fSize,
                      color: (widget.transactionItem.isPositive ?? false)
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
          // Middle column: Name + Type-specific info + Date + Time (takes remaining space)
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              mainAxisSize: MainAxisSize.min,
              children: [
                // Dynamic beneficiary - show based on transaction type (same as transactions_list_screen)
                _buildBeneficiaryColumn(),
                SizedBox(height: 2.h),
                // Type-specific info based on transaction type
                _buildMiddleColumnInfo(),
                // Date + Time
                Row(
                  children: [
                    Text(
                      widget.transactionItem.date ?? '',
                      style: TextStyleHelper.instance.label11MediumInter,
                    ),
                    if (widget.transactionItem.time?.isNotEmpty ?? false) ...[
                      SizedBox(width: 4.h),
                      Text(
                        '-',
                        style: TextStyleHelper.instance.label11MediumInter,
                      ),
                      SizedBox(width: 4.h),
                      Text(
                        widget.transactionItem.time ?? '',
                        style: TextStyleHelper.instance.label10MediumInter,
                      ),
                    ],
                  ],
                ),
              ],
            ),
          ),
          SizedBox(width: 8.h),
          // Right column: Amount + Countdown (fixed width, right aligned)
          // For RECLAM type, show reclamation status instead of amount
          SizedBox(
            width: 70.h,
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.end,
              mainAxisSize: MainAxisSize.min,
              children: [
                // Show amount for normal transactions, reclamation status for RECLAM
                if (widget.transactionItem.typeOpCode == 'RECLAM')
                  _buildReclamationStatus()
                else ...[
                  // Amount
                  if (widget.transactionItem.bgenOTP != true)
                    Text(
                      widget.transactionItem.amount ?? '',
                      style: TextStyleHelper.instance.body12SemiBoldInter
                          .copyWith(
                            fontSize: 9.fSize,
                            color: (widget.transactionItem.isPositive ?? false)
                                ? Color(0xFF39AE99)
                                : appTheme.red_A700,
                          ),
                      overflow: TextOverflow.ellipsis,
                    ),
                  // OTP Countdown
                  if (_showOTPCountdown() || _isExpired()) _buildOTPCountdown(),
                ],
              ],
            ),
          ),
        ],
      ),
    );
  }

  /// Get combined canal badge text (canal - ONUS/OFFUS)
  /// Matches the pattern from transactions_list_screen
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

  /// Build beneficiary as a separate column after date
  /// Following the same logic as transactions_list_screen
  Widget _buildBeneficiaryColumn() {
    final type = widget.transactionItem.type?.toLowerCase() ?? '';

    // For Cash Out, show telDonneur (the beneficiary)
    if (type.contains('cash out')) {
      if (widget.transactionItem.telDonneur != null &&
          widget.transactionItem.telDonneur!.isNotEmpty) {
        return Text(
          widget.transactionItem.telDonneur!,
          style: TextStyleHelper.instance.label10MediumInter.copyWith(
            color: appTheme.gray_600,
          ),
          overflow: TextOverflow.ellipsis,
        );
      }
    }

    // First, show telBeneficiaire if available (for outgoing transactions)
    if (widget.transactionItem.telBeneficiaire != null &&
        widget.transactionItem.telBeneficiaire!.isNotEmpty) {
      return Text(
        widget.transactionItem.telBeneficiaire!,
        style: TextStyleHelper.instance.label10MediumInter.copyWith(
          color: appTheme.gray_600,
        ),
        overflow: TextOverflow.ellipsis,
      );
    }

    // Then try to show name field as beneficiary
    if (widget.transactionItem.name != null &&
        widget.transactionItem.name!.isNotEmpty) {
      return Text(
        widget.transactionItem.name!,
        style: TextStyleHelper.instance.label10MediumInter.copyWith(
          color: appTheme.gray_600,
        ),
        overflow: TextOverflow.ellipsis,
      );
    }

    // For OTP, show OTP info in this column
    if (type.contains('otp') || widget.transactionItem.bgenOTP == true) {
      return _buildOTPInfo();
    }

    // For virement, show RIB
    if (type.contains('virement')) {
      return _buildBeneficiaryRIB();
    }

    // For transfert or payment, show beneficiary info
    if (type.contains('transfert') ||
        type.contains('fond') ||
        type.contains('paiement')) {
      return _buildBeneficiaryInfo();
    }

    // For cashin, show the name or telDonneur/telBeneficiaire from infos
    if (type.contains('cash')) {
      return _buildBeneficiaryInfo();
    }

    // For other transactions with infos, show the first info
    if (widget.transactionItem.infos != null &&
        widget.transactionItem.infos!.isNotEmpty) {
      return _buildBeneficiaryInfo();
    }

    return const SizedBox.shrink();
  }

  bool _showOTPCountdown() {
    return widget.transactionItem.bgenOTP == true && _remainingSeconds > 0;
  }

  bool _isExpired() {
    return widget.transactionItem.bgenOTP == true && _remainingSeconds <= 0;
  }

  bool _showAdditionalInfo() {
    return widget.transactionItem.infos != null &&
        widget.transactionItem.infos!.isNotEmpty;
  }

  bool _showBeneficiaryInfo() {
    // Check if there's beneficiary info in the first info item
    if (widget.transactionItem.infos != null &&
        widget.transactionItem.infos!.isNotEmpty) {
      final firstInfo = widget.transactionItem.infos!.first;
      // Look for common beneficiary keys
      return firstInfo.keys.any(
        (key) =>
            key.toLowerCase().contains('benef') ||
            key.toLowerCase().contains('bénéf') ||
            key.toLowerCase().contains('donneur') ||
            key.toLowerCase().contains('partieversante'),
      );
    }
    return false;
  }

  Widget _buildMiddleColumnInfo() {
    final type = widget.transactionItem.type?.toLowerCase() ?? '';

    // OTP type: Already handled in _buildBeneficiaryColumn(), skip here to avoid duplication
    if (type.contains('otp') || widget.transactionItem.bgenOTP == true) {
      return const SizedBox.shrink();
    }

    // Virement type: Show Bénéficiaire RIB info
    if (type.contains('virement')) {
      return _buildBeneficiaryRIB();
    }

    // Transfert de Fonds: Show Bénéficiaire info
    if (type.contains('transfert') || type.contains('fond')) {
      return _buildBeneficiaryInfo();
    }

    // Default: Show beneficiary if available
    if (_showBeneficiaryInfo()) {
      return _buildBeneficiaryInfo();
    }

    return const SizedBox.shrink();
  }

  /// Check if OTP info should be rendered in the middle column
  /// Returns true if this is an OTP transaction that already has its info rendered in _buildBeneficiaryColumn
  bool _shouldShowOTPInMiddleColumn() {
    final type = widget.transactionItem.type?.toLowerCase() ?? '';
    // OTP is handled in _buildBeneficiaryColumn, so don't duplicate in _buildMiddleColumnInfo
    return !(type.contains('otp') || widget.transactionItem.bgenOTP == true);
  }

  Widget _buildOTPInfo() {
    // Show OTP info on one line: combine Montant and OTP

    if (widget.transactionItem.infos != null &&
        widget.transactionItem.infos!.isNotEmpty) {
      final List<String> items = [];
      for (var info in widget.transactionItem.infos!) {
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

  Widget _buildEmetteurInfo() {
    // Show Emetteur from infos
    if (widget.transactionItem.infos != null &&
        widget.transactionItem.infos!.isNotEmpty) {
      for (var info in widget.transactionItem.infos!) {
        final label = info['label'] ?? '';
        if (label.toLowerCase().contains('donneur') ||
            label.toLowerCase().contains('émetteur') ||
            label.toLowerCase().contains('emetteur')) {
          return Text(
            info['value'] ?? '',
            style: TextStyleHelper.instance.label10MediumInter.copyWith(
              color: appTheme.gray_600,
            ),
            overflow: TextOverflow.ellipsis,
          );
        }
      }
    }
    return const SizedBox.shrink();
  }

  Widget _buildBeneficiaryRIB() {
    // Show RIB of beneficiary directly from ribBeneficiaire field
    final rib = widget.transactionItem.ribBeneficiaire;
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

  Widget _buildBeneficiaryInfo() {
    // Add null/empty check before accessing .first
    if (widget.transactionItem.infos == null ||
        widget.transactionItem.infos!.isEmpty) {
      return const SizedBox.shrink();
    }
    final firstInfo = widget.transactionItem.infos!.first;
    String? beneficiaryKey;
    for (var key in firstInfo.keys) {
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

  Widget _buildOTPCountdown() {
    final isExpired = _remainingSeconds <= 0;
    final countdownText = isExpired
        ? 'Expiré'
        : '${(_remainingSeconds ~/ 60).toString().padLeft(2, '0')}:${(_remainingSeconds % 60).toString().padLeft(2, '0')}';

    return Container(
      margin: EdgeInsets.only(top: 2.h),
      padding: EdgeInsets.symmetric(horizontal: 6.h, vertical: 1.h),
      decoration: BoxDecoration(
        color: isExpired
            ? appTheme.errorColor.withOpacity(0.1)
            : _remainingSeconds < 30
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
                : _remainingSeconds < 30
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
                  : _remainingSeconds < 30
                  ? appTheme.errorColor
                  : appTheme.primaryColor,
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildAdditionalInfo() {
    // Add null/empty check before accessing .first
    if (widget.transactionItem.infos == null ||
        widget.transactionItem.infos!.isEmpty) {
      return const SizedBox.shrink();
    }
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: widget.transactionItem.infos!.map((info) {
        return Padding(
          padding: EdgeInsets.only(top: 2.h),
          child: Row(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text(
                '${info['label']}: ',
                style: TextStyleHelper.instance.label10MediumInter.copyWith(
                  color: appTheme.gray_600,
                ),
              ),
              Expanded(
                child: Text(
                  info['value'] ?? '',
                  style: TextStyleHelper.instance.label10MediumInter.copyWith(
                    color: appTheme.black_900,
                  ),
                  overflow: TextOverflow.ellipsis,
                ),
              ),
            ],
          ),
        );
      }).toList(),
    );
  }

  /// Build reclamation status widget with color coding
  /// Matches the pattern from transactions_list_screen
  Widget _buildReclamationStatus() {
    final item = widget.transactionItem;

    // Check if reclamation has been treated (reclamReponseDate is not null)
    final isTreated = item.reclamReponseDate != null;
    final statusColor = isTreated ? Color(0xFF39AE99) : appTheme.errorColor;
    final statusText = isTreated ? 'Déjà traité' : 'En cours';

    return Column(
      crossAxisAlignment: CrossAxisAlignment.end,
      children: [
        Container(
          padding: EdgeInsets.symmetric(horizontal: 6.h, vertical: 2.h),
          child: Text(
            statusText,
            style: TextStyleHelper.instance.label10MediumInter.copyWith(
              color: statusColor,
              fontWeight: FontWeight.w600,
              fontSize: 9.fSize,
            ),
          ),
        ),
      ],
    );
  }
}
