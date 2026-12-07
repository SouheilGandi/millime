import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:millime/core/app_export.dart';
import 'package:millime/features/profile/update_password/widgets/field_sections.dart';
import 'package:millime/features/profile/update_password/widgets/header_card.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';
import 'package:millime/features/profile/gestion_pin/provider/gestion_pin_provider.dart';
import 'package:millime/widgets/app_bar/custom_app_bar_v2.dart';

class GestionPinScreen extends StatefulWidget {
  const GestionPinScreen({super.key});

  static Widget builder(BuildContext context) {
    return ChangeNotifierProvider<GestionPinProvider>(
      create: (context) => GestionPinProvider(),
      child: const GestionPinScreen(),
    );
  }

  @override
  State<GestionPinScreen> createState() => _GestionPinScreenState();
}

class _GestionPinScreenState extends State<GestionPinScreen> {
  late TextEditingController _newPinController;
  late TextEditingController _confirmPinController;
  late GestionPinProvider _provider;

  @override
  void initState() {
    super.initState();
    _newPinController = TextEditingController();
    _confirmPinController = TextEditingController();

    WidgetsBinding.instance.addPostFrameCallback((_) {
      _provider = Provider.of<GestionPinProvider>(context, listen: false);
      _provider.initialize(context);
    });
  }

  @override
  void dispose() {
    _newPinController.dispose();
    _confirmPinController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: appTheme.white_A700,
      appBar: CustomAppBarV2(title: "key_gestion_pin".tr),
      body: Consumer<GestionPinProvider>(
        builder: (context, provider, child) {
          return SafeArea(
            child: SingleChildScrollView(
              padding: EdgeInsets.all(16.h),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  HeaderCard(
                    title: 'key_gestion_pin'.tr,
                    description: provider.hasExistingPin
                        ? "key_change_pin".tr
                        : "key_create_pin".tr,
                  ),

                  SizedBox(height: 24.h),

                  // New PIN field
                  FieldLabel("key_nouveau_pin".tr),

                  SizedBox(height: 8.h),
                  Focus(
                    onFocusChange: (gotFocus) {
                      if (!gotFocus &&
                          _newPinController.text.length ==
                              GestionPinProvider.kPinLength) {
                        if (_newPinController.text == provider.newPin) {
                          // Same PIN as before
                        }
                      }
                    },
                    child: TextFormField(
                      style: TextStyle(color: appTheme.black_900),
                      controller: _newPinController,
                      obscureText: provider.obscureNewPin,
                      keyboardType: TextInputType.number,
                      textInputAction: TextInputAction.next,
                      maxLength: GestionPinProvider.kPinLength,
                      inputFormatters: [FilteringTextInputFormatter.digitsOnly],
                      onChanged: (value) => provider.updateNewPin(value),
                      decoration: InputDecoration(
                        hintText: 'key_nv_pin'.tr,
                        hintStyle: TextStyle(color: appTheme.greyCustom),
                        suffixIcon: Icon(
                          Icons.lock_outline,
                          color: appTheme.greyCustom,
                        ),
                        contentPadding: const EdgeInsets.symmetric(
                          horizontal: 16,
                          vertical: 16,
                        ),
                        counterText: '',
                        border: OutlineInputBorder(
                          borderRadius: BorderRadius.circular(12),
                          borderSide: BorderSide(color: appTheme.borderColor),
                        ),
                        enabledBorder: OutlineInputBorder(
                          borderRadius: BorderRadius.circular(12),
                          borderSide: BorderSide(color: appTheme.borderColor),
                        ),
                        focusedBorder: OutlineInputBorder(
                          borderRadius: BorderRadius.circular(12),
                          borderSide: BorderSide(
                            color: appTheme.primaryColor,
                            width: 2,
                          ),
                        ),
                        errorText: provider.newPinError,
                      ),
                    ),
                  ),

                  SizedBox(height: 24.h),

                  // Confirm PIN field
                  FieldLabel("key_confirmer_nouveau_pin".tr),
                  SizedBox(height: 8.h),
                  Focus(
                    onFocusChange: (gotFocus) {
                      if (!gotFocus &&
                          _newPinController.text.length ==
                              GestionPinProvider.kPinLength &&
                          _confirmPinController.text !=
                              _newPinController.text) {
                        provider.updateButtonState();
                      }
                    },
                    child: TextFormField(
                      style: TextStyle(color: appTheme.black_900),
                      controller: _confirmPinController,
                      obscureText: provider.obscureConfirmPin,
                      keyboardType: TextInputType.number,
                      textInputAction: TextInputAction.done,
                      maxLength: GestionPinProvider.kPinLength,
                      inputFormatters: [FilteringTextInputFormatter.digitsOnly],
                      onChanged: (value) => provider.updateConfirmPin(value),
                      // style: TextStyleHelper.instance.title16MediumManrope.copyWith(
                      //   color: appTheme.onBackground,
                      //   letterSpacing: 8,
                      // ),
                      decoration: InputDecoration(
                        hintText: 'key_confirmer_nouveau_pin'.tr,

                        hintStyle: TextStyle(color: appTheme.greyCustom),
                        suffixIcon: Icon(
                          Icons.lock_outline,
                          color: appTheme.greyCustom,
                        ),
                        contentPadding: const EdgeInsets.symmetric(
                          horizontal: 16,
                          vertical: 16,
                        ),
                        counterText: '',
                        border: OutlineInputBorder(
                          borderRadius: BorderRadius.circular(12),
                          borderSide: BorderSide(color: appTheme.borderColor),
                        ),
                        enabledBorder: OutlineInputBorder(
                          borderRadius: BorderRadius.circular(12),
                          borderSide: BorderSide(color: appTheme.borderColor),
                        ),
                        focusedBorder: OutlineInputBorder(
                          borderRadius: BorderRadius.circular(12),
                          borderSide: BorderSide(
                            color: appTheme.primaryColor,
                            width: 2,
                          ),
                        ),
                        errorText: provider.confirmPinError,
                      ),
                    ),
                  ),

                  SizedBox(height: 32.h),

                  // Error message
                  if (provider.errorMessage != null)
                    Container(
                      padding: EdgeInsets.all(12.h),
                      decoration: BoxDecoration(
                        color: appTheme.errorContainer,
                        borderRadius: BorderRadius.circular(8),
                      ),
                      child: Row(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Icon(
                            Icons.error_outline,
                            color: appTheme.errorColor,
                            size: 20,
                          ),
                          SizedBox(width: 8.h),
                          Expanded(
                            child: Text(
                              provider.errorMessage!,
                              style: TextStyleHelper.instance.body14RegularSyne
                                  .copyWith(color: appTheme.errorColor),
                            ),
                          ),
                        ],
                      ),
                    ),

                  SizedBox(height: 16.h),

                  // Submit button
                  SizedBox(
                    width: double.infinity,
                    height: 56.h,

                    child: ElevatedButton(
                      onPressed:
                          provider.isLoading || provider.bDisableSubmitBtn
                          ? null
                          : () => provider.submitPin(context),
                      style: ElevatedButton.styleFrom(
                        backgroundColor: appTheme.primaryColor,
                        foregroundColor: Colors.white,
                        elevation: 0,
                        padding: const EdgeInsets.symmetric(vertical: 18),
                        shape: RoundedRectangleBorder(
                          borderRadius: BorderRadius.circular(30),
                        ),
                      ),
                      child: Text(
                        'key_valider'.tr,
                        style: TextStyle(
                          fontSize: 16,
                          fontWeight: FontWeight.w600,
                        ),
                      ),
                    ),
                  ),
                ],
              ),
            ),
          );
        },
      ),
    );
  }
}
