import 'package:flutter/material.dart';
import 'package:millime/core/app_export.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';
import 'package:millime/features/transactions/cashout/model/cashout_mode.dart';
import 'package:millime/features/transactions/cashout/provider/cashout_provider.dart';
import 'package:millime/widgets/app_bar/custom_app_bar_v2.dart';

class CashoutScreen extends StatefulWidget {
  CashoutScreen({Key? key}) : super(key: key);

  static Widget builder(BuildContext context) {
    return ChangeNotifierProvider<CashoutProvider>(
      create: (context) => CashoutProvider(),
      child: CashoutScreen(),
    );
  }

  @override
  State<CashoutScreen> createState() => CashoutScreenState();
}

class CashoutScreenState extends State<CashoutScreen> {
  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addPostFrameCallback((_) {
      context.read<CashoutProvider>().initialize(context);
      final formatter = context.read<CashoutProvider>().currencyFormatter;
      if (formatter != null) {
        context.read<CashoutProvider>().amountController.text = formatter
            .formatString('0');
      }
    });
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: appTheme.white_A700,
      appBar: CustomAppBarV2(title: "key_retrait".tr),
      body: Consumer<CashoutProvider>(
        builder: (context, provider, _) {
          return Padding(
            padding: const EdgeInsets.symmetric(vertical: 16.0),
            child: Column(
              children: [
                _buildTabSwitcher(provider),
                Expanded(
                  child: SingleChildScrollView(
                    padding: const EdgeInsets.all(24.0),
                    child: Column(
                      children: [
                        if (provider.cashoutType == CashoutType.autrui) ...[
                          _inputField(
                            "key_nom".tr,
                            "key_enter_name".tr,
                            provider.lastNameController,
                          ),
                          _inputField(
                            "key_prenom".tr,
                            "key_enter_first_name".tr,
                            provider.firstNameController,
                          ),

                          _dropdownField(provider),
                          _inputField(
                            "key_num_piece".tr,
                            "key_enter_id_number".tr,
                            provider.idNumberController,
                          ),
                        ],
                        _inputField(
                          "key_montant".tr,
                          "0,000",
                          provider.amountController,
                          provider: provider,
                          suffix: provider.deviseCodeAlpha,
                          isNumber: true,
                        ),
                        const SizedBox(height: 30),
                        _submitButton(context, provider),
                      ],
                    ),
                  ),
                ),
              ],
            ),
          );
        },
      ),
    );
  }

  // UI Components
  Widget _buildTabSwitcher(CashoutProvider provider) {
    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: 20.0),
      child: Row(
        children: [
          _tabButton(
            "key_moi".tr,
            provider.cashoutType == CashoutType.myself,
            () => provider.setCashoutType(CashoutType.myself),
            isLeftTab: true,
          ),
          _tabButton(
            "key_autrui".tr,
            provider.cashoutType == CashoutType.autrui,
            () => provider.setCashoutType(CashoutType.autrui),
            isRightTab: true,
          ),
        ],
      ),
    );
  }

  Widget _tabButton(
    String label,
    bool isActive,
    VoidCallback onTap, {
    bool isLeftTab = false,
    bool isRightTab = false,
  }) {
    return Expanded(
      child: InkWell(
        onTap: onTap,
        borderRadius: isLeftTab
            ? const BorderRadius.vertical(top: Radius.circular(12))
            : isRightTab
            ? const BorderRadius.vertical(top: Radius.circular(12))
            : null,
        child: Container(
          padding: const EdgeInsets.symmetric(vertical: 16),
          decoration: BoxDecoration(
            color: isActive ? appTheme.blue_gray_700_01 : Colors.transparent,
            border: Border(bottom: BorderSide(color: appTheme.gray_400)),
            borderRadius: isLeftTab
                ? const BorderRadius.vertical(top: Radius.circular(12))
                : isRightTab
                ? const BorderRadius.vertical(top: Radius.circular(12))
                : null,
          ),
          alignment: Alignment.center,
          child: Text(
            label,
            style: TextStyle(
              color: isActive ? appTheme.white_A700 : appTheme.black_900,
              fontWeight: FontWeight.bold,
            ),
          ),
        ),
      ),
    );
  }

  Widget _inputField(
    String label,
    String hint,
    TextEditingController controller, {
    CashoutProvider? provider,
    String? suffix,
    bool isNumber = false,
  }) {
    return Padding(
      padding: const EdgeInsets.only(bottom: 16),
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
          const SizedBox(height: 8),
          TextField(
            style: TextStyle(color: appTheme.black_900),
            inputFormatters:
                suffix == 'TND' && provider?.currencyFormatter != null
                ? [provider!.currencyFormatter!]
                : null,
            controller: controller,
            keyboardType: isNumber ? TextInputType.number : TextInputType.text,
            decoration: InputDecoration(
              hintText: hint,
              suffixText: suffix,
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

  Widget _dropdownField(CashoutProvider provider) {
    return Padding(
      padding: const EdgeInsets.only(bottom: 16),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(
            "key_type_piece_retrait".tr,
            style: TextStyle(color: Colors.grey, fontWeight: FontWeight.w500),
          ),
          const SizedBox(height: 8),
          DropdownButtonFormField<String>(
            decoration: InputDecoration(
              border: OutlineInputBorder(
                borderRadius: BorderRadius.circular(12),
              ),
              contentPadding: const EdgeInsets.symmetric(horizontal: 16),
            ),
            hint: Text("key_select_id_type".tr),
            items: ["CIN", "Passport"]
                .map(
                  (val) => DropdownMenuItem(
                    value: val,
                    child: Text(
                      val,
                      style: TextStyle(color: appTheme.black_900),
                    ),
                  ),
                )
                .toList(),
            onChanged: provider.setSelectedIdType,
          ),
        ],
      ),
    );
  }

  Widget _submitButton(BuildContext context, CashoutProvider provider) {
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
        onPressed: () => provider.submitForm(context),
        child: Text(
          'key_valider'.tr,
          style: TextStyle(
            color: Colors.white,
            fontSize: 16,
            fontWeight: FontWeight.bold,
          ),
        ),
      ),
    );
  }
}
