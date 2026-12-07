import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

import '../../../core/app_export.dart';
import '../../../localizationMillime/localization/app_localization.dart';
import '../../../widgets/custom_text_form_field.dart';
import 'models/personal_informations_model.dart';
import 'provider/personal_informations_provider.dart';

class PersonalInformationsScreen extends StatefulWidget {
  const PersonalInformationsScreen({super.key});

  static Widget builder(BuildContext context) {
    return ChangeNotifierProvider<PersonalInformationsProvider>(
      create: (context) => PersonalInformationsProvider(),
      child: const PersonalInformationsScreen(),
    );
  }

  @override
  State<PersonalInformationsScreen> createState() =>
      _PersonalInformationsScreenState();
}

class _PersonalInformationsScreenState
    extends State<PersonalInformationsScreen> {
  // Add focus node for phone field
  final FocusNode _phoneFocusNode = FocusNode();

  // Add focus node for email field
  final FocusNode _emailFocusNode = FocusNode();
  final FocusNode _numPieceFocusNode = FocusNode();

  @override
  void initState() {
    super.initState();

    WidgetsBinding.instance.addPostFrameCallback((_) {
      context.read<PersonalInformationsProvider>().initialize();

      _numPieceFocusNode.addListener(() {
        if (!_numPieceFocusNode.hasFocus) {
          _validateNumPieceOnBlur();
        }
      });
    });
  }

  void _validateNumPieceOnBlur() {
    final provider = context.read<PersonalInformationsProvider>();
    final numPiece = provider.numeroPieceController.text;
    final codePiece = provider.typePieceController.text;

    // Only validate if document number is not empty and has correct length
    if (numPiece.isNotEmpty && numPiece.length >= 7) {
      provider.validateNumPieceMatch(codePiece, numPiece);
    }
  }

  @override
  void dispose() {
    _phoneFocusNode.dispose();
    _emailFocusNode.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: appTheme.white_A700,
      appBar: CustomProgressAppBar(
        backgroundColor: appTheme.white_A700,
        progressBackgroundColor: appTheme.black_900,
        currentStep: 3,
        totalSteps: 5,
      ),
      body: SafeArea(
        child: Column(
          children: [
            Expanded(
              child: SingleChildScrollView(
                padding: EdgeInsets.symmetric(horizontal: 20.h, vertical: 10.h),
                child: Consumer<PersonalInformationsProvider>(
                  builder: (context, provider, child) {
                    return Form(
                      key: provider.formKey,
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Text(
                            'key_personal_information'.tr,
                            style: TextStyleHelper.instance.title18SemiBoldSyne
                                .copyWith(color: appTheme.black_900),
                          ),
                          SizedBox(height: 6.h),
                          Text(
                            'key_personal_information_description'.tr,
                            style: TextStyleHelper.instance.body14RegularSyne
                                .copyWith(
                                  color: appTheme.onSurfaceVariant,
                                  height: 1.4,
                                ),
                          ),
                          SizedBox(height: 8.h),
                          _buildDocumentTypeDropdown(context, provider),
                          SizedBox(height: 6.h),
                          _buildTextField(
                            focusNode: _numPieceFocusNode,
                            maxLength: 8,
                            context: context,
                            label: '${'key_document_number'.tr} *',
                            controller: provider.numeroPieceController,
                            hintText: 'key_enter_document_number'.tr,
                            autovalidateMode:
                                AutovalidateMode.onUserInteraction,
                            validator: (value) {
                              if (value == null || value.isEmpty) {
                                return 'key_field_required'.tr;
                              }

                              // Validate based on selected document type
                              final selectedType =
                                  provider.typePieceController.text;
                              if (selectedType.isNotEmpty) {
                                final validation = provider
                                    .validateDocumentNumber(
                                      selectedType,
                                      value,
                                    );
                                if (!validation.isValid) {
                                  return validation.errorMessage ??
                                      'key_invalid_document_number_format'.tr;
                                }
                              }

                              // Check for compte existant error
                              if (provider.compteExistantError != null) {
                                return provider.compteExistantError;
                              }

                              return null;
                            },
                          ),
                          // Show personal info fields only when no account exists
                          if (!provider.compteExistant) ...[
                            _buildTextField(
                              context: context,
                              label: 'key_last_name'.tr,
                              controller: provider.nomController,
                              readOnly: provider.isFieldsDisabled,
                              hintText: 'key_enter_last_name'.tr,
                              autovalidateMode:
                                  AutovalidateMode.onUserInteraction,
                              validator: (value) {
                                if (value == null || value.isEmpty) {
                                  return 'key_field_required'.tr;
                                }
                                if (value.length == 1) {
                                  return 'key_minimum_characters'.tr;
                                }
                                return null;
                              },
                            ),
                            SizedBox(height: 10.h),
                            _buildTextField(
                              context: context,
                              label: 'key_first_name'.tr,
                              controller: provider.prenomController,
                              readOnly: provider.isFieldsDisabled,
                              hintText: 'key_enter_first_name'.tr,
                              autovalidateMode:
                                  AutovalidateMode.onUserInteraction,
                              validator: (value) {
                                if (value == null || value.isEmpty) {
                                  return 'key_field_required'.tr;
                                }
                                if (value.length == 1) {
                                  return 'key_minimum_characters'.tr;
                                }
                                return null;
                              },
                            ),
                            SizedBox(height: 10.h),
                            _buildTextField(
                              context: context,
                              label: 'key_date_of_birth'.tr,
                              controller: provider.dateController,
                              readOnly: true,
                              onTap: () => provider.selectDate(context),
                              hintText: 'key_select_birth_date'.tr,
                              validator: (value) {
                                if (value == null || value.isEmpty) {
                                  return 'key_field_required'.tr;
                                }
                                // Parse the date in DD-MM-YYYY format and check if person is at least 18 years old
                                try {
                                  final parts = value.split('-');
                                  if (parts.length != 3)
                                    throw FormatException(
                                      'Invalid date format',
                                    );
                                  final day = int.parse(parts[0]);
                                  final month = int.parse(parts[1]);
                                  final year = int.parse(parts[2]);
                                  final date = DateTime(year, month, day);
                                  final now = DateTime.now();
                                  final age = now.difference(date).inDays / 365;
                                  if (age < 18) {
                                    return 'key_must_be_18_years'.tr;
                                  }
                                } catch (e) {
                                  return 'key_invalid_date'.tr;
                                }
                                return null;
                              },
                            ),
                            SizedBox(height: 10.h),
                            _buildTextField(
                              context: context,
                              label: 'key_address'.tr,
                              controller: provider.adresseController,
                              readOnly: provider.isFieldsDisabled,
                              hintText: 'key_enter_address'.tr,
                              autovalidateMode:
                                  AutovalidateMode.onUserInteraction,
                              validator: (value) {
                                if (value == null || value.isEmpty) {
                                  return 'key_field_required'.tr;
                                }
                                if (value.length == 1) {
                                  return 'key_minimum_characters'.tr;
                                }
                                return null;
                              },
                            ),
                            SizedBox(height: 10.h),
                            _buildTextField(
                              maxLength: 8,
                              context: context,
                              label: 'key_phone_number'.tr,
                              controller: provider.phoneController,
                              focusNode: _phoneFocusNode,
                              keyboardType: TextInputType.phone,
                              //readOnly: provider.isFieldsDisabled,
                              hintText: 'key_enter_phone_number'.tr,
                              inputFormatters: [
                                FilteringTextInputFormatter.digitsOnly,
                              ],
                              autovalidateMode:
                                  AutovalidateMode.onUserInteraction,
                              onChanged: (value) =>
                                  provider.updateNumeroTelephone(value),
                              validator: (value) {
                                if (value == null || value.isEmpty) {
                                  return 'key_field_required'.tr;
                                }
                                if (value.length != 8) {
                                  return 'key_invalid_phone_length'.tr;
                                }
                                if (value == '00000000') {
                                  return 'key_invalid_phone_number'.tr;
                                }

                                // Check for phone number mismatch error
                                if (provider.phoneNumberMismatchError != null) {
                                  return provider.phoneNumberMismatchError;
                                }

                                return null;
                              },
                            ),
                            SizedBox(height: 6.h),
                            _buildTextField(
                              context: context,
                              label: 'key_email'.tr,
                              controller: provider.emailController,
                              focusNode: _emailFocusNode,
                              keyboardType: TextInputType.emailAddress,
                              // readOnly: provider.isFieldsDisabled,
                              hintText: 'key_enter_email'.tr,
                              autovalidateMode:
                                  AutovalidateMode.onUserInteraction,
                              onChanged: (value) => provider.updateEmail(value),
                              validator: (value) {
                                if (value == null || value.isEmpty) {
                                  return 'key_field_required'.tr;
                                }
                                final emailRegex = RegExp(
                                  r'^[^@]+@[^@]+\.[^@]+$',
                                );
                                if (!emailRegex.hasMatch(value)) {
                                  return 'key_invalid_email_format'.tr;
                                }

                                // Check for email mismatch error
                                if (provider.emailMismatchError != null) {
                                  return provider.emailMismatchError;
                                }

                                return null;
                              },
                            ),
                            SizedBox(height: 12.h),
                            Text(
                              'key_account_type'.tr,
                              style: TextStyleHelper
                                  .instance
                                  .body14SemiBoldManrope
                                  .copyWith(color: appTheme.onSurfaceVariant),
                            ),
                            SizedBox(height: 10.h),
                            Row(
                              children: [
                                Expanded(
                                  child: _buildRadioOption(
                                    context: context,
                                    value: AccountType.titulaire,
                                    label: 'key_holder_only'.tr,
                                    provider: provider,
                                  ),
                                ),
                                SizedBox(width: 16.h),
                                Expanded(
                                  child: _buildRadioOption(
                                    context: context,
                                    value: AccountType.titulaireEtSignataire,
                                    label: 'key_holder_and_signatory'.tr,
                                    provider: provider,
                                  ),
                                ),
                              ],
                            ),
                            SizedBox(height: 5.h),
                          ],
                        ],
                      ),
                    );
                  },
                ),
              ),
            ),
            Container(
              padding: EdgeInsets.all(24.h),
              child: Consumer<PersonalInformationsProvider>(
                builder: (context, provider, child) {
                  return SizedBox(
                    width: double.infinity,
                    height: 56.h,
                    child: ElevatedButton(
                      onPressed: provider.isLoading
                          ? null
                          : () => provider.onSubmit(context),
                      style: ElevatedButton.styleFrom(
                        backgroundColor: appTheme.primaryColor,
                        shape: RoundedRectangleBorder(
                          borderRadius: BorderRadius.circular(28),
                        ),
                        elevation: 0,
                      ),
                      child: provider.isLoading
                          ? SizedBox(
                              height: 20.h,
                              width: 20.h,
                              child: CircularProgressIndicator(
                                strokeWidth: 2,
                                valueColor: AlwaysStoppedAnimation<Color>(
                                  appTheme.onPrimary,
                                ),
                              ),
                            )
                          : Text(
                              'key_next'.tr,
                              style: TextStyleHelper.instance.body14BoldManrope
                                  .copyWith(color: appTheme.onPrimary),
                            ),
                    ),
                  );
                },
              ),
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildTextField({
    required BuildContext context,
    required String label,
    required TextEditingController controller,
    FocusNode? focusNode,
    TextInputType? keyboardType,
    bool readOnly = false,
    VoidCallback? onTap,
    String? hintText,
    String? Function(String?)? validator,
    List<TextInputFormatter>? inputFormatters,
    AutovalidateMode? autovalidateMode,
    int maxLength = 35,
    Function(String)? onChanged,
  }) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text(
          label,
          style: TextStyleHelper.instance.body14SemiBoldManrope.copyWith(
            color: appTheme.onSurfaceVariant,
          ),
        ),
        SizedBox(height: 4.h),
        CustomTextFormField(
          textStyle: TextStyle(color: appTheme.black_900),
          fillColor: appTheme.white_A700,
          maxLength: maxLength,
          controller: controller,
          focusNode: focusNode,
          textInputType: keyboardType,
          readOnly: readOnly,
          hintText: hintText,
          contentPadding: EdgeInsets.symmetric(
            horizontal: 16.h,
            vertical: 12.h,
          ),
          inputFormatters: inputFormatters,
          autovalidateMode: autovalidateMode,
          onTap: onTap,
          onChanged: onChanged,
          validator:
              validator ??
              (value) {
                if (value == null || value.isEmpty) {
                  return 'key_field_required'.tr;
                }
                return null;
              },
        ),
      ],
    );
  }

  Widget _buildDocumentTypeDropdown(
    BuildContext context,
    PersonalInformationsProvider provider,
  ) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text(
          '${'key_document_type'.tr} *',
          style: TextStyleHelper.instance.body14SemiBoldManrope.copyWith(
            color: appTheme.onSurfaceVariant,
          ),
        ),
        SizedBox(height: 4.h),
        Container(
          height: 48.h,
          padding: EdgeInsets.symmetric(horizontal: 16.h),
          decoration: BoxDecoration(
            color: appTheme.white_A700,
            border: Border.all(color: appTheme.gray_400, width: 1.h),
            borderRadius: BorderRadius.circular(12.h),
          ),
          child: provider.isLoadingDocumentTypes
              ? Center(
                  child: SizedBox(
                    height: 20.h,
                    width: 20.h,
                    child: CircularProgressIndicator(
                      strokeWidth: 2,
                      valueColor: AlwaysStoppedAnimation<Color>(
                        appTheme.primaryColor,
                      ),
                    ),
                  ),
                )
              : DropdownButtonFormField<String>(
                  value: provider.typePieceController.text.isNotEmpty
                      ? provider.typePieceController.text
                      : null,
                  hint: Center(
                    child: Text(
                      'key_select_document_type'.tr,
                      style: TextStyleHelper.instance.body14RegularSyne
                          .copyWith(color: appTheme.gray_600),
                    ),
                  ),
                  items: provider.documentTypes.map((type) {
                    return DropdownMenuItem<String>(
                      value: type['code'],
                      child: Center(
                        child: Text(
                          type['label']!,
                          style: TextStyleHelper.instance.body14RegularSyne
                              .copyWith(color: appTheme.black_900),
                        ),
                      ),
                    );
                  }).toList(),
                  onChanged: (value) {
                    if (value != null) {
                      provider.typePieceController.text = value;
                      provider.updateTypePiece(value);
                    }
                  },
                  decoration: const InputDecoration(
                    border: InputBorder.none,
                    contentPadding: EdgeInsets.zero,
                  ),
                  validator: (value) {
                    if (value == null || value.isEmpty) {
                      return 'key_field_required'.tr;
                    }
                    return null;
                  },
                ),
        ),
      ],
    );
  }

  Widget _buildRadioOption({
    required BuildContext context,
    required AccountType value,
    required String label,
    required PersonalInformationsProvider provider,
  }) {
    final isSelected = provider.selectedAccountTypeTituSignataire == value;
    return InkWell(
      onTap: () => provider.selectAccountType(value),
      child: Row(
        children: [
          Container(
            width: 24.h,
            height: 24.h,
            decoration: BoxDecoration(
              shape: BoxShape.circle,
              border: Border.all(
                color: isSelected ? appTheme.primaryColor : appTheme.onSurface,
                width: 2,
              ),
            ),
            child: isSelected
                ? Center(
                    child: Container(
                      width: 12.h,
                      height: 12.h,
                      decoration: BoxDecoration(
                        shape: BoxShape.circle,
                        color: appTheme.primaryColor,
                      ),
                    ),
                  )
                : null,
          ),
          SizedBox(width: 8.h),
          Flexible(
            child: Text(
              label,
              style: TextStyleHelper.instance.body14RegularSyne.copyWith(
                color: appTheme.onSurfaceVariant,
              ),
            ),
          ),
        ],
      ),
    );
  }
}
