import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:flutter_contacts/flutter_contacts.dart' as flutter_contacts;
import 'package:millime/localizationMillime/localization/app_localization.dart';
import 'package:millime/theme/theme_helper.dart';
import 'package:millime/features/transactions/transfert/provider/transfert_provider.dart';
import 'package:millime/features/transactions/transfert/model/service_provider_model.dart';
import 'package:millime/services/implementations/transaction_service_impl.dart';
import 'package:millime/core/provider/auth_provider.dart';
import 'package:millime/widgets/app_bar/custom_app_bar_v2.dart';
import 'package:provider/provider.dart';
import 'package:permission_handler/permission_handler.dart';
import 'package:currency_text_input_formatter/currency_text_input_formatter.dart';

//TODO ADD VALIDATION LOGIC FOR SENDING MONEY
class TransferScreen extends StatefulWidget {
  const TransferScreen({super.key});

  static Widget builder(BuildContext context) {
    // Create the transaction service with auth provider dependencies
    final authProvider = Provider.of<AuthProvider>(context, listen: false);
    final transactionService = TransactionServiceImpl(
      authProvider.authRepository.httpClient,
      authProvider.authRepository,
    );

    return ChangeNotifierProvider<TransferProvider>(
      create: (context) => TransferProvider(transactionService),
      child: TransferScreen(),
    );
  }

  @override
  State<TransferScreen> createState() => _TransferScreenState();
}

class _TransferScreenState extends State<TransferScreen> {
  // Contacts management state
  flutter_contacts.Contact? _contact;
  Uint8List? _avatar;

  CurrencyTextInputFormatter? _formatter;
  CurrencyTextInputFormatter? _soldeFormatter;
  String? emptyamount;
  TextEditingController montantController = TextEditingController();
  TextEditingController soldeController = TextEditingController();
  TextEditingController beneficiaryController = TextEditingController();

  // Form key + autovalidate state (errors only appear after first submit attempt
  // or after the user has typed something — avoids screaming red on first paint).
  final GlobalKey<FormState> _formKey = GlobalKey<FormState>();
  AutovalidateMode _autovalidateMode = AutovalidateMode.disabled;

  @override
  void initState() {
    super.initState();

    _formatter = CurrencyTextInputFormatter.currency(
      locale: 'fr',
      symbol: '',
      decimalDigits: 3, // Default to 3 decimal places
      enableNegative: false,
    );

    _soldeFormatter = CurrencyTextInputFormatter.currency(
      locale: 'fr',
      symbol: '',
      decimalDigits: 3, // Default to 3 decimal places
      enableNegative: false,
    );

    emptyamount = _soldeFormatter!.formatString('0');
    montantController.text = _soldeFormatter!.formatString('0');

    WidgetsBinding.instance.addPostFrameCallback((_) {
      context.read<TransferProvider>().initialize(context);
    });
    _askPermissions(null);

    // Initialize beneficiary controller with provider's mobile value
    beneficiaryController.text = context
        .read<TransferProvider>()
        .transfer
        .mobile;
  }

  @override
  Widget build(BuildContext context) {
    final provider = context.watch<TransferProvider>();
    final serviceProviders = context.read<TransferProvider>().serviceProviders;

    return Scaffold(
      backgroundColor: appTheme.white_A700,
      appBar: CustomAppBarV2(title: "Transfert"),
      body: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Expanded(
            child: SingleChildScrollView(
              child: Padding(
                padding: const EdgeInsets.all(20.0),
                child: Form(
                  key: _formKey,
                  autovalidateMode: _autovalidateMode,
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.stretch,
                    children: [
                      _buildFieldLabel("key_beneficiaire".tr),
                      _buildBeneficiaryField(provider),
                      const SizedBox(height: 20),

                      _buildFieldLabel("key_institut_beneficiaire".tr),
                      _buildDropdownField(serviceProviders, provider),
                      const SizedBox(height: 20),

                      _buildFieldLabel("amount".tr),
                      _buildAmountField(provider),
                      const SizedBox(height: 20),

                      _buildFieldLabel("key_description".tr),
                      _buildCustomTextField(
                        keyboardType: TextInputType.text,
                        hint: "key_description".tr,
                        onChanged: provider.updateDescription,
                        maxLines: 3,
                      ),
                      const SizedBox(height: 20),

                      // Server-side / provider error banner
                      if (provider.errorMessage != null &&
                          provider.errorMessage!.isNotEmpty)
                        _buildErrorBanner(provider),
                    ],
                  ),
                ),
              ),
            ),
          ),
          Padding(
            padding: const EdgeInsets.all(20.0),
            child: ElevatedButton(
              onPressed: () {
                // Switch on autovalidation after first attempt so the user
                // gets continuous feedback as they correct things.
                setState(() {
                  _autovalidateMode = AutovalidateMode.onUserInteraction;
                });
                if (_formKey.currentState?.validate() ?? false) {
                  provider.clearError();
                  provider.validateAndProcessTransfer(context);
                }
              },
              style: ElevatedButton.styleFrom(
                backgroundColor:
                    appTheme.primaryColor, // Couleur teal de l'image
                padding: const EdgeInsets.symmetric(vertical: 16),
                shape: RoundedRectangleBorder(
                  borderRadius: BorderRadius.circular(30),
                ),
              ),
              child: Text(
                "key_valider".tr,
                style: TextStyle(fontSize: 18, color: appTheme.whiteCustom),
              ),
            ),
          ),
        ],
      ),
    );
  }

  @override
  void dispose() {
    montantController.dispose();
    soldeController.dispose();
    beneficiaryController.dispose();
    super.dispose();
  }

  Widget _buildBeneficiaryField(TransferProvider provider) {
    return Row(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Expanded(
          child: TextFormField(
            style: TextStyle(color: appTheme.black_900),
            key: const ValueKey('beneficiary_field'),
            controller: beneficiaryController,
            maxLength: 8,
            inputFormatters: [FilteringTextInputFormatter.digitsOnly],
            onChanged: (value) {
              provider.updateMobile(value);
              if (provider.errorMessage != null) provider.clearError();
              if (value.length == 8) {
                _checkContactByPhoneNumber(value);
              } else {
                setState(() {
                  _contact = null;
                  _avatar = null;
                });
              }
            },
            keyboardType: TextInputType.phone,
            decoration: _inputDecoration(hint: "key_canal_mobile".tr),
            validator: (value) {
              final v = (value ?? '').trim();
              if (v.isEmpty) return 'err_champ_requis'.tr;
              if (v.length != 8) return 'key_invalid_phone_length'.tr;
              if (!RegExp(r'^[24579]').hasMatch(v)) {
                return 'err_phone_prefix_invalid'.tr;
              }
              if (v == provider.transfer.senderPhone) {
                return 'err_self_transfer'.tr;
              }
              return null;
            },
          ),
        ),
        const SizedBox(width: 8),
        // Match the field's natural top alignment (label + 8h baseline)
        Padding(
          padding: const EdgeInsets.only(top: 0),
          child: SizedBox(
            height: 48,
            width: 48,
            child: OutlinedButton(
              onPressed: () => _askPermissions('/nativeContactPicker'),
              style: OutlinedButton.styleFrom(
                padding: EdgeInsets.zero,
                side: BorderSide(color: appTheme.greyCustom),
                shape: RoundedRectangleBorder(
                  borderRadius: BorderRadius.circular(10),
                ),
              ),
              child: Icon(
                Icons.contact_page,
                color: appTheme.primaryColor,
                size: 30,
              ),
            ),
          ),
        ),
      ],
    );
  }

  Widget _buildAmountField(TransferProvider provider) {
    return TextFormField(
      style: TextStyle(color: appTheme.black_900),
      controller: montantController,
      inputFormatters: [_formatter!],
      keyboardType: TextInputType.number,
      onChanged: (value) {
        final rawValue = _formatter!.getUnformattedValue();
        if (rawValue.toString().isNotEmpty) {
          provider.updateAmount(double.tryParse(rawValue.toString()) ?? 0.0);
        } else {
          provider.updateAmount(0.0);
        }
        if (provider.errorMessage != null) provider.clearError();
      },
      decoration: _inputDecoration(
        hint: '0,000',
        suffixText: provider.deviseCodeAlpha,
      ),
      validator: (_) {
        // provider.transfer.amount is stored in millimes (× 1000).
        final amountMillimes = provider.transfer.amount;
        if (amountMillimes <= 0) return 'err_montant_nul'.tr;
        if (amountMillimes > provider.currentBalance * 1000) {
          return 'err_solde_insuffisant'.tr;
        }
        // Local mirror of the provider's 5000 TND limit (5,000,000 millimes).
        if (amountMillimes > 5000000) return 'err_plafond_depasse'.tr;
        return null;
      },
    );
  }

  Widget _buildErrorBanner(TransferProvider provider) {
    return Container(
      margin: const EdgeInsets.only(top: 4, bottom: 4),
      padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 10),
      decoration: BoxDecoration(
        color: appTheme.errorColor.withValues(alpha: 0.1),
        borderRadius: BorderRadius.circular(10),
        border: Border.all(color: appTheme.errorColor.withValues(alpha: 0.4)),
      ),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Icon(Icons.error_outline, color: appTheme.errorColor, size: 18),
          const SizedBox(width: 8),
          Expanded(
            child: Text(
              provider.errorMessage ?? '',
              style: TextStyle(color: appTheme.errorColor, fontSize: 13),
            ),
          ),
          GestureDetector(
            onTap: () => provider.clearError(),
            child: Icon(Icons.close, color: appTheme.errorColor, size: 16),
          ),
        ],
      ),
    );
  }

  /// Shared decoration so all form fields render identically (and both
  /// errored and normal states use the same border radius + spacing).
  InputDecoration _inputDecoration({required String hint, String? suffixText}) {
    return InputDecoration(
      counterText: '',
      hintText: hint,
      hintStyle: TextStyle(color: appTheme.greyCustom),
      suffixText: suffixText,
      contentPadding: const EdgeInsets.symmetric(horizontal: 16, vertical: 12),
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
        borderSide: BorderSide(color: appTheme.primaryColor, width: 1.5),
      ),
      errorBorder: OutlineInputBorder(
        borderRadius: BorderRadius.circular(10),
        borderSide: BorderSide(color: appTheme.errorColor, width: 1),
      ),
      focusedErrorBorder: OutlineInputBorder(
        borderRadius: BorderRadius.circular(10),
        borderSide: BorderSide(color: appTheme.errorColor, width: 1.5),
      ),
      errorMaxLines: 2,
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
    List<TextInputFormatter>? inputFormatters = const [],
  }) {
    return TextField(
      style: TextStyle(color: appTheme.black_900),
      controller: ctrl,
      maxLength: maxLength,
      maxLines: maxLines,
      onChanged: onChanged,
      keyboardType: keyboardType,
      inputFormatters: inputFormatters ?? [_formatter!],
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

  Widget _buildDropdownField(
    List<ServiceProvider> serviceProviders,
    TransferProvider provider,
  ) {
    return DropdownButtonFormField<String>(
      isExpanded: true,
      initialValue: provider.transfer.establishment,
      hint: Text(
        "key_institut_beneficiaire".tr,
        style: TextStyle(color: appTheme.greyCustom),
      ),
      style: TextStyle(color: appTheme.black_900, fontSize: 14),
      decoration: _inputDecoration(hint: "key_institut_beneficiaire".tr),
      items: serviceProviders.map((ServiceProvider serviceProvider) {
        return DropdownMenuItem<String>(
          value: serviceProvider.code,
          child: Text(
            serviceProvider.abreviation,
            style: TextStyle(color: appTheme.black_900),
          ),
        );
      }).toList(),
      onChanged: (v) {
        provider.updateEstablishment(v);
        if (provider.errorMessage != null) provider.clearError();
      },
      // validator: (v) =>
      //     (v == null || v.isEmpty) ? 'err_institut_required'.tr : null,
    );
  }

  Future<void> _askPermissions(String? routeName) async {
    try {
      // Try flutter_contacts first
      bool hasPermission =
          await flutter_contacts.FlutterContacts.requestPermission();

      if (!hasPermission) {
        // Fallback to permission_handler
        PermissionStatus permissionStatus = await Permission.contacts.request();

        if (permissionStatus == PermissionStatus.granted) {
          hasPermission = true;
        } else if (permissionStatus == PermissionStatus.permanentlyDenied) {
          _showPermissionError("err1_contact");
          return;
        }
      }

      if (hasPermission) {
        if (routeName != null) {
          _pickContact();
        }
      } else {
        _showPermissionError("err2_contact");
      }
    } catch (e) {
      // Handle any errors during permission request
      _showPermissionError("err2_contact");
    }
  }

  Future<void> _pickContact() async {
    try {
      // Open the contact picker
      final selectedContact =
          await flutter_contacts.FlutterContacts.openExternalPick();

      if (selectedContact != null) {
        // Get the full contact details with photo
        final fullContact = await flutter_contacts.FlutterContacts.getContact(
          selectedContact.id,
          withProperties: true,
          withPhoto: true,
        );

        if (fullContact != null && fullContact.phones.isNotEmpty) {
          // Get the first phone number and clean it
          String strPhone = fullContact.phones.first.number.replaceAll(
            RegExp(r'[^\d+]'),
            '',
          );

          try {
            // Process the phone number using the existing validation logic
            strPhone = _traiterChaine(strPhone, 8, ["00216", "+216"]);

            // Set the phone number in the text field
            if (!mounted) {
              return;
            }
            final provider = context.read<TransferProvider>();
            provider.updateMobile(strPhone);

            beneficiaryController.text = strPhone;

            // Get avatar if available
            Uint8List? avatar;
            if (fullContact.photo != null && fullContact.photo!.isNotEmpty) {
              avatar = fullContact.photo;
            }

            // Update the UI state
            setState(() {
              _contact = fullContact;
              _avatar = avatar;
            });
          } on Exception catch (e) {
            if (!mounted) {
              return;
            }
            debugPrint("Business exception processing phone: $e");
            final provider = context.read<TransferProvider>();
            provider.updateMobile('');
            beneficiaryController.text = '';
            setState(() {
              _contact = null;
              _avatar = null;
            });
            _showPermissionError("err3_contact");
          }
        } else {
          debugPrint("Selected contact has no phone numbers");
          _showPermissionError("err7_contact");
        }
      } else {
        debugPrint("No contact selected by user");
        // Don't show error message when user cancels contact selection
      }
    } catch (e) {
      debugPrint("Error picking contact: $e");
      // Check if it's a permission-related error
      if (e.toString().toLowerCase().contains('permission') ||
          e.toString().toLowerCase().contains('denied')) {
        _showPermissionError("err2_contact");
      } else {
        _showPermissionError("err1_contact");
      }
    }
  }

  Future<void> _checkContactByPhoneNumber(String phoneNumber) async {
    try {
      debugPrint("Checking contact by phone number: $phoneNumber");

      // Get all contacts with their phone numbers and photos
      final allContacts = await flutter_contacts.FlutterContacts.getContacts(
        withProperties: true,
        withPhoto: true,
      );

      debugPrint("Found ${allContacts.length} total contacts");

      // Filter contacts that have a phone number ending with the given number
      final matchingContacts = allContacts.where((contact) {
        return contact.phones.any((phone) {
          // Clean the phone number (remove spaces, dashes, etc.)
          String cleanPhone = phone.number.replaceAll(RegExp(r'[^0-9]'), '');
          // Check if it ends with our phone number or contains it
          return cleanPhone.endsWith(phoneNumber) ||
              cleanPhone.contains(phoneNumber) ||
              (cleanPhone.length >= 8 &&
                  cleanPhone.substring(cleanPhone.length - 8) == phoneNumber);
        });
      }).toList();

      debugPrint("Found ${matchingContacts.length} matching contacts");

      if (matchingContacts.isNotEmpty) {
        // Take the first matching contact
        final foundContact = matchingContacts.first;
        debugPrint("Using contact: ${foundContact.displayName}");

        // Get the contact with photo if available
        Uint8List? avatar;
        if (foundContact.photo != null && foundContact.photo!.isNotEmpty) {
          avatar = foundContact.photo;
        }

        setState(() {
          _contact = foundContact;
          _avatar = avatar;
        });
      } else {
        debugPrint("No matching contact found");
        setState(() {
          _contact = null;
          _avatar = null;
        });
      }
    } catch (e) {
      debugPrint("Error checking contact by phone number: $e");
      setState(() {
        _contact = null;
        _avatar = null;
      });
      // Don't show error message for automatic contact lookup failures
      // as this is a background operation
    }
  }

  String _traiterChaine(String phone, int minLength, List<String> suffixes) {
    if (phone.length == minLength && _estUneChaineDeNombres(phone)) {
      if (phone.startsWith(RegExp(r'^[0178].*'))) {
        throw Exception("err4_contact");
      }

      return phone;
    } else if (phone.length < minLength) {
      throw Exception("err6_contact");
    } else {
      for (String suffix in suffixes) {
        if (phone.startsWith(suffix)) {
          // return phone.substring(phone.length - minLength);
          if (phone.substring(suffix.length).length < 8) {
            throw Exception("err5_contact");
          }
          if (phone.startsWith(RegExp(r'^[0178].*'))) {
            throw Exception("err4_contact");
          }
          return phone.substring(suffix.length);
        }
      }
      throw Exception("err3_contact");
    }
  }

  bool _estUneChaineDeNombres(String chaine) {
    RegExp regex = RegExp(r'^\d+$');
    return regex.hasMatch(chaine);
  }

  void _showPermissionError(String errorCode) {
    // Simple error display - in production you would use proper localization
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(
        content: Text(_getErrorMessage(errorCode)),
        backgroundColor: Colors.red,
      ),
    );
  }

  String _getErrorMessage(String errorCode) {
    // Simple error message mapping - replace with proper localization
    switch (errorCode) {
      case "err1_contact":
        return "key_er1_contact".tr;
      case "err2_contact":
        return "key_er2_contact".tr;
      case "err3_contact":
        return "key_er3_contact".tr;
      case "err4_contact":
        return "key_er4_contact".tr;
      case "err5_contact":
        return "key_er5_contact".tr;
      case "err6_contact":
        return "key_er6_contact".tr;
      case "err7_contact":
        return "key_er7_contact".tr;
      default:
        return "key_er8_contact".tr;
    }
  }
}
