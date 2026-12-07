import 'dart:convert';
import 'dart:math';
import 'dart:typed_data';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:intl/intl.dart' as intl;
import 'package:currency_text_input_formatter/currency_text_input_formatter.dart';
import 'package:millime/core/build_info.dart';
import 'package:millime/core/provider/auth_provider.dart';
import 'package:millime/core/utils/http_client_wrapper.dart';
import 'package:millime/core/utils/navigator_service.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';
import 'package:millime/models/transaction.dart';
import 'package:millime/models/transaction_resume.dart';
import 'package:millime/models/virem.dart';
import 'package:millime/models/viremPerm.dart';
import 'package:millime/routes/app_routes.dart';
import 'package:millime/features/transactions/paiement/constants.dart';
import 'package:millime/features/transactions/common/confirmation/confirmation_dialog.dart';
import 'package:millime/features/transactions/common/recu/recu_model.dart';
import 'package:provider/provider.dart';

//todo exception
/// Provider for Virement (Money Transfer) screen
class VirementProvider extends ChangeNotifier {
  AuthProvider _authProvider = AuthProvider();
  late HttpClientWrapper _httpClientWrapper;

  // Form Controllers
  final TextEditingController ribController = TextEditingController();
  final TextEditingController nomPrenomController = TextEditingController();
  final TextEditingController montantController = TextEditingController();
  final TextEditingController motifController = TextEditingController();
  final TextEditingController dateEcheanceController = TextEditingController();
  final TextEditingController dateDebutController = TextEditingController();
  final TextEditingController nombreVirementsController =
      TextEditingController();

  // Currency formatter
  CurrencyTextInputFormatter? _currencyFormatter;

  // State variables
  String _typeVirement = 'ordinaire'; // ordinaire, echeance, permanent
  String _selectedPeriodicity = 'Jour'; // Jour, Mois
  bool _inProcess = false;
  bool _transactionCanceled = false;
  bool _passwordVerified = false;

  // Transaction related
  double _montantTransaction = 0.0;
  double _compteSolde = 0.0;
  List<entryTitleValue> _transactionStatus = [];

  // Selected dates
  DateTime? _selectedDateEcheance;
  DateTime? _selectedDateDebut;

  // Institutions and agences
  List<dynamic> _agences = [];
  Map<String, dynamic> _institutionsMap = {};
  Map<String, dynamic> _agencesMap = {};

  // Getters
  String get typeVirement => _typeVirement;
  String get selectedPeriodicity => _selectedPeriodicity;
  bool get inProcess => _inProcess;
  bool get transactionCanceled => _transactionCanceled;
  bool get passwordVerified => _passwordVerified;
  double get montantTransaction => _montantTransaction;
  double get compteSolde => _compteSolde;
  List<entryTitleValue> get transactionStatus => _transactionStatus;
  List<dynamic> get agences => _agences;
  Map<String, dynamic> get institutionsMap => _institutionsMap;
  Map<String, dynamic> get agencesMap => _agencesMap;
  DateTime? get selectedDateEcheance => _selectedDateEcheance;
  DateTime? get selectedDateDebut => _selectedDateDebut;

  /// Get devise decimal places from AuthProvider (language-aware)
  int get deviseNbrDec {
    return _authProvider.deviseNbrDec;
  }

  /// Get devise code alpha from AuthProvider (language-aware)
  String get deviseCodeAlpha {
    return _authProvider.deviseCodeAlpha;
  }

  /// Get user telephone
  String get userTel {
    return _authProvider.currentPhoneNumber ?? '';
  }

  /// Initialize the provider
  void initialize(BuildContext context) {
    _authProvider = context.read<AuthProvider>();
    _httpClientWrapper = _authProvider.httpClientWrapper;

    // Initialize currency formatter
    _currencyFormatter = CurrencyTextInputFormatter(
      intl.NumberFormat.currency(
        locale: 'fr_TN',
        symbol: '',
        decimalDigits: deviseNbrDec,
      ),
      enableNegative: false,
    );

    // Update compteSolde
    _compteSolde = (_authProvider.userAccount?['compteSolde'] ?? 0.0)
        .toDouble();

    // Load agences
    _loadAgences();

    notifyListeners();
  }

  /// Load agences from API
  Future<void> _loadAgences() async {
    try {
      final response = await _httpClientWrapper.getUrl(
        'http://${backendServer}${BackendServerConstants.developmentPort}/agence/',
      );

      if (response.statusCode <= 206 && response.contentLength! > 0) {
        _agences = jsonDecode(response.body);

        // Build institutions and agences maps
        _institutionsMap = Map.fromIterable(
          _agences,
          key: (a) => a['insFin']['insFinCodeNum'],
          value: (a) => a['insFin'],
        );

        _agencesMap = Map.fromIterable(
          _agences,
          key: (a) => a['agenceRegulateurCode'],
          value: (a) => a,
        );

        notifyListeners();
      }
    } catch (e) {
      print('Error loading agences: $e');
    }
  }

  /// Set the type of virement
  void setTypeVirement(String type) {
    _typeVirement = type;
    notifyListeners();
  }

  /// Get currency formatter
  CurrencyTextInputFormatter? get currencyFormatter => _currencyFormatter;

  /// Update amount from text field
  void updateAmount(double amount) {
    _montantTransaction = amount;
    notifyListeners();
  }

  /// Set the periodicity
  void setPeriodicity(String value) {
    _selectedPeriodicity = value;
    notifyListeners();
  }

  /// Set the date echeance
  void setDateEcheance(DateTime date) {
    _selectedDateEcheance = date;
    notifyListeners();
  }

  /// Set the date debut
  void setDateDebut(DateTime date) {
    _selectedDateDebut = date;
    notifyListeners();
  }

  /// Validate RIB format and check institution
  String? validateRib(String? value) {
    if (value == null || value.isEmpty) {
      return 'Entrer un RIB valide';
    }

    final rib = value.replaceAll('-', '');
    final myRib = _authProvider.userAccount?['compteRib'] ?? '';

    if (rib.length < 20) {
      return 'Entrer un RIB valide';
    }

    if (rib == myRib) {
      return 'Entrer un RIB différent';
    }

    if (!isValidTunisianRIB(rib)) {
      return 'RIB non valide';
    }

    return null;
  }

  bool isValidTunisianRIB(String rib) {
    // Remove any dashes or spaces from the input
    String cleanedRIB = rib.replaceAll(RegExp(r'[-\s]'), '');

    // Check length, which should be 20 digits (excluding dashes)
    if (cleanedRIB.length != 20 || !RegExp(r'^\d+$').hasMatch(cleanedRIB)) {
      return false; // Invalid format
    }
    if (cleanedRIB == '0' * 20) {
      return false; // Invalid RIB: all zeros
    }

    String ribWithoutKey = cleanedRIB.substring(0, 18);
    String Key = cleanedRIB.substring(18);

    // Convert RIB to BigInt for modulo calculation
    try {
      BigInt ribNumber = BigInt.parse(ribWithoutKey + '00');
      BigInt keyNumber = BigInt.parse(Key);
      BigInt calculatedKey = BigInt.from(97) - ribNumber % BigInt.from(97);

      // Tunisian RIB is valid if divisible by 97
      return calculatedKey == keyNumber;
    } catch (e) {
      return false; // Parsing error, likely due to an invalid input format
    }
  }

  /// Validate Tunisian RIB
  bool isValidTunisianRIBold(String rib) {
    // Remove dashes
    final cleanRib = rib.replaceAll('-', '');

    if (cleanRib.length != 20) return false;

    // Check if all characters are digits
    if (!RegExp(r'^\d{20}$').hasMatch(cleanRib)) return false;

    // Extract components
    final codeBanque = cleanRib.substring(0, 2);
    final codeGuichet = cleanRib.substring(2, 5);
    final numeroCompte = cleanRib.substring(5, 18);
    final cleRib = cleanRib.substring(18, 20);

    // Validate code banque (01-99)
    final banque = int.tryParse(codeBanque);
    if (banque == null || banque < 1 || banque > 99) return false;

    // Validate code guichet (00001-99999)
    final guichet = int.tryParse(codeGuichet);
    if (guichet == null || guichet < 1) return false;

    // Validate clé RIB (00-97)
    final cle = int.tryParse(cleRib);
    if (cle == null || cle > 97) return false;

    // Calculate and verify RIB key
    final calculatedCle = calculateRibKey(cleanRib.substring(0, 18));
    return calculatedCle == cle;
  }

  /// Calculate RIB key
  int calculateRibKey(String rib17) {
    final Map<String, int> alphabetValues = {};
    for (int i = 0; i < 26; i++) {
      alphabetValues[String.fromCharCode(65 + i)] = i + 10;
    }

    BigInt sum = BigInt.from(0);

    for (int i = 0; i < rib17.length; i++) {
      final char = rib17[i];
      final value = int.tryParse(char) ?? alphabetValues[char]!;

      // Weights: 1, 2, 1, 2, 1, 2, 1, 2, 1, 2, 1, 2, 1, 2, 1, 2, 1
      final weight = (i % 2 == 0) ? 1 : 2;

      sum += BigInt.from(value * weight);
    }

    final remainder = sum % BigInt.from(97);
    return (98 - remainder.toInt()) % 97;
  }

  /// Validate amount
  String? validateMontant(String? value) {
    if (value == null || value.isEmpty) {
      return 'err_champ_requis'.tr;
    }

    // Parse amount from text - remove all separators and convert to double
    // Handle both regular space and non-breaking space (NBSP) used by CurrencyTextInputFormatter
    final cleanedValue = value
        .replaceAll(RegExp(r'[\s ]'), '')
        .replaceAll(',', '.');
    final montant = double.tryParse(cleanedValue) ?? 0.0;
    final montantMillimes = montant * pow(10, deviseNbrDec);

    if (montant <= 0) {
      return 'err_montant_nul'.tr;
    }

    if (montantMillimes > _compteSolde) {
      return 'err_solde_insuffisant'.tr;
    }

    return null;
  }

  /// Process the virement
  Future<void> processVirement(BuildContext context) async {
    // Parse amount from controller text - remove all formatting and convert to double
    // Handle both regular space and non-breaking space (NBSP) used by CurrencyTextInputFormatter
    final montantText = montantController.text;
    final cleanedValue = montantText
        .replaceAll(RegExp(r'[\s ]'), '')
        .replaceAll(',', '.');
    final montant = double.tryParse(cleanedValue) ?? 0.0;
    final montantMillimes = montant * pow(10, deviseNbrDec);

    // Create transaction object
    final transaction = Transaction(
      codeOperation: "VIREM",
      telDonneur: userTel,
      montant: montantMillimes,
      tva: 0,
      commHT: 0,
      institutionBenificiaire: null,
      institutionEmetteur: codeInsFin,
      canal: CODE_CANAL_MOBIL,
      transInfoLibre: motifController.text,
    );

    // Evaluate transaction
    final res = await _authProvider.evaluerTransfererFond(transaction);

    if (res is String) {
      return; // Error will be handled by the screen
    } else if (res is Uint8List) {
      return; // Error will be handled by the screen
    }

    res.tva = res.tva.abs();
    final deviseMillimeCnt = pow(10, deviseNbrDec);
    final montantTTC = transaction.montant! + res.commHT + res.tva;

    if (_compteSolde >= montantTTC) {
      await _showPasswordDialog(context, res, transaction, deviseMillimeCnt);
    } else {
      // Error will be handled by the screen
    }
  }

  Future<void> _showPasswordDialog(
    BuildContext context,
    dynamic res,
    Transaction transaction,
    num deviseMillimeCnt,
  ) async {
    final commHT = res.commHT;
    final tva = res.tva;
    final onus = res.institutionBenificiaire == res.institutionEmetteur;

    final montant = transaction.montant! / deviseMillimeCnt;
    final commHTDisplay = (commHT ?? 0) / deviseMillimeCnt;
    final tvaDisplay = (tva ?? 0) / deviseMillimeCnt;

    await showDialog(
      context: context,
      barrierDismissible: false,
      builder: (context) => ConfirmationDialog(
        title: 'key_virement_title'.tr,
        labelConfirmButton: 'key_confirmer'.tr,
        authMethod: _authProvider.authMethod ?? 'password',
        details: {
          'key_solde avant'.tr:
              '${(_compteSolde / deviseMillimeCnt).toStringAsFixed(deviseNbrDec)} $deviseCodeAlpha',
          ' ': ' ',
          'key_operations'.tr: 'key_virement_title'.tr,
          'key_montant'.tr:
              '${montant.toStringAsFixed(deviseNbrDec)} $deviseCodeAlpha',
          'key_res_hist_commHT'.tr:
              '${commHTDisplay.toStringAsFixed(deviseNbrDec)} $deviseCodeAlpha',
          'key_tva'.tr:
              '${tvaDisplay.toStringAsFixed(deviseNbrDec)} $deviseCodeAlpha',
          'key_beneficiaire'.tr: nomPrenomController.text,
        },
        description: motifController.text,
        isOnus: onus,
        onCancel: () => Navigator.pop(context),
        onConfirm: (pinPass, setError) async {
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

          Navigator.pop(context);
          await _executeVirement(context, transaction);
        },
      ),
    );
  }

  String? currentDateFormat;
  Future<void> _executeVirement(
    BuildContext context,
    Transaction transaction,
  ) async {
    try {
      final deviseMillimeCnt = pow(10, deviseNbrDec);
      DateTime? dateEcheance;
      DateTime? dateDebut;
      DateTime? dateFin;
      currentDateFormat =
          'key_current_date_format'.tr; //'key_current_format'.tr;

      final rib = ribController.text.replaceAll('-', '');

      if (_typeVirement == 'echeance') {
        // Use the selected date from state instead of parsing from text
        //  dateEcheance = intl.DateFormat(currentDateFormat, AppLocalization.of().locale.languageCode)
        // .parse(_selectedDateEcheance.toString());

        dateEcheance = _selectedDateEcheance;
      }

      if (_typeVirement == 'permanent') {
        // Use the selected date from state instead of parsing from text
        dateDebut = _selectedDateDebut;

        // Calculate end date based on periodicity
        final nombreVirements =
            int.tryParse(nombreVirementsController.text) ?? 1;
        dateFin = _calculateEndDate(
          dateDebut!,
          _selectedPeriodicity,
          nombreVirements,
        );
      }

      dynamic res;
      print(dateEcheance);
      print('DEBUG: CIN for avatar: $dateEcheance');

      if (_typeVirement == 'ordinaire' || _typeVirement == 'echeance') {
        final virem = Virem(
          viremBenRib: rib,
          viremLibelle: motifController.text,
          viremMont: transaction.montant,
          deviseCodeNum: deviseCodeAlpha,
          viremBenNom: nomPrenomController.text,
          viremDoNom:
              _authProvider.userAccount?['personnePMand']?['ppNom'] ?? '',
          viremEcheance: dateEcheance,
        );

        res = await _authProvider.createVirem(
          virem,
          _authProvider.userAccount?['compteRib'] ?? '',
        );
      } else if (_typeVirement == 'permanent') {
        final viremPerm = ViremPerm(
          viremPermBenRib: rib,
          viremPermBenNom: nomPrenomController.text,
          viremPermBenPrenom: nomPrenomController.text,
          viremPermMont: transaction.montant,
          viremPermDoNom:
              _authProvider.userAccount?['personnePMand']?['ppNom'] ?? '',
          viremPermDoPrenom:
              _authProvider.userAccount?['personnePMand']?['ppPrenom'] ?? '',
          deviseCodeNum: deviseCodeAlpha,
          viremPermDateDeb: dateDebut,
          viremPermDateFin: dateFin,
          viremPermPeriodicite: _selectedPeriodicity == 'Jour' ? 'JJ' : 'MM',
        );

        res = await _authProvider.createViremPerm(
          viremPerm,
          _authProvider.userAccount?['compteRib'] ?? '',
        );
      }

      if (res == null) {
        // Success - navigate to home
        NavigatorService.pushNamed(AppRoutes.accountDashboardScreen);
        return;
      }

      if (res is Transaction) {
        // Update account balance
        await _authProvider.getCompteByTelGestionPlus(userTel);

        // Build transaction status
        _transactionStatus = _buildTransactionStatus(res);

        // Navigate to receipt
        final receiptModel = ReceiptModel(
          title: res.codeOperation ?? "VIREM",
          timestamp: DateTime.now(),
          authorizationCode: res.paymentReference ?? "",
          beneficiary: nomPrenomController.text,
          invoiceReference: rib,
          amount: (res.montant ?? 0) / deviseMillimeCnt,
          commission: (res.commHT ?? 0) / deviseMillimeCnt,
          tva: (res.tva ?? 0) / deviseMillimeCnt,
          total:
              ((res.montant ?? 0) + (res.commHT ?? 0) + (res.tva ?? 0)) /
              deviseMillimeCnt,
          newBalance: (res.soldeApres ?? 0) / deviseMillimeCnt,
          initialBalance: (res.soldeAvant ?? 0) > 0
              ? (res.soldeAvant ?? 0) / deviseMillimeCnt
              : ((res.soldeApres ?? 0) +
                        (res.montant ?? 0) +
                        (res.commHT ?? 0) +
                        (res.tva ?? 0)) /
                    deviseMillimeCnt,
          description: res.transInfoLibre ?? '',
        );

        NavigatorService.pushNamed(
          AppRoutes.receiptScreen,
          arguments: receiptModel,
        );
      } else if (res is Virem) {
        NavigatorService.pushNamed(AppRoutes.accountDashboardScreen);
      } else if (res is String) {
        // Error will be handled by the screen
      } else if (res is Uint8List) {
        // Error will be handled by the screen
      }
    } catch (e) {
      print('Error executing virement: $e');
    }
  }

  DateTime _calculateEndDate(
    DateTime startDate,
    String periodicity,
    int nombreVirements,
  ) {
    if (nombreVirements <= 0) return startDate;

    switch (periodicity.toLowerCase()) {
      case 'jour':
        return startDate.add(Duration(days: nombreVirements - 1));
      case 'mois':
        return DateTime(
          startDate.year,
          startDate.month + nombreVirements - 1,
          startDate.day,
        );
      default:
        return startDate;
    }
  }

  List<entryTitleValue> _buildTransactionStatus(Transaction res) {
    final status = <entryTitleValue>[];
    final currentLG = AppLocalization.of().locale.languageCode;
    final dateFormat = 'key_current_date_format'.tr;
    final timeFormat = 'H:mm';

    final formatter = intl.DateFormat(dateFormat, currentLG);
    final timeformatter = intl.DateFormat(timeFormat);

    final deviseMillimeCnt = pow(10, deviseNbrDec);
    final onus = res.institutionBenificiaire == res.institutionEmetteur;

    status.add(
      entryTitleValue(
        title: formatter.format(DateTime.now()),
        value: "",
        secondValue: timeformatter.format(DateTime.now()),
      ),
    );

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
        value: ribController.text + ' ' + nomPrenomController.text,
      ),
    );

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

  /// Clear form
  void clearForm() {
    ribController.text = '';
    nomPrenomController.text = '';
    montantController.text = '';
    motifController.text = '';
    dateEcheanceController.text = '';
    dateDebutController.text = '';
    nombreVirementsController.text = '';
    _typeVirement = 'ordinaire';
    _selectedPeriodicity = 'Jour';
    notifyListeners();
  }

  @override
  void dispose() {
    ribController.dispose();
    nomPrenomController.dispose();
    montantController.dispose();
    motifController.dispose();
    dateEcheanceController.dispose();
    dateDebutController.dispose();
    nombreVirementsController.dispose();
    super.dispose();
  }
}
