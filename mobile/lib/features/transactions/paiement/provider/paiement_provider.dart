import 'dart:convert';
import 'dart:math';
import 'dart:typed_data';
import 'package:flutter/material.dart';
import 'package:intl/intl.dart' as intl;
import 'package:millime/core/app_export.dart';
import 'package:millime/core/build_info.dart';
import 'package:millime/core/provider/auth_provider.dart';
import 'package:millime/core/utils/http_client_wrapper.dart';
import 'package:millime/core/utils/navigator_service.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';
import 'package:millime/models/transaction.dart';
import 'package:millime/models/transaction_resume.dart';
import 'package:millime/routes/app_routes.dart';
import 'package:millime/features/transactions/paiement/constants.dart';
import 'package:millime/features/transactions/paiement/models/invoice_data.dart';
import 'package:millime/features/transactions/common/confirmation/confirmation_dialog.dart';
import 'package:millime/features/transactions/common/recu/recu_model.dart';
import 'package:provider/provider.dart';

/// Provider for Paiement/Bill Payment screen
class PaiementProvider extends ChangeNotifier {
  late AuthProvider _authProvider;
  late HttpClientWrapper _httpClientWrapper;

  // Form Controllers
  final TextEditingController facturierController = TextEditingController();
  final TextEditingController refFactureController = TextEditingController();

  // State variables
  String? _selectedFacturierCode;
  String? _selectedCritereCode;
  int? _selectedValueCharge;

  bool _bShow = false;
  bool _bDisableCriteres = false;
  bool _bStep2 = false;
  bool _inProcess = false;
  bool _transactionCanceled = false;
  bool _passwordVerified = false;

  String _abonne = "";
  String _id = "";
  String _strdateValidite = "";
  String _strmontant = "";
  String _facturierDsg = "";
  String _personneM_mf = "";
  num _currentInvoiceAmount = 0;
  int? _transAgregateurId;

  // Lists for dropdowns
  List<dynamic> _criteresFacturier = [];
  List<DropdownMenuItem<String>> _criteresItems = [];
  List<int> _chargesPossibles = [];
  List<DropdownMenuItem<dynamic>> _chargesItems = [];

  // Transaction related
  double _montantTransaction = 0.0;
  String _destinataire = "";
  String? _nReservation_billerAuthIds;
  List<entryTitleValue> _transactionStatus = [];

  // Getters
  String? get selectedFacturierCode => _selectedFacturierCode;
  String? get selectedCritereCode => _selectedCritereCode;
  int? get selectedValueCharge => _selectedValueCharge;

  bool get bShow => _bShow;
  bool get bDisableCriteres => _bDisableCriteres;
  bool get bStep2 => _bStep2;
  bool get inProcess => _inProcess;

  String get abonne => _abonne;
  String get id => _id;
  String get strdateValidite => _strdateValidite;
  String get strmontant => _strmontant;
  String get facturierDsg => _facturierDsg;
  String get personneM_mf => _personneM_mf;
  num get currentInvoiceAmount => _currentInvoiceAmount;
  int? get transAgregateurId => _transAgregateurId;

  List<dynamic> get criteresFacturier => _criteresFacturier;
  List<DropdownMenuItem<String>> get criteresItems => _criteresItems;
  List<int> get chargesPossibles => _chargesPossibles;
  List<DropdownMenuItem<dynamic>> get chargesItems => _chargesItems;

  double get montantTransaction => _montantTransaction;
  String get destinataire => _destinataire;
  String? get nReservation_billerAuthIds => _nReservation_billerAuthIds;
  List<entryTitleValue> get transactionStatus => _transactionStatus;

  /// Get devise decimal places from AuthProvider (language-aware)
  int get deviseNbrDec {
    return _authProvider.deviseNbrDec;
  }

  /// Get devise code alpha from AuthProvider (language-aware)
  String get deviseCodeAlpha {
    return _authProvider.deviseCodeAlpha;
  }

  /// Get compte solde from userAccount
  double get compteSolde {
    return (_authProvider.userAccount?['compteSolde'] ?? 0.0).toDouble();
  }

  /// Initialize the provider
  void initialize(BuildContext context) {
    _authProvider = context.read<AuthProvider>();
    _httpClientWrapper = _authProvider.httpClientWrapper;
    notifyListeners();
  }

  /// Set the facturier and load its criteria
  Future<void> setFacturier(
    String facturierCode, {
    String? critere,
    String? reference,
  }) async {
    _selectedFacturierCode = facturierCode;
    _bShow = false;

    // Load criteria for the facturier
    _criteresFacturier = await chargeCritere(facturierCode);

    print(_criteresFacturier);
    // Build dropdown items
    _criteresItems = List.generate(
      _criteresFacturier.length,
      (i) => DropdownMenuItem(
        child: Text(
          _getCritereDisplayName(
            facturierCode,
            _criteresFacturier[i]['critere']['critereCode'],
          ),
          style: TextStyle(color: appTheme.black_900),
        ),
        value: _criteresFacturier[i]['critere']['critereCode'],
      ),
    );

    // Set default or provided critere
    if (critere != null) {
      _selectedCritereCode = critere;
    } else if (_criteresFacturier.isNotEmpty) {
      final defaultCritere = _criteresFacturier.firstWhere(
        (ele) => ele["facturierCritereBoolDefaut"] == "O",
        orElse: () => _criteresFacturier.first,
      );
      _selectedCritereCode = defaultCritere["critere"]['critereCode'];
      _bDisableCriteres = _criteresFacturier.length == 1;
    }

    // Set facturier display name
    if (_criteresFacturier.isNotEmpty) {
      facturierController.text =
          _criteresFacturier[0]["facturier"]['facturierDsg'];
      _facturierDsg = _criteresFacturier[0]["facturier"]['facturierDsg'];
      _transAgregateurId =
          _criteresFacturier[0]["facturier"]['agregateur']['agregateurId'];
    }

    // If reference is provided, extract invoices
    if (reference != null && reference.isNotEmpty) {
      refFactureController.text = reference;
      await extractInvoices();
    }

    notifyListeners();
  }

  String _getCritereDisplayName(String facturierCode, String critereCode) {
    final critereType = facturierCodeToCritereType[facturierCode];
    if (critereType != null && critereType[critereCode] != null) {
      return critereType[critereCode]!.desg ?? "";
    }
    return "";
  }

  /// Set the critere code
  void setCritereCode(String? value) {
    _selectedCritereCode = value;
    notifyListeners();
  }

  /// Set the charge value
  void setSelectedValueCharge(int? value) {
    _selectedValueCharge = value;
    notifyListeners();
  }

  /// Clear the form
  void clearForm() {
    refFactureController.text = "";
    _id = "";
    _abonne = "";
    _strmontant = "";
    _strdateValidite = "";
    if (_criteresFacturier.isNotEmpty) {
      final defaultCritere = _criteresFacturier.firstWhere(
        (ele) => ele["facturierCritereBoolDefaut"] == "O",
        orElse: () => _criteresFacturier.first,
      );
      _selectedCritereCode = defaultCritere["critere"]['critereCode'];
    }
    _bShow = false;
    notifyListeners();
  }

  /// Extract invoices based on reference
  Future<void> extractInvoices() async {
    if (refFactureController.text.isEmpty || _selectedCritereCode == null) {
      return;
    }

    _setInProcess(true);

    try {
      final invoices = await extractInvoicesApi(
        _selectedFacturierCode!,
        _selectedCritereCode!,
        refFactureController.text,
      );

      print('DEBUG: extractInvoices - Invoices found: ${invoices.length}');
      if (invoices.isEmpty) {
        _setInProcess(false);
        return; // Error will be shown by the screen
      }

      if (invoices.length == 1) {
        await _handleSingleInvoice(invoices[0]);
      } else {
        await _handleMultipleInvoices(invoices);
      }
    } catch (e) {
      // Error will be handled by the screen
    } finally {
      _setInProcess(false);
    }
  }

  Future<void> _handleSingleInvoice(dynamic invoice) async {
    _personneM_mf = invoice['clientMf'] ?? "";
    _strdateValidite = invoice['objectExpiryDate'] ?? "";

    final strMontantRaw = invoice['objectOriginalAmount'];
    _currentInvoiceAmount = int.parse(strMontantRaw);

    if (_selectedFacturierCode == CODE_FACTURIER_STA) {
      _initSTAChargesPossible(_currentInvoiceAmount.toInt());
    }

    final intMontant = _currentInvoiceAmount / pow(10, deviseNbrDec);
    _strmontant =
        '${intMontant.toStringAsFixed(deviseNbrDec)} $deviseCodeAlpha';

    if (_strdateValidite.isNotEmpty && _strdateValidite.length > 4) {
      final dateValidite = DateTime.parse(_strdateValidite);
      _strdateValidite = _formatDate(dateValidite);
    }

    _id = invoice['id'] ?? "";
    _abonne = invoice['clientName'] ?? "";
    _bShow = true;

    notifyListeners();
  }

  Future<void> _handleMultipleInvoices(List<dynamic> invoices) async {
    final invoicesData = invoices
        .map(
          (e) => InvoiceData(
            e['clientName'],
            e['objectRef'],
            _selectedFacturierCode!,
            "REFFACTU",
            _formatAmount(e['objectOriginalAmount']),
            _formatDate(DateTime.parse(e['objectExpiryDate'])),
          ),
        )
        .toList();

    NavigatorService.pushNamed(
      AppRoutes.invoiceSelectionScreen,
      arguments: {"invoices": invoicesData, "facturierDsg": _facturierDsg},
    );
  }

  String _formatDate(DateTime date) {
    return "${date.day.toString().padLeft(2, '0')}-${date.month.toString().padLeft(2, '0')}-${date.year}";
  }

  String _formatAmount(String strAmount) {
    final intMontant = int.parse(strAmount) / pow(10, deviseNbrDec);
    return '${intMontant.toStringAsFixed(deviseNbrDec)} $deviseCodeAlpha';
  }

  void _initSTAChargesPossible(int soldeSTA) {
    final isPP = _personneM_mf.isEmpty;
    final min = isPP ? SOLDE_STA_MIN_PP : SOLDE_STA_MIN_PM;
    final max = isPP ? SOLDE_STA_MAX_PP : SOLDE_STA_MAX_PM;
    final interval = isPP ? INTERVAL_STA_PP : INTERVAL_STA_PM;

    _chargesPossibles = _calculateIntervals(
      min: min,
      max: max,
      interval: interval,
      solde: soldeSTA,
    );

    _chargesItems = List.generate(
      _chargesPossibles.length,
      (i) => DropdownMenuItem(
        value: _chargesPossibles[i],
        child: Text(
          (_chargesPossibles[i] / pow(10, deviseNbrDec)).toStringAsFixed(0),
          style: TextStyle(color: appTheme.black_900),
        ),
      ),
    );
  }

  List<int> _calculateIntervals({
    required int min,
    required int max,
    required int interval,
    required int solde,
  }) {
    List<int> result = [];
    int start = min;
    if (solde > min) {
      start = ((solde / interval).ceil() * interval);
    }

    for (int i = start; i <= max && i <= start + 10 * interval; i += interval) {
      result.add(i);
      if (result.length >= 10) break;
    }
    return result;
  }

  /// Process the transaction
  Future<void> processTransaction(BuildContext context) async {
    if (_selectedFacturierCode == null || _selectedCritereCode == null) {
      return;
    }

    final param =
        facturierCodeToCritereType[_selectedFacturierCode]?[_selectedCritereCode];

    _montantTransaction = (_selectedFacturierCode != CODE_FACTURIER_STA)
        ? _currentInvoiceAmount.toDouble()
        : (_selectedValueCharge ?? 0).toDouble();

    if (_montantTransaction <= 0) {
      return; // Error will be shown by the screen
    }

    try {
      final response = await orderInvoice(
        _id,
        "055-01-W",
        _montantTransaction.toStringAsFixed(0),
        param?.url ?? 'invoices',
      );

      if (response == null) {
        return; // Error will be shown by the screen
      }

      _nReservation_billerAuthIds = response["billerAuthIds"];

      // Extract merchant MSISDN
      final merchantMsisdn = _getValueForHeader(
        _getValueForHeader(
              response["destinationAccount"],
              MERCHANT_ACCOUNT_INFORMATION,
            ) ??
            "",
        MERCHANT_MSISDN,
      );

      if (merchantMsisdn != null) {
        if (merchantMsisdn.length == 10) {
          _destinataire = merchantMsisdn.substring(merchantMsisdn.length - 8);
          _destinataire = NUM_AFFILIATION + _destinataire;
        } else if (merchantMsisdn.length == 8) {
          _destinataire = merchantMsisdn;
          _destinataire = NUM_MOBILE + _destinataire;
        }
      }
      if (!context.mounted) {
        return;
      }

      await _confirmAndExecuteTransaction(context);
    } catch (e) {
      // Error will be handled by the screen
    }
  }

  String? _getValueForHeader(String inputString, String header) {
    int currentIndex = 0;
    final int inputLength = inputString.length;

    while (currentIndex < inputLength) {
      if (currentIndex + 4 > inputLength) break;

      String currentHeader = inputString.substring(
        currentIndex,
        currentIndex + 2,
      );
      int fieldLength = int.parse(
        inputString.substring(currentIndex + 2, currentIndex + 4),
      );

      if (currentIndex + 4 + fieldLength > inputLength) break;

      if (currentHeader == header) {
        return inputString.substring(
          currentIndex + 4,
          currentIndex + 4 + fieldLength,
        );
      }

      currentIndex += 4 + fieldLength;
    }
    return null;
  }

  Future<void> _confirmAndExecuteTransaction(BuildContext context) async {
    final transaction = Transaction(
      facturierCode: _selectedFacturierCode,
      transAgregateurId: _transAgregateurId,
      critereCode: _selectedCritereCode,
      transFacturierCritereValue: refFactureController.text,
      transTypeOpRef: _nReservation_billerAuthIds,
      codeOperation: "PAIEMENT",
      telDonneur: _authProvider.currentPhoneNumber,
      telBeneficiaire: _destinataire,
      montant: _montantTransaction,
      tva: 0,
      commHT: 0,
      institutionBenificiaire: 'null',
      institutionEmetteur: codeInsFin,
      canal: CODE_CANAL_MOBIL,
      transInfoLibre: "paiement".translate([_facturierDsg]),
    );

    final res = await evaluerPayerFacture(transaction);

    if (res is String) {
      return; // Error will be handled by the screen
    } else if (res is Uint8List) {
      return; // Error will be handled by the screen
    }

    res.tva = res.tva.abs();
    final deviseMillimeCnt = pow(10, deviseNbrDec);
    final compteSoldeValue = compteSolde;
    final montantTTC = _montantTransaction + res.commHT + res.tva;

    if (compteSoldeValue >= montantTTC) {
      await _showPasswordDialog(
        context,
        res,
        transaction,
        deviseMillimeCnt,
        compteSoldeValue,
      );
    } else {
      // Error will be shown by the screen
    }
  }

  Future<void> _showPasswordDialog(
    BuildContext context,
    dynamic res,
    Transaction transaction,
    num deviseMillimeCnt,
    double compteSoldeValue,
  ) async {
    final commHT = res.commHT;
    final tva = res.tva;
    final onus = res.institutionBenificiaire == res.institutionEmetteur;

    final deviseMillimeCntNum = deviseMillimeCnt.toInt();
    final montant = _montantTransaction / deviseMillimeCntNum;
    final commHTDisplay = (commHT ?? 0) / deviseMillimeCntNum;
    final tvaDisplay = (tva ?? 0) / deviseMillimeCntNum;

    final zeroAmount =
        '${(0.0).toStringAsFixed(deviseNbrDec)} $deviseCodeAlpha';

    await showDialog(
      context: context,
      barrierDismissible: false,
      builder: (context) => ConfirmationDialog(
        title: 'key_paiement_facture'.tr,
        labelConfirmButton: 'key_confirmer'.tr,
        authMethod: _authProvider.authMethod ?? 'password',
        details: {
          // 1. Solde avant FIRST
          'key_solde avant'.tr:
              '${(compteSoldeValue / deviseMillimeCntNum).toStringAsFixed(deviseNbrDec)} $deviseCodeAlpha',
          // 2. Empty separator line (renders as a blank row)
          ' ': ' ',
          // 3. Operation designation
          'key_operation'.tr: 'key_paiement_facture'.tr,
          // 4. Amount
          'key_montant'.tr:
              '${montant.toStringAsFixed(deviseNbrDec)} $deviseCodeAlpha',
          // 5. Commission HT — always 0 for Paiement (borne by beneficiary)
          'key_res_hist_commHT'.tr: zeroAmount,
          // 6. TVA — always 0 for Paiement (follows commission)
          'key_tva'.tr: zeroAmount,
          // 7. Beneficiary
          'key_beneficiaire'.tr: _facturierDsg,
        },
        description: transaction.transFacturierCritereValue ?? '',
        isOnus: onus,
        onCancel: () => Navigator.pop(context),
        onConfirm: (pinPass, setError) async {
          // Validate credentials
          final authMethod = _authProvider.authMethod ?? 'password';
          bool isValid = false;

          if (authMethod == 'pin') {
            isValid = _authProvider.currentPin == pinPass;
          } else {
            isValid = _authProvider.currentPassword == pinPass;
          }

          if (!isValid) {
            final errorMsg = authMethod == 'pin'
                ? 'key_pin_incorrect'.tr
                : 'key_mdp_incor'.tr;
            setError(errorMsg);
            return;
          }

          // Close dialog and proceed with payment
          Navigator.pop(context);
          await _executePayment(context, transaction);
        },
      ),
    );
  }

  Future<void> _executePayment(
    BuildContext context,
    Transaction transaction,
  ) async {
    print('[DEBUG] _executePayment called');
    try {
      final res = await payerFacture(transaction);
      print('[DEBUG] payerFacture returned: $res');
      if (res != null) {
        if (res is Transaction) {
          print('[DEBUG] Payment successful, navigating to receipt');
          // Update account balance
          await _authProvider.getCompteByTelGestionPlus(
            _authProvider.currentPhoneNumber ?? "",
          );

          // Build transaction status
          _transactionStatus = _buildTransactionStatus(res);

          // Build sender (donneur d'ordre) full name from user account
          final personne = _authProvider.userAccount?['personnePMand'];
          final senderFullName = personne != null
              ? '${personne['ppNom'] ?? ''} ${personne['ppPrenom'] ?? ''}'
                    .trim()
              : (_authProvider.currentPhoneNumber ?? '');

          // For Paiement: commission and TVA are borne by the beneficiary
          // (e.g. SONEDE), not the donneur d'ordre — display 0 / hide them.
          // The deducted balance only reflects the bill amount.
          final paiementMontant = (res.montant ?? 0) / 1000;
          final paiementSoldeApres = (res.soldeApres ?? 0) / 1000;
          final paiementSoldeAvant = (res.soldeAvant ?? 0) > 0
              ? (res.soldeAvant ?? 0) / 1000
              : paiementSoldeApres + paiementMontant;

          // Create ReceiptModel from Transaction
          final receiptModel = ReceiptModel(
            title: res.codeOperation ?? "PAIEMENT",
            timestamp: DateTime.now(),
            authorizationCode: res.paymentReference ?? "",
            beneficiary: _facturierDsg,
            invoiceReference: res.transFacturierCritereValue ?? "",
            amount: paiementMontant,
            commission: 0, // Paiement: borne by beneficiary
            tva: 0, // Paiement: follows commission
            total: paiementMontant, // No commission/TVA for donneur
            newBalance: paiementSoldeApres,
            initialBalance: paiementSoldeAvant,
            description: res.transInfoLibre ?? "",
            isPaiement: true,
            senderName: senderFullName,
          );

          // Navigate to receipt screen
          NavigatorService.pushNamed(
            AppRoutes.receiptScreen,
            arguments: receiptModel,
          );
        } else if (res is String) {
          print('[DEBUG] Payment returned String error');
          // Error will be handled by the screen
        } else if (res is Uint8List) {
          print('[DEBUG] Payment returned Uint8List error');
          // Error will be handled by the screen
        }
      }
    } catch (e) {
      print('[DEBUG] _executePayment error: $e');
      // Error will be handled by the screen
    }
  }

  List<entryTitleValue> _buildTransactionStatus(Transaction res) {
    final status = <entryTitleValue>[];
    final currentLG = AppLocalization.of().locale.languageCode;
    final formatter = intl.DateFormat('key_current_date_format'.tr, currentLG);
    final timeformatter = intl.DateFormat("H:mm");

    status.add(
      entryTitleValue(
        title: formatter.format(DateTime.now()),
        value: "",
        secondValue: timeformatter.format(DateTime.now()),
      ),
    );

    final onus = res.institutionBenificiaire == res.institutionEmetteur;
    status.add(
      entryTitleValue(
        title: "${"key_operations".tr}: ",
        value: res.codeOperation?.tr,
        secondValue: onus ? "    ONUS" : "    OFFUS",
      ),
    );

    status.add(
      entryTitleValue(title: "${"key_code".tr}: ", value: res.paymentReference),
    );

    status.add(
      entryTitleValue(
        title: "${"key_beneficiaire".tr}: ",
        value: _facturierDsg,
      ),
    );

    status.add(
      entryTitleValue(
        title: "${"key_reference".tr}: ",
        value: res.transFacturierCritereValue,
      ),
    );

    status.add(
      entryTitleValue(
        title: "${"key_institution".tr}: ",
        value: res.institutionBenificiaire,
      ),
    );

    final deviseMillimeCnt = pow(10, deviseNbrDec);
    status.add(
      entryTitleValue(
        title: "${"key_montant".tr}: ",
        value: (res.montant! / deviseMillimeCnt).toStringAsFixed(deviseNbrDec),
        secondValue: deviseCodeAlpha,
      ),
    );

    if (res.commHT! > 0) {
      status.add(
        entryTitleValue(
          title: "${"key_commHT".tr}: ",
          value: (res.commHT! / deviseMillimeCnt).toStringAsFixed(deviseNbrDec),
          secondValue: deviseCodeAlpha,
        ),
      );
    }

    if (res.tva! > 0) {
      status.add(
        entryTitleValue(
          title: "${"key_tva".tr}: ",
          value: ((res.tva!).abs() / deviseMillimeCnt).toStringAsFixed(
            deviseNbrDec,
          ),
          secondValue: deviseCodeAlpha,
        ),
      );
    }

    status.add(
      entryTitleValue(
        title: "${"key_soldeAvant".tr}: ",
        value: ((res.soldeAvant!).abs() / deviseMillimeCnt).toStringAsFixed(
          deviseNbrDec,
        ),
        secondValue: deviseCodeAlpha,
      ),
    );

    status.add(
      entryTitleValue(
        title: "${"key_soldeApres".tr}: ",
        value: ((res.soldeApres!).abs() / deviseMillimeCnt).toStringAsFixed(
          deviseNbrDec,
        ),
        secondValue: deviseCodeAlpha,
      ),
    );

    status.add(
      entryTitleValue(title: "${"key_desc".tr}: ", value: res.transInfoLibre),
    );

    return status;
  }

  Future<List<dynamic>> chargeCritere(String codeFacturier) async {
    List<dynamic> listeCriteres = [];

    final response = await _httpClientWrapper.getUrl(
      'http://${backendServer}${BackendServerConstants.developmentPort}/facturierCritere/',
    );

    if (response.statusCode <= 206 && response.contentLength! > 0) {
      listeCriteres = jsonDecode(utf8.decode(response.bodyBytes));
      // devs = jsonDecode(utf8.decode(response.bodyBytes));

      List<dynamic> filtrelisteCriteres = [];
      filtrelisteCriteres = listeCriteres
          .where(
            (e) => e['facturier']['facturierAgregateurCode'] == codeFacturier,
          )
          .toList();

      return filtrelisteCriteres;
    } else
      return [];
  }

  Future<List<dynamic>> extractInvoicesApi(
    String biller,
    String critere,
    String ref,
  ) async {
    if (biller.isEmpty || critere.isEmpty || ref.isEmpty) {
      print(
        'DEBUG: extractInvoicesApi - Invalid input: biller=$biller, critere=$critere, ref=$ref',
      );
      return [];
    }

    print(
      'DEBUG: extractInvoicesApi - Input: biller=$biller, critere=$critere, ref=$ref',
    );

    var param;
    if (facturierCodeToCritereType[biller] != null &&
        facturierCodeToCritereType[biller]?.length == 1) {
      String? firstKey = facturierCodeToCritereType[biller]?.keys.firstOrNull;
      param = facturierCodeToCritereType[biller]?[firstKey];
      print(
        'DEBUG: extractInvoicesApi - Single critere found, using firstKey=$firstKey',
      );
    } else {
      param = facturierCodeToCritereType[biller]?[critere];
      print('DEBUG: extractInvoicesApi - Using critere=$critere, param=$param');
    }

    // Check if param is null
    if (param == null) {
      print(
        'DEBUG: extractInvoicesApi - ERROR: param is null for biller=$biller, critere=$critere',
      );
      print(
        'DEBUG: extractInvoicesApi - Available critere types: ${facturierCodeToCritereType[biller]?.keys.toList()}',
      );
      return [];
    }

    final queryParams = {
      'biller': biller,
      if (param?.param == 'objectReference') 'objectReference': ref,
      if (param?.param == 'clientCode') 'clientCode': ref,
      'critereType': param?.url,
      'paramName': param?.param,
    };

    print('DEBUG: extractInvoicesApi - queryParams: $queryParams');

    var uri = Uri.http(
      '${backendServer}${BackendServerConstants.developmentPort}',
      '/facturier/extract',
      queryParams,
    );

    final finalUri = uri.replace(queryParameters: queryParams);

    print('DEBUG: extractInvoicesApi - finalUri: $finalUri');

    var response = await _httpClientWrapper.getUrl(finalUri.toString());
    print(
      'DEBUG: extractInvoicesApi - Response: statusCode=${response.statusCode}, contentLength=${response.contentLength}',
    );

    List<dynamic> listeInvoices = [];
    if (response.statusCode <= 206 && response.contentLength! > 0) {
      listeInvoices = jsonDecode(utf8.decode(response.bodyBytes));
      print(
        'DEBUG: extractInvoicesApi - Success, invoices count: ${listeInvoices.length}',
      );
      return listeInvoices;
    } else {
      print(
        'DEBUG: extractInvoicesApi - Failed with status: ${response.statusCode}',
      );
      return [];
    }
  }

  Future<dynamic> orderInvoice(
    String id,
    String paymentMean,
    String addedAmount,
    String critereType,
  ) async {
    if (id.isEmpty || paymentMean.isEmpty || addedAmount.isEmpty) return null;

    var queryParameters = {
      'paymentMean': paymentMean,
      'addedAmount': addedAmount,
      'critereType': critereType,
    };

    var uri = Uri.http(
      '${backendServer}${BackendServerConstants.developmentPort}',
      '/facturier/order/' + id,
      queryParameters,
    );
    final finalUri = uri.replace(queryParameters: queryParameters);

    print('DEBUG: orderInvoice - URL: $finalUri');

    var response = await _httpClientWrapper.getUrl(finalUri.toString());
    print(
      'DEBUG: orderInvoice - Response: statusCode=${response.statusCode}, contentLength=${response.contentLength}',
    );

    dynamic invoice;
    if (response.statusCode <= 206 && response.contentLength! > 0) {
      invoice = jsonDecode(response.body);
      print(
        'DEBUG: orderInvoice - Success, billerAuthIds: ${invoice?["billerAuthIds"]}',
      );
      return invoice;
    } else {
      print('DEBUG: orderInvoice - Failed with status: ${response.statusCode}');
      return null;
    }
  }

  Future<dynamic> evaluerPayerFacture(Transaction transaction) async {
    try {
      final response = await _httpClientWrapper.postUrl(
        'http://${backendServer}${BackendServerConstants.developmentPort}/transfererFond/evaluate',
        headers: {'Content-Type': 'application/json; charset=UTF-8'},
        body: <String, dynamic>{
          'facturierCode': transaction.facturierCode?.toString(),
          'transAgregateurId': transaction.transAgregateurId?.toString(),
          'critereCode': transaction.critereCode?.toString(),
          'transFacturierCritereValue': transaction.transFacturierCritereValue
              ?.toString(),
          'transTypeOpRef': transaction.transTypeOpRef?.toString(),
          'telDonneur': transaction.telDonneur?.toString(),
          'telBeneficiaire': transaction.telBeneficiaire?.toString(),
          'institutionBenificiaire':
              transaction.institutionBenificiaire?.toString() ?? '',
          'institutionEmetteur':
              transaction.institutionEmetteur?.toString() ?? '',
          'codeOperation': transaction.codeOperation?.toString() ?? '',
          'montant': transaction.montant?.toString() ?? '0',
          'tva': transaction.tva?.toString() ?? '0',
          'commHT': transaction.commHT?.toString() ?? '0',
          'transInfoLibre': transaction.transInfoLibre?.toString() ?? '',
          'canal': transaction.canal?.toString() ?? '',
        },
        useFormUrlEncoded: false,
      );

      if (response.statusCode <= 206 && response.contentLength! > 0) {
        return Transaction.fromJson(jsonDecode(response.body));
      } else {
        return response.bodyBytes;
      }
    } catch (e) {
      return null;
    }
  }

  Future<dynamic> payerFacture(Transaction transaction) async {
    try {
      final response = await _httpClientWrapper.postUrl(
        'http://${backendServer}${BackendServerConstants.developmentPort}/transfererFond/process',
        headers: {'Content-Type': 'application/json; charset=UTF-8'},
        body: <String, dynamic>{
          'facturierCode': transaction.facturierCode?.toString(),
          'transAgregateurId': transaction.transAgregateurId?.toString(),
          'critereCode': transaction.critereCode?.toString(),
          'transFacturierCritereValue': transaction.transFacturierCritereValue
              ?.toString(),
          'transTypeOpRef': transaction.transTypeOpRef?.toString(),
          'telDonneur': transaction.telDonneur?.toString(),
          'telBeneficiaire': transaction.telBeneficiaire?.toString(),
          'institutionBenificiaire':
              transaction.institutionBenificiaire?.toString() ?? '',
          'institutionEmetteur':
              transaction.institutionEmetteur?.toString() ?? '',
          'codeOperation': transaction.codeOperation?.toString() ?? '',
          'montant': transaction.montant?.toString() ?? '0',
          'tva': transaction.tva?.toString() ?? '0',
          'commHT': transaction.commHT?.toString() ?? '0',
          'transInfoLibre': transaction.transInfoLibre?.toString() ?? '',
          'canal': transaction.canal?.toString() ?? '',
        },
        useFormUrlEncoded: false,
      );

      if (response.statusCode <= 206 && response.contentLength! > 0) {
        return Transaction.fromJson(jsonDecode(response.body));
      } else {
        return response.bodyBytes;
      }
    } catch (e) {
      return null;
    }
  }

  // Helper methods
  void _setInProcess(bool value) {
    _inProcess = value;
    notifyListeners();
  }

  String _mapJsonToError(String jsonStr) {
    try {
      final json = jsonDecode(jsonStr);
      return json['message'] ?? json['error'] ?? jsonStr;
    } catch (e) {
      return jsonStr;
    }
  }

  String _mapJsonByteArrayUTFToError(Uint8List bytes) {
    try {
      final jsonStr = utf8.decode(bytes);
      return _mapJsonToError(jsonStr);
    } catch (e) {
      return "Erreur inconnue";
    }
  }

  @override
  void dispose() {
    facturierController.dispose();
    refFactureController.dispose();
    super.dispose();
  }
}
