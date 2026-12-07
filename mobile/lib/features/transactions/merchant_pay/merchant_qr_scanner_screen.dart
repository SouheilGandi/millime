// ignore_for_file: non_constant_identifier_names

import 'dart:convert';
import 'dart:math';
import 'dart:typed_data';

import 'package:flutter/material.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';
import 'package:millime/widgets/app_bar/custom_app_bar_v2.dart';
import 'package:mobile_scanner/mobile_scanner.dart';
import 'package:currency_text_input_formatter/currency_text_input_formatter.dart';

import 'package:millime/core/app_export.dart';
import 'package:millime/models/transaction.dart';
import 'package:millime/features/transactions/emvco.dart';
import 'package:millime/features/transactions/paiement/constants.dart';
import 'package:millime/features/transactions/common/recu/recu_model.dart';
import 'package:millime/features/transactions/common/confirmation/confirmation_dialog.dart';

import 'scanner_error_widget.dart';

class MerchantQrScannerScreen extends StatefulWidget {
  const MerchantQrScannerScreen({super.key});

  static Widget builder(BuildContext context) {
    return const MerchantQrScannerScreen();
  }

  @override
  State<MerchantQrScannerScreen> createState() =>
      _MerchantQrScannerScreenState();
}

class _MerchantQrScannerScreenState extends State<MerchantQrScannerScreen> {
  String overlayText = "key_scanner_qr".tr;
  bool camStarted = false;
  bool camPaused = false;
  Map<String, dynamic> emvcofields = {};
  final MobileScannerController controller = MobileScannerController(
    formats: const [BarcodeFormat.qrCode],
    autoStart: false,
  );

  bool bcrcError = false;
  bool _isProcessing = false;
  bool _qrCodeDetected = false;

  // Amount input for when QR has no amount
  final TextEditingController _amountController = TextEditingController();
  CurrencyTextInputFormatter? _amountFormatter;
  bool get _hasAmountInQr =>
      emvcofields.containsKey('amount') && emvcofields['amount'] != null;

  // Account balance and currency info from AuthProvider
  double _compteSolde = 0.0;
  int _deviseNbrDec = 3;
  String _deviseCodeAlpha = "TND";

  // Transaction labels
  Map<String, dynamic> transactionLabelsTraduction = {};
  String? op_lg;
  String? ins_lg;
  String? desc_lg;
  String? benef_lg;
  String? montant_lg;
  String? commHT_lg;
  String? tva_lg;
  String? reference_lg;
  String? soldeAvant_lg;
  String? soldeApres_lg;

  @override
  void initState() {
    super.initState();
    _initializeLabels();
    _initializeAmountFormatter();
    _loadAccountData();
  }

  void _initializeAmountFormatter() {
    // Get dynamic decimal places from AuthProvider
    final authProvider = context.read<AuthProvider>();
    final decimalDigits = authProvider.deviseNbrDec;

    _amountFormatter = CurrencyTextInputFormatter.currency(
      locale: 'fr',
      symbol: '',
      decimalDigits: decimalDigits,
      enableNegative: false,
    );
  }

  void _initializeLabels() {
    transactionLabelsTraduction = {
      "montant": "Montant",
      "tva": "TVA",
      "commHT": "Commission HT",
      "desc": "Description",
      "refTrans": "Réf. opération",
      "soldeAvant": "Solde avant",
      "soldeApres": "Nouveau Solde",
    };

    // TODO: Add localization support
    op_lg = "Opération";
    ins_lg = "Institution";
    desc_lg = transactionLabelsTraduction["desc"] ?? "";
    benef_lg = "Bénéficiaire";
    montant_lg = transactionLabelsTraduction["montant"] ?? "";
    commHT_lg = transactionLabelsTraduction["commHT"] ?? "";
    tva_lg = transactionLabelsTraduction["tva"] ?? "";
    soldeAvant_lg = transactionLabelsTraduction["soldeAvant"] ?? "";
    soldeApres_lg = transactionLabelsTraduction["soldeApres"] ?? "";
    reference_lg = "Référence";
  }

  /// Get devise decimal places from userAccount
  int get deviseNbrDec {
    return _deviseNbrDec;
  }

  /// Get devise code alpha from userAccount
  String get deviseCodeAlpha {
    return _deviseCodeAlpha;
  }

  /// Get compte solde from userAccount
  double get compteSolde {
    return _compteSolde;
  }

  /// Load account data from AuthProvider
  Future<void> _loadAccountData() async {
    final authProvider = context.read<AuthProvider>();
    final userAccount = authProvider.userAccount;

    if (mounted) {
      setState(() {
        // Get balance
        _compteSolde = (userAccount?['compteSolde'] ?? 0.0).toDouble();

        // Get decimal places from AuthProvider (default to 3 for TND)
        _deviseNbrDec = authProvider.deviseNbrDec;

        // Get currency code from AuthProvider (e.g., "TND", "EUR", "USD")
        _deviseCodeAlpha = authProvider.deviseCodeAlpha;
      });
    }
  }

  /// Format amount for display with currency (French locale with comma)
  /// Amounts from API are in millimes, so divide by 1000
  String formatMontant(double amount) {
    final divisor = pow(10, deviseNbrDec).toInt();
    final displayAmount = amount / divisor;
    // Use comma as decimal separator for French locale
    final formatted = displayAmount
        .toStringAsFixed(deviseNbrDec)
        .replaceAll('.', ',');
    return '$formatted $_deviseCodeAlpha';
  }

  /// Format account balance for display (balance is in millimes)
  String formatBalance() {
    return formatMontant(_compteSolde);
  }

  @override
  void dispose() {
    controller.dispose();
    _amountController.dispose();
    super.dispose();
  }

  void startCamera() {
    if (camStarted) {
      return;
    }

    setState(() {
      camStarted = true;
    });

    WidgetsBinding.instance.addPostFrameCallback((_) {
      controller
          .start()
          .then((_) {
            // Camera started successfully
          })
          .catchError((Object error, StackTrace stackTrace) {
            if (mounted) {
              setState(() {
                camStarted = false;
              });
              ScaffoldMessenger.of(context).showSnackBar(
                SnackBar(
                  content: Text('Erreur! $error'),
                  backgroundColor: Colors.red,
                ),
              );
            }
          });
    });
  }

  void stopCamera() {
    if (!camStarted) {
      return;
    }

    controller
        .stop()
        .then((_) {
          if (mounted) {
            setState(() {
              camStarted = false;
            });
          }
        })
        .catchError((Object error, StackTrace stackTrace) {
          if (mounted) {
            ScaffoldMessenger.of(context).showSnackBar(
              SnackBar(
                content: Text('Failed to stop camera: $error'),
                backgroundColor: Colors.red,
              ),
            );
          }
        });
  }

  void onBarcodeDetect(BarcodeCapture barcodeCapture) {
    final barcode = barcodeCapture.barcodes.last;
    setState(() {
      overlayText =
          barcodeCapture.barcodes.last.displayValue ??
          barcode.rawValue ??
          'Barcode has no displayable value';
    });

    if (EMVCoFields.verifyCRC(overlayText)) {
      emvcofields = EMVCoFields.parseFields(overlayText);
      debugPrint('EMVCo Fields parsed: $emvcofields');
      // Mark QR as detected and stop camera
      _qrCodeDetected = true;
      stopCamera();
    } else {
      setState(() {
        bcrcError = true;
        overlayText = 'Code QR invalide ou corrompu';
      });
    }
  }

  @override
  Widget build(BuildContext context) {
    final scanWindow = Rect.fromCenter(
      center: MediaQuery.of(context).size.center(Offset.zero),
      width: 300,
      height: 300,
    );

    return Scaffold(
      backgroundColor: appTheme.white_A700,
      appBar: CustomAppBarV2(title: 'key_lecture_qr'.tr),
      body: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Expanded(
            child: camStarted
                ? Stack(
                    fit: StackFit.expand,
                    children: [
                      Center(
                        child: MobileScanner(
                          fit: BoxFit.contain,
                          onDetect: onBarcodeDetect,
                          controller: controller,
                          scanWindow: scanWindow,
                          // errorBuilder: (context, error, child) {
                          //   return ScannerErrorWidget(error: error);
                          // },
                        ),
                      ),
                      CustomPaint(painter: ScannerOverlay(scanWindow)),
                      if (bcrcError)
                        ScannerErrorWidget(
                          error: MobileScannerException(
                            errorCode: MobileScannerErrorCode.genericError,
                          ),
                        ),
                      Padding(
                        padding: const EdgeInsets.all(16.0),
                        child: Align(
                          alignment: Alignment.bottomCenter,
                          child: Row(
                            mainAxisAlignment: MainAxisAlignment.spaceEvenly,
                            children: [
                              IconButton(
                                onPressed: () => controller.toggleTorch(),
                                icon: const Icon(
                                  Icons.flash_on,
                                  color: Colors.white,
                                ),
                              ),
                              IconButton(
                                onPressed: () => controller.switchCamera(),
                                icon: const Icon(
                                  Icons.cameraswitch_rounded,
                                  color: Colors.white,
                                ),
                              ),
                            ],
                          ),
                        ),
                      ),
                    ],
                  )
                : SingleChildScrollView(
                    padding: const EdgeInsets.all(20.0),
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.stretch,
                      children: buildMerchantPayDetails(),
                    ),
                  ),
          ),
          // Hide scanner button once QR code is detected
          if (!camStarted && !_qrCodeDetected)
            Padding(
              padding: const EdgeInsets.all(20.0),
              child: ElevatedButton(
                onPressed: startCamera,
                style: ElevatedButton.styleFrom(
                  backgroundColor: appTheme.primaryColor,
                  padding: const EdgeInsets.symmetric(vertical: 16),
                  shape: RoundedRectangleBorder(
                    borderRadius: BorderRadius.circular(30),
                  ),
                  elevation: 0,
                ),
                child: Row(
                  mainAxisAlignment: MainAxisAlignment.center,
                  children: [
                    Icon(Icons.camera_alt, color: appTheme.whiteCustom),
                    const SizedBox(width: 8),
                    Text(
                      'key_scanner'.tr,
                      style: TextStyle(
                        fontSize: 18,
                        color: appTheme.whiteCustom,
                      ),
                    ),
                  ],
                ),
              ),
            ),
        ],
      ),
    );
  }

  Widget _buildFieldLabel(String label) {
    return Padding(
      padding: const EdgeInsets.only(bottom: 8.0),
      child: Text(
        label,
        style: TextStyle(color: appTheme.onSurface, fontSize: 14),
      ),
    );
  }

  Widget buildTextField(
    String labelText,
    String initialValue, {
    bool isEditable = false,
    Function(String)? onChanged,
  }) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        _buildFieldLabel(labelText),
        if (isEditable && !_hasAmountInQr)
          TextField(
            controller: _amountController,
            keyboardType: TextInputType.number,
            inputFormatters: [_amountFormatter!],
            onChanged: onChanged,
            decoration: InputDecoration(
              hintText: '0,${'0' * _deviseNbrDec}',
              hintStyle: TextStyle(color: appTheme.greyCustom),
              suffixText: _deviseCodeAlpha,
              contentPadding: const EdgeInsets.symmetric(
                horizontal: 16,
                vertical: 12,
              ),
              border: OutlineInputBorder(
                borderRadius: BorderRadius.circular(10),
                borderSide: BorderSide(color: appTheme.greyCustom),
              ),
              enabledBorder: OutlineInputBorder(
                borderRadius: BorderRadius.circular(10),
                borderSide: BorderSide(color: appTheme.greyCustom),
              ),
              focusedBorder: OutlineInputBorder(
                borderRadius: BorderRadius.circular(10),
                borderSide: BorderSide(color: appTheme.primaryColor, width: 2),
              ),
            ),
          )
        else
          Container(
            padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 12),
            decoration: BoxDecoration(
              border: Border.all(color: appTheme.greyCustom),
              borderRadius: BorderRadius.circular(10),
            ),
            child: Text(
              initialValue,
              style: TextStyle(color: appTheme.onBackground, fontSize: 14),
            ),
          ),
        const SizedBox(height: 20),
      ],
    );
  }

  List<Widget> buildEMVCoFieldsList(
    Map<String, dynamic> emvcoFields,
    List<String> fieldNames,
  ) {
    return fieldNames.map((fieldName) {
      if (emvcoFields.containsKey(fieldName)) {
        if (fieldName == 'amount') {
          // QR amount from EMVCo field 54 is in millimes
          // Divide by 1000 to display in TND format
          final amountValue = emvcoFields[fieldName];
          double amountInMillimes = 0.0;

          if (amountValue is int) {
            amountInMillimes = amountValue.toDouble();
          } else if (amountValue is String) {
            amountInMillimes = double.tryParse(amountValue) ?? 0.0;
          }

          // Convert millimes to currency for display: divide by 10^deviseNbrDec
          final amountInCurrency =
              amountInMillimes / pow(10, deviseNbrDec).toDouble();
          final displayAmount = amountInCurrency
              .toStringAsFixed(deviseNbrDec)
              .replaceAll('.', ',');
          return buildTextField(
            'amount'.tr,
            '$displayAmount $_deviseCodeAlpha',
            isEditable: true,
          );
        }
        return buildTextField(fieldName, emvcoFields[fieldName]!);
      } else {
        // No amount in QR - show editable field
        if (fieldName == 'amount') {
          return buildTextField('amount'.tr, '', isEditable: true);
        }
        return buildTextField(fieldName, '');
      }
    }).toList()..add(buildContinuePaiement());
  }

  List<Widget> buildMerchantPayDetails() {
    final fieldsToShow = ['merchantName', 'amount'];
    return emvcofields.isEmpty
        ? [
            Center(
              child: Text(
                "key_appuyez_sur_scanner".tr,
                style: TextStyle(color: appTheme.greyCustom, fontSize: 14),
                textAlign: TextAlign.center,
              ),
            ),
          ]
        : buildEMVCoFieldsList(emvcofields, fieldsToShow);
  }

  Widget buildContinuePaiement() {
    return Padding(
      padding: const EdgeInsets.only(top: 20),
      child: ElevatedButton(
        onPressed: _isProcessing
            ? null
            : () {
                // Validate amount if QR has no amount
                if (!_hasAmountInQr) {
                  final rawValue = _amountFormatter?.getUnformattedValue();
                  if (rawValue == null ||
                      rawValue.toString().isEmpty ||
                      rawValue == 0) {
                    ScaffoldMessenger.of(context).showSnackBar(
                      SnackBar(
                        content: Text('key_entrer_montant'.tr),
                        backgroundColor: Colors.red,
                      ),
                    );
                    return;
                  }
                }
                processTransaction(context, overlayText);
              },
        style: ElevatedButton.styleFrom(
          backgroundColor: appTheme.primaryColor,
          padding: const EdgeInsets.symmetric(vertical: 16),
          shape: RoundedRectangleBorder(
            borderRadius: BorderRadius.circular(30),
          ),
          elevation: 0,
        ),
        child: Text(
          'key_continuer'.tr,
          style: TextStyle(fontSize: 18, color: appTheme.whiteCustom),
        ),
      ),
    );
  }

  /// Build the confirmation message for the transaction
  String buildMsgCommissions(
    List<double> commissions,
    String? op,
    bool onus,
    double montant,
    String merchant,
    String? desc,
  ) {
    final StringBuffer msg = StringBuffer();
    final deviseMillimeCnt = pow(10, deviseNbrDec).toInt();

    msg.writeln('$op_lg: $op ${onus ? "ONUS" : "OFFUS"}');
    msg.writeln('$benef_lg: $merchant');
    msg.writeln('$montant_lg: ${formatMontant(montant)}');

    if (commissions[0] > 0) {
      msg.writeln('$commHT_lg: ${formatMontant(commissions[0])}');
    }
    if (commissions[1] > 0) {
      msg.writeln('$tva_lg: ${formatMontant(commissions[1])}');
    }

    msg.writeln('$soldeAvant_lg: ${formatMontant(compteSolde)}');

    if (desc != null && desc.isNotEmpty) {}

    return msg.toString();
  }

  /// Process the merchant payment transaction
  Future<void> processTransaction(BuildContext context, String qrCode) async {
    if (_isProcessing) return;

    final authProvider = context.read<AuthProvider>();

    // Get merchant info from EMVCo fields
    // Amount in QR is in TND format (e.g., "10.500")
    String? destinataireMsisdn =
        emvcofields["MerchantAccountInformation"]?["MerchantMsisdn"];

    // Parse amount - QR amount is already in millimes
    double montantTransactionInMillimes;

    if (_hasAmountInQr) {
      // Use amount from QR code (already in millimes)
      dynamic amountValue = emvcofields["amount"];
      if (amountValue is int) {
        montantTransactionInMillimes = amountValue.toDouble();
      } else if (amountValue is String) {
        // String values are already in millimes format
        montantTransactionInMillimes = double.tryParse(amountValue) ?? 0.0;
      } else {
        montantTransactionInMillimes = 0.0;
      }
    } else {
      // Use amount entered by user - convert from TND input to millimes
      final rawValue = _amountFormatter?.getUnformattedValue() ?? 0;
      montantTransactionInMillimes =
          (rawValue as num).toDouble() * pow(10, deviseNbrDec).toDouble();
      debugPrint(
        'User entered amount: $rawValue TND -> $montantTransactionInMillimes millimes',
      );
    }

    final merchant = emvcofields["merchantName"] ?? "";

    // Debug: print amount for troubleshooting
    debugPrint(
      'QR Amount (millimes): ${_hasAmountInQr ? emvcofields["amount"] : "(user entered)"} -> $montantTransactionInMillimes millimes',
    );

    // Format phone number
    if (destinataireMsisdn != null) {
      if (destinataireMsisdn.length == 10) {
        destinataireMsisdn = destinataireMsisdn.substring(
          destinataireMsisdn.length - 8,
        );
        destinataireMsisdn = NUM_AFFILIATION + destinataireMsisdn;
      } else if (destinataireMsisdn.length == 8) {
        destinataireMsisdn = NUM_MOBILE + destinataireMsisdn;
      }
    }

    // Get commissions (currently 0 for merchant payment)
    List<double> comm2 = [0.0, 0.0];

    // Amount is already in millimes from QR code conversion
    double montantTTC = montantTransactionInMillimes + comm2[0] + comm2[1];

    // Reload account balance and wait for it
    await _loadAccountData();

    // Debug: print balance for troubleshooting
    debugPrint(
      'Account Balance (millimes): $compteSolde, Transaction amount (millimes): $montantTTC',
    );

    // Compare both in millimes
    if (compteSolde >= montantTTC) {
      // Show confirmation dialog with transaction details
      await _showConfirmationDialog(
        context,
        authProvider,
        montantTransactionInMillimes,
        comm2,
        merchant,
        destinataireMsisdn,
        qrCode,
      );
    } else {
      _showErrorDialog("Échec de la transaction", "Solde insuffisant");
    }
  }

  /// Show confirmation dialog with transaction details
  Future<void> _showConfirmationDialog(
    BuildContext context,
    AuthProvider authProvider,
    double montantTransaction,
    List<double> commissions,
    String merchant,
    String? destinataireMsisdn,
    String qrCode,
  ) async {
    // Store values for use in callback
    final amount = montantTransaction;
    final commHT = commissions[0];
    final tva = commissions[1];
    final totalAmount = amount + commHT + tva;
    final merchantName = merchant;
    final beneficiaryPhone = destinataireMsisdn;
    final qr = qrCode;
    final auth = authProvider;

    await showDialog(
      context: context,
      barrierDismissible: false,
      builder: (dialogContext) => ConfirmationDialog(
        labelConfirmButton: 'key_payer'.tr,
        authMethod: authProvider.authMethod ?? 'password',
        details: {
          'amount'.tr: formatMontant(amount),
          'key_res_hist_commHT'.tr: formatMontant(commHT),
          'key_res_hist_tva'.tr: formatMontant(tva),
          'key_solde avant'.tr: formatBalance(),
          'key_beneficiaire'.tr: merchantName,
        },
        description: 'key_paiement_commerçant'.tr,
        isOnus: false, // Same institution for merchant payment
        onCancel: () => Navigator.pop(dialogContext),
        onConfirm: (pinPass, setError) async {
          final authMethod = auth.authMethod ?? 'password';

          // Verify password/PIN against stored credentials
          bool isValid = false;

          if (authMethod == 'pin') {
            isValid = auth.currentPin == pinPass;
          } else {
            isValid = auth.currentPassword == pinPass;
          }

          if (!isValid) {
            setError(
              authMethod == 'pin'
                  ? 'Code PIN incorrect'
                  : 'Mot de passe incorrect',
            );
            return;
          }

          // Close dialog and process transaction
          Navigator.pop(dialogContext);
          await _processMerchantPayment(
            qr,
            amount,
            beneficiaryPhone,
            merchantName,
          );
        },
      ),
    );
  }

  /// Process the actual merchant payment after confirmation
  Future<void> _processMerchantPayment(
    String qrCode,
    double montantTransaction,
    String? destinataireMsisdn,
    String merchant,
  ) async {
    setState(() {
      _isProcessing = true;
    });

    final authProvider = context.read<AuthProvider>();

    // Create transaction object
    Transaction transaction = Transaction(
      qrCode: qrCode,
      codeOperation: "PAIECOMM",
      telDonneur: authProvider.currentPhoneNumber,
      telBeneficiaire: destinataireMsisdn,
      montant: montantTransaction,
      tva: 0,
      commHT: 0,
      institutionBenificiaire: 'null',
      institutionEmetteur: codeInsFin,
      canal: CODE_CANAL_MOBIL,
      transInfoLibre: "paiecomm",
    );

    try {
      var res = await authProvider.payerCommercant(transaction);

      if (res != null) {
        if (res is Transaction) {
          // Success - navigate to receipt screen
          await _navigateToReceipt(res, merchant);
        } else if (res is String) {
          // Error response as string
          final errorMsg = _mapJsonToError(res);
          _showErrorDialog("Échec de la transaction", errorMsg);
        } else if (res is Uint8List) {
          // Error response as bytes
          final errorMsg = _mapJsonByteArrayUTFToError(res);
          _showErrorDialog("Échec de la transaction", errorMsg);
        }
      } else {
        _showErrorDialog(
          "Échec de la transaction",
          "Réponse invalide du serveur",
        );
      }
    } on Exception catch (e) {
      _showErrorDialog("Échec de la transaction", e.toString());
    } finally {
      if (mounted) {
        setState(() {
          _isProcessing = false;
        });
      }
    }
  }

  /// Map JSON string to error message
  String _mapJsonToError(String jsonStr) {
    try {
      final json = jsonDecode(jsonStr);
      return json['message'] ?? json['error'] ?? jsonStr;
    } catch (e) {
      return jsonStr;
    }
  }

  /// Map JSON bytes to error message
  String _mapJsonByteArrayUTFToError(Uint8List bytes) {
    try {
      final jsonStr = utf8.decode(bytes);
      return _mapJsonToError(jsonStr);
    } catch (e) {
      return "Erreur inconnue";
    }
  }

  /// Navigate to success screen after successful transaction
  Future<void> _navigateToReceipt(Transaction res, String merchantName) async {
    // Reload account balance
    await _loadAccountData();

    if (!mounted) return;

    // Create ReceiptModel from Transaction
    final deviseMillimeCnt = pow(10, deviseNbrDec).toInt();
    final receiptModel = ReceiptModel(
      title: res.codeOperation ?? "PAIEMENT COMMERÇANT",
      timestamp: DateTime.now(),
      authorizationCode: res.paymentReference ?? "",
      beneficiary: merchantName,
      invoiceReference: res.transInfoLibre ?? "",
      amount: (res.montant ?? 0) / deviseMillimeCnt,
      commission: (res.commHT ?? 0) / deviseMillimeCnt,
      tva: (res.tva ?? 0) / deviseMillimeCnt,
      total:
          ((res.montant ?? 0) + (res.commHT ?? 0) + (res.tva ?? 0)) /
          deviseMillimeCnt,
      initialBalance: (res.soldeAvant ?? 0) / deviseMillimeCnt,
      newBalance: (res.soldeApres ?? 0) / deviseMillimeCnt,
      description: res.transInfoLibre ?? "Paiement commerçant",
    );

    // Navigate to receipt screen
    NavigatorService.pushNamed(
      AppRoutes.receiptScreen,
      arguments: receiptModel,
    );
  }

  void _showErrorDialog(String title, String message) {
    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        title: Text(title),
        content: Text(message),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context),
            child: const Text('Fermer'),
          ),
        ],
      ),
    );
  }
}

class ScannerOverlay extends CustomPainter {
  ScannerOverlay(this.scanWindow);

  final Rect scanWindow;
  final double borderRadius = 12.0;

  @override
  void paint(Canvas canvas, Size size) {
    final backgroundPath = Path()..addRect(Rect.largest);
    final cutoutPath = Path()
      ..addRRect(
        RRect.fromRectAndCorners(
          scanWindow,
          topLeft: Radius.circular(borderRadius),
          topRight: Radius.circular(borderRadius),
          bottomLeft: Radius.circular(borderRadius),
          bottomRight: Radius.circular(borderRadius),
        ),
      );

    final backgroundPaint = Paint()
      ..color = Colors.black.withValues(alpha: 0.5)
      ..style = PaintingStyle.fill
      ..blendMode = BlendMode.dstOut;

    final backgroundWithCutout = Path.combine(
      PathOperation.difference,
      backgroundPath,
      cutoutPath,
    );

    final borderPaint = Paint()
      ..color = Colors.white
      ..style = PaintingStyle.stroke
      ..strokeWidth = 4.0;

    final borderRect = RRect.fromRectAndCorners(
      scanWindow,
      topLeft: Radius.circular(borderRadius),
      topRight: Radius.circular(borderRadius),
      bottomLeft: Radius.circular(borderRadius),
      bottomRight: Radius.circular(borderRadius),
    );

    canvas.drawPath(backgroundWithCutout, backgroundPaint);
    canvas.drawRRect(borderRect, borderPaint);
  }

  @override
  bool shouldRepaint(covariant CustomPainter oldDelegate) {
    return false;
  }
}
