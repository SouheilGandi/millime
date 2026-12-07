import 'dart:io';
import 'dart:typed_data';

import 'package:flutter/material.dart';
import 'package:millime/core/app_export.dart';
import 'package:millime/features/profile/compte_wallet/presentation/widgets/section_card.dart';
import 'package:millime/features/profile/fiche_client/widgets/documents_section.dart';
import 'package:millime/features/profile/fiche_client/widgets/info_row.dart';
import 'package:millime/features/profile/fiche_client/widgets/person_tab_bar.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';
import 'package:millime/models/docInY.dart';
import 'package:millime/features/profile/fiche_client/data.dart';
import 'package:millime/features/profile/fiche_client/provider/fiche_client_provider.dart';
import 'package:millime/features/profile/fiche_client/fiche_client_resume.dart';
import 'package:millime/widgets/app_bar/custom_app_bar_v2.dart';
import 'package:path_provider/path_provider.dart';
import 'package:pdf/pdf.dart';
import 'package:open_file/open_file.dart';

class FicheClientScreen extends StatefulWidget {
  const FicheClientScreen({super.key});

  static Widget builder(BuildContext context) {
    return ChangeNotifierProvider<FicheClientProvider>(
      create: (context) => FicheClientProvider(),
      child: const FicheClientScreen(),
    );
  }

  @override
  State<FicheClientScreen> createState() => _FicheClientScreenState();
}

class _FicheClientScreenState extends State<FicheClientScreen>
    with SingleTickerProviderStateMixin {
  late AnimationController _animController;
  late Animation<double> _fadeAnim;

  // 0 = Titulaire/Signataire  |  1 = Mandataire
  int _selectedTab = 0;

  @override
  void initState() {
    super.initState();
    _animController = AnimationController(
      vsync: this,
      duration: const Duration(milliseconds: 450),
    );
    _fadeAnim = CurvedAnimation(parent: _animController, curve: Curves.easeOut);
    WidgetsBinding.instance.addPostFrameCallback((_) {
      context.read<FicheClientProvider>().initialize(context);
      _animController.forward();
    });
  }

  @override
  void dispose() {
    _animController.dispose();
    super.dispose();
  }

  // ─── PDF ─────────────────────────────────────────────────────────────────────

  Future<void> _downloadPdf(BuildContext context) async {
    final provider = context.read<FicheClientProvider>();
    try {
      _showLoadingDialog(context);
      if (provider.docinys.isEmpty && !provider.isLoading) {
        await provider.refreshDocuments();
      }
      if (provider.isLoading) {
        await Future.delayed(const Duration(seconds: 2));
      }
      final data = CustomData(
        compte: provider.compte,
        docinys: provider.docinys,
        senario: provider.senario,
        devise: provider.deviseCode,
      );
      final bytes = await generateResume(PdfPageFormat.a4, data);
      if (context.mounted) {
        Navigator.pop(context);
      }
      final directory = await getExternalStorageDirectory();
      if (directory != null) {
        final file = File('${directory.path}/FicheClient.pdf');
        await file.writeAsBytes(bytes);
        if (context.mounted) {
          _showResultDialog(
            context,
            isSuccess: true,
            title: 'lbl_f_licitations'.tr,
            message: 'msg_inf_download'.tr,
          );
        }
        await OpenFile.open(file.path);
      }
    } catch (e) {
      if (context.mounted) Navigator.pop(context);
      if (context.mounted) {
        _showResultDialog(
          context,
          isSuccess: false,
          title: 'key_erreur'.tr,
          message: 'Error generating PDF. Please try again.',
        );
      }
    }
  }

  // ─── DIALOGS ─────────────────────────────────────────────────────────────────

  void _showLoadingDialog(BuildContext context) {
    showDialog(
      context: context,
      barrierDismissible: false,
      builder: (_) => Dialog(
        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(16)),
        child: Padding(
          padding: const EdgeInsets.symmetric(horizontal: 24, vertical: 20),
          child: Row(
            mainAxisSize: MainAxisSize.min,
            children: [
              SizedBox(
                width: 22,
                height: 22,
                child: CircularProgressIndicator(
                  strokeWidth: 2.5,
                  color: appTheme.primaryColor,
                ),
              ),
              const SizedBox(width: 16),
              Text(
                'Traitement en cours...',
                style: TextStyle(fontSize: 14, color: appTheme.black_900),
              ),
            ],
          ),
        ),
      ),
    );
  }

  void _showResultDialog(
    BuildContext context, {
    required bool isSuccess,
    required String title,
    required String message,
  }) {
    showDialog(
      context: context,
      builder: (_) => Dialog(
        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(20)),
        child: Padding(
          padding: const EdgeInsets.all(28),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              Container(
                width: 60,
                height: 60,
                decoration: BoxDecoration(
                  color: (isSuccess ? Colors.green : appTheme.errorColor)
                      .withValues(alpha: 0.1),
                  shape: BoxShape.circle,
                ),
                child: Icon(
                  isSuccess
                      ? Icons.check_circle_outline_rounded
                      : Icons.error_outline_rounded,
                  color: isSuccess ? Colors.green : appTheme.errorColor,
                  size: 30,
                ),
              ),
              const SizedBox(height: 16),
              Text(
                title,
                style: TextStyle(
                  fontSize: 16,
                  fontWeight: FontWeight.w700,
                  color: isSuccess ? appTheme.black_900 : appTheme.errorColor,
                ),
              ),
              const SizedBox(height: 8),
              Text(
                message,
                textAlign: TextAlign.center,
                style: TextStyle(fontSize: 13, color: appTheme.greyCustom),
              ),
              const SizedBox(height: 24),
              SizedBox(
                width: double.infinity,
                child: ElevatedButton(
                  onPressed: () => Navigator.pop(context),
                  style: ElevatedButton.styleFrom(
                    backgroundColor: appTheme.primaryColor,
                    foregroundColor: Colors.white,
                    elevation: 0,
                    padding: const EdgeInsets.symmetric(vertical: 13),
                    shape: RoundedRectangleBorder(
                      borderRadius: BorderRadius.circular(12),
                    ),
                  ),
                  child: Text('key_fermer'.tr),
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }

  void _showImageDialog(BuildContext context, Uint8List imageBytes) {
    showDialog(
      context: context,
      builder: (_) => Dialog(
        backgroundColor: Colors.transparent,
        insetPadding: const EdgeInsets.all(20),
        child: Stack(
          alignment: Alignment.center,
          children: [
            Container(
              decoration: BoxDecoration(
                borderRadius: BorderRadius.circular(16),
                color: Colors.white.withValues(alpha: 0.75),
              ),
              child: ClipRRect(
                borderRadius: BorderRadius.circular(16),
                child: InteractiveViewer(
                  minScale: 0.8,
                  maxScale: 4.0,
                  child: Image.memory(imageBytes, fit: BoxFit.contain),
                ),
              ),
            ),
            Positioned(
              top: 10,
              right: 10,
              child: GestureDetector(
                onTap: () => Navigator.pop(context),
                child: Container(
                  width: 34,
                  height: 34,
                  decoration: BoxDecoration(
                    color: Colors.black.withValues(alpha: 0.55),
                    shape: BoxShape.circle,
                  ),
                  child: const Icon(
                    Icons.close_rounded,
                    color: Colors.white,
                    size: 18,
                  ),
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }

  // ─── BUILD ───────────────────────────────────────────────────────────────────

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: appTheme.backgroundColor,
      appBar: CustomAppBarV2(title: "key_fiche_client".tr),
      body: Consumer<FicheClientProvider>(
        builder: (context, provider, _) {
          if (provider.isLoading) {
            return Center(
              child: CircularProgressIndicator(color: appTheme.primaryColor),
            );
          }

          final bool hasMandataire = provider.senario != "1";

          return FadeTransition(
            opacity: _fadeAnim,
            child: Column(
              children: [
                // Tab switcher — only shown when mandataire exists
                if (hasMandataire) ...[
                  PersonTabBar(
                    selectedIndex: _selectedTab,
                    labels: [
                      provider.senario == '1'
                          ? 'lbl_titu_sign'.tr
                          : 'lbl_tutulaire'.tr,
                      'key_mandataire'.tr,
                    ],
                    onTabChanged: (i) => setState(() => _selectedTab = i),
                  ),
                  const SizedBox(height: 4),
                ],

                // Main content
                Expanded(
                  child: AnimatedSwitcher(
                    duration: const Duration(milliseconds: 260),
                    switchInCurve: Curves.easeOut,
                    switchOutCurve: Curves.easeIn,
                    child: hasMandataire
                        ? _buildPersonView(
                            key: ValueKey(_selectedTab),
                            provider: provider,
                            isMandataire: _selectedTab == 1,
                          )
                        : _buildPersonView(
                            key: const ValueKey('single'),
                            provider: provider,
                            isMandataire: false,
                          ),
                  ),
                ),
              ],
            ),
          );
        },
      ),
      bottomNavigationBar: _buildBottomBar(context),
    );
  }

  // ─── PERSON VIEW ─────────────────────────────────────────────────────────────

  Widget _buildPersonView({
    required Key key,
    required FicheClientProvider provider,
    required bool isMandataire,
  }) {
    final Map<String, String> infoMap = isMandataire
        ? provider.personnePMand
        : (provider.pppm == "pm"
              ? provider.personneMTitu
              : provider.personnePTitu);

    final List<DocInY> docs = isMandataire
        ? provider.docinyMand
        : provider.docinyTitu;

    return ListView(
      key: key,
      padding: const EdgeInsets.fromLTRB(16, 16, 16, 24),
      children: [
        // ── Identity ──────────────────────────────────────────────────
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

        // ── Wallet contact (titulaire, scenario 1) ────────────────────
        // if (!isMandataire && provider.senario == "1") ...[
        //   const SizedBox(height: 12),
        //   SectionCard(
        //     icon: Icons.manage_accounts_outlined,
        //     title: 'key_gestion_wallet'.tr,
        //     child: Column(
        //       children: [
        //         InfoRow(
        //           label: 'key_tel_wallet'.tr,
        //           value: provider.walletNoTelGestion ?? '',
        //         ),
        //         InfoRow(
        //           label: 'key_email_wallet'.tr,
        //           value: provider.walletEmailGestion ?? '',
        //         ),
        //       ],
        //     ),
        //   ),
        //   const SizedBox(height: 12),
        //   SectionCard(
        //     icon: Icons.security_outlined,
        //     title: 'key_recup_wallet'.tr,
        //     child: Column(
        //       children: [
        //         InfoRow(
        //           label: 'key_tel_wallet'.tr,
        //           value: provider.walletGesNoTelSecours ?? '',
        //         ),
        //         InfoRow(
        //           label: 'key_email_wallet'.tr,
        //           value: provider.walletEmailSecours ?? '',
        //         ),
        //       ],
        //     ),
        //   ),
        // ],

        // // ── Wallet contact (mandataire) ───────────────────────────────
        // if (isMandataire) ...[
        //   const SizedBox(height: 12),
        //   SectionCard(
        //     icon: Icons.manage_accounts_outlined,
        //     title: 'key_gestion_wallet'.tr,
        //     child: Column(
        //       children: [
        //         InfoRow(
        //           label: 'key_tel_mobile_gestion'.tr,
        //           value: provider.walletNoTelGestion ?? '',
        //         ),
        //         InfoRow(
        //           label: 'key_placeh_manag_email'.tr,
        //           value: provider.walletEmailGestion ?? '',
        //         ),
        //         InfoRow(
        //           label: 'key_tel_recup'.tr,
        //           value: provider.walletGesNoTelSecours ?? '',
        //         ),
        //         InfoRow(
        //           label: 'key_email_recup'.tr,
        //           value: provider.walletEmailSecours ?? '',
        //         ),
        //       ],
        //     ),
        //   ),
        // ],

        // ── Documents ─────────────────────────────────────────────────
        const SizedBox(height: 16),
        DocumentsSection(
          docs: docs,
          isLoading: provider.isDocumentsLoading,
          onImageTap: (bytes) => _showImageDialog(context, bytes),
        ),
      ],
    );
  }

  // ─── BOTTOM BAR ──────────────────────────────────────────────────────────────

  Widget _buildBottomBar(BuildContext context) {
    return Container(
      padding: const EdgeInsets.fromLTRB(16, 10, 16, 16),
      decoration: BoxDecoration(
        color: appTheme.white_A700,
        boxShadow: [
          BoxShadow(
            color: Colors.black.withValues(alpha: 0.06),
            blurRadius: 14,
            offset: const Offset(0, -3),
          ),
        ],
      ),
      child: SafeArea(
        child: Row(
          children: [
            Expanded(
              child: OutlinedButton.icon(
                onPressed: () => Navigator.pop(context),
                icon: const Icon(Icons.arrow_back_rounded, size: 17),
                label: Text('key_fermer'.tr),
                style: OutlinedButton.styleFrom(
                  foregroundColor: appTheme.primaryColor,
                  side: BorderSide(
                    color: appTheme.primaryColor.withValues(alpha: 0.6),
                  ),
                  padding: const EdgeInsets.symmetric(vertical: 13),
                  shape: RoundedRectangleBorder(
                    borderRadius: BorderRadius.circular(12),
                  ),
                ),
              ),
            ),
            const SizedBox(width: 12),
            Expanded(
              child: ElevatedButton.icon(
                onPressed: () => _downloadPdf(context),
                icon: const Icon(Icons.download_rounded, size: 17),
                label: Text('key_telecharger'.tr),
                style: ElevatedButton.styleFrom(
                  backgroundColor: appTheme.primaryColor,
                  foregroundColor: Colors.white,
                  elevation: 0,
                  padding: const EdgeInsets.symmetric(vertical: 13),
                  shape: RoundedRectangleBorder(
                    borderRadius: BorderRadius.circular(12),
                  ),
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }
}
