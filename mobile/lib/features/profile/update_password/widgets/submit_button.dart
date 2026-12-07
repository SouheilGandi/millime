import 'package:flutter/material.dart';
import 'package:millime/core/utils/size_utils.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';
import 'package:millime/theme/theme_helper.dart';

/// Submit button — gradient when active, muted when disabled
class SubmitButton extends StatelessWidget {
  const SubmitButton({
    super.key,
    required this.isLoading,
    required this.isDisabled,
    required this.onPressed,
  });

  final bool isLoading;
  final bool isDisabled;
  final VoidCallback onPressed;

  @override
  Widget build(BuildContext context) {
    final bool inactive = isLoading || isDisabled;

    return SizedBox(
      width: double.infinity,
      height: 54.h,
      child: DecoratedBox(
        decoration: BoxDecoration(
          borderRadius: BorderRadius.circular(14),
          gradient: inactive
              ? null
              : LinearGradient(colors: [appTheme.cyan_900, appTheme.teal_400]),
          color: inactive ? null : null,
          boxShadow: inactive
              ? []
              : [
                  BoxShadow(
                    color: appTheme.cyan_900.withValues(alpha: 0.35),
                    blurRadius: 14,
                    offset: const Offset(0, 5),
                  ),
                ],
        ),
        child: ElevatedButton(
          onPressed: inactive ? null : onPressed,
          style: ElevatedButton.styleFrom(
            backgroundColor: Colors.transparent,
            shadowColor: Colors.transparent,
            disabledBackgroundColor: appTheme.greyCustom.withValues(
              alpha: 0.15,
            ),
            foregroundColor: appTheme.white_A700,
            disabledForegroundColor: appTheme.greyCustom,
            shape: RoundedRectangleBorder(
              borderRadius: BorderRadius.circular(14),
            ),
          ),
          child: isLoading
              ? SizedBox(
                  width: 22.h,
                  height: 22.h,
                  child: CircularProgressIndicator(
                    color: appTheme.white_A700,
                    strokeWidth: 2.2,
                  ),
                )
              : Text(
                  "key_mettre_jour".tr,
                  style: TextStyle(
                    fontSize: 15,
                    fontWeight: FontWeight.w600,
                    color: inactive ? appTheme.greyCustom : appTheme.white_A700,
                    letterSpacing: 0.3,
                  ),
                ),
        ),
      ),
    );
  }
}
