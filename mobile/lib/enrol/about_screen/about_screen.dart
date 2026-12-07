// lib/enrol/about_screen/about_screen.dart
// About screen showing app information

import 'package:flutter/material.dart';
import 'package:millime/core/app_export.dart';
import 'package:millime/core/build_info.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';

class AboutScreen extends StatelessWidget {
  static Widget builder(BuildContext context) {
    return const AboutScreen();
  }

  const AboutScreen({super.key});

  @override
  Widget build(BuildContext context) {
    final isRtl = AppLocalization.of().locale.languageCode == 'ar';
    
    // Format the about message with version
    String aboutMessage = "msg_apropos".tr;
    if (aboutMessage.contains('{{0}}')) {
      aboutMessage = aboutMessage.replaceAll('{{0}}', 'v$version $compilationDate');
    }
    
    return Scaffold(
      backgroundColor: appTheme.backgroundColor,
      appBar: AppBar(
        backgroundColor: appTheme.surfaceColor,
        elevation: 0,
        leading: IconButton(
          icon: Icon(
            isRtl ? Icons.arrow_forward : Icons.arrow_back,
            color: appTheme.onSurface,
          ),
          onPressed: () => Navigator.of(context).pop(),
        ),
        title: Text(
          "key_apropos".tr,
          style: TextStyle(
            color: appTheme.onSurface,
            fontSize: 20,
            fontWeight: FontWeight.w600,
          ),
        ),
        centerTitle: true,
      ),
      body: Container(
        color: appTheme.backgroundColor,
        width: double.maxFinite,
        padding: EdgeInsets.symmetric(horizontal: 20, vertical: 30),
        child: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            // App Icon
            Image.asset(
              ImageConstant.imgMillimeLogo,
              width: 70,
              height: 70,
            ),
            SizedBox(height: 30),
            // About message
            Expanded(
              child: SingleChildScrollView(
                child: Text(
                  aboutMessage,
                  style: TextStyle(
                    color: appTheme.onSurface,
                    fontSize: 14,
                    height: 1.5,
                  ),
                  textAlign: TextAlign.center,
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }
}
