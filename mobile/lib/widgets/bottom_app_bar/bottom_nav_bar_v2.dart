import 'dart:typed_data';

import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:millime/core/utils/navigator_service.dart';
import 'package:millime/core/utils/size_utils.dart';
import 'package:millime/features/account_dashboard_screen/provider/account_dashboard_provider.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';
import 'package:millime/routes/app_routes.dart';
import 'package:millime/theme/provider/dashboard_theme_provider.dart';
import 'package:millime/theme/text_style_helper.dart';
import 'package:millime/theme/theme_helper.dart';
import 'package:provider/provider.dart';

class BottomAppBarV2 extends StatelessWidget {
  const BottomAppBarV2({super.key});

  @override
  Widget build(BuildContext context) {
    context.watch<DashboardThemeProvider>();

    final dashboardProvider = context.watch<AccountDashboardProvider>();
    final Uint8List? avatar =
        dashboardProvider.accountDashboardModel.userAvatar;
    final int favorisCount = dashboardProvider.favorisCount;

    return Container(
      decoration: BoxDecoration(
        color: appTheme.white_A700,
        boxShadow: [
          BoxShadow(
            color: appTheme.black_900.withValues(alpha: 0.06),
            blurRadius: 16,
            offset: const Offset(0, -4),
          ),
        ],
      ),
      child: BottomAppBar(
        height: 78.h,
        color: appTheme.white_A700,
        elevation: 0,
        shape: const CircularNotchedRectangle(),
        notchMargin: 8.h,
        padding: EdgeInsets.symmetric(horizontal: 4.h),
        child: Row(
          mainAxisAlignment: MainAxisAlignment.spaceBetween,
          children: [
            Expanded(
              child: BottomAppBarItemV2(
                icon: Icons.home_outlined,
                activeIcon: Icons.home_rounded,
                title: 'key_home'.tr,
                isActive: true, // dashboard is always the home tab
                onTap: () {},
              ),
            ),
            Expanded(
              child: BottomAppBarItemV2(
                icon: Icons.receipt_long_outlined,
                activeIcon: Icons.receipt_long,
                title: 'key_factures'.tr,
                badgeCount: favorisCount,
                onTap: () async {
                  await NavigatorService.pushNamed(AppRoutes.billsHubScreen);
                  if (context.mounted) {
                    context
                        .read<AccountDashboardProvider>()
                        .refreshFavorisCount();
                  }
                },
              ),
            ),
            // Spacer for the center FAB notch
            SizedBox(width: 56.h),
            Expanded(
              child: BottomAppBarItemV2(
                icon: Icons.account_balance_wallet_outlined,
                activeIcon: Icons.account_balance_wallet_rounded,
                title: 'key_services'.tr,
                onTap: () {
                  NavigatorService.pushNamed(AppRoutes.servicesListScreen);
                },
              ),
            ),
            Expanded(
              child: BottomAppBarItemV2(
                profileImage: avatar,
                fallbackIcon: Icons.person_outline_rounded,
                title: 'key_mon_profile'.tr,
                onTap: () {
                  NavigatorService.pushNamed(AppRoutes.profileScreen);
                },
              ),
            ),
          ],
        ),
      ),
    );
  }
}

class BottomAppBarItemV2 extends StatelessWidget {
  const BottomAppBarItemV2({
    super.key,
    this.icon,
    this.activeIcon,
    required this.title,
    required this.onTap,
    this.profileImage,
    this.fallbackIcon,
    this.badgeCount = 0,
    this.isActive = false,
  });

  final IconData? icon;

  /// Filled variant rendered when [isActive] is true. Falls back to [icon].
  final IconData? activeIcon;
  final IconData? fallbackIcon;
  final String title;
  final VoidCallback onTap;
  final Uint8List? profileImage;
  final int badgeCount;
  final bool isActive;

  @override
  Widget build(BuildContext context) {
    final bool hasAvatar = profileImage != null && profileImage!.isNotEmpty;

    final Color activeColor = appTheme.primaryColor;
    final Color inactiveColor = appTheme.black_900.withValues(alpha: 0.55);
    final Color tint = isActive ? activeColor : inactiveColor;

    final IconData? renderIcon = isActive ? (activeIcon ?? icon) : icon;

    final Widget iconWidget = renderIcon != null
        ? Icon(renderIcon, size: 24, color: tint)
        : ClipOval(
            child: hasAvatar
                ? Image.memory(
                    profileImage!,
                    height: 24.h,
                    width: 24.h,
                    fit: BoxFit.cover,
                    errorBuilder: (context, error, stackTrace) =>
                        Icon(fallbackIcon ?? Icons.person, size: 22, color: tint),
                  )
                : Icon(fallbackIcon ?? Icons.person, size: 22, color: tint),
          );

    return InkWell(
      borderRadius: BorderRadius.circular(20.h),
      onTap: () {
        HapticFeedback.lightImpact();
        onTap();
      },
      child: Padding(
        padding: EdgeInsets.symmetric(vertical: 6.h),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            // Pill behind the icon when active — Material 3 style.
            AnimatedContainer(
              duration: const Duration(milliseconds: 220),
              curve: Curves.easeOutCubic,
              padding: EdgeInsets.symmetric(horizontal: 18.h, vertical: 4.h),
              decoration: BoxDecoration(
                color: isActive
                    ? activeColor.withValues(alpha: 0.14)
                    : Colors.transparent,
                borderRadius: BorderRadius.circular(16.h),
              ),
              child: Stack(
                clipBehavior: Clip.none,
                children: [
                  iconWidget,
                  if (badgeCount > 0)
                    Positioned(
                      top: -4,
                      right: -8,
                      child: Container(
                        padding: EdgeInsets.symmetric(
                          horizontal: 5.h,
                          vertical: 1.h,
                        ),
                        constraints: BoxConstraints(
                          minWidth: 16.h,
                          minHeight: 16.h,
                        ),
                        decoration: BoxDecoration(
                          color: appTheme.errorColor,
                          borderRadius: BorderRadius.circular(10.h),
                          border: Border.all(
                            color: appTheme.white_A700,
                            width: 1.5,
                          ),
                        ),
                        alignment: Alignment.center,
                        child: Text(
                          badgeCount > 99 ? '99+' : '$badgeCount',
                          style: const TextStyle(
                            color: Colors.white,
                            fontSize: 10,
                            fontWeight: FontWeight.bold,
                            height: 1.0,
                          ),
                        ),
                      ),
                    ),
                ],
              ),
            ),
            SizedBox(height: 4.h),
            AnimatedDefaultTextStyle(
              duration: const Duration(milliseconds: 220),
              curve: Curves.easeOutCubic,
              style: TextStyleHelper.instance.body12RegularDMSans.copyWith(
                color: tint,
                fontSize: 11,
                fontWeight: isActive ? FontWeight.w700 : FontWeight.w500,
              ),
              child: Text(
                title,
                maxLines: 1,
                overflow: TextOverflow.ellipsis,
              ),
            ),
          ],
        ),
      ),
    );
  }
}
