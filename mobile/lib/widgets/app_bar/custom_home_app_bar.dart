import 'package:flutter/material.dart';
import 'package:millime/core/app_export.dart';
import 'package:millime/theme/provider/dashboard_theme_provider.dart';

//todo add dark/light mode toggle
class CustomHomeAppBar extends StatelessWidget implements PreferredSizeWidget {
  const CustomHomeAppBar({super.key, this.unreadNotificationsCount});
  final int? unreadNotificationsCount;

  @override
  Widget build(BuildContext context) {
    return AppBar(
      backgroundColor: appTheme.white_A700,
      title: _buildContent(context),
    );
  }

  @override
  Size get preferredSize => Size.fromHeight(56.h);

  Widget _buildContent(BuildContext context) {
    return Row(
      //mainAxisAlignment: MainAxisAlignment.center,
      crossAxisAlignment: CrossAxisAlignment.center,
      children: [
        SizedBox(width: 10.h),
        _buildTitleSection(),
        Spacer(),
        _buildNotificationSection(),
        SizedBox(width: 10.h),
        _buildDarkModeToggle(context),
        SizedBox(width: 2.h),
      ],
    );
  }

  Widget _buildDarkModeToggle(BuildContext context) {
    return Consumer<DashboardThemeProvider>(
      builder: (context, themeProvider, _) {
        return GestureDetector(
          onTap: () => themeProvider.setDarkMode(!themeProvider.isDarkMode),
          child: Container(
            width: 36.h,
            height: 36.h,
            decoration: BoxDecoration(
              color: themeProvider.isDarkMode
                  ? appTheme.cyan_200_16
                  : appTheme.colorFF9BC4.withValues(alpha: 0.3),
              borderRadius: BorderRadius.circular(10.h),
            ),
            child: Center(
              child: Icon(
                themeProvider.isDarkMode
                    ? Icons.nightlight_round
                    : Icons.wb_sunny_outlined,
                color: appTheme.primaryColor,
                size: 20.h,
              ),
            ),
          ),
        );
      },
    );
  }

  Widget _buildTitleSection() {
    return Row(
      children: [
        Container(
          margin: EdgeInsets.only(bottom: 4.h),
          child: CustomImageView(
            imagePath: ImageConstant.imgLogo2,
            height: 24.h,
            width: 38.h,
            fit: BoxFit.contain,
          ),
        ),
        Container(
          margin: EdgeInsets.only(left: 15.h, bottom: 4.h),
          child: Text(
            "MILLIME",
            style: TextStyleHelper.instance.headlineAppBarMediumDMSans.copyWith(
              letterSpacing: 2,
              height: 1.22,
            ),
          ),
        ),
      ],
    );
  }

  Widget _buildNotificationSection() {
    return GestureDetector(
      onTap: () {
        NavigatorService.pushNamed(AppRoutes.notificationsListScreen);
      },
      child: Container(
        margin: EdgeInsets.only(right: 10.h),
        child: Stack(
          children: [
            CustomImageView(
              imagePath: ImageConstant.imgIconNotification,
              height: 25.h,
              width: 30.h,
              fit: BoxFit.contain,
              color: appTheme.primaryColor,
              margin: EdgeInsets.only(bottom: 4.h),
            ),
            if (unreadNotificationsCount != null &&
                unreadNotificationsCount! > 0)
              _buildNotificationsCountBadge(),
          ],
        ),
      ),
    );
  }

  Widget _buildNotificationsCountBadge() {
    return Positioned(
      top: 4.h,
      right: 0.h,
      child: Container(
        constraints: BoxConstraints(minWidth: 16.h, minHeight: 16.h),
        padding: EdgeInsets.symmetric(horizontal: 4.h, vertical: 2.h),
        decoration: BoxDecoration(
          color: appTheme.errorColor,
          borderRadius: BorderRadius.circular(10.h),
          border: Border.all(color: appTheme.whiteCustom, width: 1.5.h),
        ),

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
              height: 1,
            ),
          ),
        ),
      ),
    );
  }
}
