import 'dart:math';

import 'package:flutter/material.dart';
import 'package:millime/core/provider/auth_provider.dart';
import 'package:millime/features/account_dashboard_screen/provider/account_dashboard_provider.dart';
import 'package:millime/theme/theme_helper.dart';
import 'package:millime/features/transactions/cashout_otp/cashout_otp_model.dart';
import 'package:millime/features/transactions/cashout_otp/cashout_otp_provider.dart';
import 'package:provider/provider.dart';

// Height spacing unit - use multiples of this for consistent spacing
const double _spacingUnit = 8.0;

class OtpWithdrawalScreen extends StatefulWidget {
  const OtpWithdrawalScreen({super.key});

  @override
  State<OtpWithdrawalScreen> createState() => _OtpWithdrawalScreenState();

  static Widget builder(BuildContext context) {
    return ChangeNotifierProvider<OtpProvider>(
      create: (context) => OtpProvider(),
      child: OtpWithdrawalScreen(),
    );
  }
}

class _OtpWithdrawalScreenState extends State<OtpWithdrawalScreen> {
  OtpModel? otpModel;
  AuthProvider? _authProvider;
  dynamic compte;

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addPostFrameCallback((_) {
      otpModel = ModalRoute.of(context)?.settings.arguments as OtpModel?;
      if (otpModel != null) {
        context.read<OtpProvider>().initializeWithModel(otpModel!);
        _authProvider = Provider.of<AuthProvider>(context, listen: false);
        compte = _authProvider?.compte;
      }
    });
  }

  @override
  Widget build(BuildContext context) {
    final otpProv = context.watch<OtpProvider>();
    String otpCode = otpModel?.code ?? "------";

    final Color primaryColor = otpProv.isExpired
        ? Colors.red
        : const Color(0xFF4DB6AC);
    const deviseNbrDec = 3;
    final montant =
        otpModel?.otpMontAutorise != null && otpModel!.otpMontAutorise > 0
        ? "${(otpModel!.otpMontAutorise / pow(10, deviseNbrDec)).toStringAsFixed(3)} TND"
        : "";

    return PopScope(
      onPopInvoked: (didPop) async {
        if (didPop) return;
        context.read<AccountDashboardProvider>().refresh();
        Navigator.pop(context);
      },
      child: Scaffold(
        backgroundColor: appTheme.white_A700,
        appBar: AppBar(
          elevation: 0,
          backgroundColor: appTheme.white_A700,
          leading: IconButton(
            icon: Icon(
              Icons.arrow_back_ios,
              color: appTheme.black_900,
              size: 20,
            ),
            onPressed: () {
              context.read<AccountDashboardProvider>().refresh();
              Navigator.pop(context);
            },
          ),
          title: Text(
            "Code de retrait",
            style: TextStyle(
              color: appTheme.black_900,
              fontWeight: FontWeight.bold,
            ),
          ),
          centerTitle: true,
        ),
        body: Padding(
          padding: const EdgeInsets.symmetric(horizontal: 24.0),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              SizedBox(height: _spacingUnit * 2.5),
              _buildStatusHeader(otpProv.isExpired, primaryColor),
              SizedBox(height: _spacingUnit * 2.5),
              _buildOtpCode(otpCode, otpProv.isExpired),
              SizedBox(height: _spacingUnit * 5),
              _buildTimerBanner(otpProv, primaryColor),
              if (montant.isNotEmpty) ...[
                SizedBox(height: _spacingUnit * 5),
                _buildInfoRow("Montant", montant),
              ],

              SizedBox(height: _spacingUnit * 2),
              _buildBeneficiaryRow(),
              SizedBox(height: _spacingUnit * 2),
              _buildInfoRow(
                "Date de génération",
                _formatDateTime(otpModel?.generationDate),
              ),
              SizedBox(height: _spacingUnit * 2),
              _buildInfoRow("Téléphone", otpModel?.phoneNumber ?? ""),
              SizedBox(height: _spacingUnit * 2),
              _buildInfoRow(
                "Délai d'expiration",
                _formatDateTime(otpModel?.expirationDate),
              ),
            ],
          ),
        ),
      ),
    );
  }

  Widget _buildInfoRow(String label, String value) {
    return Row(
      mainAxisAlignment: MainAxisAlignment.spaceBetween,
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Expanded(
          child: Text(
            label,
            style: TextStyle(
              color: appTheme.black_900,
              fontSize: 16,
              fontWeight: FontWeight.w600,
            ),
          ),
        ),
        Expanded(
          child: Text(
            value,
            style: TextStyle(color: appTheme.gray_700, fontSize: 15),
            textAlign: TextAlign.end,
          ),
        ),
      ],
    );
  }

  Widget _buildBeneficiaryRow() {
    String beneficiaryName =
        "${otpModel?.otpBenNom ?? ""} ${otpModel?.otpBenPrenom ?? ""}".trim();
    String? codePiece = otpModel?.otpBenTypePieceIdentCode;

    if (codePiece != null && codePiece.contains("CIN")) {
      codePiece = "CIN";
    }
    final beneficiaryIdInfo =
        "${codePiece ?? ""} ${otpModel?.otpBenPieceIdentNo ?? ""}".trim();

    if (compte != null &&
        compte["personnePTitu"]["ppNoPieceIdentite"] ==
            otpModel?.otpBenPieceIdentNo) {
      beneficiaryName = "Moi-même";
    }
    //}
    return Row(
      mainAxisAlignment: MainAxisAlignment.spaceBetween,
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Expanded(
          child: Text(
            "Bénéficiaire",
            style: TextStyle(
              color: appTheme.black_900,
              fontSize: 16,
              fontWeight: FontWeight.w600,
            ),
          ),
        ),
        Expanded(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.end,
            children: [
              if (beneficiaryName.isNotEmpty) ...[
                Text(
                  beneficiaryName,
                  style: TextStyle(
                    fontSize: 15,
                    fontWeight: FontWeight.w600,
                    color: appTheme.gray_700,
                  ),
                  textAlign: TextAlign.end,
                ),
              ],
              if (beneficiaryIdInfo.isNotEmpty) ...[
                Text(
                  beneficiaryIdInfo,
                  style: TextStyle(fontSize: 14, color: appTheme.gray_700),
                  textAlign: TextAlign.end,
                ),
              ],
            ],
          ),
        ),
      ],
    );
  }

  String _formatDateTime(DateTime? date) {
    if (date == null) return "";
    return "${date.day.toString().padLeft(2, '0')}-${date.month.toString().padLeft(2, '0')}-${date.year.toString().substring(2)} ${date.hour.toString().padLeft(2, '0')}:${date.minute.toString().padLeft(2, '0')}";
  }

  Widget _buildStatusHeader(bool isExpired, Color color) {
    return Row(
      children: [
        Text(
          "OTP",
          style: TextStyle(
            fontSize: 18,
            fontWeight: FontWeight.w600,
            color: appTheme.black_900,
          ),
        ),
        SizedBox(width: _spacingUnit * 1.5),
        Container(
          padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 4),
          decoration: BoxDecoration(
            color: color.withValues(alpha: 0.15),
            borderRadius: BorderRadius.circular(20),
          ),
          child: Text(
            isExpired ? "expiré" : "actif",
            style: TextStyle(
              color: color,
              fontSize: 13,
              fontWeight: FontWeight.bold,
            ),
          ),
        ),
      ],
    );
  }

  Widget _buildOtpCode(String code, bool isExpired) {
    return Row(
      mainAxisAlignment: MainAxisAlignment.spaceBetween,
      children: code
          .split('')
          .map(
            (char) => Container(
              width: 42,
              height: 55,
              decoration: BoxDecoration(
                border: Border.all(color: appTheme.black_900, width: 1.5),
                borderRadius: BorderRadius.circular(10),
              ),
              child: Center(
                child: Text(
                  char,
                  style: TextStyle(
                    fontSize: 28,
                    fontWeight: FontWeight.bold,
                    color: isExpired ? Colors.redAccent : appTheme.black_900,
                  ),
                ),
              ),
            ),
          )
          .toList(),
    );
  }

  Widget _buildTimerBanner(OtpProvider prov, Color color) {
    return Container(
      width: double.infinity,
      padding: const EdgeInsets.symmetric(vertical: 20),
      decoration: BoxDecoration(
        color: color.withValues(alpha: .1),
        borderRadius: BorderRadius.circular(12),
      ),
      child: Center(
        child: Text(
          prov.isExpired
              ? "OTP expiré"
              : "OTP expire dans ${prov.formattedTime}",
          style: TextStyle(
            color: color,
            fontWeight: FontWeight.bold,
            fontSize: 15,
          ),
        ),
      ),
    );
  }
}
