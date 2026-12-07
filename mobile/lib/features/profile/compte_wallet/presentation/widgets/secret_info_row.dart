import 'package:flutter/material.dart';
import 'package:millime/theme/theme_helper.dart';

/// RIB row — show/hide + copy
class SecretInfoRow extends StatelessWidget {
  const SecretInfoRow({
    super.key,
    required this.label,
    required this.rawValue,
    required this.maskedValue,
    required this.displayValue,
    required this.isRevealed,
    required this.onToggle,
    required this.onCopy,
  });

  final String label;
  final String rawValue;
  final String maskedValue;
  final String displayValue;
  final bool isRevealed;
  final VoidCallback onToggle;
  final VoidCallback onCopy;

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.only(bottom: 11),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.center,
        children: [
          Icon(
            Icons.credit_card_outlined,
            size: 15,
            color: appTheme.greyCustom,
          ),
          const SizedBox(width: 10),
          SizedBox(
            width: 110,
            child: Text(
              label,
              style: TextStyle(fontSize: 12, color: appTheme.greyCustom),
            ),
          ),
          const SizedBox(width: 6),
          Expanded(
            child: Text(
              isRevealed
                  ? (displayValue.isNotEmpty ? displayValue : rawValue)
                  : (maskedValue.isNotEmpty ? maskedValue : '••••••••••••'),
              style: TextStyle(
                fontSize: 13,
                fontWeight: FontWeight.w500,
                color: appTheme.black_900,
                letterSpacing: isRevealed ? 0.5 : 1,
              ),
            ),
          ),
          // Show/hide toggle
          GestureDetector(
            onTap: onToggle,
            child: Padding(
              padding: const EdgeInsets.only(left: 6),
              child: Icon(
                isRevealed
                    ? Icons.visibility_off_outlined
                    : Icons.visibility_outlined,
                size: 16,
                color: appTheme.greyCustom,
              ),
            ),
          ),
          const SizedBox(width: 10),
          // Copy
          GestureDetector(
            onTap: onCopy,
            child: Icon(
              Icons.copy_rounded,
              size: 15,
              color: appTheme.primaryColor,
            ),
          ),
        ],
      ),
    );
  }
}
