import 'package:flutter/material.dart';
import 'package:millime/core/app_export.dart';
import 'package:millime/features/account_dashboard_screen/provider/account_dashboard_provider.dart';
import 'package:millime/features/account_dashboard_screen/widgets/services_widgets/service_item_widget.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';
import 'package:smooth_page_indicator/smooth_page_indicator.dart';

class ServiceCarouselSection extends StatefulWidget {
  const ServiceCarouselSection({super.key, required this.provider});
  final AccountDashboardProvider provider;

  @override
  State<ServiceCarouselSection> createState() => _ServiceCarouselSectionState();
}

class _ServiceCarouselSectionState extends State<ServiceCarouselSection> {
  // viewportFraction: 1/3 means exactly 3 items visible at all times

  final PageController _pageController = PageController(
    viewportFraction: 1 / 3,
  );

  @override
  void dispose() {
    _pageController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final services = widget.provider.accountDashboardModel.serviceItems ?? [];

    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        // see more header
        Row(
          mainAxisAlignment: MainAxisAlignment.spaceBetween,
          children: [
            Text(
              'key_services'.tr,
              style: TextStyleHelper.instance.title16BoldManrope,
            ),
            GestureDetector(
              onTap: () => context
                  .read<AccountDashboardProvider>()
                  .onSeeMoreServicesPressed(),
              child: Text(
                'lbl_voir_plus'.tr,
                style: TextStyleHelper.instance.body15SemiBoldManrope.copyWith(
                  fontWeight: FontWeight.normal,
                ),
              ),
            ),
          ],
        ),
        SizedBox(height: 10.h),
        //carousel
        SizedBox(
          height: 90.h,
          child: PageView.builder(
            controller: _pageController,
            itemCount: services.length,
            padEnds: false,
            itemBuilder: (context, index) => ServiceItemWidget(
              serviceItem: services[index],
              onTap: () => context
                  .read<AccountDashboardProvider>()
                  .onServiceItemTap(services[index]),
            ),
          ),
        ),
        SizedBox(height: 8.h),

        //dots indicator
        if (services.length > 1)
          Center(
            child: SmoothPageIndicator(
              controller: _pageController,
              count: services.length - 2,
              effect: WormEffect(
                dotHeight: 6.h,
                dotWidth: 6.h,
                spacing: 6.h,
                activeDotColor: appTheme.blue_gray_700,
                dotColor: appTheme.blue_gray_700.withValues(alpha: 0.25),
              ),
            ),
          ),
      ],
    );
  }
}
