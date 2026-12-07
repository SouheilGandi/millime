// lib/profile/fiche_client/fiche_client_resume.dart
// PDF generation for Fiche Client

import 'dart:async';
import 'dart:convert';

import 'dart:typed_data';

import 'package:flutter/foundation.dart' show debugPrint;
import 'package:flutter/services.dart' show rootBundle;

import 'package:millime/core/utils/image_constant.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';
import 'package:millime/models/docInY.dart';

import 'package:pdf/pdf.dart';
import 'package:pdf/widgets.dart' as pw;
import 'package:printing/printing.dart';

import 'data.dart';

const PdfColor green = PdfColor.fromInt(0xff9ce5d0);
const PdfColor lightGreen = PdfColor.fromInt(0xffcdf1e7);

Future<Uint8List> generateResume(PdfPageFormat format, CustomData data) async {
  final doc = pw.Document(title: 'Fiche', author: 'Millime');

  final pageTheme = await _myPageTheme(format);

  Map<String, String> infos = {};
  Map<String, String> infosT = {};
  Map<String, String> infosM = {};

  if (data.senario == "2") {
    infosT = data.loadInfosfromCompte2(pppm: "pp", mandtitu: "titu");
    infosM = data.loadInfosfromCompte2(pppm: "pp", mandtitu: "mand");
  } else if (data.senario == "3") {
    infosT = data.loadInfosfromCompte2(pppm: "pm", mandtitu: "titu");
    infosM = data.loadInfosfromCompte2(pppm: "pp", mandtitu: "mand");
  } else {
    infosT = data.loadInfosfromCompte2(pppm: "pp", mandtitu: "titu");
  }

  List<DocInY> docinyTitu =
      data.docinys
          ?.where(
            (doc) => (data.senario != "3")
                ? doc.ppIdTitu != null
                : doc.pmIdTitu != null,
          )
          .toList() ??
      [];

  List<DocInY> docinyMand =
      data.docinys?.where((doc) => doc.ppIdMand != null).toList() ?? [];

  debugPrint('PDF Generation - Total docs: ${data.docinys?.length ?? 0}');
  debugPrint('PDF Generation - Titulaire docs: ${docinyTitu.length}');
  debugPrint('PDF Generation - Mandataire docs: ${docinyMand.length}');

  doc.addPage(
    pw.MultiPage(
      pageTheme: pageTheme,
      build: (pw.Context context) => [
        pw.Partitions(
          children: [
            pw.Partition(
              child: pw.Column(
                crossAxisAlignment: pw.CrossAxisAlignment.start,
                children: <pw.Widget>[
                  pw.Container(
                    padding: const pw.EdgeInsets.only(left: 30, bottom: 5),
                    child: pw.Column(
                      crossAxisAlignment: pw.CrossAxisAlignment.start,
                      children: <pw.Widget>[
                        pw.Text(
                          'key_fiche_client'.tr,
                          textScaleFactor: 2,
                          style: pw.Theme.of(context).defaultTextStyle.copyWith(
                            fontWeight: pw.FontWeight.bold,
                          ),
                        ),
                        pw.Padding(padding: const pw.EdgeInsets.only(top: 5)),
                        pw.Padding(padding: pw.EdgeInsets.zero),
                      ],
                    ),
                  ),
                  _Category(
                    title: data.senario == "1"
                        ? 'lbl_titu_sign'.tr
                        : 'lbl_tutulaire'.tr,
                  ),

                  // Display info in pairs
                  for (var i = 0; i < infosT.values.length - 1; i = i + 2)
                    pw.Row(
                      children: [
                        _Block2(value: infosT.values.toList()[i]),
                        _Block2(value: infosT.values.toList()[i + 1]),
                      ],
                    ),
                  if (infosT.values.length % 2 != 0)
                    _Block2(
                      value: infosT.values.toList()[infosT.values.length - 1],
                    ),

                  if (data.senario == "1")
                    _Block(
                      title: "key_gestion_wallet".tr,
                      value: data.compte['wallet']?['walletNoTelGestion'] ?? '',
                    ),
                  if (data.senario == "1")
                    _Block(
                      title: 'key_email'.tr,
                      value: data.compte['wallet']?['walletEmailGestion'] ?? '',
                    ),
                  if (data.senario == "1")
                    _Block(
                      title: "key_recup_wallet".tr,
                      value:
                          data.compte['wallet']?['walletGesNoTelSecours'] ?? '',
                    ),
                  if (data.senario == "1")
                    _Block(
                      title: 'key_email'.tr,
                      value: data.compte['wallet']?['walletEmailSecours'] ?? '',
                    ),
                  pw.SizedBox(height: 10),

                  // Documents for titulaire
                  pw.Row(
                    children: [
                      ...List.generate(
                        docinyTitu.length,
                        (indexTitu) => pw.Container(
                          width: 200,
                          height: 80,
                          color: lightGreen,
                          child: _buildDocImage(docinyTitu[indexTitu]),
                        ),
                      ),
                    ],
                  ),

                  // Mandataire section
                  if (data.senario != "1")
                    _Category(title: 'key_mandataire'.tr),
                  if (data.senario != "1")
                    for (var i = 0; i < infosM.values.length - 1; i = i + 2)
                      pw.Row(
                        children: [
                          _Block2(value: infosM.values.toList()[i]),
                          _Block2(value: infosM.values.toList()[i + 1]),
                        ],
                      ),
                  if (data.senario != "1")
                    if (infosM.values.length % 2 != 0)
                      _Block2(
                        value: infosM.values.toList()[infosM.values.length - 1],
                      ),

                  if (data.senario != "1")
                    _Block(
                      title: 'key_tap_y_num'.tr,
                      value: data.compte['wallet']?['walletNoTelGestion'] ?? '',
                    ),
                  if (data.senario != "1")
                    _Block(
                      title: 'key_tap_y_email'.tr,
                      value: data.compte['wallet']?['walletEmailGestion'] ?? '',
                    ),
                  if (data.senario != "1")
                    _Block(
                      title: 'key_tel_recup'.tr,
                      value:
                          data.compte['wallet']?['walletGesNoTelSecours'] ?? '',
                    ),
                  if (data.senario != "1")
                    _Block(
                      title: 'key_email_recup'.tr,
                      value: data.compte['wallet']?['walletEmailSecours'] ?? '',
                    ),
                  pw.SizedBox(height: 10),

                  if (data.senario != "1")
                    pw.Row(
                      children: [
                        ...List.generate(
                          docinyMand.length,
                          (index) => pw.Container(
                            width: 200,
                            height: 80,
                            color: lightGreen,
                            child: _buildDocImage(docinyMand[index]),
                          ),
                        ),
                        pw.SizedBox(width: 5),
                      ],
                    ),

                  _Category(title: 'key_copmte_wallet'.tr),

                  pw.Row(
                    children: [
                      _Block(
                        title: 'key_rib_relevé1'.tr,
                        value: data.compte['compteRib'] ?? '',
                      ),
                      _Block(
                        title: 'key_devise'.tr,
                        value: (data.devise ?? "TND"),
                      ),
                      _Block(
                        title: 'key_level'.tr,
                        value:
                            data.compte['niveauCompte']?['niveauCompteCode'] ??
                            '',
                      ),
                      _Block(
                        title: 'key_statut'.tr,
                        value:
                            data.compte['statutCompte']?['statutCompteDsg'] ??
                            '',
                      ),
                    ],
                  ),
                  pw.Row(
                    children: [
                      _Block(
                        title: 'key_num_wallet'.tr,
                        value: data.compte['wallet']?['walletNo'] ?? '',
                      ),
                      _Block(
                        title: 'key_type_wallet'.tr,
                        value:
                            data.compte['wallet']?['typeWallet']?['typeWalletDsg'] ??
                            '',
                      ),
                      _Block(
                        title: 'key_statut'.tr,
                        value:
                            data.compte['wallet']?['statutWallet']?['statutWalletDsg'] ??
                            '',
                      ),
                    ],
                  ),
                ],
              ),
            ),
          ],
        ),
      ],
    ),
  );

  return doc.save();
}

pw.Widget _buildDocImage(DocInY doc) {
  try {
    final imageScan = doc.docInYImageScan;
    debugPrint(
      'Building doc image - docInId: ${doc.docInId}, has image: ${imageScan != null && imageScan.isNotEmpty}',
    );
    if (imageScan != null && imageScan.isNotEmpty) {
      final bytes = base64.decode(imageScan);
      debugPrint('Decoded ${bytes.length} bytes for document ${doc.docInId}');
      return pw.Image(pw.MemoryImage(bytes), width: 180, height: 70);
    }
  } catch (e) {
    debugPrint('Error building doc image: $e');
  }
  return pw.Container(
    width: 180,
    height: 70,
    color: PdfColors.grey300,
    child: pw.Center(
      child: pw.Text('No Image', style: const pw.TextStyle(fontSize: 10)),
    ),
  );
}

Future<pw.PageTheme> _myPageTheme(PdfPageFormat format) async {
  bool rtl = false;
  try {
    rtl = AppLocalization.of().locale.languageCode == 'ar';
  } catch (e) {
    rtl = false;
  }

  format = format.applyMargin(
    left: 2.0 * PdfPageFormat.cm,
    top: 1.0 * PdfPageFormat.cm,
    right: 2.0 * PdfPageFormat.cm,
    bottom: 1.0 * PdfPageFormat.cm,
  );

  return pw.PageTheme(
    textDirection: rtl ? pw.TextDirection.rtl : pw.TextDirection.ltr,
    pageFormat: format,
    theme: pw.ThemeData.withFont(
      base: await PdfGoogleFonts.notoNaskhArabicRegular(),
      bold: await PdfGoogleFonts.notoNaskhArabicRegular(),
      icons: await PdfGoogleFonts.materialIcons(),
    ),
    buildBackground: (pw.Context context) {
      return pw.FullPage(ignoreMargins: true);
    },
  );
}

class _Block extends pw.StatelessWidget {
  _Block({this.title, this.value, this.icon});

  final String? title;
  final String? value;
  final pw.IconData? icon;

  @override
  pw.Widget build(pw.Context context) {
    return pw.Column(
      crossAxisAlignment: pw.CrossAxisAlignment.start,
      children: <pw.Widget>[
        pw.Row(
          crossAxisAlignment: pw.CrossAxisAlignment.start,
          children: <pw.Widget>[
            pw.Container(
              width: 6,
              height: 6,
              margin: const pw.EdgeInsets.only(top: 5.5, left: 2, right: 5),
              decoration: const pw.BoxDecoration(
                color: green,
                shape: pw.BoxShape.circle,
              ),
            ),
            pw.Text(
              title ?? "",
              style: pw.Theme.of(
                context,
              ).defaultTextStyle.copyWith(fontWeight: pw.FontWeight.bold),
            ),
            pw.SizedBox(width: 10),
            pw.Text(value ?? ""),
            if (icon != null) pw.Icon(icon!, color: lightGreen, size: 18),
          ],
        ),
      ],
    );
  }
}

class _Category extends pw.StatelessWidget {
  _Category({required this.title});

  final String title;

  @override
  pw.Widget build(pw.Context context) {
    return pw.Container(
      decoration: const pw.BoxDecoration(
        color: lightGreen,
        borderRadius: pw.BorderRadius.all(pw.Radius.circular(6)),
      ),
      margin: const pw.EdgeInsets.only(bottom: 10, top: 20),
      padding: const pw.EdgeInsets.fromLTRB(10, 4, 10, 4),
      child: pw.Text(title, textScaleFactor: 1.5),
    );
  }
}

class _Block2 extends pw.StatelessWidget {
  _Block2({this.value, this.icon});

  final String? value;
  final pw.IconData? icon;

  @override
  pw.Widget build(pw.Context context) {
    return pw.Column(
      crossAxisAlignment: pw.CrossAxisAlignment.start,
      children: <pw.Widget>[
        pw.Row(
          crossAxisAlignment: pw.CrossAxisAlignment.start,
          children: <pw.Widget>[
            pw.Container(
              width: 6,
              height: 6,
              margin: const pw.EdgeInsets.only(top: 5.5, left: 2, right: 5),
              decoration: const pw.BoxDecoration(
                color: green,
                shape: pw.BoxShape.circle,
              ),
            ),
            pw.Text(value ?? ""),
            if (icon != null) pw.Icon(icon!, color: lightGreen, size: 18),
          ],
        ),
      ],
    );
  }
}
