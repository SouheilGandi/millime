import 'package:flutter/material.dart';
import 'package:millime/theme/theme_helper.dart';

/// Standard icon + label + value row, with optional copy button
class InfoRow extends StatelessWidget {
  const InfoRow({
    super.key,
    required this.icon,
    required this.label,
    required this.value,
    this.copyValue,
    this.onCopy,
  });

  final IconData icon;
  final String label;
  final String value;
  final String? copyValue;
  final VoidCallback? onCopy;

  @override
  Widget build(BuildContext context) {
    final bool isEmpty = value.isEmpty || value == '—';
    return Padding(
      padding: const EdgeInsets.only(bottom: 11),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Icon(icon, size: 15, color: appTheme.greyCustom),
          const SizedBox(width: 10),
          SizedBox(
            width: 110,
            child: Text(
              label,
              style: TextStyle(
                fontSize: 12,
                color: appTheme.greyCustom,
                height: 1.4,
              ),
            ),
          ),
          const SizedBox(width: 6),
          Expanded(
            child: Text(
              value,
              style: TextStyle(
                fontSize: 13,
                fontWeight: FontWeight.w500,
                color: isEmpty ? appTheme.greyCustom : appTheme.black_900,
                height: 1.4,
              ),
            ),
          ),
          if (onCopy != null)
            GestureDetector(
              onTap: onCopy,
              child: Padding(
                padding: const EdgeInsets.only(left: 6),
                child: Icon(
                  Icons.copy_rounded,
                  size: 15,
                  color: appTheme.primaryColor,
                ),
              ),
            ),
        ],
      ),
    );
  }
}
