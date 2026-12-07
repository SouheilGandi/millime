import 'dart:typed_data';
import 'package:flutter/material.dart';
import 'package:millime/theme/provider/dashboard_theme_provider.dart';

import '../core/app_export.dart';

class CustomAppBar extends StatelessWidget implements PreferredSizeWidget {
  const CustomAppBar({
    super.key,
    this.title,
    this.leadingIcon,
    this.onLeadingPressed,
    this.logoImagePath,
    this.notificationImagePath,
    this.profileImagePath,
    this.profileImageBytes,
    this.unreadNotificationsCount,
    this.onNotificationTap,
    this.onProfileTap,
    this.backgroundColor,
    this.titleTextStyle,
    this.height,
  });

  /// The title text to display in the app bar
  final String? title;

  /// Optional path to the leading icon (SVG/PNG)
  final String? leadingIcon;

  /// Callback function when leading icon is tapped
  final VoidCallback? onLeadingPressed;

  /// Path to the logo image (SVG supported)
  final String? logoImagePath;

  /// Path to the notification icon image
  final String? notificationImagePath;

  /// Path to the profile image
  final String? profileImagePath;

  /// Uint8List of profile image bytes (for dynamic avatar)
  final Uint8List? profileImageBytes;

  /// Number of unread notifications
  final int? unreadNotificationsCount;

  /// Callback function when notification icon is tapped
  final VoidCallback? onNotificationTap;

  /// Callback function when profile image is tapped
  final VoidCallback? onProfileTap;

  /// Background color of the app bar
  final Color? backgroundColor;

  /// Text style for the title text
  final TextStyle? titleTextStyle;

  /// Height of the app bar
  final double? height;

  @override
  Size get preferredSize => Size.fromHeight(height ?? 56.h);

  @override
  Widget build(BuildContext context) {
    return AppBar(
      backgroundColor: backgroundColor,
      elevation: 0,
      automaticallyImplyLeading: false,
      toolbarHeight: height ?? 56.h,
      title: _buildAppBarContent(),

      titleSpacing: leadingIcon != null ? 0 : 28.h,
      leading: leadingIcon != null ? _buildLeading() : null,
      //  title: title != null ? _buildTitle() : null,
      leadingWidth: leadingIcon != null ? 62.h : null,
    );
  }

  Widget _buildLeading() {
    return GestureDetector(
      onTap: onLeadingPressed,
      child: Container(
        margin: EdgeInsets.only(left: 28.h, bottom: 2.h),
        alignment: Alignment.bottomLeft,
        child: CustomImageView(
          imagePath: leadingIcon!,
          height: 12.h,
          width: 6.h,
          fit: BoxFit.contain,
        ),
      ),
    );
  }

  Widget _buildAppBarContent() {
    return Padding(
      padding: EdgeInsets.symmetric(horizontal: 22.h, vertical: 8.h),
      child: Row(
        mainAxisAlignment: MainAxisAlignment.center,
        crossAxisAlignment: CrossAxisAlignment.end,
        children: [
          if (logoImagePath != null) _buildLogoSection(),
          if (title != null) _buildTitleSection(),
          Spacer(),
          if (notificationImagePath != null) _buildNotificationSection(),
          if (profileImagePath != null || profileImageBytes != null)
            _buildProfileSection(),
        ],
      ),
    );
  }

  Widget _buildLogoSection() {
    return Container(
      margin: EdgeInsets.only(bottom: 4.h),
      child: CustomImageView(
        imagePath: logoImagePath!,
        height: 24.h,
        width: 38.h,
        fit: BoxFit.contain,
      ),
    );
  }

  Widget _buildTitleSection() {
    return Container(
      margin: EdgeInsets.only(left: 15.h, bottom: 4.h),
      child: Text(
        title ?? "MILLIME",
        style:
            titleTextStyle ??
            TextStyleHelper.instance.title18SemiBoldSyne.copyWith(
              letterSpacing: 2,
              height: 1.22,
            ),
      ),
    );
  }

  Widget _buildNotificationSection() {
    return GestureDetector(
      onTap: onNotificationTap,
      child: Container(
        margin: EdgeInsets.only(right: 10.h),
        child: Stack(
          children: [
            CustomImageView(
              //backgroundColor: appTheme.blue_gray_100,
              imagePath: notificationImagePath!,
              height: 25.h,
              width: 30.h,
              fit: BoxFit.contain,
              color: appTheme.primaryColor,
              margin: EdgeInsets.only(bottom: 4.h),
            ),
            if (unreadNotificationsCount != null &&
                unreadNotificationsCount! > 0)
              _buildNotificationsBadge(),
          ],
        ),
      ),
    );
  }

  Widget _buildNotificationsBadge() {
    return Positioned(
      top: 4.h,
      right: 0.h, // Shifted to the right of the bell icon
      child: Container(
        // 1. Use constraints to force a minimum size (circle shape)
        constraints: BoxConstraints(minWidth: 16.h, minHeight: 16.h),
        padding: EdgeInsets.symmetric(horizontal: 4.h, vertical: 2.h),
        decoration: BoxDecoration(
          color: appTheme.errorColor,
          // 2. High radius keeps it circular/pill-shaped
          borderRadius: BorderRadius.circular(10.h),
          border: Border.all(
            color: appTheme.whiteCustom,
            width: 1.5.h, // Slightly thinner border looks cleaner
          ),
        ),
        // 3. Center the text within the constraints
        child: Center(
          widthFactor: 1,
          heightFactor: 1,
          child: Text(
            unreadNotificationsCount! > 9
                ? '9+'
                : unreadNotificationsCount.toString(),
            textAlign: TextAlign.center,
            style: TextStyleHelper.instance.label10BoldManrope.copyWith(
              color: appTheme.whiteCustom,
              fontSize: 8.fSize,
              height: 1, // Removes extra line-height spacing
            ),
          ),
        ),
      ),
    );
  }

  Widget _buildProfileSection() {
    return GestureDetector(
      onTap: onProfileTap,
      child: Container(
        height: 34.h,
        width: 32.h,
        decoration: BoxDecoration(borderRadius: BorderRadius.circular(16.h)),
        child: ClipRRect(
          borderRadius: BorderRadius.circular(16.h),
          child: profileImageBytes != null
              ? Image.memory(
                  profileImageBytes!,
                  height: 34.h,
                  width: 32.h,
                  fit: BoxFit.cover,
                )
              : CustomImageView(
                  imagePath: profileImagePath!,
                  height: 34.h,
                  width: 32.h,
                  fit: BoxFit.cover,
                ),
        ),
      ),
    );
  }
}

                                // Consumer<DashboardThemeProvider>(
                                //   builder: (context, themeProvider, child) {
                                //     return ListTile(
                                //       leading: Container(
                                //         width: 42,
                                //         height: 40,
                                //         decoration: BoxDecoration(
                                //           borderRadius: BorderRadius.circular(
                                //             15,
                                //           ),
                                //           color: appTheme.overlayDark,
                                //         ),
                                //         child: Center(
                                //           child: CustomImageView(
                                //             imagePath: themeProvider.isDarkMode
                                //                 ? ImageConstant.imgDark
                                //                 : ImageConstant.imgLight,
                                //             height: 24,
                                //             width: 24,
                                //             color: appTheme.primaryColor,
                                //           ),
                                //         ),
                                //       ),
                                //       title: Text(
                                //         'key_mode'.tr,
                                //         style: TextStyle(
                                //           fontWeight: FontWeight.w500,
                                //           fontSize: 16.0,
                                //           color: appTheme.black_900,
                                //         ),
                                //       ),
                                //       subtitle: Text(
                                //         themeProvider.isDarkMode
                                //             ? 'key_mode_nuit'.tr
                                //             : 'key_mode_jour'.tr,
                                //         style: TextStyle(
                                //           color: appTheme.onSurfaceVariant,
                                //         ),
                                //       ),
                                //       trailing: Switch(
                                //         value: themeProvider.isDarkMode,
                                //         onChanged: (value) {
                                //           themeProvider.setDarkMode(value);
                                //           NavigatorService.pushNamedAndRemoveUntil(
                                //             AppRoutes.loginPassPinScreen,
                                //           );
                                //         },

                                //         activeThumbColor: appTheme.primaryColor,
                                //       ),
                                //     );
                                //   },
                                // ),