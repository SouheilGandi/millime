import 'package:flutter/material.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';

/// Hero balance card at top of screen
class BalanceCard extends StatelessWidget {
  const BalanceCard({
    super.key,
    required this.balance,
    required this.currency,
    required this.decimalPlaces,
    required this.isVisible,
    required this.compteStatut,
    required this.statusColor,
    required this.onToggleVisibility,
  });

  final double? balance;
  final String currency;
  final int decimalPlaces;
  final bool isVisible;
  final String compteStatut;
  final Color statusColor;
  final VoidCallback onToggleVisibility;

  @override
  Widget build(BuildContext context) {
    return Container(
      width: double.infinity,
      padding: const EdgeInsets.fromLTRB(22, 22, 22, 24),
      decoration: BoxDecoration(
        borderRadius: BorderRadius.circular(20),
        gradient: LinearGradient(
          begin: const Alignment(0.3, -1.0),
          end: const Alignment(-0.3, 1.0),
          colors: [const Color(0xFF156778), const Color(0xFF228E91)],
        ),
        boxShadow: [
          BoxShadow(
            color: const Color(0xFF156778).withValues(alpha: 0.35),
            blurRadius: 20,
            offset: const Offset(0, 8),
          ),
        ],
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          // Header row
          Row(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            children: [
              Text(
                'key_solde'.tr,
                style: const TextStyle(
                  color: Colors.white70,
                  fontSize: 13,
                  fontWeight: FontWeight.w500,
                ),
              ),
              if (compteStatut.isNotEmpty)
                Container(
                  padding: const EdgeInsets.symmetric(
                    horizontal: 10,
                    vertical: 4,
                  ),
                  decoration: BoxDecoration(
                    color: Colors.white.withValues(alpha: 0.15),
                    borderRadius: BorderRadius.circular(20),
                    border: Border.all(
                      color: Colors.white.withValues(alpha: 0.3),
                    ),
                  ),
                  child: Text(
                    compteStatut,
                    style: const TextStyle(
                      color: Colors.white,
                      fontSize: 11,
                      fontWeight: FontWeight.w600,
                    ),
                  ),
                ),
            ],
          ),

          const SizedBox(height: 18),

          // Balance row
          Row(
            crossAxisAlignment: CrossAxisAlignment.end,
            children: [
              Expanded(
                child: isVisible
                    ? RichText(
                        text: TextSpan(
                          children: [
                            TextSpan(
                              text: balance != null
                                  ? balance!
                                        .toStringAsFixed(decimalPlaces)
                                        .split('.')[0]
                                  : '—',
                              style: const TextStyle(
                                color: Colors.white,
                                fontSize: 40,
                                fontWeight: FontWeight.w700,
                                letterSpacing: -1,
                                height: 1,
                              ),
                            ),
                            if (balance != null && decimalPlaces > 0)
                              TextSpan(
                                text:
                                    ',${balance!.toStringAsFixed(decimalPlaces).split('.')[1]}',
                                style: const TextStyle(
                                  color: Colors.white70,
                                  fontSize: 22,
                                  fontWeight: FontWeight.w500,
                                  height: 1.5,
                                ),
                              ),
                            TextSpan(
                              text: '  $currency',
                              style: const TextStyle(
                                color: Colors.white60,
                                fontSize: 16,
                                fontWeight: FontWeight.w500,
                                height: 2.2,
                              ),
                            ),
                          ],
                        ),
                      )
                    : Text(
                        '•••••• $currency',
                        style: const TextStyle(
                          color: Colors.white,
                          fontSize: 32,
                          fontWeight: FontWeight.w700,
                          letterSpacing: 2,
                          height: 1.2,
                        ),
                      ),
              ),
              GestureDetector(
                onTap: onToggleVisibility,
                child: Container(
                  width: 38,
                  height: 38,
                  decoration: BoxDecoration(
                    color: Colors.white.withValues(alpha: 0.15),
                    borderRadius: BorderRadius.circular(12),
                  ),
                  child: Icon(
                    isVisible ? Icons.visibility_off : Icons.visibility,
                    color: Colors.white,
                    size: 20,
                  ),
                ),
              ),
            ],
          ),
        ],
      ),
    );
  }
}
