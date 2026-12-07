import 'dart:async';
import 'dart:convert';
import 'dart:io';

import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:provider/provider.dart';
import 'package:millime/core/app_export.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';
import 'package:millime/providers/app_language_provider.dart';
import 'package:millime/widgets/custom_app_bar.dart';
import 'package:flutter_svg/flutter_svg.dart';
import 'package:path_provider/path_provider.dart';
import 'package:permission_handler/permission_handler.dart';
import 'package:printing/printing.dart';
import 'package:millime/core/utils/image_constant.dart';
import 'package:millime/enrol/gen_dialogues/gen_dialogues.dart';
import 'package:millime/widgets/custum_button.dart';

import 'provider/accordion_document_provider.dart';
import 'widgets/accordion_document_web_view_widget.dart';

class AccordionDocumentScreen extends StatefulWidget {
  const AccordionDocumentScreen({Key? key}) : super(key: key);

  static Widget builder(BuildContext context) {
    return ChangeNotifierProvider<AccordionDocumentProvider>(
      create: (context) => AccordionDocumentProvider(),
      child: AccordionDocumentScreen(),
    );
  }

  @override
  State<AccordionDocumentScreen> createState() =>
      _AccordionDocumentScreenState();
}

class _AccordionDocumentScreenState extends State<AccordionDocumentScreen> {
  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addPostFrameCallback((_) {
      context.read<AccordionDocumentProvider>().initialize(0, 'fr', true);
    });
  }

  @override
  Widget build(BuildContext context) {
    return Consumer<AccordionDocumentProvider>(
      builder: (context, provider, child) {
        return Scaffold(
          body: AccordionDocumentPage(
            provider.accordionDocumentModel.documentIndex ?? 0,
            provider.accordionDocumentModel.lang ?? 'fr',
            provider.accordionDocumentModel.showReadAndApprouved ?? true,
          ),
        );
      },
    );
  }
}

/// Main page for displaying FAQ document with same structure as TermsConditionsScreenV2
class AccordionDocumentPage extends StatefulWidget {
  final int documentIndex;
  final String lang;
  final bool show_read_and_approuved;
  const AccordionDocumentPage(
    this.documentIndex,
    this.lang,
    this.show_read_and_approuved, {
    super.key,
  });

  @override
  AccordionDocumentPageState createState() => AccordionDocumentPageState();
}

class AccordionDocumentPageState extends State<AccordionDocumentPage> {
  bool collapseAll = true;
  List<bool> articleExpandedStates = [];
  int? articleCount;
  List articles = [];
  String title = '';
  String fileName = '';
  String iconName = 'help';
  bool _isDisposed = false;
  Timer? _debounceTimer;

  // PDF download state
  bool _isDownloadingPdf = false;
  String? _downloadingPdfTitle;

  // Fetch content from the json file
  Future<void> readJson(
    int documentIndex,
    String lang,
    bool show_read_and_approuved,
  ) async {
    try {
      final String response = await rootBundle.loadString(
        'assets/files/docs_$lang.json',
      );
      final data = await json.decode(response);

      if (data["documents"] == null || data["documents"].isEmpty) {
        throw Exception('No documents found in JSON');
      }

      if (documentIndex >= data["documents"].length) {
        throw Exception('Document index $documentIndex out of range');
      }

      setState(() {
        articles = data["documents"][documentIndex]["articles"] ?? [];
        title =
            data["documents"][documentIndex]["titre"] ?? "Document sans titre";
        fileName = data["documents"][documentIndex]["file"] ?? "";
        iconName = data["documents"][documentIndex]["icon"] ?? "help";
        articleCount = articles.length;
        // Initialize article expansion states - all closed initially
        articleExpandedStates = List.generate(
          articles.length,
          (index) => false,
        );
      });
    } catch (e) {
      setState(() {
        title = 'Erreur de chargement';
        articles = [];
        articleCount = 0;
        articleExpandedStates = [];
      });
    }
  }

  @override
  void initState() {
    super.initState();
    readJson(widget.documentIndex, widget.lang, widget.show_read_and_approuved);
  }

  @override
  void dispose() {
    _isDisposed = true;
    _debounceTimer?.cancel();
    super.dispose();
  }

  void toggleArticleExpansion(int articleIndex) {
    if (_isDisposed) return;
    setState(() {
      articleExpandedStates[articleIndex] =
          !articleExpandedStates[articleIndex];
    });
  }

  void _toggleCollapseAll() {
    if (_isDisposed) return;
    setState(() {
      collapseAll = !collapseAll;
      for (int i = 0; i < articleExpandedStates.length; i++) {
        articleExpandedStates[i] = !collapseAll;
      }
    });
  }

  // PDF Methods
  Future<Uint8List> _loadPdfFromAssets(String pdfFilename) async {
    String pdfPath = 'assets/files/pdfs/$pdfFilename';
    final ByteData data = await rootBundle.load(pdfPath);
    return data.buffer.asUint8List();
  }

  Future<void> _downloadPdfLocally(
    String pdfFilename,
    String documentTitle,
  ) async {
    if (_isDownloadingPdf) return;

    try {
      setState(() {
        _isDownloadingPdf = true;
        _downloadingPdfTitle = documentTitle;
      });

      if (Platform.isAndroid) {
        PermissionStatus storageStatus = await Permission.storage.status;
        PermissionStatus manageStatus =
            await Permission.manageExternalStorage.status;

        if (!storageStatus.isGranted && !manageStatus.isGranted) {
          if (storageStatus.isDenied || storageStatus.isPermanentlyDenied) {
            storageStatus = await Permission.storage.request();
          }
          if (!storageStatus.isGranted) {
            if (manageStatus.isDenied || manageStatus.isPermanentlyDenied) {
              manageStatus = await Permission.manageExternalStorage.request();
            }
          }
        }
      }

      final pdfBytes = await _loadPdfFromAssets(pdfFilename);

      Directory? directory;
      String filePath;
      bool savedToExternalStorage = false;

      if (Platform.isAndroid) {
        try {
          directory = Directory('/storage/emulated/0/Download');
          if (await directory.exists()) {
            filePath = '${directory.path}/$documentTitle.pdf';
            savedToExternalStorage = true;
          } else {
            directory = await getApplicationDocumentsDirectory();
            filePath = '${directory.path}/$documentTitle.pdf';
          }
        } catch (e) {
          directory = await getApplicationDocumentsDirectory();
          filePath = '${directory.path}/$documentTitle.pdf';
        }
      } else if (Platform.isIOS) {
        directory = await getApplicationDocumentsDirectory();
        filePath = '${directory.path}/$documentTitle.pdf';
      } else {
        throw Exception('key_unsupported_platform'.tr);
      }

      final file = File(filePath);
      await file.writeAsBytes(pdfBytes);

      if (mounted) {
        String locationMessage;
        if (Platform.isAndroid) {
          locationMessage = savedToExternalStorage
              ? 'key_downloaded_to_downloads_folder'.tr
              : 'key_downloaded_to_app_documents_android'.tr;
        } else {
          locationMessage = 'key_downloaded_to_app_documents'.tr;
        }

        showDialog(
          context: context,
          builder: (context) => GenDialogues(
            iconPath: "${ImageConstant.basePath}success-icon.svg",
            title: 'key_congratulations'.tr,
            message: ' $locationMessage',
            width: 335.h,
            height: 264.h,
            buttons: [
              CustomButton(
                text: 'key_close'.tr,
                width: double.infinity,
                onPressed: () => Navigator.of(context).pop(),
              ),
            ],
          ),
        );
      }
    } catch (e) {
      if (mounted) {
        showDialog(
          context: context,
          builder: (context) => GenDialogues(
            iconPath: "${ImageConstant.basePath}fail-icon.svg",
            title: 'key_error'.tr,
            message: '${'key_download_error'.tr}: ${e.toString()}',
            width: 335.h,
            height: 264.h,
            buttons: [
              CustomButton(
                text: 'key_close'.tr,
                width: double.infinity,
                onPressed: () => Navigator.of(context).pop(),
              ),
            ],
          ),
        );
      }
    } finally {
      if (mounted) {
        setState(() {
          _isDownloadingPdf = false;
          _downloadingPdfTitle = null;
        });
      }
    }
  }

  Future<void> _sharePdf(String pdfFilename, String documentTitle) async {
    try {
      final pdfBytes = await _loadPdfFromAssets(pdfFilename);
      await Printing.sharePdf(bytes: pdfBytes, filename: '$documentTitle.pdf');
    } catch (e) {
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(
            content: Text('${'key_share_pdf_error'.tr}: ${e.toString()}'),
            backgroundColor: Colors.red,
            duration: const Duration(seconds: 5),
          ),
        );
      }
    }
  }

  Widget _getIconFromName(String iconName, {double? size, Color? color}) {
    if (iconName.toLowerCase().endsWith('.svg')) {
      final svgPath = '${ImageConstant.basePath}$iconName';
      return SvgPicture.asset(
        svgPath,
        width: size ?? 20.h,
        height: size ?? 20.h,
        color: color ?? appTheme.cyan_900,
      );
    }

    IconData iconData;
    switch (iconName.toLowerCase()) {
      case 'description':
        iconData = Icons.description;
        break;
      case 'shield':
        iconData = Icons.shield;
        break;
      case 'help':
        iconData = Icons.help_outline;
        break;
      default:
        iconData = Icons.help_outline;
    }

    return Icon(
      iconData,
      size: size ?? 20.h,
      color: color ?? appTheme.cyan_900,
    );
  }

  @override
  Widget build(BuildContext context) {
    return Consumer<AppLanguageProvider>(
      builder: (context, languageProvider, child) {
        // Show loading indicator if data is not loaded yet
        if (articles.isEmpty && title.isEmpty) {
          return Scaffold(
            appBar: CustomAppBar(),
            body: Center(
              child: Column(
                mainAxisAlignment: MainAxisAlignment.center,
                children: [
                  CircularProgressIndicator(
                    valueColor: AlwaysStoppedAnimation<Color>(
                      appTheme.cyan_900,
                    ),
                  ),
                  SizedBox(height: 16.h),
                  Text(
                    'key_loading_documents'.tr,
                    style: TextStyleHelper.instance.body14RegularSyne.copyWith(
                      color: appTheme.gray_600,
                      fontSize: 12.fSize,
                    ),
                  ),
                ],
              ),
            ),
          );
        }

        return Scaffold(
          appBar: (widget.show_read_and_approuved)
              ? CustomAppBar()
              : AppBar(
                  actions: [
                    Container(
                      margin: EdgeInsets.only(right: 16.h),
                      child: Row(
                        mainAxisSize: MainAxisSize.min,
                        children: [
                          GestureDetector(
                            onTap: _toggleCollapseAll,
                            child: AnimatedContainer(
                              duration: Duration(milliseconds: 200),
                              width: 50.h,
                              height: 26.h,
                              decoration: BoxDecoration(
                                borderRadius: BorderRadius.circular(13.h),
                                color: collapseAll
                                    ? appTheme.whiteCustom.withOpacity(0.3)
                                    : appTheme.whiteCustom,
                                border: Border.all(
                                  color: appTheme.whiteCustom.withOpacity(0.5),
                                  width: 1.h,
                                ),
                              ),
                              child: Stack(
                                children: [
                                  AnimatedPositioned(
                                    duration: Duration(milliseconds: 200),
                                    curve: Curves.easeInOut,
                                    left: collapseAll ? 2.h : 26.h,
                                    top: 2.h,
                                    child: Container(
                                      width: 22.h,
                                      height: 22.h,
                                      decoration: BoxDecoration(
                                        shape: BoxShape.circle,
                                        color: collapseAll
                                            ? appTheme.whiteCustom
                                            : appTheme.primaryColor,
                                        boxShadow: [
                                          BoxShadow(
                                            color: appTheme.black_900
                                                .withOpacity(0.2),
                                            blurRadius: 4.h,
                                            offset: Offset(0, 2.h),
                                          ),
                                        ],
                                      ),
                                      child: Icon(
                                        collapseAll
                                            ? Icons.visibility_off
                                            : Icons.visibility,
                                        color: collapseAll
                                            ? appTheme.primaryColor
                                            : appTheme.whiteCustom,
                                        size: 14.h,
                                      ),
                                    ),
                                  ),
                                ],
                              ),
                            ),
                          ),
                        ],
                      ),
                    ),
                  ],
                  backgroundColor: appTheme.primaryColor,
                  elevation: 2,
                  title: Text(
                    title,
                    style: TextStyle(
                      color: appTheme.whiteCustom,
                      fontWeight: FontWeight.w600,
                      fontSize: 18.fSize,
                    ),
                  ),
                ),
          body: SingleChildScrollView(
            padding: EdgeInsets.all(20.h),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                // Document Section - Same structure as TermsConditionsScreenV2
                _buildDocumentSection(context, languageProvider),
                SizedBox(height: 20.h),
              ],
            ),
          ),
        );
      },
    );
  }

  Widget _buildDocumentSection(
    BuildContext context,
    AppLanguageProvider languageProvider,
  ) {
    return Container(
      margin: EdgeInsets.only(bottom: 16.h),
      padding: EdgeInsets.all(16.h),
      decoration: BoxDecoration(
        color: appTheme.white_A700,
        borderRadius: BorderRadius.circular(15.h),
        border: Border.all(color: appTheme.borderColor, width: 1.h),
        boxShadow: [
          BoxShadow(
            color: appTheme.black_900.withValues(alpha: .05),
            blurRadius: 8.h,
            offset: Offset(0, 2.h),
          ),
        ],
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          // Document Title with Icon - Same as TermsConditionsScreenV2
          Row(
            children: [
              Container(
                padding: EdgeInsets.all(10.h),
                decoration: BoxDecoration(
                  color: appTheme.customLightGray,
                  borderRadius: BorderRadius.circular(8.h),
                ),
                child: _getIconFromName(iconName),
              ),
              SizedBox(width: 12.h),
              Expanded(
                child: Text(
                  title,
                  style: TextStyleHelper.instance.title16SemiBoldManrope
                      .copyWith(color: appTheme.black_900, fontSize: 14.fSize),
                  textAlign: languageProvider.isRTL
                      ? TextAlign.right
                      : TextAlign.left,
                ),
              ),
            ],
          ),
          SizedBox(height: 16.h),

          // Articles - Same as TermsConditionsScreenV2 _buildArticleItem
          if (articles.isNotEmpty)
            Column(
              children: articles.asMap().entries.map<Widget>((entry) {
                int articleIndex = entry.key;
                dynamic article = entry.value;
                return _buildArticleItem(
                  context,
                  articleIndex,
                  article,
                  languageProvider,
                );
              }).toList(),
            ),

          SizedBox(height: 16.h),

          // Download and Share buttons (NO checkbox for FAQ)
          Row(
            children: [
              const Spacer(),
              // Download button
              InkWell(
                onTap: () {
                  if (fileName.isNotEmpty) {
                    _downloadPdfLocally(fileName, title);
                  } else {
                    ScaffoldMessenger.of(context).showSnackBar(
                      SnackBar(
                        content: Text('key_no_pdf_available'.tr),
                        backgroundColor: Colors.orange,
                      ),
                    );
                  }
                },
                child: Container(
                  padding: EdgeInsets.all(6.h),
                  decoration: BoxDecoration(
                    color: _isDownloadingPdf && _downloadingPdfTitle == title
                        ? appTheme.gray_300
                        : appTheme.customLightGray,
                    borderRadius: BorderRadius.circular(6.h),
                  ),
                  child: _isDownloadingPdf && _downloadingPdfTitle == title
                      ? SizedBox(
                          width: 21.h,
                          height: 22.h,
                          child: CircularProgressIndicator(
                            strokeWidth: 2,
                            valueColor: AlwaysStoppedAnimation<Color>(
                              appTheme.primaryColor,
                            ),
                          ),
                        )
                      : _getIconFromName(
                          'download.svg',
                          size: 12.h,
                          color: appTheme.primaryColor,
                        ),
                ),
              ),
              SizedBox(width: 8.h),
              // Share button
              InkWell(
                onTap: () {
                  if (fileName.isNotEmpty) {
                    _sharePdf(fileName, title);
                  } else {
                    ScaffoldMessenger.of(context).showSnackBar(
                      SnackBar(
                        content: Text('key_no_pdf_available'.tr),
                        backgroundColor: Colors.orange,
                      ),
                    );
                  }
                },
                child: Container(
                  padding: EdgeInsets.all(6.h),
                  decoration: BoxDecoration(
                    color: appTheme.customLightGray,
                    borderRadius: BorderRadius.circular(6.h),
                  ),
                  child: _getIconFromName(
                    'share.svg',
                    size: 12.h,
                    color: appTheme.primaryColor,
                  ),
                ),
              ),
            ],
          ),
        ],
      ),
    );
  }

  // Same as TermsConditionsScreenV2 _buildArticleItem
  Widget _buildArticleItem(
    BuildContext context,
    int articleIndex,
    dynamic article,
    AppLanguageProvider languageProvider,
  ) {
    final isExpanded = articleIndex < articleExpandedStates.length
        ? articleExpandedStates[articleIndex]
        : false;

    return Container(
      margin: EdgeInsets.only(bottom: 10.h),
      constraints: BoxConstraints(minHeight: 50.h),
      decoration: BoxDecoration(
        color: appTheme.gray_300,
        borderRadius: BorderRadius.circular(8.h),
        boxShadow: [
          BoxShadow(
            color: appTheme.black_900.withValues(alpha: 0.03),
            blurRadius: 4.h,
            offset: Offset(0, 1.h),
          ),
        ],
      ),
      child: Column(
        children: [
          InkWell(
            onTap: () {
              toggleArticleExpansion(articleIndex);
            },
            borderRadius: BorderRadius.circular(8.h),
            child: Padding(
              padding: EdgeInsets.symmetric(horizontal: 12.h, vertical: 10.h),
              child: Row(
                children: [
                  Expanded(
                    child: Text(
                      article["titre"] ?? "Article ${articleIndex + 1}",
                      style: TextStyleHelper.instance.body14SemiBoldManrope
                          .copyWith(
                            color: appTheme.black_900,
                            fontSize: 12.fSize,
                          ),
                      textAlign: languageProvider.isRTL
                          ? TextAlign.right
                          : TextAlign.left,
                    ),
                  ),
                  Icon(
                    isExpanded
                        ? Icons.keyboard_arrow_up
                        : Icons.keyboard_arrow_down,
                    color: appTheme.black_900,
                    size: 20.h,
                  ),
                ],
              ),
            ),
          ),
          if (isExpanded)
            Container(
              padding: EdgeInsets.fromLTRB(16.h, 0, 16.h, 16.h),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    article["résumé"] ?? "",
                    style: TextStyleHelper.instance.label9BoldManrope.copyWith(
                      color: appTheme.black_900,
                      height: 1.5,
                    ),
                    textAlign: languageProvider.isRTL
                        ? TextAlign.right
                        : TextAlign.left,
                  ),
                  SizedBox(height: 12.h),
                  InkWell(
                    onTap: () {
                      // Construct the correct path based on language
                      String htmlFileName;
                      if (fileName.isNotEmpty) {
                        // Use the fileName from JSON if available
                        htmlFileName = fileName;
                      } else if (widget.lang == 'ar') {
                        // Fallback for Arabic
                        htmlFileName = 'faq_ar.html';
                      } else if (widget.lang == 'en') {
                        // Fallback for English
                        htmlFileName = 'faq_en.html';
                      } else {
                        // Default to French
                        htmlFileName = 'faq_fr.html';
                      }
                      final fullUrl = "assets/files/$htmlFileName";
                      final articleTitle = article["titre"] ?? title;
                      final ancre = article["ancre"];

                      Navigator.of(context).push(
                        MaterialPageRoute(
                          builder: (_) => AccordionDocumentWebViewWidget(
                            fullUrl,
                            articleTitle,
                            anchor: ancre,
                          ),
                        ),
                      );
                    },
                    borderRadius: BorderRadius.circular(20.h),
                    child: Container(
                      padding: EdgeInsets.symmetric(
                        horizontal: 16.h,
                        vertical: 8.h,
                      ),
                      decoration: BoxDecoration(
                        gradient: LinearGradient(
                          colors: [
                            appTheme.cyan_900.withValues(alpha: .1),
                            appTheme.cyan_900.withValues(alpha: .05),
                          ],
                          begin: Alignment.centerLeft,
                          end: Alignment.centerRight,
                        ),
                        borderRadius: BorderRadius.circular(20.h),
                        border: Border.all(
                          color: appTheme.cyan_900.withValues(alpha: .3),
                          width: 1.h,
                        ),
                      ),
                      child: Row(
                        mainAxisSize: MainAxisSize.min,
                        children: [
                          Icon(
                            Icons.article_outlined,
                            color: appTheme.cyan_900,
                            size: 16.h,
                          ),
                          SizedBox(width: 6.h),
                          Text(
                            'key_read_more'.tr,
                            style: TextStyleHelper.instance.label9BoldManrope
                                .copyWith(color: appTheme.cyan_900),
                          ),
                          SizedBox(width: 4.h),
                          Icon(
                            Icons.arrow_forward_ios,
                            color: appTheme.cyan_900,
                            size: 12.h,
                          ),
                        ],
                      ),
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
