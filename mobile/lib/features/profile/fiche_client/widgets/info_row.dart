import 'package:flutter/material.dart';
import 'package:millime/theme/theme_helper.dart';

/// Aligned key/value row
class InfoRow1 extends StatelessWidget {
  const InfoRow1({super.key, required this.label, required this.value});
  final String label;
  final String value;

  @override
  Widget build(BuildContext context) {
    if (value.isEmpty) return const SizedBox.shrink();
    return Padding(
      padding: const EdgeInsets.only(bottom: 9),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          SizedBox(
            width: 120,
            child: Text(
              label,
              style: TextStyle(
                fontSize: 12,
                color: appTheme.greyCustom,
                height: 1.4,
              ),
            ),
          ),
          const SizedBox(width: 8),
          Expanded(
            child: Text(
              value,
              style: TextStyle(
                fontSize: 13,
                fontWeight: FontWeight.w500,
                color: appTheme.black_900,
                height: 1.4,
              ),
            ),
          ),
        ],
      ),
    );
  }
}
