import 'package:flutter/material.dart';
import 'package:millime/core/app_export.dart';
import 'package:millime/features/profile/update_password/widgets/field_sections.dart';
import 'package:millime/features/profile/update_password/widgets/header_card.dart';
import 'package:millime/features/profile/update_password/widgets/password_strength.dart';
import 'package:millime/features/profile/update_password/widgets/submit_button.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';
import 'package:millime/features/profile/update_password/provider/profile_update_password_provider.dart';
import 'package:millime/widgets/app_bar/custom_app_bar_v2.dart';
import 'package:millime/widgets/custom_text_form_field.dart';

class ProfileUpdatePasswordScreen extends StatefulWidget {
  const ProfileUpdatePasswordScreen({super.key});

  static Widget builder(BuildContext context) {
    return ChangeNotifierProvider<ProfileUpdatePasswordProvider>(
      create: (context) => ProfileUpdatePasswordProvider(),
      child: const ProfileUpdatePasswordScreen(),
    );
  }

  @override
  State<ProfileUpdatePasswordScreen> createState() =>
      _ProfileUpdatePasswordScreenState();
}

class _ProfileUpdatePasswordScreenState
    extends State<ProfileUpdatePasswordScreen>
    with SingleTickerProviderStateMixin {
  late TextEditingController _oldPasswordController;
  late TextEditingController _newPasswordController;
  late TextEditingController _confirmPasswordController;
  late ProfileUpdatePasswordProvider _provider;

  late AnimationController _animController;
  late List<Animation<double>> _fieldAnims;

  @override
  void initState() {
    super.initState();
    _oldPasswordController = TextEditingController();
    _newPasswordController = TextEditingController();
    _confirmPasswordController = TextEditingController();

    _animController = AnimationController(
      vsync: this,
      duration: const Duration(milliseconds: 600),
    );
    _fieldAnims = List.generate(4, (i) {
      final start = i * 0.15;
      return CurvedAnimation(
        parent: _animController,
        curve: Interval(
          start,
          (start + 0.5).clamp(0, 1),
          curve: Curves.easeOut,
        ),
      );
    });
    _animController.forward();

    WidgetsBinding.instance.addPostFrameCallback((_) {
      _provider = Provider.of<ProfileUpdatePasswordProvider>(
        context,
        listen: false,
      );
      _provider.initialize(context);
    });
  }

  @override
  void dispose() {
    _oldPasswordController.dispose();
    _newPasswordController.dispose();
    _confirmPasswordController.dispose();
    _animController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: appTheme.backgroundColor,
      appBar: CustomAppBarV2(title: "key_changer_mdp".tr),
      body: Consumer<ProfileUpdatePasswordProvider>(
        builder: (context, provider, _) {
          return SafeArea(
            child: SingleChildScrollView(
              padding: EdgeInsets.fromLTRB(20.h, 8.h, 20.h, 32.h),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  _FadeSlide(
                    animation: _fieldAnims[0],
                    child: HeaderCard(
                      title: 'key_changer_mdp'.tr,
                      description: 'key_changer_mdp_description'.tr,
                    ),
                  ),

                  SizedBox(height: 24.h),

                  _FadeSlide(
                    animation: _fieldAnims[0],
                    child: FieldLabel("key_old_password".tr),
                  ),
                  SizedBox(height: 8.h),
                  _FadeSlide(
                    animation: _fieldAnims[0],
                    child: CustomTextFormField(
                      textStyle: TextStyle(color: Colors.black),
                      controller: _oldPasswordController,
                      obscureText: provider.obscureOldPassword,
                      hintText: '••••••••',
                      textInputAction: TextInputAction.next,
                      onChanged: (v) => provider.updateOldPassword(
                        v,
                        confirmPassword: _confirmPasswordController.text,
                        newPassword: _newPasswordController.text,
                      ),
                      suffix: EyeButton(
                        obscure: provider.obscureOldPassword,
                        onTap: provider.toggleOldPasswordVisibility,
                      ),
                      validator: (_) => provider.oldPasswordError,
                    ),
                  ),

                  SizedBox(height: 20.h),

                  _FadeSlide(
                    animation: _fieldAnims[1],
                    child: FieldLabel("key_nouveau_mdp".tr),
                  ),
                  SizedBox(height: 8.h),
                  _FadeSlide(
                    animation: _fieldAnims[1],
                    child: CustomTextFormField(
                      hintText: '••••••••',
                      textStyle: TextStyle(color: Colors.black),
                      controller: _newPasswordController,
                      obscureText: provider.obscureNewPassword,
                      textInputAction: TextInputAction.next,
                      onChanged: (v) => provider.updateNewPassword(
                        v,
                        confirmPassword: _confirmPasswordController.text,
                        oldPassword: _oldPasswordController.text,
                      ),
                      suffix: EyeButton(
                        obscure: provider.obscureNewPassword,
                        onTap: provider.toggleNewPasswordVisibility,
                      ),
                      validator: (_) => provider.newPasswordError,
                    ),
                  ),

                  if (_newPasswordController.text.isNotEmpty) ...[
                    SizedBox(height: 12.h),
                    _FadeSlide(
                      animation: _fieldAnims[1],
                      child: PasswordStrengthCard(provider: provider),
                    ),
                  ],

                  SizedBox(height: 20.h),

                  _FadeSlide(
                    animation: _fieldAnims[2],
                    child: FieldLabel("key_confirm_mdp".tr),
                  ),
                  SizedBox(height: 8.h),
                  _FadeSlide(
                    animation: _fieldAnims[2],
                    child: CustomTextFormField(
                      hintText: '••••••••',

                      textStyle: TextStyle(color: Colors.black),
                      controller: _confirmPasswordController,
                      obscureText: provider.obscureConfirmPassword,
                      textInputAction: TextInputAction.done,
                      onChanged: (v) => provider.updateConfirmPassword(
                        v,
                        newPassword: _newPasswordController.text,
                        oldPassword: _oldPasswordController.text,
                      ),
                      suffix: EyeButton(
                        obscure: provider.obscureConfirmPassword,
                        onTap: provider.toggleConfirmPasswordVisibility,
                      ),
                      validator: (_) => provider.confirmPasswordError,
                    ),
                  ),

                  SizedBox(height: 20.h),
                  //error message
                  if (provider.errorMessage != null) ...[
                    _FadeSlide(
                      animation: _fieldAnims[2],
                      child: _ErrorBanner(message: provider.errorMessage!),
                    ),
                    SizedBox(height: 16.h),
                  ],

                  _FadeSlide(
                    animation: _fieldAnims[3],
                    child: SubmitButton(
                      isLoading: provider.isLoading,
                      isDisabled: provider.bDisableSubmitBtn,
                      onPressed: () => provider.submitPassword(
                        context,
                        oldPassword: _oldPasswordController.text,
                        newPassword: _newPasswordController.text,
                        confirmPassword: _confirmPasswordController.text,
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

/// Entrance animation
class _FadeSlide extends StatelessWidget {
  const _FadeSlide({required this.animation, required this.child});
  final Animation<double> animation;
  final Widget child;

  @override
  Widget build(BuildContext context) {
    return AnimatedBuilder(
      animation: animation,
      builder: (_, __) => Opacity(
        opacity: animation.value,
        child: Transform.translate(
          offset: Offset(0, 18 * (1 - animation.value)),
          child: child,
        ),
      ),
    );
  }
}

class _ErrorBanner extends StatelessWidget {
  const _ErrorBanner({required this.message});
  final String message;

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 12),
      decoration: BoxDecoration(
        color: appTheme.errorColor.withValues(alpha: 0.08),
        borderRadius: BorderRadius.circular(12),
        border: Border.all(color: appTheme.errorColor.withValues(alpha: 0.25)),
      ),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Icon(
            Icons.error_outline_rounded,
            color: appTheme.errorColor,
            size: 18,
          ),
          const SizedBox(width: 10),
          Expanded(
            child: Text(
              message,
              style: TextStyle(
                fontSize: 13,
                color: appTheme.errorColor,
                height: 1.4,
              ),
            ),
          ),
        ],
      ),
    );
  }
}
