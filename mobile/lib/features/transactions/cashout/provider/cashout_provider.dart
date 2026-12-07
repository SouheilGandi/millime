import 'dart:convert';
import 'dart:math';
import 'package:currency_text_input_formatter/currency_text_input_formatter.dart';
import 'package:flutter/material.dart';
import 'package:millime/core/build_info.dart';
import 'package:millime/core/provider/auth_provider.dart';
import 'package:millime/core/utils/http_client_wrapper.dart';
import 'package:millime/core/utils/navigator_service.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';
import 'package:millime/models/transaction_resume.dart';
import 'package:millime/routes/app_routes.dart';
import 'package:millime/features/transactions/cashout/model/cashout_mode.dart';
import 'package:millime/features/transactions/cashout_otp/cashout_otp_model.dart';
import 'package:provider/provider.dart';
import 'package:intl/intl.dart' as intl;

class CashoutProvider extends ChangeNotifier {
  // Current Tab State
  CashoutType _cashoutType = CashoutType.myself;
  CashoutType get cashoutType => _cashoutType;

  // Form Controllers
  final TextEditingController amountController = TextEditingController();
  final TextEditingController firstNameController = TextEditingController();
  final TextEditingController lastNameController = TextEditingController();
  final TextEditingController idNumberController = TextEditingController();

  String? _selectedIdType;
  String? get selectedIdType => _selectedIdType;
  late HttpClientWrapper httpClientWrapper;
  CurrencyTextInputFormatter? _currencyFormatter;

  CurrencyTextInputFormatter? get currencyFormatter => _currencyFormatter;
  //todo retrait exception Exception has occurred. LateError (LateInitializationError: Field '_authProvider@1462260180' has not been initialized.)
  AuthProvider _authProvider = AuthProvider();
  void initialize(BuildContext context) {
    _authProvider = context.read<AuthProvider>();
    // authProvider = Provider.of<AuthProvider>(context, listen: false);

    httpClientWrapper = _authProvider.httpClientWrapper;

    _currencyFormatter = CurrencyTextInputFormatter.currency(
      locale: 'fr',
      symbol: '',
      decimalDigits: 3, // Default to 3 decimal places
      enableNegative: false,
    );

    notifyListeners();
  }

  void setCashoutType(CashoutType type) {
    _cashoutType = type;
    notifyListeners();
  }

  void setSelectedIdType(String? value) {
    _selectedIdType = value;
    notifyListeners();
  }

  CashoutModel? data;
  void submitForm(BuildContext context) {
    data = CashoutModel(
      amount: double.tryParse(amountController.text) ?? 0.0,
      firstName: _cashoutType == CashoutType.autrui
          ? firstNameController.text
          : null,
      lastName: _cashoutType == CashoutType.autrui
          ? lastNameController.text
          : null,
      idType: _cashoutType == CashoutType.autrui ? _selectedIdType : null,
      idNumber: _cashoutType == CashoutType.autrui
          ? idNumberController.text
          : null,
      type: _cashoutType,
    );

    onPressed(context);
    debugPrint("Form Data Ready: ${data?.toJson()}");
    // logic for API call goes here
  }

  @override
  void dispose() {
    amountController.dispose();
    firstNameController.dispose();
    lastNameController.dispose();
    idNumberController.dispose();
    super.dispose();
  }

  Future<dynamic> getOtpNominatifByNoTelGestion(
    String noTelGest,
    String montant,
    String code,
    String numId,
    String nom,
    String prenom,
  ) async {
    try {
      if ('0'.allMatches(montant).length != 2) {
      } else {}

      final response = await httpClientWrapper.postUrl(
        'http://$backendServer${BackendServerConstants.developmentPort}/otp/generate',
        body: {
          'noTelGest': noTelGest,
          'montant': montant,
          'codeId': code,
          'numId': numId,
          'nom': nom,
          'prenom': prenom,
        },
        useFormUrlEncoded: true,
      );

      dynamic otp;
      if (response.statusCode <= 206 && response.contentLength! > 0) {
        otp = jsonDecode(response.body);

        return otp;
      } else if (response.statusCode <= 206) {
        return null;
      } else if (response.statusCode == 422) {
        return response;
      } else {
        return Future.error('Pb de connection');
      }
    } catch (ex) {
      return Future.error('Pb de connection');
    }
  }

  List<entryTitleValue> transactionStatus = [];
  List<Entree> otpRequestStatus = [];

  int deviseNbrDec = 3;

  /// Get devise code alpha from AuthProvider
  String get deviseCodeAlpha {
    return _authProvider.deviseCodeAlpha;
  }

  bool moiMemeAutrui = false;
  List? fields;
  dynamic otp = {};
  intl.DateFormat? dateFormatter;
  int countDownInMinutes = 15;

  onPressed(BuildContext context) async {
    // Ensure currency formatter is initialized
    _currencyFormatter ??= CurrencyTextInputFormatter.currency(
      locale: 'fr',
      symbol: '',
      decimalDigits: 3, // Default to 3 decimal places
      enableNegative: false,
    );
    double montant =
        double.tryParse(_currencyFormatter!.getUnformattedValue().toString()) ??
        0.00;
    montant = montant * pow(10, deviseNbrDec);
    // Get current user phone from auth provider
    final authProvider = context.read<AuthProvider>();
    final userTel = authProvider.currentPhoneNumber;

    otp = await getOtpNominatifByNoTelGestion(
      userTel ?? "",
      montant.toString(),
      // selectedValueTypePiece ??
      //"TNCIN",
      data?.idType ?? "",
      //numIdent .text,
      data?.idNumber ?? "",
      //nom      .text,
      data?.lastName ?? "",
      //prenom   .text
      data?.firstName ?? "",
    );

    otpRequestStatus = [];
    countDownInMinutes = otp["otpExpireDelaiCommun"];

    debugPrint(
      'OTP Ready: otp["otpExpireDelaiCommun"]=${otp["otpExpireDelaiCommun"]}',
    );
    debugPrint('OTP Ready: otp["otpExpireDelaiCommun"]=${otp["otpNo"]}');
    debugPrint(
      'OTP Ready: otp["otpExpireDelaiCommun"]=${otp["otpMontAutorise"]}',
    );
    debugPrint('OTP Ready: otp["otpExpireDelaiCommun"]=$otp');

    OtpModel otpModel = OtpModel(
      code: otp["otpNo"],
      phoneNumber: userTel ?? "",
      generationDate: DateTime.parse(otp["otpCreationDateTime"]),
      expirationDate: DateTime.parse(
        otp["otpCreationDateTime"],
      ).add(Duration(minutes: otp["otpExpireDelaiCommun"])),
      status: OtpStatus.active,
      otpExpireDelaiCommun: otp["otpExpireDelaiCommun"],
      otpExpireDelaiSpecifique: otp["otpExpireDelaiSpecifique"],
      otpMontAutorise: otp["otpMontAutorise"] == 999999999999
          ? -1.0
          : otp["otpMontAutorise"],
      otpBenTypePieceIdentCode: otp["otpBenTypePieceIdentCode"] ?? "",
      otpBenPieceIdentNo: otp["otpBenPieceIdentNo"] ?? "",
      otpBenNom: otp["otpBenNom"] ?? "",
      otpBenPrenom: otp["otpBenPrenom"] ?? "",
    );

    debugPrint('Navigating to OTP Screen with otpModel: $otpModel');
    NavigatorService.popAndPushNamed(
      AppRoutes.cashoutOtpScreen,
      arguments: otpModel,
    );

    otpRequestStatus.add(
      Entree(
        title: "",
        value: "key_date".tr,
        secondValue: dateFormatter?.format(DateTime.now()),
        emphasize: false,
      ),
    );

    otpRequestStatus.add(
      Entree(
        title: "",
        value: "key_otp".tr,
        secondValue: otp["otpNo"],
        emphasize: true,
      ),
    );

    num montant2 = otp["otpMontAutorise"];
    montant2 = montant2 / pow(10, deviseNbrDec);

    if (montant2 > 0 && montant2 != 999999999.999) {
      otpRequestStatus.add(
        Entree(
          title: "",
          value: "key_montant".tr,
          secondValue:
              '${montant.toStringAsFixed(deviseNbrDec)} ${('deviseCodeAlpha')}',
          emphasize: false,
        ),
      );
    }

    otpRequestStatus.add(
      Entree(
        title: "",
        value: "key_tel".tr,
        secondValue: userTel,
        emphasize: false,
      ),
    );

    otpRequestStatus.add(
      Entree(title: "", value: "key_delai_expiration".tr, countdown: true),
    );

    fields = otpRequestStatus
        .map(
          (e) => Entree(
            title: e.title,
            value: e.value,
            secondValue: e.secondValue,
            emphasize: e.emphasize,
            countdown: e.countdown,
          ),
        )
        .toList();
  }
}

class Entree {
  String? title;
  String? value;
  String? secondValue;
  bool? countdown;
  bool? emphasize = false;

  Entree({
    this.title,
    this.value,
    this.secondValue,
    this.emphasize,
    this.countdown,
  });
}
