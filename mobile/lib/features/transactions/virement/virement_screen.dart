import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:intl/intl.dart' as intl;
import 'package:mask_text_input_formatter/mask_text_input_formatter.dart';
import 'package:millime/core/app_export.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';
import 'package:millime/features/transactions/virement/provider/virement_provider.dart';
import 'package:millime/widgets/app_bar/custom_app_bar_v2.dart';

/// Brand color constant for date picker theme
final Color _kBrandPrimaryColor = appTheme.cyan_900;

/// Height spacing unit - use multiples of this for consistent spacing
const double _spacingUnit = 0.0005;

/// Custom TextInputFormatter for Tunisian RIB format: ##-###-#############-##
class RibInputFormatter extends TextInputFormatter {
  final String mask;
  final RegExp filter;

  RibInputFormatter({required this.mask, required this.filter});

  @override
  TextEditingValue formatEditUpdate(
    TextEditingValue oldValue,
    TextEditingValue newValue,
  ) {
    final oldText = oldValue.text;
    final newText = newValue.text;

    if (newText.length < oldText.length) {
      // Allow deletion
      return newValue;
    }

    // Filter only digits
    final digitsOnly = newText.replaceAll(RegExp(r'[^0-9]'), '');

    // Build masked text
    String maskedText = '';
    int digitIndex = 0;

    for (int i = 0; i < mask.length && digitIndex < digitsOnly.length; i++) {
      if (mask[i] == '#') {
        maskedText += digitsOnly[digitIndex];
        digitIndex++;
      } else {
        maskedText += mask[i];
      }
    }

    return TextEditingValue(
      text: maskedText,
      selection: TextSelection.collapsed(offset: maskedText.length),
    );
  }

  /// Get unmasked text (only digits)
  String getUnmaskedText(String text) {
    return text.replaceAll(RegExp(r'[^0-9]'), '');
  }
}

/// UpperCaseTextFormatter to convert text to uppercase
class UpperCaseTextFormatter extends TextInputFormatter {
  const UpperCaseTextFormatter();

  @override
  TextEditingValue formatEditUpdate(
    TextEditingValue oldValue,
    TextEditingValue newValue,
  ) {
    return TextEditingValue(
      text: newValue.text.toUpperCase(),
      selection: newValue.selection,
    );
  }
}

/// Date input formatter - allows only digits and dashes in DD-MM-YYYY format
class DateInputFormatter extends TextInputFormatter {
  @override
  TextEditingValue formatEditUpdate(
    TextEditingValue oldValue,
    TextEditingValue newValue,
  ) {
    final oldText = oldValue.text;
    final newText = newValue.text;

    // Allow deletion
    if (newText.length < oldText.length) {
      return newValue;
    }

    // Filter only digits
    final digitsOnly = newText.replaceAll(RegExp(r'[^0-9]'), '');

    // Build DD-MM-YYYY format
    String formattedText = '';

    for (int i = 0; i < digitsOnly.length && i < 8; i++) {
      if (i == 2 || i == 4) {
        formattedText += '-';
      }
      formattedText += digitsOnly[i];
    }

    return TextEditingValue(
      text: formattedText,
      selection: TextSelection.collapsed(offset: formattedText.length),
    );
  }
}

/// DateMask class to encapsulate date field configuration (similar to old app)
class DateMask {
  final String label;
  final String hint;
  final TextInputType textInputType;
  final String? Function(String?)? validator;
  final MaskTextInputFormatter formatter;
  final TextEditingController textController;

  DateMask({
    required this.label,
    required this.hint,
    required this.textInputType,
    required this.validator,
    required this.formatter,
    required this.textController,
  });
}

class VirementScreen extends StatefulWidget {
  const VirementScreen({super.key});

  static Widget builder(BuildContext context) {
    return ChangeNotifierProvider<VirementProvider>(
      create: (context) => VirementProvider(),
      child: const VirementScreen(),
    );
  }

  @override
  State<VirementScreen> createState() => _VirementScreenState();
}

class _VirementScreenState extends State<VirementScreen> {
  final _formKey = GlobalKey<FormState>();
  DateTime? _selectedDateEcheance;
  DateTime? _selectedDateDebut;

  // Locale-aware date formatting (similar to old app)
  String? _currentDateFormat;
  String _currentLg = 'fr';

  /// Date mask formatter for date fields (similar to old app)
  final dateMaskFormatter = MaskTextInputFormatter(
    mask: '##-##-####',
    filter: {"#": RegExp(r'[0-9]')},
  );

  /// Get locale-aware date formatter
  intl.DateFormat _getDateFormatter() {
    return intl.DateFormat(_currentDateFormat ?? 'dd-MM-yyyy', _currentLg);
  }

  /// Calculate end date for permanent transfers (similar to old app)
  DateTime calculateEndDate({
    required DateTime startDate,
    required String periodicity,
    required int numEvents,
  }) {
    if (numEvents <= 0) {
      throw ArgumentError("numEvents must be positive");
    }

    DateTime endDate = startDate;

    switch (periodicity.toLowerCase()) {
      case 'jour':
        endDate = startDate.add(Duration(days: numEvents - 1));
        break;
      case 'semaine':
        endDate = startDate.add(Duration(days: (numEvents - 1) * 7));
        break;
      case 'mois':
        endDate = DateTime(
          startDate.year,
          startDate.month + numEvents - 1,
          startDate.day,
        );
        break;
      default:
        throw ArgumentError(
          "Unsupported periodicity. Use 'jour', 'semaine', or 'mois'.",
        );
    }

    return endDate;
  }

  /// Computed property for last transfer date display (similar to old app)
  String get strDateDernierVir {
    final provider = context.read<VirementProvider>();

    if (provider.typeVirement != 'permanent') {
      return '';
    }

    if (provider.dateDebutController.text.isEmpty ||
        provider.nombreVirementsController.text.isEmpty) {
      return "jj-mm-yyyy";
    }

    try {
      final dateStart = _getDateFormatter().parse(
        provider.dateDebutController.text,
      );
      final nbreVir = int.tryParse(provider.nombreVirementsController.text);

      if (dateStart != null && nbreVir != null && nbreVir > 0) {
        final dateEnd = calculateEndDate(
          startDate: dateStart,
          periodicity: provider.selectedPeriodicity,
          numEvents: nbreVir,
        );
        return _getDateFormatter().format(dateEnd);
      }
    } catch (e) {
      return "jj-mm-yyyy";
    }

    return "jj-mm-yyyy";
  }

  @override
  void initState() {
    super.initState();
    _currentLg = AppLocalization.of().locale.languageCode;
    _currentDateFormat = 'key_current_date_format'.tr;

    WidgetsBinding.instance.addPostFrameCallback((_) {
      final provider = context.read<VirementProvider>();
      provider.initialize(context);

      // Initialize montant controller with formatted zero after formatter is ready
      Future.delayed(const Duration(milliseconds: 100), () {
        if (mounted) {
          final emptyAmount =
              provider.currencyFormatter?.formatString('0') ?? '0';
          provider.montantController.text = emptyAmount;
        }
      });
    });
  }

  Future<void> _openDatePicker(
    TextEditingController controller,
    DateTime? selectedDate,
    Function(DateTime?) onDateSelected,
  ) async {
    DateTime? date;
    if (controller.text.isNotEmpty) {
      try {
        date = _getDateFormatter().parse(controller.text);
      } catch (e) {
        date = null;
      }
    }

    FocusScope.of(context).unfocus();

    DateTime? pickedDate = await showDatePicker(
      context: context,
      initialDate: date ?? DateTime.now(),
      firstDate: DateTime(1900),
      lastDate: DateTime(2100),
      locale: Locale(_currentLg, _currentLg.toUpperCase()),
      helpText: "key_selection_date".tr,
      confirmText: "key_confirmer".tr,
      cancelText: "key_annuler".tr,
      builder: (BuildContext context, Widget? child) {
        return Theme(
          data: Theme.of(context).copyWith(
            colorScheme: Theme.of(context).brightness == Brightness.light
                ? ColorScheme.light(
                    primary: appTheme.cyan_900,
                    onPrimary: Colors.white,
                    surface: Colors.white,
                    onSurface: Colors.black,
                  )
                : ColorScheme.dark(
                    primary: appTheme.cyan_900,
                    onPrimary: Colors.white,
                    surface: Colors.grey[900]!,
                    onSurface: Colors.white,
                  ),
            textButtonTheme: TextButtonThemeData(
              style: TextButton.styleFrom(foregroundColor: appTheme.cyan_900),
            ),
          ),
          child: child!,
        );
      },
    );

    if (pickedDate != null) {
      setState(() {
        controller.text = _getDateFormatter().format(pickedDate);
      });
      onDateSelected(pickedDate);
      _formKey.currentState?.validate();
    }
  }

  /// Build date field with calendar picker (similar to old app)
  Widget _buildDateField({
    required String label,
    required String hint,
    required TextEditingController controller,
    required DateTime? selectedDate,
    required Function(DateTime?) onDateSelected,
    String? Function(String?)? validator,
  }) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text(
          label,
          style: TextStyle(
            color: appTheme.gray_600,
            fontWeight: FontWeight.w500,
          ),
        ),
        SizedBox(height: _spacingUnit),
        Row(
          crossAxisAlignment: CrossAxisAlignment.center,
          children: [
            Expanded(
              child: Stack(
                children: [
                  TextFormField(
                    controller: controller,
                    readOnly: true,
                    onTap: () async {
                      await _openDatePicker(
                        controller,
                        selectedDate,
                        onDateSelected,
                      );
                    },
                    validator: validator,
                    inputFormatters: [
                      const UpperCaseTextFormatter(),
                      dateMaskFormatter,
                    ],
                    style: TextStyle(color: appTheme.black_900, fontSize: 15),
                    decoration: InputDecoration(
                      hintText: hint,
                      border: OutlineInputBorder(
                        borderRadius: BorderRadius.circular(12),
                        borderSide: BorderSide(color: Colors.grey.shade300),
                      ),
                      contentPadding: const EdgeInsets.symmetric(
                        horizontal: 16,
                        vertical: 16,
                      ),
                    ),
                  ),
                  Positioned(
                    right: 0,
                    top: 0,
                    child: SizedBox(
                      width: 48,
                      height: 56,
                      child: Material(
                        type: MaterialType.transparency,
                        child: InkWell(
                          borderRadius: const BorderRadius.all(
                            Radius.circular(24),
                          ),
                          child: const Icon(
                            Icons.clear,
                            color: Colors.grey,
                            size: 20,
                          ),
                          onTap: () {
                            setState(() => controller.clear());
                            onDateSelected(null);
                            _formKey.currentState?.validate();
                          },
                        ),
                      ),
                    ),
                  ),
                ],
              ),
            ),
            const SizedBox(width: 8),

            SizedBox(
              height: 56,
              width: 48,
              child: OutlinedButton(
                onPressed: () async {
                  // same date picker logic — extracted below
                  await _openDatePicker(
                    controller,
                    selectedDate,
                    onDateSelected,
                  );
                },
                style: OutlinedButton.styleFrom(
                  padding: EdgeInsets.zero,
                  side: BorderSide(color: Colors.grey.shade300),
                  shape: RoundedRectangleBorder(
                    borderRadius: BorderRadius.circular(12),
                  ),
                ),
                child: Icon(
                  Icons.calendar_today,
                  color: appTheme.black_900,
                  size: 18,
                ),
              ),
            ),
          ],
        ),
      ],
    );
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: appTheme.white_A700,
      appBar: CustomAppBarV2(title: "Virement"),
      body: Consumer<VirementProvider>(
        builder: (context, provider, _) {
          return Form(
            key: _formKey,
            child: Column(
              children: [
                Expanded(
                  child: SingleChildScrollView(
                    padding: const EdgeInsets.all(24.0),
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.center,
                      children: [
                        _buildTypeVirementSelector(provider),
                        SizedBox(height: 13),
                        SizedBox(height: _spacingUnit * 3),
                        _buildRibField(provider),
                        SizedBox(height: _spacingUnit * 2),
                        _buildNomPrenomField(provider),
                        SizedBox(height: _spacingUnit * 2),
                        _buildMontantField(provider, context),
                        SizedBox(height: _spacingUnit * 2),
                        _buildMotifField(provider),
                        if (provider.typeVirement == 'echeance') ...[
                          SizedBox(height: _spacingUnit * 2),
                          _buildDateField(
                            label: "key_echeance".tr,
                            hint: "JJ-MM-AAAA",
                            controller: provider.dateEcheanceController,
                            selectedDate: _selectedDateEcheance,
                            onDateSelected: (date) {
                              setState(() {
                                _selectedDateEcheance = date;
                              });
                            },
                            validator: (value) {
                              if (value == null || value.isEmpty) {
                                return 'err_champ_requis'.tr;
                              }
                              return null;
                            },
                          ),
                        ],
                        if (provider.typeVirement == 'permanent') ...[
                          SizedBox(height: _spacingUnit * 2),

                          _buildDateField(
                            label: "Date 1er virement",
                            hint: "JJ-MM-AAAA",
                            controller: provider.dateDebutController,
                            selectedDate: _selectedDateDebut,
                            onDateSelected: (date) {
                              setState(() {
                                _selectedDateDebut = date;
                              });
                            },
                            validator: (value) {
                              if (value == null || value.isEmpty) {
                                return 'err_champ_requis'.tr;
                              }
                              return null;
                            },
                          ),
                          const SizedBox(height: 16),
                          SizedBox(height: _spacingUnit * 2),
                          _buildPeriodiciteAndNombreVirementsRow(provider),
                        ],
                      ],
                    ),
                  ),
                ),
                Padding(
                  padding: const EdgeInsets.all(24.0),
                  child: _buildSubmitButton(context, provider),
                ),
              ],
            ),
          );
        },
      ),
    );
  }

  Widget _buildTypeVirementSelector(VirementProvider provider) {
    // FIX: Use Row with SingleChildScrollView to fit all 3 radio buttons on same line
    return SingleChildScrollView(
      scrollDirection: Axis.horizontal,
      child: Row(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          _buildRadioButton(provider, "ordinaire", "key_ordinaire".tr),
          SizedBox(width: _spacingUnit * 1.5),
          _buildRadioButton(provider, "echeance", "key_echeance".tr),
          SizedBox(width: _spacingUnit * 1.5),
          _buildRadioButton(provider, "permanent", "key_permanent".tr),
        ],
      ),
    );
  }

  Widget _buildRadioButton(
    VirementProvider provider,
    String value,
    String label,
  ) {
    return Row(
      mainAxisSize: MainAxisSize.min,
      children: [
        Radio<String>(
          value: value,
          groupValue: provider.typeVirement,
          onChanged: (value) => provider.setTypeVirement(value!),
          materialTapTargetSize: MaterialTapTargetSize.shrinkWrap,
          visualDensity: VisualDensity.compact,
        ),
        Text(label, style: TextStyle(color: appTheme.black_900, fontSize: 12)),
      ],
    );
  }

  Widget _buildRibField(VirementProvider provider) {
    return _inputField(
      "key_rib_benef".tr,
      "key_rib".tr,
      provider.ribController,
      keyboardType: TextInputType.number,
      inputFormatters: [
        RibInputFormatter(
          mask: '##-###-#############-##',
          filter: RegExp(r'[0-9]'),
        ),
      ],
      validator: (value) => provider.validateRib(value),
    );
  }

  Widget _buildNomPrenomField(VirementProvider provider) {
    return _inputField(
      "key_nom_prenom".tr,
      "key_nom_prenom".tr,
      provider.nomPrenomController,
      validator: (value) {
        if (value == null || value.isEmpty) {
          return 'err_champ_requis'.tr;
        }
        return null;
      },
    );
  }

  Widget _buildMontantField(VirementProvider provider, BuildContext context) {
    return Padding(
      padding: const EdgeInsets.only(bottom: 8),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(
            "key_montant_virem".tr,
            style: TextStyle(
              color: appTheme.gray_600,
              fontWeight: FontWeight.w500,
            ),
          ),
          SizedBox(height: _spacingUnit),
          TextFormField(
            controller: provider.montantController,
            keyboardType: TextInputType.number,
            // Use provider's currency formatter - same pattern as cashout_screen.dart
            inputFormatters: provider.currencyFormatter != null
                ? [provider.currencyFormatter!]
                : null,
            validator: (value) => provider.validateMontant(value),
            style: TextStyle(color: appTheme.black_900, fontSize: 15),
            onChanged: (value) {
              // Parse amount from text - remove all separators and convert to double
              // Handle both regular space and non-breaking space (NBSP) used by CurrencyTextInputFormatter
              final cleanedValue = value
                  .replaceAll(RegExp(r'[\s ]'), '')
                  .replaceAll(',', '.');
              final montant = double.tryParse(cleanedValue) ?? 0.0;
              provider.updateAmount(montant);
            },
            decoration: InputDecoration(
              hintText: "0,000",
              suffixText: provider.deviseCodeAlpha,
              border: OutlineInputBorder(
                borderRadius: BorderRadius.circular(12),
                borderSide: BorderSide(color: appTheme.gray_400),
              ),
              contentPadding: const EdgeInsets.symmetric(
                horizontal: 16,
                vertical: 16,
              ),
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildMotifField(VirementProvider provider) {
    return _inputField(
      "key_description".tr,
      "key_description".tr,
      provider.motifController,
      validator: (value) {
        if (value == null || value.isEmpty) {
          return 'err_champ_requis'.tr;
        }
        return null;
      },
    );
  }

  Widget _buildPeriodiciteAndNombreVirementsRow(VirementProvider provider) {
    return Row(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Expanded(
          flex: 5,
          child: Padding(
            padding: const EdgeInsets.only(left: 0),
            child: _buildNombreVirementsField(provider),
          ),
        ),
        Expanded(
          flex: 4,
          child: Padding(
            padding: const EdgeInsets.only(right: 0),
            child: _buildPeriodiciteField(provider),
          ),
        ),
      ],
    );
  }

  Widget _buildPeriodiciteField(VirementProvider provider) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text(
          "Périodicité",
          style: const TextStyle(
            color: Colors.grey,
            fontWeight: FontWeight.w500,
          ),
        ),
        SizedBox(height: _spacingUnit),
        // Use Row with SingleChildScrollView for consistent layout
        Column(
          crossAxisAlignment: CrossAxisAlignment.end,
          children: [
            Row(
              mainAxisSize: MainAxisSize.min,
              children: [
                SizedBox(width: 40),
                Radio<String>(
                  value: 'Jour',
                  groupValue: provider.selectedPeriodicity,
                  onChanged: (value) => provider.setPeriodicity(value!),
                  materialTapTargetSize: MaterialTapTargetSize.shrinkWrap,
                  visualDensity: VisualDensity.compact,
                ),
                const Text("Jour"),
              ],
            ),
            // SizedBox(width: _spacingUnit * 2),
            Row(
              mainAxisSize: MainAxisSize.min,
              children: [
                Radio<String>(
                  value: 'Mois',
                  groupValue: provider.selectedPeriodicity,
                  onChanged: (value) => provider.setPeriodicity(value!),
                  materialTapTargetSize: MaterialTapTargetSize.shrinkWrap,
                  visualDensity: VisualDensity.compact,
                ),
                const Text("Mois"),
              ],
            ),
          ],
        ),
      ],
    );
  }

  Widget _buildNombreVirementsField(VirementProvider provider) {
    return _inputField(
      "Nombre de virements",
      "0",
      provider.nombreVirementsController,
      keyboardType: TextInputType.number,
      validator: (value) {
        if (value == null || value.isEmpty) {
          return 'err_champ_requis'.tr;
        }
        return null;
      },
    );
  }

  Widget _inputField(
    String label,
    String hint,
    TextEditingController controller, {
    TextInputType? keyboardType,
    String? Function(String?)? validator,
    List<TextInputFormatter>? inputFormatters,
  }) {
    return Padding(
      padding: const EdgeInsets.only(bottom: 8),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(
            label,
            maxLines: 1,
            overflow: TextOverflow.ellipsis,
            style: TextStyle(
              color: appTheme.gray_600,
              fontWeight: FontWeight.w500,
            ),
          ),
          SizedBox(height: _spacingUnit),
          TextFormField(
            controller: controller,
            keyboardType: keyboardType,
            validator: validator,
            inputFormatters: inputFormatters,
            style: TextStyle(color: appTheme.black_900, fontSize: 15),
            decoration: InputDecoration(
              hintText: hint,
              border: OutlineInputBorder(
                borderRadius: BorderRadius.circular(12),
                borderSide: BorderSide(color: Colors.grey.shade300),
              ),
              contentPadding: const EdgeInsets.symmetric(
                horizontal: 16,
                vertical: 16,
              ),
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildSubmitButton(BuildContext context, VirementProvider provider) {
    return SizedBox(
      width: double.infinity,
      height: 56,
      child: ElevatedButton(
        style: ElevatedButton.styleFrom(
          backgroundColor: const Color(0xFF136371),
          shape: RoundedRectangleBorder(
            borderRadius: BorderRadius.circular(28),
          ),
        ),
        onPressed: () {
          if (_formKey.currentState!.validate()) {
            // Update dates in provider before processing
            if (_selectedDateEcheance != null) {
              provider.setDateEcheance(_selectedDateEcheance!);
            }
            if (_selectedDateDebut != null) {
              provider.setDateDebut(_selectedDateDebut!);
            }
            provider.processVirement(context);
          }
        },
        child: Text(
          "valider".tr,
          style: const TextStyle(
            color: Colors.white,
            fontSize: 16,
            fontWeight: FontWeight.bold,
          ),
        ),
      ),
    );
  }
}
