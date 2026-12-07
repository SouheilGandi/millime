import 'package:flutter/material.dart';
import 'package:millime/theme/theme_helper.dart';

/// Decorative header card — lock icon + subtitle
class HeaderCard extends StatelessWidget {
  const HeaderCard({super.key, required this.title, required this.description});

  final String title;
  final String description;

  @override
  Widget build(BuildContext context) {
    return Container(
      width: double.infinity,
      padding: const EdgeInsets.symmetric(vertical: 24, horizontal: 20),
      decoration: BoxDecoration(
        borderRadius: BorderRadius.circular(20),
        gradient: LinearGradient(
          begin: Alignment(0.3, -1.0),
          end: Alignment(-0.3, 1.0),
          colors: [appTheme.cyan_900, appTheme.teal_400],
        ),
        boxShadow: [
          BoxShadow(
            color: appTheme.cyan_900.withValues(alpha: 0.30),
            blurRadius: 18,
            offset: const Offset(0, 7),
          ),
        ],
      ),
      child: Row(
        children: [
          Container(
            width: 52,
            height: 52,
            decoration: BoxDecoration(
              color: appTheme.white_A700.withValues(alpha: 0.15),
              borderRadius: BorderRadius.circular(16),
            ),
            child: Icon(
              Icons.lock_outline_rounded,
              color: appTheme.white_A700,
              size: 26,
            ),
          ),
          const SizedBox(width: 16),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  // 'key_changer_mdp'.tr,
                  title,
                  style: TextStyle(
                    color: appTheme.white_A700,
                    fontSize: 15,
                    fontWeight: FontWeight.w700,
                  ),
                ),
                const SizedBox(height: 4),
                Text(
                  //'key_changer_mdp_description'.tr,
                  description,
                  style: TextStyle(
                    color: appTheme.white_A700.withValues(alpha: 0.75),
                    fontSize: 12,
                    height: 1.4,
                  ),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}
