import 'dart:async';
import 'dart:math';

import 'package:flutter/material.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';
import 'package:millime/widgets/app_bar/custom_app_bar_v2.dart';
import 'package:qr_flutter/qr_flutter.dart';

import 'package:millime/core/app_export.dart';
import 'package:millime/core/utils/functions.dart';
import 'package:millime/features/transactions/paiement/constants.dart';

import 'package:currency_text_input_formatter/currency_text_input_formatter.dart';

class MerchantQrGeneratorScreen extends StatefulWidget {
  const MerchantQrGeneratorScreen({super.key});

  static Widget builder(BuildContext context) {
    return const MerchantQrGeneratorScreen();
  }

  @override
  State<MerchantQrGeneratorScreen> createState() =>
      _MerchantQrGeneratorScreenState();
}

class _MerchantQrGeneratorScreenState extends State<MerchantQrGeneratorScreen> {
  final _formKey = GlobalKey<FormState>();

  // Currency formatter for amount input (French locale with comma)
  CurrencyTextInputFormatter? _amountFormatter;

  // Controllers for form fields
  TextEditingController? amountController;
  TextEditingController? merchantNameController;
  TextEditingController? merchantCityController;

  String qrCodeData = '';
  bool qrGenerated = false;

  // Account data
  String _merchantName = '';
  String _merchantCity = '';
  String _walletId = '';
  String _affiliationNo = '';
  String _msisdn = '';
  final String _globalId = 'com.DigiPay.www';
  int _deviseNbrDec = 3;
  String _deviseCodeAlpha = '788'; // TND numeric code

  /// Get dynamic currency code alpha from AuthProvider (e.g., "TND", "EUR", "USD")
  String get deviseCodeAlpha {
    final authProvider = context.read<AuthProvider>();
    return authProvider.deviseCodeAlpha;
  }

  /// Get dynamic currency numeric code from AuthProvider (e.g., "788" for TND)
  String get deviseCodeNum {
    return _deviseCodeAlpha;
  }

  /// Update amount formatter with new decimal digits
  void _updateAmountFormatter(int decimalDigits) {
    _amountFormatter = CurrencyTextInputFormatter.currency(
      locale: 'fr',
      symbol: '',
      decimalDigits: decimalDigits,
      enableNegative: false,
    );
    // Re-format the current amount with new decimal digits
    if (amountController != null && amountController!.text.isNotEmpty) {
      final currentValue = _amountFormatter!.getUnformattedValue();
      amountController!.text = _amountFormatter!.formatString(
        currentValue.toString(),
      );
    }
  }

  // Countdown timer
  Timer? _countdownTimer;
  int _remainingSeconds = 15 * 60; // 15 minutes default

  @override
  void initState() {
    super.initState();

    // Get dynamic decimal places from AuthProvider
    final authProvider = context.read<AuthProvider>();
    final decimalDigits = authProvider.deviseNbrDec;

    // Initialize currency formatter with French locale (comma as decimal separator)
    _amountFormatter = CurrencyTextInputFormatter.currency(
      locale: 'fr',
      symbol: '',
      decimalDigits: decimalDigits,
      enableNegative: false,
    );

    amountController = TextEditingController(
      text: _amountFormatter!.formatString('0'),
    );
    merchantNameController = TextEditingController(text: '');
    merchantCityController = TextEditingController(text: '');
    _loadMerchantData();
  }

  /// Load merchant data from AuthProvider user account
  Future<void> _loadMerchantData() async {
    final authProvider = context.read<AuthProvider>();
    final userAccount = authProvider.userAccount;
    final compte = authProvider.compteValue;

    if (userAccount != null && mounted) {
      setState(() {
        // Get merchant name from compteEx
        _merchantName =
            userAccount['compteLib'] ??
            userAccount['compteEx']?['compteLib'] ??
            userAccount['compteEx']?['compteDenom'] ??
            '';

        // Get merchant city
        _merchantCity = userAccount['compteEx']?['compteVille'] ?? '';

        // Get wallet ID
        _walletId = userAccount['compteEx']?['compteNum'] ?? '';

        // Get affiliation number
        _affiliationNo = userAccount['compteEx']?['compteAbrege'] ?? '';

        // Get devise info
        _deviseNbrDec = userAccount['deviseNbrDec'] ?? 3;
        _deviseCodeAlpha = userAccount['deviseCodeAlpha'] ?? '788';

        // Update currency formatter decimal digits
        _updateAmountFormatter(_deviseNbrDec);

        // Get MSISDN from phone number
        _msisdn = authProvider.currentPhoneNumber ?? '';
      });

      // Pre-fill the form fields
      if (mounted) {
        setState(() {
          merchantNameController?.text = _merchantName;
          merchantCityController?.text = _merchantCity;
        });
      }
    }

    // Also check compte object
    if (compte != null && mounted) {
      setState(() {
        if (_merchantName.isEmpty) {
          _merchantName = compte['compteLib'] ?? '';
          merchantNameController?.text = _merchantName;
        }
        if (_walletId.isEmpty) {
          _walletId = compte['compteNum'] ?? '';
        }
        if (_affiliationNo.isEmpty) {
          _affiliationNo = compte['compteAbrege'] ?? '';
        }
        _deviseNbrDec = compte['deviseNbrDec'] ?? 3;
        _deviseCodeAlpha = compte['deviseCodeAlpha'] ?? '788';

        // Update currency formatter decimal digits
        _updateAmountFormatter(_deviseNbrDec);
      });
    }
  }

  String generateTLV(String? tag, String? value) {
    if (tag == null || value == null) return '';
    String length = value.length.toString().padLeft(2, '0');
    return '$tag$length$value';
  }

  void generateQRCode() {
    if (_formKey.currentState!.validate()) {
      String qrCodeString = '';

      // Get amount using formatter - returns value in smallest currency unit (millimes)
      final rawValue = _amountFormatter!.getUnformattedValue();
      final intMontant = rawValue.toInt() * pow(10, _deviseNbrDec);

      // EMVCo QR Code Fields
      // 00 - Payload Format Indicator
      qrCodeString += generateTLV('00', '01');

      // 01 - Point of Initiation Method (12 = static QR can be used multiple times)
      qrCodeString += generateTLV('01', '12');

      // 52 - Merchant Category Code (0000 for general)
      qrCodeString += generateTLV('52', '0000');

      // 53 - Transaction Currency (788 = TND)
      qrCodeString += generateTLV('53', _deviseCodeAlpha);

      // 54 - Transaction Amount
      qrCodeString += generateTLV('54', intMontant.toInt().toString());

      // 58 - Country Code (TUN for Tunisia)
      qrCodeString += generateTLV('58', 'TUN');

      // 59 - Merchant Name
      qrCodeString += generateTLV(
        '59',
        merchantNameController?.text ?? _merchantName,
      );

      // 60 - Merchant City
      qrCodeString += generateTLV(
        '60',
        merchantCityController?.text ?? _merchantCity,
      );

      // 29 - Merchant Account Information (composed field)
      String merchantAccountInfo = '';
      // 00 - Globally Unique Identifier
      merchantAccountInfo += generateTLV('00', _globalId);
      // 02 - Affiliation No
      merchantAccountInfo += generateTLV('02', _affiliationNo);
      // 03 - Wallet ID / MSISDN
      merchantAccountInfo += generateTLV(
        '03',
        _walletId.isNotEmpty ? _walletId : _msisdn,
      );
      qrCodeString += generateTLV('29', merchantAccountInfo);

      // 62 - Additional Data Field (composed field)
      String additionalData = '';
      // 05 - Reference Label / Merchant MSISDN
      additionalData += generateTLV('05', _msisdn);
      // 06 - Payment Code (can be used to identify payment type)
      additionalData += generateTLV('06', '01');
      // 07 - Service Code
      additionalData += generateTLV('07', '11');
      qrCodeString += generateTLV('62', additionalData);

      // 64 - Merchant Information Language Template
      String merchantInfoLang = '';
      merchantInfoLang += generateTLV('00', 'FR'); // French
      merchantInfoLang += generateTLV(
        '01',
        merchantNameController?.text ?? _merchantName,
      );
      merchantInfoLang += generateTLV(
        '02',
        merchantCityController?.text ?? _merchantCity,
      );
      qrCodeString += generateTLV('64', merchantInfoLang);

      // Calculate CRC
      qrCodeString += '6304';
      String crc = calculateCRC16(qrCodeString);
      qrCodeString += crc;

      setState(() {
        qrCodeData = qrCodeString;
        qrGenerated = true;
        // Start countdown timer
        _startCountdown();
      });

      debugPrint('QR Code Data: $qrCodeString');
    }
  }

  /// Start countdown timer for QR code expiration
  void _startCountdown() {
    _countdownTimer?.cancel();
    _remainingSeconds = QRCODE_TIME_OUT * 60; // 15 minutes in seconds

    _countdownTimer = Timer.periodic(const Duration(seconds: 1), (timer) {
      if (mounted) {
        setState(() {
          _remainingSeconds--;
        });

        if (_remainingSeconds <= 0) {
          timer.cancel();
          // QR code expired - regenerate
          if (mounted) {
            setState(() {
              qrGenerated = false;
              qrCodeData = '';
            });
            ScaffoldMessenger.of(context).showSnackBar(
              const SnackBar(
                content: Text('QR Code expiré, Veuillez régénérer'),
                backgroundColor: Colors.orange,
              ),
            );
          }
        }
      }
    });
  }

  /// Format remaining time as MM:SS
  String get formattedRemainingTime {
    final minutes = _remainingSeconds ~/ 60;
    final seconds = _remainingSeconds % 60;
    return '${minutes.toString().padLeft(2, '0')}:${seconds.toString().padLeft(2, '0')}';
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: appTheme.white_A700,
      appBar: CustomAppBarV2(title: 'generer_qrcode'.tr),
      body: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Expanded(
            child: SingleChildScrollView(
              child: Padding(
                padding: const EdgeInsets.all(20.0),
                child: Form(
                  key: _formKey,
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.stretch,
                    children: [
                      _buildFieldLabel('Montant'),
                      _buildCustomTextField(
                        ctrl: amountController,
                        hint: '0,${'0' * _deviseNbrDec}',
                        suffixText: deviseCodeAlpha,
                        onChanged: (value) {
                          // Amount validation handled by formatter
                        },
                        keyboardType: TextInputType.number,
                      ),
                      const SizedBox(height: 20),
                      _buildFieldLabel('Nom du marchand'),
                      _buildCustomTextField(
                        ctrl: merchantNameController,
                        hint: 'Nom du marchand',
                        onChanged: (value) {},
                      ),
                      const SizedBox(height: 20),
                      _buildFieldLabel('Ville'),
                      _buildCustomTextField(
                        ctrl: merchantCityController,
                        hint: 'Ville',
                        onChanged: (value) {},
                      ),
                      const SizedBox(height: 24),
                      _buildGenerateButton(),
                      const SizedBox(height: 24),
                      if (qrCodeData.isNotEmpty) _buildQrCodeDisplay(),
                    ],
                  ),
                ),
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

  Widget _buildCustomTextField({
    TextEditingController? ctrl,
    int maxLength = TextField.noMaxLength,
    required String hint,
    String? suffixText,
    Function(String)? onChanged,
    TextInputType? keyboardType,
    int maxLines = 1,
  }) {
    return TextField(
      style: TextStyle(color: appTheme.black_900),
      controller: ctrl,
      maxLength: maxLength,
      maxLines: maxLines,
      onChanged: onChanged,
      keyboardType: keyboardType,
      inputFormatters: suffixText != null && suffixText.isNotEmpty
          ? [_amountFormatter!]
          : null,
      decoration: InputDecoration(
        counterText: '',
        hintText: hint,
        hintStyle: TextStyle(color: appTheme.greyCustom),
        suffixText: suffixText,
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
      ),
    );
  }

  Widget _buildGenerateButton() {
    return Row(
      mainAxisAlignment: MainAxisAlignment.end,
      children: [
        ElevatedButton(
          onPressed: qrGenerated
              ? () {
                  setState(() {
                    qrCodeData = '';
                    qrGenerated = false;
                  });
                  generateQRCode();
                }
              : () {
                  if (_formKey.currentState!.validate()) {
                    generateQRCode();
                  }
                },
          style: ElevatedButton.styleFrom(
            backgroundColor: appTheme.primaryColor,
            padding: const EdgeInsets.symmetric(vertical: 16, horizontal: 30),
            shape: RoundedRectangleBorder(
              borderRadius: BorderRadius.circular(30),
            ),
            elevation: 0,
          ),
          child: Text(
            qrGenerated ? 'Régénérer' : 'Générer QR Code',
            style: TextStyle(
              fontSize: 16,
              color: appTheme.whiteCustom,
              fontWeight: FontWeight.w500,
            ),
          ),
        ),
      ],
    );
  }

  Widget _buildQrCodeDisplay() {
    final isExpiringSoon = _remainingSeconds < 60; // Less than 1 minute

    // Use the TextField value directly - it's already formatted by CurrencyTextInputFormatter
    // The TextField shows the amount in TND format (e.g., "10,500")
    // No division needed
    final String displayAmount = amountController?.text ?? '0';

    return Container(
      padding: const EdgeInsets.all(8),
      color: Colors.grey.shade100,
      child: Center(
        child: Column(
          children: [
            Text(
              '$displayAmount $deviseCodeAlpha',
              style: const TextStyle(fontSize: 16, fontWeight: FontWeight.w800),
            ),
            const SizedBox(height: 16),
            QrImageView(
              data: qrCodeData,
              version: QrVersions.auto,
              size: 200.0,
            ),
            const SizedBox(height: 16),
            // Countdown timer display
            Container(
              padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 6),
              decoration: BoxDecoration(
                color: isExpiringSoon
                    ? Colors.red.shade100
                    : Colors.grey.shade100,
                borderRadius: BorderRadius.circular(20),
              ),
              child: Row(
                mainAxisSize: MainAxisSize.min,
                children: [
                  Icon(
                    Icons.timer,
                    size: 16,
                    color: isExpiringSoon ? Colors.red : Colors.grey,
                  ),
                  const SizedBox(width: 4),
                  Text(
                    'Expire dans: $formattedRemainingTime',
                    style: TextStyle(
                      fontSize: 12,
                      color: isExpiringSoon ? Colors.red : Colors.grey.shade700,
                      fontWeight: isExpiringSoon
                          ? FontWeight.bold
                          : FontWeight.normal,
                    ),
                  ),
                ],
              ),
            ),
            const SizedBox(height: 8),
            const Text(
              'Scannez ce code pour payer',
              style: TextStyle(fontSize: 13),
            ),
          ],
        ),
      ),
    );
  }

  @override
  void dispose() {
    _countdownTimer?.cancel();
    amountController?.dispose();
    merchantNameController?.dispose();
    merchantCityController?.dispose();
    super.dispose();
  }
}
