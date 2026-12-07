import 'package:flutter/material.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';
import 'package:millime/theme/theme_helper.dart';
import 'package:millime/features/transactions/paiement/provider/paiement_provider.dart';
import 'package:millime/features/transactions/paiement/constants.dart';
import 'package:millime/widgets/app_bar/custom_app_bar_v2.dart';
import 'package:provider/provider.dart';

/// Height spacing unit - use multiples of this for consistent spacing
const double _spacingUnit = 1.0;

class PaiementScreen extends StatefulWidget {
  const PaiementScreen({super.key});

  static Widget builder(BuildContext context) {
    return ChangeNotifierProvider<PaiementProvider>(
      create: (context) => PaiementProvider(),
      child: const PaiementScreen(),
    );
  }

  @override
  State<PaiementScreen> createState() => _PaiementScreenState();
}

class _PaiementScreenState extends State<PaiementScreen> {
  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addPostFrameCallback((_) {
      final provider = context.read<PaiementProvider>();
      provider.initialize(context);

      final arguments =
          ModalRoute.of(context)!.settings.arguments as Map<String, dynamic>?;
      debugPrint("PaiementScreen arguments: $arguments");
      if (arguments != null) {
        provider.setFacturier(
          arguments["facturier"] as String,
          critere: arguments["critere"] as String?,
          reference: arguments["reference"] as String?,
        );
      }
    });
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: appTheme.white_A700,
      appBar: CustomAppBarV2(title: "Paiement Facture"),
      body: Consumer<PaiementProvider>(
        builder: (context, provider, _) {
          return Column(
            children: [
              Expanded(
                child: SingleChildScrollView(
                  padding: const EdgeInsets.all(24.0),
                  child: Column(
                    children: [
                      _buildFacturierField(provider),
                      SizedBox(height: _spacingUnit * 8),
                      _buildCritereDropdown(provider),
                      SizedBox(height: _spacingUnit * 8),
                      _buildRefFactureField(provider),
                      SizedBox(height: _spacingUnit * 8),
                      if (provider.bShow) ...[
                        if (provider.selectedFacturierCode !=
                            CODE_FACTURIER_STA) ...[
                          _buildInfoField("key_abonne".tr, provider.abonne),
                          SizedBox(height: _spacingUnit * 8),
                        ],
                        if (provider.strdateValidite.isNotEmpty) ...[
                          _buildInfoField(
                            "key_date_limite".tr,
                            provider.strdateValidite,
                          ),
                          SizedBox(height: _spacingUnit * 8),
                        ],
                        _buildInfoField(
                          provider.selectedFacturierCode == CODE_FACTURIER_STA
                              ? "Solde STA"
                              : "key_montant".tr,
                          provider.strmontant,
                        ),
                        SizedBox(height: _spacingUnit * 8),
                        if (provider.selectedFacturierCode ==
                            CODE_FACTURIER_STA)
                          _buildChargesDropdown(provider),
                      ],
                      SizedBox(height: _spacingUnit * 8),
                    ],
                  ),
                ),
              ),
              Padding(
                padding: const EdgeInsets.all(24.0),
                child: _buildSubmitButton(context, provider),
              ),
            ],
          );
        },
      ),
    );
  }
  //TODO SOLVE THE DISPOSE EXCEPTION

  Widget _buildFacturierField(PaiementProvider provider) {
    return _inputField(
      "key_label_facturier".tr,
      "key_label_facturier".tr,
      provider.facturierController,
      isDisabled: true,
    );
  }

  Widget _buildCritereDropdown(PaiementProvider provider) {
    return _dropdownField(
      "key_critere".tr,
      provider.criteresItems,
      provider.selectedCritereCode,
      provider.bDisableCriteres
          ? null
          : (value) => provider.setCritereCode(value),
    );
  }

  Widget _buildRefFactureField(PaiementProvider provider) {
    return Focus(
      onFocusChange: (hasFocus) async {
        if (!hasFocus) {
          await provider.extractInvoices();
        }
      },
      child: _inputField(
        "key_ref_facture".tr,
        "key_ref_facture".tr,
        provider.refFactureController,
      ),
    );
  }

  Widget _buildInfoField(String label, String value) {
    return _inputField(
      label,
      value,
      TextEditingController(text: value),
      isDisabled: true,
    );
  }

  Widget _buildChargesDropdown(PaiementProvider provider) {
    return _dropdownField(
      "key_charge".tr,
      provider.chargesItems.cast<DropdownMenuItem<dynamic>>(),
      provider.selectedValueCharge,
      (value) => provider.setSelectedValueCharge(value),
    );
  }

  Widget _inputField(
    String label,
    String hint,
    TextEditingController controller, {
    bool isDisabled = false,
  }) {
    return Padding(
      padding: const EdgeInsets.only(bottom: _spacingUnit * 4),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(
            label,
            style: TextStyle(
              color: appTheme.gray_600,
              fontWeight: FontWeight.w500,
            ),
          ),
          SizedBox(height: _spacingUnit * 4),
          TextField(
            enabled: !isDisabled,
            controller: controller,
            style: TextStyle(color: appTheme.black_900, fontSize: 15),
            decoration: InputDecoration(
              hintText: hint,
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

  Widget _dropdownField(
    String label,
    List<DropdownMenuItem<dynamic>> items,
    dynamic value,
    void Function(dynamic)? onChanged,
  ) {
    return Padding(
      padding: const EdgeInsets.only(bottom: _spacingUnit * 4),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(
            label,
            style: TextStyle(
              color: appTheme.gray_600,
              fontWeight: FontWeight.w500,
            ),
          ),
          SizedBox(height: _spacingUnit * 4),
          DropdownButtonFormField<dynamic>(
            decoration: InputDecoration(
              border: OutlineInputBorder(
                borderRadius: BorderRadius.circular(12),
                borderSide: BorderSide(color: appTheme.gray_400),
              ),
              contentPadding: const EdgeInsets.symmetric(horizontal: 16),
            ),
            initialValue: value,
            hint: Text(label),
            items: items,
            onChanged: onChanged,
            dropdownColor: appTheme.white_A700,
          ),
        ],
      ),
    );
  }

  Widget _buildSubmitButton(BuildContext context, PaiementProvider provider) {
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
        onPressed: () => provider.processTransaction(context),
        child: Text(
          "key_payer".tr,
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
