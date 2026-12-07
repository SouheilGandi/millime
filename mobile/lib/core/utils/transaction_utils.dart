import 'dart:math';

import 'package:intl/intl.dart';

import '../../features/account_dashboard_screen/models/transaction_item_model.dart';
import '../../models/transaction.dart';
import 'image_constant.dart';

/// Shared utilities for transaction processing
/// Used by both dashboard and full transaction list screens
class TransactionUtils {
  /// Transform Transaction model to TransactionItemModel
  static TransactionItemModel transformToItem(
    Transaction trans,
    dynamic userAccount,
    String userTel,
  ) {
    final deviseNbrDec = userAccount?['deviseNbrDec'] ?? 3;
    final deviseCodeAlpha = userAccount?['deviseCodeAlpha'] ?? 'TND';

    // Determine if outgoing (negative) or incoming (positive)
    final isPositive = trans.telDonneur != userTel;

    // Calculate formatted amount
    final montant = (trans.montant ?? 0) / pow(10, deviseNbrDec);

    // Check if amount is null/zero using montantNul logic
    final montantStr = montant.toStringAsFixed(deviseNbrDec);
    final formattedAmount =
        '${isPositive ? '+' : '-'}${montant.toStringAsFixed(deviseNbrDec)} $deviseCodeAlpha';

    // Determine name based on transaction type
    String name;
    if (trans.codeOperation == 'Paiement') {
      // For Paiement transactions, use the facturier code to label mapping
      final facturierCode = trans.facturierCode ?? '';
      name =
          _facturierCodeToLabel(trans.telBeneficiaire ?? '') ??
          trans.transInfoLibre ??
          '';
    } else {
      name = isPositive
          ? trans.nomBeneficiaire ?? trans.telDonneur ?? ''
          : trans.telBeneficiaire ?? '';
    }

    // Parse and format date
    final dateTime = parseDate(trans.paymentDatetime ?? '');
    final dateStr = formatDate(dateTime);
    final timeStr = formatTime(dateTime);

    // Get icon based on operation type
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
    final infos = _buildTransactionInfos(trans, userTel);
    final params = trans.params;

    // Get canal label for filtering
    final canal = _getCanalLabel(trans.canal ?? '');

    // Determine ONUS/OFFUS status
    final isOnUs = _determineOnUs(trans);

    return TransactionItemModel(
      type: bgenOTP ? 'Gen. OTP' : trans.codeOperation ?? '',
      name: name,
      amount: formattedAmount,
      date: dateStr,
      time: timeStr,
      dateTime: dateTime,
      icon: icon,
      isPositive: isPositive,
      id: trans.transId?.toString() ?? '',
      ribBeneficiaire: trans.ribBeneficiaire ?? '',
      telBeneficiaire: trans.telBeneficiaire ?? '',
      telDonneur: trans.telDonneur ?? '',
      canal: canal,
      counterDown: counterDown,
      bgenOTP: bgenOTP,
      bOTPutilse: bOTPutilse,
      isOnUs: isOnUs,
      infos: infos,
      params: params,
      // Include full transaction object for receipt navigation
      transaction: trans,
      transactionRef: trans.transReference,
      typeOpCode: trans.codeOp,
    );
  }

  /// Get icon for operation type
  static String _getIconForOperation(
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
          _facturierCodeToLabel(transaction?.telBeneficiaire ?? '') ??
          'Paiement';
    }

    final icons = {
      'Cash in': ImageConstant.imgTransCashin,
      'Cash out': ImageConstant.imgTransCashout,
      'Cash out ATM': ImageConstant.imgTransCashoutAtm,
      'Transfert de Fonds': ImageConstant.imgTransTransfert,
      'Paiement': ImageConstant.imgTransPaiement,
      'Paiement Marchand': ImageConstant.imgTransPc,
      'Generation OTP': ImageConstant.imgTransGenOtp,
      'Reclamation': ImageConstant.imgTransReclam,
      'SONEDE': ImageConstant.imgTransSonede,
      'STEG': ImageConstant.imgTransSteg,
      'CNTE': ImageConstant.imgTransCnte,
      'STA': ImageConstant.imgTransSta,
      'TOPNET': ImageConstant.imgTransTopnet,
    };
    return icons[item] ?? ImageConstant.imgTransTransfert;
  }

  /// Get canal label for filtering
  static String _getCanalLabel(String canal) {
    final labels = {
      '00': 'Mobile',
      '011': 'Agence',
      '012': 'Agent',
      '02': 'POS',
      '03': 'ATM',
    };
    return labels[canal] ?? canal;
  }

  /// Determine ONUS/OFFUS status based on beneficiary bank
  /// ONUS: same bank (institutionBenificiaire == institutionEmetteur)
  /// OFFUS: different bank
  /// Returns null if not applicable (e.g., Cash in/out, OTP)
  static bool? _determineOnUs(Transaction trans) {
    final codeOp = trans.codeOperation ?? '';
    print(trans.toMap());
    // These transaction types don't have ONUS/OFFUS distinction
    final notApplicable = [
      'Cash in',
      'Cash out',
      'Cash out ATM',
      'Generation OTP',
      'Paiement',
      'Reclamation',
    ];

    if (notApplicable.contains(codeOp)) {
      return true;
    }

    ///institutionBenificiaire: 055, institutionEmetteur: 055
    // For Virement and Transfert de Fonds, check institutions
    if (codeOp == 'Virement' || codeOp == 'Transfert de Fonds') {
      if (trans.institutionBenificiaire != null &&
          trans.institutionBenificiaire!.isNotEmpty) {
        return trans.institutionBenificiaire == trans.institutionEmetteur;
      }
      return false;
    }

    // For Paiement Marchand, check if same institution
    if (codeOp == 'Paiement Marchand') {
      return trans.institutionBenificiaire == trans.institutionEmetteur;
    }

    return null;
  }

  /// Facturier code to label mapping
  static String? _facturierCodeToLabel(String code) {
    final labels = {
      'SONEDE': 'SONEDE',
      'STEG': 'STEG',
      'CNTE': 'CNTE',
      'STA': 'STA',
      'TOPNET': 'TOPNET',
    };
    return labels[code];
  }

  /// Parse date string to DateTime
  static DateTime parseDate(String dateStr) {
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

  /// Check if amount is null/zero
  static bool _montantNul(String montant) {
    return '0'.allMatches(montant).length == 12 ||
        ('0'.allMatches(montant).length == 4 && montant.length == 5);
  }

  /// Format date for display (e.g., "8 oct 2025")
  static String formatDate(DateTime date) {
    return DateFormat('d MMM yyyy', 'fr').format(date);
  }

  /// Format time for display (e.g., "18:30")
  static String formatTime(DateTime date) {
    final hour = date.hour;
    final minute = date.minute;

    if (hour == 0 && minute == 0) {
      return '';
    }
    if (minute == 0) {
      return hour.toString().padLeft(2, '0');
    }
    return '${hour.toString().padLeft(2, '0')}:${minute.toString().padLeft(2, '0')}';
  }

  /// Calculate remaining seconds for OTP countdown
  static int _calculateOTPCountdown(Transaction trans) {
    if (trans.codeOperation != 'Generation OTP') {
      return 0;
    }

    if (trans.bOTPutilse == true) {
      return 0;
    }

    final dateTime = parseDate(trans.paymentDatetime ?? '');
    const otpValidityDuration = Duration(minutes: 15);
    final expiryTime = dateTime.add(otpValidityDuration);
    final remaining = expiryTime.difference(DateTime.now());
    return remaining.inSeconds > 0 ? remaining.inSeconds : 0;
  }

  /// Build additional info for transaction display
  static List<Map<String, String>> _buildTransactionInfos(
    Transaction trans,
    String userTel,
  ) {
    final List<Map<String, String>> infos = [];
    final montantemis = trans.telDonneur == userTel;

    switch (trans.codeOperation) {
      case 'Virement':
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
        if (trans.transInfoLibre != null && trans.transInfoLibre!.isNotEmpty) {
          infos.add({'label': 'Commerçant', 'value': trans.transInfoLibre!});
        }
        break;

      case 'Paiement':
        break;

      case 'Generation OTP':
        if (trans.otp != null && trans.otp!.isNotEmpty) {
          infos.add({'label': 'OTP', 'value': trans.otp!});
        }
        break;

      case 'Cash out':
        if (trans.telDonneur != null && trans.telDonneur!.isNotEmpty) {
          infos.add({'label': 'Donneur', 'value': trans.telDonneur!});
        }
        break;

      case 'Cash out ATM':
        if (trans.telDonneur != null && trans.telDonneur!.isNotEmpty) {
          infos.add({'label': "Donneur d'ordre", 'value': trans.telDonneur!});
        }
        break;

      case 'Transfert de Fonds':
        break;

      case 'Cash in':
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
        if (trans.transReference != null && trans.transReference!.isNotEmpty) {
          infos.add({'label': 'Référence', 'value': trans.transReference!});
        }
    }

    return infos;
  }
}
