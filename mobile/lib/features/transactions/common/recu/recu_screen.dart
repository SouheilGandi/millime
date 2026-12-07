import 'package:flutter/material.dart';
import 'package:intl/intl.dart';
import 'package:millime/core/app_export.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';
import 'package:millime/features/transactions/common/recu/recu_model.dart';
import 'package:millime/models/transaction.dart';
import 'package:millime/models/typeReclam.dart';
import 'package:millime/widgets/app_bar/custom_app_bar_v2.dart';

/// Height spacing unit - use multiples of this for consistent spacing
const double _spacingUnit = 0.5;

class ReceiptPage extends StatefulWidget {
  final ReceiptModel data;

  const ReceiptPage({super.key, required this.data});

  @override
  State<ReceiptPage> createState() => _ReceiptPageState();
}

class _ReceiptPageState extends State<ReceiptPage> {
  final TextEditingController _descriptionController = TextEditingController();
  bool _isSubmitting = false;
  String? _reclamationType;
  String? _errorMessage;
  bool _submissionSuccess = false;
  bool _hasExistingReclamation =
      false; // Check if transaction already has a reclamation
  TypeReclam? _loadedTypeReclam; // Store loaded typeReclam from API

  /// Get devise code from AuthProvider (language-aware)
  String get _deviseCodeAlpha {
    try {
      final authProvider = context.read<AuthProvider>();
      return authProvider.deviseCodeAlpha;
    } catch (e) {
      return 'TND'; // Fallback
    }
  }

  /// Get decimal places from AuthProvider (language-aware)
  int get _deviseNbrDec {
    try {
      final authProvider = context.read<AuthProvider>();
      return authProvider.deviseNbrDec;
    } catch (e) {
      return 3; // Fallback
    }
  }

  @override
  void initState() {
    super.initState();
    // Load reclamation type and check for existing reclamations
    _loadReclamationType();
    // Defer reclamation check to after build to avoid setState during build
    WidgetsBinding.instance.addPostFrameCallback((_) {
      _checkExistingReclamations();
    });
  }

  /// Check if this transaction already has a pending reclamation
  Future<void> _checkExistingReclamations() async {
    if (widget.data.transactionRef == null ||
        widget.data.transactionRef!.isEmpty) {
      return;
    }

    try {
      final reclamationProvider = context.read<ReclamationProvider>();
      final userTel = reclamationProvider.getUserPhone();

      if (userTel == null || userTel.isEmpty) return;

      // Load user's reclamations
      await reclamationProvider.loadReclamations(userTel);

      // Check if this transaction already has a pending reclamation
      // A pending reclamation is one where reclamReponseDate is null
      final hasPending = reclamationProvider.reclamations.any(
        (reclam) =>
            reclam.transRef == widget.data.transactionRef &&
            reclam.reclamReponseDate == null,
      );

      if (mounted) {
        setState(() {
          _hasExistingReclamation = hasPending;
        });
      }
    } catch (e) {
      // Error checking existing reclamations
    }
  }

  /// Load reclamation type from API based on transaction operation code
  /// This matches the old app behavior: chargerListeTypeReclam(codeOp)
  Future<void> _loadReclamationType() async {
    if (widget.data.typeOpCode == null || widget.data.typeOpCode!.isEmpty) {
      return;
    }

    try {
      final reclamationProvider = context.read<ReclamationProvider>();
      final typeReclam = await reclamationProvider.loadTypeReclamByCodeOp(
        widget.data.typeOpCode ?? '',
      );

      if (typeReclam != null && mounted) {
        setState(() {
          _loadedTypeReclam = typeReclam;
          _reclamationType = typeReclam.typeReclamDsg;
        });
      } else if (mounted) {
        // Fallback to local mapping if API returns nothing
        setState(() {
          _reclamationType = _getReclamationType(widget.data.typeOpCode);
        });
      }
    } catch (e) {
      // Error loading typeReclam
      // Fallback to local mapping on error
      if (mounted) {
        setState(() {
          _reclamationType = _getReclamationType(widget.data.typeOpCode);
        });
      }
    }
  }

  @override
  void dispose() {
    _descriptionController.dispose();
    super.dispose();
  }

  /// Map transaction codeOp to reclamation type
  String? _getReclamationType(String? codeOp) {
    if (codeOp == null || codeOp.isEmpty) return null;

    // Map transaction operation codes to reclamation types
    // These map to the typeReclam codes from the backend
    switch (codeOp.toUpperCase()) {
      case 'TRANFOND':
      case 'TRANFOND_WALLET':
        return 'Transfert de Fonds';
      case 'VIREM':
      case 'VIREMENT':
        return 'Virement';
      case 'PAIEMENT':
      case 'PAIECOMM':
        return 'Paiement';
      case 'CASHIN':
        return 'Cash in';
      case 'CASHOUT':
      case 'CASH_OUT':
        return 'Cash out';
      default:
        return codeOp;
    }
  }

  /// Check if transaction is OTP (Cash Out should show full info like regular transactions)
  bool _isOTPOrCashOut(ReceiptModel data) {
    return data.isOTP;
  }

  /// Show the reclamation bottom sheet
  void _showReclamationBottomSheet() {
    showModalBottomSheet(
      context: context,
      isScrollControlled: true,
      backgroundColor: Colors.transparent,
      builder: (context) => _buildReclamationBottomSheet(),
    );
  }

  Widget _buildReclamationBottomSheet() {
    return Container(
      padding: EdgeInsets.only(
        bottom: MediaQuery.of(context).viewInsets.bottom,
      ),
      decoration: BoxDecoration(
        color: appTheme.white_A700,
        borderRadius: BorderRadius.vertical(top: Radius.circular(20)),
      ),
      child: SingleChildScrollView(
        padding: const EdgeInsets.all(24),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            // Handle bar
            Center(
              child: Container(
                width: 40,
                height: 4,
                decoration: BoxDecoration(
                  color: Colors.grey[300],
                  borderRadius: BorderRadius.circular(2),
                ),
              ),
            ),
            const SizedBox(height: _spacingUnit * 20),

            // Title
            Text(
              'key_reclamer'.tr,
              style: TextStyle(
                fontSize: 20,
                fontWeight: FontWeight.bold,
                color: appTheme.black_900,
              ),
            ),
            const SizedBox(height: _spacingUnit * 8),

            // Auto-detected type info
            if (_reclamationType != null) ...[
              Container(
                padding: const EdgeInsets.symmetric(
                  horizontal: 12,
                  vertical: _spacingUnit * 8,
                ),
                decoration: BoxDecoration(
                  color: appTheme.primaryColor.withValues(alpha: 0.1),
                  borderRadius: BorderRadius.circular(8),
                ),
                child: Row(
                  children: [
                    Icon(
                      Icons.info_outline,
                      size: 16,
                      color: appTheme.primaryColor,
                    ),
                    const SizedBox(width: 8),
                    Expanded(
                      child: Text(
                        'Type: $_reclamationType',
                        style: TextStyle(
                          color: appTheme.primaryColor,
                          fontWeight: FontWeight.w500,
                        ),
                      ),
                    ),
                  ],
                ),
              ),
              const SizedBox(height: _spacingUnit * 16),
            ],

            // Description label
            Text(
              "key_des_reclam".tr,
              style: TextStyle(
                fontSize: 14,
                fontWeight: FontWeight.w600,
                color: appTheme.black_900,
              ),
            ),
            const SizedBox(height: _spacingUnit * 8),

            // Description text field
            TextField(
              style: TextStyle(color: appTheme.black_900),
              controller: _descriptionController,
              maxLines: 4,
              decoration: InputDecoration(
                hintText: 'key_desc_probleme'.tr,
                hintStyle: TextStyle(color: appTheme.greyCustom),
                border: OutlineInputBorder(
                  borderRadius: BorderRadius.circular(12),
                  borderSide: BorderSide(color: appTheme.borderColor),
                ),
                enabledBorder: OutlineInputBorder(
                  borderRadius: BorderRadius.circular(12),
                  borderSide: BorderSide(color: appTheme.borderColor),
                ),
                focusedBorder: OutlineInputBorder(
                  borderRadius: BorderRadius.circular(12),
                  borderSide: BorderSide(
                    color: appTheme.primaryColor,
                    width: 2,
                  ),
                ),
              ),
            ),
            const SizedBox(height: _spacingUnit * 8),

            // Error message
            if (_errorMessage != null) ...[
              Container(
                padding: const EdgeInsets.all(12),
                decoration: BoxDecoration(
                  color: appTheme.errorColor.withOpacity(0.1),
                  borderRadius: BorderRadius.circular(8),
                ),
                child: Row(
                  children: [
                    Icon(
                      Icons.error_outline,
                      color: appTheme.errorColor,
                      size: 20,
                    ),
                    const SizedBox(width: 8),
                    Expanded(
                      child: Text(
                        _errorMessage!,
                        style: TextStyle(
                          color: appTheme.errorColor,
                          fontSize: 12,
                        ),
                      ),
                    ),
                  ],
                ),
              ),
              const SizedBox(height: _spacingUnit * 8),
            ],

            // Success message
            if (_submissionSuccess) ...[
              Container(
                padding: const EdgeInsets.all(12),
                decoration: BoxDecoration(
                  color: appTheme.successColor.withOpacity(0.1),
                  borderRadius: BorderRadius.circular(8),
                ),
                child: Row(
                  children: [
                    Icon(
                      Icons.check_circle_outline,
                      color: appTheme.successColor,
                      size: 20,
                    ),
                    const SizedBox(width: 8),
                    Expanded(
                      child: Text(
                        'key_reclamation_success'.tr,
                        style: TextStyle(color: Colors.green, fontSize: 12),
                      ),
                    ),
                  ],
                ),
              ),
              const SizedBox(height: _spacingUnit * 8),
            ],

            const SizedBox(height: _spacingUnit * 16),

            // Submit button
            SizedBox(
              width: double.infinity,
              child: ElevatedButton(
                onPressed: _isSubmitting ? null : _submitReclamation,
                style: ElevatedButton.styleFrom(
                  backgroundColor: appTheme.primaryColor,
                  foregroundColor: Colors.white,
                  padding: const EdgeInsets.symmetric(
                    vertical: _spacingUnit * 16,
                  ),
                  shape: RoundedRectangleBorder(
                    borderRadius: BorderRadius.circular(12),
                  ),
                ),
                child: _isSubmitting
                    ? const SizedBox(
                        height: 20,
                        width: 20,
                        child: CircularProgressIndicator(
                          strokeWidth: 2,
                          color: Colors.white,
                        ),
                      )
                    : Text(
                        'key_valider'.tr,
                        style: TextStyle(
                          fontSize: 16,
                          fontWeight: FontWeight.w600,
                        ),
                      ),
              ),
            ),
            const SizedBox(height: _spacingUnit * 16),
          ],
        ),
      ),
    );
  }

  /// Submit the reclamation
  /// Uses ReclamationProvider to submit, matching old app behavior
  Future<void> _submitReclamation() async {
    final description = _descriptionController.text.trim();

    if (description.isEmpty) {
      setState(() {
        _errorMessage = 'Veuillez décrire votre problème';
      });
      return;
    }

    setState(() {
      _isSubmitting = true;
      _errorMessage = null;
    });

    try {
      // Get ReclamationProvider from context
      final reclamationProvider = context.read<ReclamationProvider>();

      // Get user info from provider (like old app: reclamDeclarant)
      final userName = reclamationProvider.getUserFullName() ?? 'User';
      final userTel = reclamationProvider.getUserPhone() ?? '';

      if (userTel.isEmpty) {
        setState(() {
          _isSubmitting = false;
          _errorMessage = 'Utilisateur non connecté';
        });
        return;
      }

      // Create Transaction object from receipt data (like old app: Transaction(transId, transReference))
      final transaction = Transaction(
        transId: widget.data.transactionId,
        transReference: widget.data.transactionRef,
        codeOp: widget.data.typeOpCode,
      );

      // Select the transaction in provider (this also loads typeReclam based on codeOp)
      reclamationProvider.selectTransaction(transaction);

      // Set the description
      reclamationProvider.setDescription(description);

      // If typeReclam wasn't loaded automatically, use the one we loaded
      if (reclamationProvider.selectedReclamationType == null &&
          _loadedTypeReclam != null) {
        reclamationProvider.selectReclamationType(_loadedTypeReclam!);
      }

      // Submit the reclamation
      final success = await reclamationProvider.submitReclamation(
        declarantTel: userTel,
        declarantName: userName,
      );

      if (success && mounted) {
        setState(() {
          _isSubmitting = false;
          _submissionSuccess = true;
        });

        // Close bottom sheet after short delay
        await Future.delayed(const Duration(seconds: 1));
        if (mounted) {
          Navigator.pop(context);
        }
      } else if (mounted) {
        setState(() {
          _isSubmitting = false;
          _errorMessage =
              reclamationProvider.error ?? 'Erreur lors de la soumission';
        });
      }
    } catch (e) {
      if (mounted) {
        setState(() {
          _isSubmitting = false;
          _errorMessage = 'Erreur lors de la soumission: $e';
        });
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    final size = MediaQuery.of(context).size;
    final isSmallScreen = size.width < 360;

    // Formatting date and time
    final String formattedDate = DateFormat(
      'dd-MM-yyyy',
    ).format(widget.data.timestamp);
    final String formattedTime = DateFormat(
      'HH:mm',
    ).format(widget.data.timestamp);

    // For OTP and Cash Out transactions, show simplified info: beneficiary, amount (in amount card), and OTP/code
    // For non-OTP/non-Cash Out transactions, show the full info rows
    final List<Map<String, String>> infoRows = [];

    if (_isOTPOrCashOut(widget.data)) {
      // OTP/Cash Out: only show beneficiary in info rows (OTP/code will be shown in amount card as title)
      infoRows.add({
        'label': 'key_beneficiaire'.tr,
        'value': widget.data.beneficiary,
      });
    } else {
      // Non-OTP: show full info (but use OTP label for Cash Out)
      infoRows.addAll([
        {
          'label': 'key_code_autorisation'.tr,
          'value': widget.data.authorizationCode,
        },

        {'label': 'key_beneficiaire'.tr, 'value': widget.data.beneficiary},
      ]);

      // Paiement: add Donneur d'ordre + Référence facture after Bénéficiaire
      if (widget.data.isPaiement) {
        if (widget.data.senderName.isNotEmpty) {
          infoRows.add({
            'label': 'key_donneur_ordre'.tr,
            'value': widget.data.senderName,
          });
        }
        if (widget.data.invoiceReference.isNotEmpty) {
          infoRows.add({
            'label': 'key_reference_facture'.tr,
            'value': widget.data.invoiceReference,
          });
        }
      }

      if (widget.data.isCashOut) {
        infoRows.add({'label': 'OTP', 'value': widget.data.otp});
      }
    }

    return Scaffold(
      backgroundColor: appTheme.white_A700,
      appBar: CustomAppBarV2(title: 'key_recu'.tr),

      body: SingleChildScrollView(
        padding: EdgeInsets.symmetric(horizontal: isSmallScreen ? 16 : 24),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            const SizedBox(height: _spacingUnit * 10),
            _buildHeaderPill(widget.data.title),
            const SizedBox(height: _spacingUnit * 20),

            // Show warning banner if data is incomplete (e.g., from notification without full fetch)
            if (!widget.data.isDataComplete) ...[
              _buildIncompleteDataWarning(),
              const SizedBox(height: _spacingUnit * 20),
            ],
            Text(
              '$formattedDate\n$formattedTime',
              textAlign: TextAlign.right,
              style: TextStyle(
                color: appTheme.blue_gray_900,
                fontWeight: FontWeight.bold,
              ),
            ),
            const Divider(height: 40, thickness: 0.5),

            // Info rows using the list generated from the model
            ...infoRows.map(
              (item) => Padding(
                padding: const EdgeInsets.symmetric(
                  vertical: _spacingUnit * 12.0,
                ),
                child: Row(
                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      item['label']!,
                      style: TextStyle(
                        fontWeight: FontWeight.w500,
                        color: appTheme.black_900,
                      ),
                    ),
                    Flexible(
                      child: Text(
                        item['value']!,
                        textAlign: TextAlign.right,
                        style: const TextStyle(
                          color: Color(0xFF136472),
                          fontWeight: FontWeight.bold,
                        ),
                      ),
                    ),
                  ],
                ),
              ),
            ),

            const SizedBox(height: _spacingUnit * 20),
            _buildAmountCard(),

            // Hide balance card for OTP and Cash Out transactions
            if (!_isOTPOrCashOut(widget.data)) ...[
              const SizedBox(height: _spacingUnit * 20),
              _buildBalanceCard(),
            ],

            // Hide description for OTP and Cash Out transactions
            if (!_isOTPOrCashOut(widget.data) &&
                widget.data.description.isNotEmpty) ...[
              const SizedBox(height: _spacingUnit * 30),
              Text(
                'key_desc_maj'.tr,
                style: const TextStyle(
                  color: Colors.grey,
                  fontSize: 12,
                  fontWeight: FontWeight.bold,
                ),
              ),
              const SizedBox(height: _spacingUnit * 5),
              Text(
                widget.data.description,
                style: const TextStyle(
                  color: Color(0xFF136472),
                  fontWeight: FontWeight.bold,
                ),
              ),
            ],

            // Reclamation button (only shown when navigating from transactions list)
            // Hide if: already submitted, or already has pending reclamation
            if (widget.data.showReclamationButton &&
                !_submissionSuccess &&
                !_hasExistingReclamation) ...[
              const SizedBox(height: _spacingUnit * 30),
              SizedBox(
                width: double.infinity,
                child: OutlinedButton.icon(
                  onPressed: _showReclamationBottomSheet,
                  icon: const Icon(Icons.report_problem_outlined),
                  label: Text('key_reclamer'.tr),
                  style: OutlinedButton.styleFrom(
                    foregroundColor: appTheme.primaryColor,
                    side: BorderSide(color: appTheme.primaryColor),
                    padding: const EdgeInsets.symmetric(
                      vertical: _spacingUnit * 14,
                    ),
                    shape: RoundedRectangleBorder(
                      borderRadius: BorderRadius.circular(12),
                    ),
                  ),
                ),
              ),
            ],

            // Show success message if reclamation was submitted
            if (_submissionSuccess) ...[
              const SizedBox(height: _spacingUnit * 30),
              Container(
                padding: const EdgeInsets.all(16),
                decoration: BoxDecoration(
                  color: appTheme.successColor.withOpacity(0.1),
                  borderRadius: BorderRadius.circular(12),
                  border: Border.all(color: appTheme.successColor),
                ),
                child: Row(
                  children: [
                    Icon(Icons.check_circle, color: appTheme.successColor),
                    const SizedBox(width: 12),
                    Expanded(
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Text(
                            'key_reclamation_soumise'.tr,
                            style: TextStyle(
                              color: appTheme.successColor,
                              fontWeight: FontWeight.bold,
                              fontSize: 14,
                            ),
                          ),
                          const SizedBox(height: 4),
                          Text(
                            'key_reclamation_message'.tr,
                            style: TextStyle(
                              color: appTheme.onSurfaceVariant,
                              fontSize: 12,
                            ),
                          ),
                        ],
                      ),
                    ),
                  ],
                ),
              ),
            ],

            // Show info if transaction already has a pending reclamation
            if (_hasExistingReclamation) ...[
              const SizedBox(height: _spacingUnit * 30),
              Container(
                padding: const EdgeInsets.all(16),
                decoration: BoxDecoration(
                  color: appTheme.primaryColor.withOpacity(0.1),
                  borderRadius: BorderRadius.circular(12),
                  border: Border.all(color: appTheme.primaryColor),
                ),
                child: Row(
                  children: [
                    Icon(Icons.info_outline, color: appTheme.primaryColor),
                    const SizedBox(width: 12),
                    Expanded(
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Text(
                            'key_reclam_en_cours'.tr,
                            style: TextStyle(
                              color: appTheme.primaryColor,
                              fontWeight: FontWeight.bold,
                              fontSize: 14,
                            ),
                          ),
                          const SizedBox(height: 4),
                          Text(
                            'key_reclam_deja'.tr,
                            style: TextStyle(
                              color: appTheme.onSurfaceVariant,
                              fontSize: 12,
                            ),
                          ),
                        ],
                      ),
                    ),
                  ],
                ),
              ),
            ],
          ],
        ),
      ),
    );
  }

  // --- Helper methods using the 'data' model ---

  Widget _buildHeaderPill(String text) {
    return Center(
      child: Container(
        padding: const EdgeInsets.symmetric(
          vertical: _spacingUnit * 12,
          horizontal: 40,
        ),
        decoration: BoxDecoration(
          border: Border.all(color: appTheme.teal_400),
          borderRadius: BorderRadius.circular(30),
        ),
        child: Text(
          text,
          style: TextStyle(
            color: appTheme.teal_400,
            fontWeight: FontWeight.w600,
          ),
        ),
      ),
    );
  }

  Widget _buildAmountCard() {
    // For OTP and Cash Out transactions, show simplified: just the amount with OTP/code label
    if (_isOTPOrCashOut(widget.data)) {
      return Container(
        padding: const EdgeInsets.all(20),
        decoration: BoxDecoration(
          color: const Color(0xFF136472),
          borderRadius: BorderRadius.circular(20),
        ),
        child: Column(
          children: [
            _row(
              'OTP',
              widget.data.authorizationCode,
              Colors.white,
              isTotal: true,
            ),
            const SizedBox(height: 10),
            _row(
              'amount'.tr,
              '${widget.data.amount.toStringAsFixed(_deviseNbrDec)} $_deviseCodeAlpha',
              Colors.white,
            ),
          ],
        ),
      );
    }

    // For incoming transfers and Paiement, don't show commission, TVA and total
    // Paiement: commission is borne by beneficiary, not the donneur d'ordre
    final bool showCommissionAndTax =
        !widget.data.isIncomingTransfer && !widget.data.isPaiement;

    return Container(
      padding: const EdgeInsets.all(20),
      decoration: BoxDecoration(
        color: const Color(0xFF136472),
        borderRadius: BorderRadius.circular(20),
      ),
      child: Column(
        children: [
          _row(
            'amount'.tr,
            '${widget.data.amount.toStringAsFixed(_deviseNbrDec)} $_deviseCodeAlpha',
            Colors.white,
          ),
          if (showCommissionAndTax) ...[
            _row(
              'key_res_hist_commHT'.tr,
              '${widget.data.commission.toStringAsFixed(_deviseNbrDec)} $_deviseCodeAlpha',
              Colors.white,
            ),
            _row(
              'key_res_hist_tva'.tr,
              '${widget.data.tva.toStringAsFixed(_deviseNbrDec)} $_deviseCodeAlpha',
              Colors.white,
            ),
            const Divider(color: Colors.white54, height: 25),
            _row(
              'key_total'.tr,
              '${widget.data.total.toStringAsFixed(_deviseNbrDec)} $_deviseCodeAlpha',
              Colors.white,
              isTotal: true,
            ),
          ],
        ],
      ),
    );
  }

  Widget _buildBalanceCard() {
    // Determine labels based on whether it's an incoming transfer
    final String initialBalanceLabel = widget.data.isIncomingTransfer
        ? 'key_solde_beneficiaire_avant'.tr
        : 'key_res_hist_soldeAvant'.tr;
    final String newBalanceLabel = widget.data.isIncomingTransfer
        ? 'key_nouveau_solde_beneficiaire'.tr
        : 'key_nouveau_solde'.tr;

    return Container(
      padding: const EdgeInsets.all(20),
      decoration: BoxDecoration(
        color: const Color(0xFFE1F9F8),
        borderRadius: BorderRadius.circular(20),
      ),
      child: Column(
        children: [
          _row(
            initialBalanceLabel,
            '${widget.data.initialBalance.toStringAsFixed(_deviseNbrDec)} $_deviseCodeAlpha',
            Colors.grey[600]!,
            isBold: false,
          ),
          const SizedBox(height: _spacingUnit * 10),
          _row(
            newBalanceLabel,
            '${widget.data.newBalance.toStringAsFixed(_deviseNbrDec)} $_deviseCodeAlpha',
            const Color(0xFF136472),
            isBold: true,
            isTotal: true,
          ),
        ],
      ),
    );
  }

  Widget _row(
    String label,
    String value,
    Color color, {
    bool isBold = true,
    bool isTotal = false,
  }) {
    return Row(
      mainAxisAlignment: MainAxisAlignment.spaceBetween,
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text(label, style: TextStyle(color: color, fontSize: 14)),
        Flexible(
          child: Text(
            value,
            textAlign: TextAlign.right,
            style: TextStyle(
              color: color,
              fontWeight: isBold ? FontWeight.bold : FontWeight.normal,
              fontSize: isTotal ? 18 : 14,
            ),
          ),
        ),
      ],
    );
  }

  /// Build warning banner for incomplete data
  /// Shown when transaction data couldn't be fully fetched from backend
  Widget _buildIncompleteDataWarning() {
    return Container(
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(
        color: appTheme.errorColor.withOpacity(0.1),
        borderRadius: BorderRadius.circular(12),
        border: Border.all(color: appTheme.errorColor),
      ),
      child: Row(
        children: [
          Icon(Icons.warning_amber, color: appTheme.errorColor, size: 24),
          const SizedBox(width: 12),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  'Détails incomplets',
                  style: TextStyle(
                    color: appTheme.errorColor,
                    fontWeight: FontWeight.bold,
                    fontSize: 14,
                  ),
                ),
                const SizedBox(height: 4),
                Text(
                  'Connexion au serveur échouée. La réclamation n\'est pas disponible pour cette transaction.',
                  style: TextStyle(
                    color: appTheme.onSurfaceVariant,
                    fontSize: 12,
                  ),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}
