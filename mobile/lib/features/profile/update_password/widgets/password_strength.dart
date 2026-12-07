import 'package:flutter/material.dart';
import 'package:millime/features/profile/update_password/provider/profile_update_password_provider.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';
import 'package:millime/theme/theme_helper.dart';

class PasswordStrengthCard extends StatelessWidget {
  const PasswordStrengthCard({super.key, required this.provider});
  final ProfileUpdatePasswordProvider provider;

  @override
  Widget build(BuildContext context) {
    final requirements = [
      (label: "mdp_8_char_min".tr, met: provider.hasMinLength),
      (label: "mdp_1_char_maj".tr, met: provider.hasUpperCase),
      (label: "mdp_1_char_min".tr, met: provider.hasLowerCase),
      (label: "mdp_1_chiffre".tr, met: provider.hasNumber),
    ];

    final metCount = requirements.where((r) => r.met).length;
    final strength = metCount / requirements.length;

    return Container(
      padding: const EdgeInsets.fromLTRB(14, 14, 14, 10),
      decoration: BoxDecoration(
        color: appTheme.white_A700,
        borderRadius: BorderRadius.circular(14),
        boxShadow: [
          BoxShadow(
            color: appTheme.black_900.withValues(alpha: 0.04),
            blurRadius: 10,
            offset: const Offset(0, 2),
          ),
        ],
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          // Strength bar header
          Row(
            children: [
              Text(
                "key_password_requirements".tr,
                style: TextStyle(
                  fontSize: 12,
                  fontWeight: FontWeight.w600,
                  color: appTheme.black_900,
                ),
              ),
              const Spacer(),
              Text(
                _strengthLabel(strength),
                style: TextStyle(
                  fontSize: 11,
                  fontWeight: FontWeight.w600,
                  color: _strengthColor(strength),
                ),
              ),
            ],
          ),
          const SizedBox(height: 8),

          // Progress bar
          ClipRRect(
            borderRadius: BorderRadius.circular(4),
            child: LinearProgressIndicator(
              value: strength,
              minHeight: 5,
              backgroundColor: appTheme.greyCustom.withValues(alpha: 0.15),
              valueColor: AlwaysStoppedAnimation<Color>(
                _strengthColor(strength),
              ),
            ),
          ),

          const SizedBox(height: 12),

          // Requirement rows — 2 per row to save space
          ...List.generate(requirements.length, (rowIndex) {
            final requirement = requirements[rowIndex];
            return Padding(
              padding: const EdgeInsets.only(bottom: 6),
              child: Row(
                children: [
                  Expanded(
                    child: _ReqItem(
                      label: requirement.label,
                      met: requirement.met,
                    ),
                  ),
                ],
              ),
            );
          }),
        ],
      ),
    );
  }

  String _strengthLabel(double v) {
    if (v < 0.4) return 'key_faible'.tr;
    if (v < 0.8) return 'key_moyen'.tr;
    return 'key_fort'.tr;
  }

  Color _strengthColor(double v) {
    if (v < 0.4) return appTheme.errorColor;
    if (v < 0.8) return appTheme.warningColor;
    return appTheme.successColor;
  }
}

/// Single requirement row item
class _ReqItem extends StatelessWidget {
  const _ReqItem({required this.label, required this.met});
  final String label;
  final bool met;

  @override
  Widget build(BuildContext context) {
    return Row(
      crossAxisAlignment: CrossAxisAlignment.center,
      children: [
        AnimatedSwitcher(
          duration: const Duration(milliseconds: 200),
          child: Icon(
            met ? Icons.check_circle_rounded : Icons.radio_button_unchecked,
            key: ValueKey(met),
            size: 15,
            color: met
                ? appTheme.successColor
                : appTheme.greyCustom.withValues(alpha: 0.5),
          ),
        ),
        const SizedBox(width: 5),
        Expanded(
          child: Text(
            label,
            style: TextStyle(
              fontSize: 11,
              color: met ? appTheme.black_900 : appTheme.greyCustom,
              fontWeight: met ? FontWeight.w500 : FontWeight.w400,
            ),
            overflow: TextOverflow.ellipsis,
          ),
        ),
      ],
    );
  }
}
