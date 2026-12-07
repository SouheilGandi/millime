import 'package:flutter/material.dart';
import 'package:http/http.dart' as http;
import 'package:millime/core/utils/functions.dart';
import 'dart:convert';
import 'package:shared_preferences/shared_preferences.dart';

import '../../../core/app_export.dart';
import '../models/personal_informations_model.dart';
import 'package:millime/core/build_info.dart';

// Constants from old version
final Map<String, Map<String, String>> codePieceToLabelMapper = {
  'fr': {'TNCIN': 'CIN', 'TNPASS': 'PS', 'TNRNE': 'RNE', 'CIN': 'CIN'},
  'en': {'TNCIN': 'CIN', 'TNPASS': 'PS', 'TNRNE': 'RNE'},
  'ar': {'TNCIN': 'CIN', 'TNPASS': 'PS', 'TNRNE': 'RNE'},
};

class RegexInfo {
  final RegExp regEx;
  final String errorMessage;

  RegexInfo({required this.regEx, required this.errorMessage});
}

class ValidationResult {
  final bool isValid;
  final String? errorMessage;

  ValidationResult({required this.isValid, this.errorMessage});
}

final Map<String, RegexInfo> regexMap = {
  'TNCIN': RegexInfo(
    regEx: RegExp(r'^[0-9]{8}$'),
    errorMessage: 'Numéro CIN érroné',
  ),
  'TNPASS': RegexInfo(
    regEx: RegExp(r'^[A-Z][0-9]{6}$'),
    errorMessage: 'err_tnpassport_regex',
  ),
  'YYYY_MM_DD': RegexInfo(
    regEx: RegExp(r'^\d{4}-\d{2}-\d{2}$'),
    errorMessage: 'La valeur doit être une date au format YYYY-MM-DD.',
  ),
};

ValidationResult doesValueMatchRegex(String key, String value) {
  final RegexInfo? regexInfo = regexMap[key];
  if (regexInfo == null) {
    throw ArgumentError('La clé $key n\'existe pas dans la map.');
  }

  if (regexInfo.regEx.hasMatch(value)) {
    return ValidationResult(isValid: true);
  } else {
    return ValidationResult(
      isValid: false,
      errorMessage: regexInfo.errorMessage,
    );
  }
}

const int tncinLength = 8;
const int tnpassLength = 7;

class PersonalInformationsProvider extends ChangeNotifier {
  PersonalInformationsModel personalInformationsModel =
      PersonalInformationsModel();

  final GlobalKey<FormState> formKey = GlobalKey<FormState>();

  // Controllers
  late final TextEditingController nomController =
      TextEditingController(); //= TextEditingController(text: 'Ben foulen');
  late final TextEditingController prenomController =
      TextEditingController(); //= TextEditingController(text: 'Foulen');
  late final TextEditingController dateController =
      TextEditingController(); //= TextEditingController(text: '06-10-2005');
  late final TextEditingController adresseController =
      TextEditingController(); //= TextEditingController(text: 'Nabeul');
  late final TextEditingController phoneController =
      TextEditingController(); //= TextEditingController(text: '98989898');
  late final TextEditingController emailController =
      TextEditingController(); //= TextEditingController(text: 'noreply@example.com');
  late final TextEditingController typePieceController =
      TextEditingController();
  late final TextEditingController numeroPieceController =
      TextEditingController();

  AccountType selectedAccountTypeTituSignataire =
      AccountType.titulaireEtSignataire;

  bool isLoading = false;

  // Add state for phone number mismatch error
  String? compteExistantError;

  // Add state for phone number mismatch error
  String? phoneNumberMismatchError;

  // Add state for email mismatch error
  String? emailMismatchError;

  // Person type: true for physical person (PP), false for moral person (PM)
  bool isPhysicalPerson = true; // Default to physical person

  // State for person/account existence handling
  bool personneExiste = false;        // Person exists (no account)
  bool compteExistant = false;        // Account already exists
  bool isFieldsDisabled = false;      // All fields should be hidden (compte existant)

  // Track last validated num piece for reset detection
  String _lastValidatedNumPiece = '';

  // Dynamic document types
  List<Map<String, String>> documentTypes = [];
  bool isLoadingDocumentTypes = false;

  void initialize() async {
    // Read person type from SharedPreferences
    SharedPreferences prefs = await SharedPreferences.getInstance();
    String? accountTypePPPM = prefs.getString('selected_account_typePPPM');
    isPhysicalPerson =
        accountTypePPPM == 'individual'; // individual = physical person

    // Retrieve stored phone number and email from TermsConditionsScreenV2
    String? storedPhoneNumber = prefs.getString('terms_phone_number');
    String? storedEmail = prefs.getString('terms_email');

    // Initialize with default values or stored values
    personalInformationsModel = PersonalInformationsModel(
      nom: nomController.text,
      prenom: prenomController.text,
      dateNaissance: dateController.text,
      adresse: adresseController.text,
      numeroTelephone: storedPhoneNumber ?? phoneController.text,
      email: storedEmail ?? emailController.text,
      typePiece: typePieceController.text,
      numeroPiece: numeroPieceController.text,
      typeCompte: selectedAccountTypeTituSignataire,
      isPhysicalPerson: isPhysicalPerson,
    );

    // Add listener to reset state when num piece changes
    numeroPieceController.addListener(_onNumPieceChanged);

    // Load dynamic document types
    loadDocumentTypes();

    notifyListeners();
  }

  void _onNumPieceChanged() {
    // When user changes num piece, reset all person/account state if different from last validated
    final currentText = numeroPieceController.text;
    
    // Only reset if the text has changed from what we last validated
    // and we have previous state set
    if (currentText != _lastValidatedNumPiece && (personneExiste || compteExistant)) {
      _resetPersonState();
    }
  }

  void _resetPersonState() {
    // Reset all person/account existence state
    personneExiste = false;
    compteExistant = false;
    isFieldsDisabled = false;
    compteExistantError = null;
    
    // Clear all personal info fields except typePiece and numeroPiece
    nomController.clear();
    prenomController.clear();
    dateController.clear();
    adresseController.clear();
    phoneController.clear();
    emailController.clear();
    
    // Reset phone and email mismatch errors
    phoneNumberMismatchError = null;
    emailMismatchError = null;
    
    notifyListeners();
  }

  Future<void> loadDocumentTypes() async {
    isLoadingDocumentTypes = true;
    notifyListeners();

    try {
      final types = await chargerListePiece(
        isPhysicalPerson,
      ); // Use the person type
      documentTypes = types.map((type) {
        final code = type['pieceIdentiteCode'] as String;
        final label =
            codePieceToLabelMapper['fr']?[code] ?? code; // Default to French
        return {'code': code, 'label': label};
      }).toList();
    } catch (e) {
      // Fallback to static types if API fails
      documentTypes = [
        {'code': 'TNCIN', 'label': 'CIN'},
        {'code': 'TNPASS', 'label': 'PS'},
        {'code': 'TNRNE', 'label': 'RNE'},
      ];
    }

    isLoadingDocumentTypes = false;
    notifyListeners();
  }

  Future<List<dynamic>> chargerListePiece(bool physique) async {
    final response = await http.get(
      Uri.parse('http://${backendServer}${BackendServerConstants.developmentPort}/pieceIdentite/'),
    );

    if (response.statusCode <= 206 && response.contentLength! > 0) {
      final listePieces = jsonDecode(response.body) as List<dynamic>;
      List<dynamic> filtrelistePieces;
      if (physique) {
        filtrelistePieces = listePieces
            .where((e) => !e['pieceIdentiteBoolPmTun'])
            .toList();
      } else {
        filtrelistePieces = listePieces
            .where((e) => e['pieceIdentiteBoolPmTun'])
            .toList();
      }
      return filtrelistePieces;
    } else {
      throw Exception('Failed to load document types');
    }
  }

  ValidationResult validateDocumentNumber(String documentType, String value) {
    try {
      return doesValueMatchRegex(documentType, value);
    } catch (e) {
      // If regex not found, check length
      if (documentType == 'TNCIN' && value.length != tncinLength) {
        return ValidationResult(
          isValid: false,
          errorMessage: 'La CIN doit contenir $tncinLength chiffres',
        );
      } else if (documentType == 'TNPASS' && value.length != tnpassLength) {
        return ValidationResult(
          isValid: false,
          errorMessage: 'Le passeport doit contenir $tnpassLength caractères',
        );
      }
      return ValidationResult(isValid: true);
    }
  } 

  Future<bool> validateNumPieceMatch(String codePiece, String numPiece) async {
    // Reset state flags at the beginning
    personneExiste = false;
    compteExistant = false;
    isFieldsDisabled = false;
    compteExistantError = null;

    dynamic response = await fetchbyComptePieceIdentite(codePiece, numPiece);

    if (response != null) {
      SharedPreferences prefs = await SharedPreferences.getInstance();
      final Map<String, dynamic> data = jsonDecode(response);

      await prefs.setBool('personne_mand_exist', true);

      // Track the validated num piece
      _lastValidatedNumPiece = numPiece;

      // Case 1: Person exists but has no account
      if (data['ppNom'] != null && data['ppNoPieceIdentite'] != null) {
        personneExiste = true;
        nomController.text = data['ppNom'] ?? '';
        prenomController.text = data['ppPrenom'] ?? '';
        // Try multiple possible date field names from API
        dateController.text = 
          data['ppDatenaissance'] ?? 
          data['ppDate'] ?? 
          data['ppDateNaissance'] ?? 
          '';
        adresseController.text = data['ppAdresse'] ?? '';
        // Also try to get phone/email if available from the person data
        if (data['ppGSM'] != null) {
          phoneController.text = data['ppGSM'] ?? '';
        }
        if (data['ppEmail'] != null) {
          emailController.text = data['ppEmail'] ?? '';
        }
        // Make fields read-only when person exists (but no account)
        isFieldsDisabled = true;
      }
      // Case 2: Account already exists
      else if (data['personnePTitu'] != null && 
               data['personnePTitu']['ppNoPieceIdentite'] != null) {
        compteExistant = true;
        isFieldsDisabled = true;
        // Set error message to display under the field
        compteExistantError = 'Un compte existe déjà avec ce numéro de pièce d\'identite';
      }
    }
    notifyListeners();
    return true;
  }

  void updateNom(String value) async {
    personalInformationsModel.nom = value;
    SharedPreferences prefs = await SharedPreferences.getInstance();
    await prefs.setString('personal_nom', value);
    notifyListeners();
  }

  void updatePrenom(String value) async {
    personalInformationsModel.prenom = value;
    SharedPreferences prefs = await SharedPreferences.getInstance();
    await prefs.setString('personal_prenom', value);
    notifyListeners();
  }

  void updateDateNaissance(String value) async {
    personalInformationsModel.dateNaissance = value;
    SharedPreferences prefs = await SharedPreferences.getInstance();
    await prefs.setString('personal_date_naissance', value);
    notifyListeners();
  }

  void updateAdresse(String value) async {
    personalInformationsModel.adresse = value;
    SharedPreferences prefs = await SharedPreferences.getInstance();
    await prefs.setString('personal_adresse', value);
    notifyListeners();
  }

  void updateNumeroTelephone(String value, {bool validateForm = true}) async {
    personalInformationsModel.numeroTelephone = value;
    SharedPreferences prefs = await SharedPreferences.getInstance();
    await prefs.setString('personal_numero_telephone', value);

    // Verify against stored phone number from TermsConditionsScreenV2
    String? storedPhoneNumber = prefs.getString('terms_phone_number');
    bool tituOnly =
        selectedAccountTypeTituSignataire.toString() == 'AccountType.titulaire';
    if (storedPhoneNumber != null && value != storedPhoneNumber && !tituOnly) {
      // Phone number doesn't match - set error for display
      phoneNumberMismatchError = 'utiliser le tél de gestion';
    } else {
      // Clear error if phone matches or no stored phone
      phoneNumberMismatchError = null;
    }

    notifyListeners();

    // Trigger form validation to show error immediately
    if (validateForm && formKey.currentState != null) {
      formKey.currentState!.validate();
    }
  }

  // New method to validate email against stored value
  Future<bool> validateEmailMatch(String email) async {
    SharedPreferences prefs = await SharedPreferences.getInstance();
    String? storedEmail = prefs.getString('terms_email');

    if (storedEmail != null && email != storedEmail) {
      emailMismatchError = 'utiliser le mail de gestion'; //err_email_different
      notifyListeners();
      return false; // Emails don't match
    }

    emailMismatchError = null;
    notifyListeners();
    return true; // Emails match or no stored email
  }

  void updateEmail(String value, {bool validateForm = true}) async {
    personalInformationsModel.email = value;
    SharedPreferences prefs = await SharedPreferences.getInstance();
    await prefs.setString('personal_email', value);

    // Verify against stored email from TermsConditionsScreenV2
    String? storedEmail = prefs.getString('terms_email');
    bool tituOnly =
        selectedAccountTypeTituSignataire.toString() == 'AccountType.titulaire';
    if (storedEmail != null && value != storedEmail && !tituOnly) {
      // Email doesn't match - set error for display
      emailMismatchError = 'utiliser le mail de gestion';
    } else {
      // Clear error if email matches or no stored email
      emailMismatchError = null;
    }

    notifyListeners();

    // Trigger form validation to show error immediately
    if (validateForm && formKey.currentState != null) {
      formKey.currentState!.validate();
    }
  }

  void updateTypePiece(String value) async {
    personalInformationsModel.typePiece = value;
    // Save to SharedPreferences for global access
    SharedPreferences prefs = await SharedPreferences.getInstance();
    await prefs.setString('selected_piece_type', value);
    notifyListeners();
  }

  void updateNumeroPiece(String value) async {
    personalInformationsModel.numeroPiece = value;
    // Save to SharedPreferences for global access
    SharedPreferences prefs = await SharedPreferences.getInstance();
    await prefs.setString('entered_id_number', value);
    notifyListeners();
  }

  void selectAccountType(AccountType type) async {
    selectedAccountTypeTituSignataire = type;
    personalInformationsModel.typeCompte = type;
    
    // Validate phone/email when account type changes
    bool tituOnly = type.toString() == 'AccountType.titulaire';
    SharedPreferences prefs = await SharedPreferences.getInstance();
    
    if (tituOnly) {
      // Disable validation for titulaire only - clear errors
      phoneNumberMismatchError = null;
      emailMismatchError = null;
    } else {
      // Enable validation - check current values against stored for titulaireEtSignataire
      String? storedPhone = prefs.getString('terms_phone_number');
      String? storedEmail = prefs.getString('terms_email');
      
      if (storedPhone != null && phoneController.text.isNotEmpty && phoneController.text != storedPhone) {
        phoneNumberMismatchError = 'utiliser le tél de gestion';
      } else {
        phoneNumberMismatchError = null;
      }
      
      if (storedEmail != null && emailController.text.isNotEmpty && emailController.text != storedEmail) {
        emailMismatchError = 'utiliser le mail de gestion';
      } else {
        emailMismatchError = null;
      }
    }
    
    notifyListeners();
  }

  void setPersonType(bool isPhysical) {
    isPhysicalPerson = isPhysical;
    personalInformationsModel.isPhysicalPerson = isPhysical;
    // Reload document types if needed
    loadDocumentTypes();
  }

  Future<void> selectDate(BuildContext context) async {
    final DateTime? picked = await showDatePicker(
      context: context,
      initialDate: DateTime(2005, 10, 6),
      firstDate: DateTime(1900),
      lastDate: DateTime.now(),
      locale: const Locale('fr', 'FR'),
      builder: (context, child) {
        return Theme(
          data: Theme.of(context).copyWith(
            colorScheme: ColorScheme.light(primary: appTheme.cyan_900),
          ),
          child: child!,
        );
      },
    );
    if (picked != null) {
      final formattedDate =
          '${picked.day.toString().padLeft(2, '0')}-${picked.month.toString().padLeft(2, '0')}-${picked.year}';
      dateController.text = formattedDate;
      updateDateNaissance(formattedDate);
      // Validate immediately after date selection
      WidgetsBinding.instance.addPostFrameCallback((_) {
        formKey.currentState?.validate();
      });
    }
  }


  void onSubmit(BuildContext context) async {
    SharedPreferences prefs = await SharedPreferences.getInstance();
    bool tituOnly =
        selectedAccountTypeTituSignataire.toString() == 'AccountType.titulaire';
    String? storedPhoneNumber = prefs.getString('terms_phone_number');
    String? storedEmail = prefs.getString('terms_email');
    phoneNumberMismatchError = null;
    emailMismatchError=null;
    if (storedPhoneNumber != null &&phoneController.text != storedPhoneNumber && !tituOnly) {
      phoneNumberMismatchError ='utiliser le tél de gestion'; // err_numero_different
      notifyListeners();
      isLoading = false;
      return;
    }
    if (storedEmail != null && emailController.text != storedEmail && !tituOnly) {
      emailMismatchError ='utiliser le mail de gestion'; 
      notifyListeners();
      isLoading = false;

      return;
    }



    if (formKey.currentState!.validate()) {
      isLoading = true;
      notifyListeners();
      // Save all form data to SharedPreferences
      await prefs.setString('personal_nom', nomController.text);
      await prefs.setString('personal_prenom', prenomController.text);
      await prefs.setString('personal_date_naissance', dateController.text);
      await prefs.setString('personal_adresse', adresseController.text);
      await prefs.setString('personal_numero_telephone', phoneController.text);
      await prefs.setString('personal_email', emailController.text);
      await prefs.setString('personal_type_piece', typePieceController.text);
      await prefs.setString(
        'personal_numero_piece',
        numeroPieceController.text,
      );
      // Also save entered_id_number for identity verification screen
      await prefs.setString(
        'entered_id_number',
        numeroPieceController.text,
      );
      await prefs.setString(
        'personal_selected_account_type',
        selectedAccountTypeTituSignataire.toString(),
      );
      await prefs.setBool('personal_is_physical_person', isPhysicalPerson);

      // Simulate form processing
      Future.delayed(Duration(milliseconds: 500), () {
        isLoading = false;
        notifyListeners();

        // Navigate to next screen
        NavigatorService.pushNamed(AppRoutes.identityVerificationScreen);
      });
    }
  }

  @override
  void dispose() {
    nomController.dispose();
    prenomController.dispose();
    dateController.dispose();
    adresseController.dispose();
    phoneController.dispose();
    emailController.dispose();
    typePieceController.dispose();
    numeroPieceController.dispose();
    super.dispose();
  }
}
