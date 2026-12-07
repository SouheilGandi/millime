import 'dart:math';

import 'package:flutter/material.dart';
import 'package:millime/core/app_export.dart';
import 'package:millime/features/profile/compte_wallet/presentation/widgets/section_card.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';
import 'package:millime/widgets/app_bar/custom_app_bar_v2.dart';

class IndicateursScreen extends StatefulWidget {
  const IndicateursScreen({super.key});

  static Widget builder(BuildContext context) => const IndicateursScreen();

  @override
  State<IndicateursScreen> createState() => _IndicateursScreenState();
}

class _IndicateursScreenState extends State<IndicateursScreen> {
  Future<List<Map<String, dynamic>>>? _future;
  String? _futurePhone;

  Future<List<Map<String, dynamic>>> _futureFor(
    AuthProvider authProvider,
    String phone,
  ) {
    if (_future == null || _futurePhone != phone) {
      _futurePhone = phone;
      _future = authProvider.getIndicateursSummary(phone);
    }
    return _future!;
  }

  void _refresh() => setState(() => _future = null);

  String _labelForCode(String code) {
    switch (code) {
      case 'SOLDE':
        return 'key_solde'.tr;
      case 'SORTIE':
        return 'key_sortie'.tr;
      default:
        return code;
    }
  }

  num _asNum(Object? v) {
    if (v is num) return v;
    if (v is String) return num.tryParse(v) ?? 0;
    return 0;
  }

  String _fmt(num value, int decimalPlaces) {
    final scaled = value / pow(10, decimalPlaces);
    return scaled.toStringAsFixed(decimalPlaces);
  }

  @override
  Widget build(BuildContext context) {
    final authProvider = context.watch<AuthProvider>();
    final phone =
        authProvider.currentPhoneNumber ??
        authProvider.userAccount?['wallet']?['walletNoTelGestion']
            ?.toString() ??
        '';
    final currency = authProvider.deviseCodeAlpha;
    final decPlaces = authProvider.deviseNbrDec;

    final niveauCompte = authProvider.userAccount?['niveauCompte'];
    final niveauCode = niveauCompte?['niveauCompteCode']?.toString() ?? '';
    final niveauDsg = niveauCompte?['niveauCompteDsg']?.toString() ?? '';

    return Scaffold(
      backgroundColor: appTheme.backgroundColor,
      appBar: CustomAppBarV2(title: 'key_indicateur'.tr),
      body: RefreshIndicator(
        color: appTheme.primaryColor,
        onRefresh: () async {
          _refresh();
          await Future<void>.delayed(const Duration(milliseconds: 50));
        },
        child: ListView(
          physics: const AlwaysScrollableScrollPhysics(),
          padding: const EdgeInsets.fromLTRB(16, 16, 16, 32),
          children: [
            if (niveauCode.isNotEmpty || niveauDsg.isNotEmpty) ...[
              _NiveauCard(code: niveauCode, designation: niveauDsg),
              const SizedBox(height: 16),
            ],
            if (phone.isEmpty)
              _Message(text: 'Aucun wallet associé')
            else
              FutureBuilder<List<Map<String, dynamic>>>(
                future: _futureFor(authProvider, phone),
                builder: (context, snap) {
                  if (snap.connectionState == ConnectionState.waiting) {
                    return const Padding(
                      padding: EdgeInsets.symmetric(vertical: 60),
                      child: Center(
                        child: CircularProgressIndicator(strokeWidth: 2.5),
                      ),
                    );
                  }
                  final rows = snap.data ?? const <Map<String, dynamic>>[];
                  if (snap.hasError || rows.isEmpty) {
                    return _Message(
                      text: 'Aucun indicateur disponible',
                      onRetry: _refresh,
                    );
                  }
                  return SectionCard(
                    icon: Icons.bar_chart_rounded,
                    title: 'key_indicateur'.tr,
                    child: _IndicateursTable(
                      rows: rows,
                      currency: currency,
                      decimalPlaces: decPlaces,
                      labelFor: _labelForCode,
                      asNum: _asNum,
                      fmt: _fmt,
                    ),
                  );
                },
              ),
          ],
        ),
      ),
    );
  }
}

// ─────────────────────────────────────────────────────────────────────────────
// Niveau hero card
// ─────────────────────────────────────────────────────────────────────────────

class _NiveauCard extends StatelessWidget {
  const _NiveauCard({required this.code, required this.designation});

  final String code;
  final String designation;

  @override
  Widget build(BuildContext context) {
    return Container(
      width: double.infinity,
      padding: const EdgeInsets.fromLTRB(20, 18, 20, 18),
      decoration: BoxDecoration(
        borderRadius: BorderRadius.circular(20),
        gradient: const LinearGradient(
          begin: Alignment(0.3, -1.0),
          end: Alignment(-0.3, 1.0),
          colors: [Color(0xFF156778), Color(0xFF228E91)],
        ),
        boxShadow: [
          BoxShadow(
            color: Color(0xFF156778).withValues(alpha: 0.30),
            blurRadius: 16,
            offset: const Offset(0, 6),
          ),
        ],
      ),
      child: Row(
        children: [
          Container(
            width: 44,
            height: 44,
            decoration: BoxDecoration(
              color: Colors.white.withValues(alpha: 0.15),
              borderRadius: BorderRadius.circular(12),
            ),
            child: const Icon(
              Icons.shield_outlined,
              color: Colors.white,
              size: 22,
            ),
          ),
          const SizedBox(width: 14),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  'key_niveau_compte'.tr,
                  style: const TextStyle(
                    color: Colors.white70,
                    fontSize: 12,
                    fontWeight: FontWeight.w500,
                  ),
                ),
                const SizedBox(height: 3),
                Text(
                  designation.isNotEmpty ? designation : code,
                  style: const TextStyle(
                    color: Colors.white,
                    fontSize: 18,
                    fontWeight: FontWeight.w700,
                  ),
                ),
              ],
            ),
          ),
          if (code.isNotEmpty)
            Container(
              padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 6),
              decoration: BoxDecoration(
                color: Colors.white.withValues(alpha: 0.20),
                borderRadius: BorderRadius.circular(20),
                border: Border.all(
                  color: Colors.white.withValues(alpha: 0.30),
                ),
              ),
              child: Text(
                code,
                style: const TextStyle(
                  color: Colors.white,
                  fontSize: 13,
                  fontWeight: FontWeight.w700,
                  letterSpacing: 0.5,
                ),
              ),
            ),
        ],
      ),
    );
  }
}

// ─────────────────────────────────────────────────────────────────────────────
// Table inside SectionCard
// ─────────────────────────────────────────────────────────────────────────────

class _IndicateursTable extends StatelessWidget {
  const _IndicateursTable({
    required this.rows,
    required this.currency,
    required this.decimalPlaces,
    required this.labelFor,
    required this.asNum,
    required this.fmt,
  });

  final List<Map<String, dynamic>> rows;
  final String currency;
  final int decimalPlaces;
  final String Function(String code) labelFor;
  final num Function(Object?) asNum;
  final String Function(num value, int decimalPlaces) fmt;

  @override
  Widget build(BuildContext context) {
    final divider = appTheme.greyCustom.withValues(alpha: 0.12);

    return Table(
      columnWidths: const {
        0: FlexColumnWidth(1.0),
        1: FlexColumnWidth(1.4),
        2: FlexColumnWidth(1.4),
        3: FlexColumnWidth(1.4),
      },
      defaultVerticalAlignment: TableCellVerticalAlignment.middle,
      children: [
        // Header row
        TableRow(
          decoration: BoxDecoration(
            border: Border(bottom: BorderSide(color: divider)),
          ),
          children: [
            _headerCell(''),
            _headerCell('key_plafond'.tr),
            _headerCell('key_solde'.tr),
            _headerCell('key_possible'.tr, highlight: true),
          ],
        ),
        // Data rows
        for (int i = 0; i < rows.length; i++)
          TableRow(
            decoration: BoxDecoration(
              border: Border(
                bottom: i == rows.length - 1
                    ? BorderSide.none
                    : BorderSide(color: divider),
              ),
            ),
            children: _rowCells(rows[i]),
          ),
      ],
    );
  }

  Widget _headerCell(String text, {bool highlight = false}) {
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 12),
      child: Text(
        text,
        textAlign: TextAlign.right,
        style: TextStyle(
          fontSize: 12,
          fontWeight: FontWeight.w600,
          color: highlight ? appTheme.primaryColor : appTheme.greyCustom,
          letterSpacing: 0.2,
        ),
      ),
    );
  }

  List<Widget> _rowCells(Map<String, dynamic> row) {
    final code = (row['code'] ?? '').toString();
    final plafond = asNum(row['plafond']);
    final solde = asNum(row['solde']);
    final possible = (plafond - solde).clamp(0, plafond);

    Widget labelCell(String text) => Padding(
          padding: const EdgeInsets.symmetric(vertical: 16),
          child: Text(
            text,
            textAlign: TextAlign.left,
            style: TextStyle(
              fontSize: 15,
              fontWeight: FontWeight.w600,
              color: appTheme.black_900,
            ),
          ),
        );

    Widget valueCell(String text, {bool highlight = false}) => Padding(
          padding: const EdgeInsets.symmetric(vertical: 16),
          child: Text(
            text,
            textAlign: TextAlign.right,
            style: TextStyle(
              fontSize: 14,
              fontWeight: highlight ? FontWeight.w700 : FontWeight.w500,
              color: highlight ? appTheme.primaryColor : appTheme.black_900,
            ),
          ),
        );

    return [
      labelCell(labelFor(code)),
      valueCell(fmt(plafond, decimalPlaces)),
      valueCell(fmt(solde, decimalPlaces)),
      valueCell(fmt(possible, decimalPlaces), highlight: true),
    ];
  }
}

// ─────────────────────────────────────────────────────────────────────────────
// Empty / error message
// ─────────────────────────────────────────────────────────────────────────────

class _Message extends StatelessWidget {
  const _Message({required this.text, this.onRetry});

  final String text;
  final VoidCallback? onRetry;

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 48),
      child: Column(
        children: [
          Text(
            text,
            textAlign: TextAlign.center,
            style: TextStyle(fontSize: 15, color: appTheme.greyCustom),
          ),
          if (onRetry != null) ...[
            const SizedBox(height: 14),
            TextButton.icon(
              onPressed: onRetry,
              icon: const Icon(Icons.refresh_rounded, size: 18),
              label: Text('key_refresh'.tr),
              style: TextButton.styleFrom(
                foregroundColor: appTheme.primaryColor,
              ),
            ),
          ],
        ],
      ),
    );
  }
}
