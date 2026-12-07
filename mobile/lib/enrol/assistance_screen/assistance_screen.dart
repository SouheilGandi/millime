// lib/enrol/assistance_screen/assistance_screen.dart
// Assistance screen showing contact information for customer support

import 'package:flutter/material.dart';
import 'package:millime/core/app_export.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';

class AssistanceScreen extends StatelessWidget {
  static Widget builder(BuildContext context) {
    return const AssistanceScreen();
  }

  const AssistanceScreen({super.key});

  @override
  Widget build(BuildContext context) {
    final isRtl = AppLocalization.of().locale.languageCode == 'ar';
    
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
          "key_assistance".tr,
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
            // Assistance message
            Expanded(
              child: SingleChildScrollView(
                child: Text(
                  "msg_assistance".tr,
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
