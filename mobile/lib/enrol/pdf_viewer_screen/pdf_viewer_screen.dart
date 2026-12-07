import 'dart:typed_data';
import 'package:flutter/material.dart';
import 'package:millime/core/app_export.dart';
import 'package:printing/printing.dart';

/// PDF Viewer Screen - Displays PDF content directly in the app
class PdfViewerScreen extends StatefulWidget {
  final String title;
  final Uint8List pdfContent;

  const PdfViewerScreen({
    Key? key,
    required this.title,
    required this.pdfContent,
  }) : super(key: key);

  static Widget builder(BuildContext context, {required String title, required Uint8List pdfContent}) {
    return PdfViewerScreen(
      title: title,
      pdfContent: pdfContent,
    );
  }

  @override
  State<PdfViewerScreen> createState() => _PdfViewerScreenState();
}

class _PdfViewerScreenState extends State<PdfViewerScreen> {
  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: appTheme.surfaceColor,
      appBar: AppBar(
        backgroundColor: appTheme.primaryColor,
        title: Text(
          widget.title,
          style: TextStyle(
            color: appTheme.white_A700,
            fontWeight: FontWeight.bold,
          ),
        ),
        leading: IconButton(
          icon: Icon(Icons.arrow_back, color: appTheme.white_A700),
          onPressed: () => Navigator.pop(context),
        ),
      ),
      body: PdfPreview(
        build: (format) async => widget.pdfContent,
        canChangeOrientation: false,
        canChangePageFormat: false,
        canDebug: false,
        pdfFileName: '${widget.title}.pdf',
        loadingWidget: Center(
          child: CircularProgressIndicator(
            color: appTheme.primaryColor,
          ),
        ),
        onError: (context, error) => Center(
          child: Text(
            'Erreur lors du chargement du PDF',
            style: TextStyle(color: appTheme.errorColor),
          ),
        ),
      ),
    );
  }
}
