import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../../core/app_export.dart';
import 'provider/accordion_document_provider.dart';
import 'accordion_document_screen.dart'; // Import AccordionDocumentPage

class AccordionDocumentWrapperScreen extends StatefulWidget {
  const AccordionDocumentWrapperScreen({Key? key}) : super(key: key);

  static Widget builder(BuildContext context) {
    return ChangeNotifierProvider<AccordionDocumentProvider>(
      create: (context) => AccordionDocumentProvider(),
      child: AccordionDocumentWrapperScreen(),
    );
  }

  @override
  State<AccordionDocumentWrapperScreen> createState() => _AccordionDocumentWrapperScreenState();
}

class _AccordionDocumentWrapperScreenState extends State<AccordionDocumentWrapperScreen> {
  int _documentIndex = 0;
  String _lang = 'fr';
  bool _showApproval = true;
  bool _isInitialized = false;

  @override
  void didChangeDependencies() {
    super.didChangeDependencies();
    // Get arguments when dependencies are available - this is called after initState
    if (!_isInitialized) {
      final args = ModalRoute.of(context)?.settings.arguments as Map<String, dynamic>?;
      _documentIndex = args?['documentIndex'] ?? 0;
      _lang = args?['lang'] ?? 'fr';
      _showApproval = args?['showApproval'] ?? true;
      _isInitialized = true;
      
      // Also initialize the provider for any other components that need it
      WidgetsBinding.instance.addPostFrameCallback((_) {
        context.read<AccordionDocumentProvider>().initialize(_documentIndex, _lang, _showApproval);
      });
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: AccordionDocumentPage(
        _documentIndex,
        _lang,
        _showApproval,
      ),
    );
  }
}