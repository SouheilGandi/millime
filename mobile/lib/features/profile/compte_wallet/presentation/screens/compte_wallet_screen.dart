import 'dart:math';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:millime/core/app_export.dart';
import 'package:millime/features/profile/compte_wallet/presentation/widgets/balance_card.dart';
import 'package:millime/features/profile/compte_wallet/presentation/widgets/info_row.dart';
import 'package:millime/features/profile/compte_wallet/presentation/widgets/secret_info_row.dart';
import 'package:millime/features/profile/compte_wallet/presentation/widgets/section_card.dart';
import 'package:millime/features/profile/compte_wallet/presentation/widgets/status_badge.dart';
import 'package:millime/features/profile/fiche_client/provider/fiche_client_provider.dart';
import 'package:millime/features/profile/fiche_client/widgets/info_row.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';
import 'package:millime/widgets/app_bar/custom_app_bar_v2.dart';

//TODO add the name , last name and the phone number for the wallet and documents screens
class CompteWalletScreen extends StatefulWidget {
  const CompteWalletScreen({super.key});

  static Widget builder(BuildContext context) {
    return const CompteWalletScreen();
  }

  @override
  State<CompteWalletScreen> createState() => _CompteWalletScreenState();
}

class _CompteWalletScreenState extends State<CompteWalletScreen>
    with SingleTickerProviderStateMixin {
  late AnimationController _animController;
  late Animation<double> _fadeAnim;

  bool _balanceVisible = false;
  bool _ribVisible = false;

  @override
  void initState() {
    super.initState();
    _animController = AnimationController(
      vsync: this,
      duration: const Duration(milliseconds: 500),
    );
    _fadeAnim = CurvedAnimation(parent: _animController, curve: Curves.easeOut);
    _animController.forward();
  }

  @override
  void dispose() {
    _animController.dispose();
    super.dispose();
  }

  // ─── HELPERS ─────────────────────────────────────────────────────────────────

  String _insertCharacter(String input, List<int> positions, String char) {
    if (input.isEmpty) return '';
    String result = input;
    int offset = 0;
    for (int pos in positions) {
      if (pos + offset < result.length) {
        result =
            result.substring(0, pos + offset) +
            char +
            result.substring(pos + offset);
        offset++;
      }
    }
    return result;
  }

  Color _statusColor(String? status) {
    if (status == null) return Colors.grey;
    final s = status.toLowerCase();
    if (s.contains('actif') || s.contains('activ')) {
      return appTheme.successColor;
    }
    if (s.contains('bloqu') || s.contains('inactif')) {
      return appTheme.errorColor;
    }
    return appTheme.primaryColor;
  }

  void _copyToClipboard(BuildContext context, String value, String label) {
    Clipboard.setData(ClipboardData(text: value));
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(
        content: Row(
          children: [
            const Icon(
              Icons.check_circle_outline,
              color: Colors.white,
              size: 18,
            ),
            const SizedBox(width: 10),
            Text('$label copié', style: const TextStyle(fontSize: 13)),
          ],
        ),
        backgroundColor: appTheme.primaryColor,
        behavior: SnackBarBehavior.floating,
        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(10)),
        duration: const Duration(seconds: 2),
        margin: const EdgeInsets.fromLTRB(16, 0, 16, 16),
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    final authProvider = context.watch<AuthProvider>();
    final userAccount = authProvider.userAccount;
    final ficheClientProvider = context.watch<FicheClientProvider>();

    // Extract data from userAccount
    final wallet = userAccount?['wallet'];
    final compte = userAccount?['compte'] ?? userAccount;
    final niveauCompte = userAccount?['niveauCompte'];

    final String rib = _insertCharacter(
      compte?['compteRib']?.toString() ?? '',
      [2, 6, 19],
      ' ',
    );
    final String walletNo = _insertCharacter(
      wallet?['walletNo']?.toString() ?? '',
      [2, 5, 8],
      ' ',
    );
    final String ribRaw = compte?['compteRib']?.toString() ?? '';
    final String walletNoRaw = wallet?['walletNo']?.toString() ?? '';

    final String compteStatut = compte?['compteStatutDsg']?.toString() ?? '';
    final String walletStatut = wallet?['walletStatutDsg']?.toString() ?? '';
    final String walletType = wallet?['walletTypeDsg']?.toString() ?? '';
    final String niveauCode =
        niveauCompte?['niveauCompteCode']?.toString() ?? '';
    final String niveauDsg = niveauCompte?['niveauCompteDsg']?.toString() ?? '';

    final double? balance = authProvider.userAccount?['compteSolde'] != null
        ? (authProvider.userAccount!['compteSolde'] as num) /
              pow(10, authProvider.deviseNbrDec)
        : null;
    final String currency = authProvider.deviseCodeAlpha;
    final int decPlaces = authProvider.deviseNbrDec;
    final Map<String, String> infoMap = ficheClientProvider.pppm == "pm"
        ? ficheClientProvider.personneMTitu
        : ficheClientProvider.personnePTitu;

    return Scaffold(
      backgroundColor: appTheme.backgroundColor,
      appBar: CustomAppBarV2(title: 'key_compte_wallet'.tr),
      body: FadeTransition(
        opacity: _fadeAnim,
        child: ListView(
          padding: const EdgeInsets.fromLTRB(16, 16, 16, 32),
          children: [
            // ── Balance hero card ──────────────────────────────────────
            BalanceCard(
              balance: balance,
              currency: currency,
              decimalPlaces: decPlaces,
              isVisible: _balanceVisible,
              compteStatut: compteStatut,
              statusColor: _statusColor(compteStatut),
              onToggleVisibility: () =>
                  setState(() => _balanceVisible = !_balanceVisible),
            ),

            const SizedBox(height: 16),
            SectionCard(
              icon: Icons.badge_outlined,
              title: 'key_identite'.tr,
              child: Column(
                children: infoMap.entries
                    .where((e) => e.value.isNotEmpty)
                    .map((e) => InfoRow1(label: e.key, value: e.value))
                    .toList(),
              ),
            ),
            const SizedBox(height: 16),

            // ── Compte section ─────────────────────────────────────────
            SectionCard(
              icon: Icons.credit_card_outlined,
              title: 'key_compte_wallet'.tr,
              trailing: StatusBadge(
                label: compteStatut,
                color: _statusColor(compteStatut),
              ),
              child: Column(
                children: [
                  // RIB row with copy + show/hide
                  SecretInfoRow(
                    label: 'RIB',
                    rawValue: ribRaw,
                    maskedValue: ribRaw.isNotEmpty
                        ? '•••• •••• •••• ${ribRaw.substring(max(0, ribRaw.length - 4))}'
                        : '',
                    displayValue: rib,
                    isRevealed: _ribVisible,
                    onToggle: () => setState(() => _ribVisible = !_ribVisible),
                    onCopy: () => _copyToClipboard(context, ribRaw, 'RIB'),
                  ),
                  const SizedBox(height: 4),
                  InfoRow(
                    icon: Icons.layers_outlined,
                    label: 'key_niveau_compte'.tr,
                    value: niveauCode.isNotEmpty
                        ? '$niveauCode${niveauDsg.isNotEmpty ? '  —  $niveauDsg' : ''}'
                        : '—',
                  ),
                  InfoRow(
                    icon: Icons.attach_money_rounded,
                    label: 'Devise',
                    value: currency,
                  ),
                ],
              ),
            ),

            const SizedBox(height: 12),

            // ── Wallet section ─────────────────────────────────────────
            SectionCard(
              icon: Icons.account_balance_wallet_outlined,
              title: 'key_num_wallet'.tr,
              trailing: StatusBadge(
                label: walletStatut,
                color: _statusColor(walletStatut),
              ),
              child: Column(
                children: [
                  InfoRow(
                    icon: Icons.tag_rounded,
                    label: 'key_num_wallet'.tr,
                    value: walletNo.isNotEmpty ? walletNo : '—',
                    copyValue: walletNoRaw.isNotEmpty ? walletNoRaw : null,
                    onCopy: walletNoRaw.isNotEmpty
                        ? () => _copyToClipboard(
                            context,
                            walletNoRaw,
                            'Numéro wallet',
                          )
                        : null,
                  ),
                  if (walletType.isNotEmpty)
                    InfoRow(
                      icon: Icons.category_outlined,
                      label: 'Type',
                      value: walletType,
                    ),
                  InfoRow(
                    icon: Icons.phone_outlined,
                    label: 'key_tel_wallet'.tr,
                    value: wallet?['walletNoTelGestion']?.toString() ?? '—',
                  ),
                  InfoRow(
                    icon: Icons.email_outlined,
                    label: 'key_email_wallet'.tr,
                    value: wallet?['walletEmailGestion']?.toString() ?? '—',
                  ),
                ],
              ),
            ),

            const SizedBox(height: 12),
          ],
        ),
      ),
    );
  }
}
