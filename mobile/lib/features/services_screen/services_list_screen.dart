import 'package:flutter/material.dart';
import 'package:millime/widgets/app_bar/custom_app_bar_v2.dart';

import '../../core/app_export.dart';
import 'models/services_list_model.dart';
import 'provider/services_list_provider.dart';

class ServicesListScreen extends StatefulWidget {
  const ServicesListScreen({super.key});

  static Widget builder(BuildContext context) {
    return ChangeNotifierProvider<ServicesListProvider>(
      create: (context) => ServicesListProvider(),
      builder: (context, child) => ServicesListScreen(),
    );
  }

  @override
  State<ServicesListScreen> createState() => _ServicesListScreenState();
}

class _ServicesListScreenState extends State<ServicesListScreen> {
  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addPostFrameCallback((_) {
      context.read<ServicesListProvider>().initialize(context);
    });
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: appTheme.white_A700,
      appBar: CustomAppBarV2(title: "Services"),
      body: Consumer<ServicesListProvider>(
        builder: (context, provider, child) {
          return Padding(
            padding: const EdgeInsets.symmetric(
              horizontal: 16.0,
              vertical: 3.0,
            ),
            child: _buildServicesGrid(provider),
          );
        },
      ),
    );
  }

  Widget _buildServicesGrid(ServicesListProvider provider) {
    final items = provider.servicesListModel.serviceItems ?? [];

    return GridView.builder(
      gridDelegate: SliverGridDelegateWithFixedCrossAxisCount(
        crossAxisCount: 2,
        mainAxisSpacing: 30.h,
        crossAxisSpacing: 30.h,
        childAspectRatio: 1.0,
      ),
      itemCount: items.length,
      itemBuilder: (context, index) {
        final serviceItem = items[index];
        return _buildServiceCard(
          context,
          serviceItem,
          (id) => provider.onServiceTapped(id, context),
        );
      },
    );
  }

  Widget _buildServiceCard(
    BuildContext context,
    ServiceItemModel serviceItem,
    Function(String) onTap,
  ) {
    return Material(
      color: appTheme.white_A700,
      elevation: 10,
      shadowColor: appTheme.cyan_900,
      borderRadius: BorderRadius.circular(16.h),
      child: InkWell(
        onTap: () => onTap(serviceItem.id ?? ''),
        borderRadius: BorderRadius.circular(16.h),
        child: Container(
          decoration: BoxDecoration(
            borderRadius: BorderRadius.circular(16.h),
            border: Border.all(
              color: appTheme.cyan_900.withValues(alpha: 0.4),
              width: 1,
            ),
          ),
          child: Column(
            mainAxisAlignment: MainAxisAlignment.center,
            children: [
              Container(
                padding: EdgeInsets.all(20.h),
                decoration: BoxDecoration(
                  color: appTheme.cyan_900.withValues(alpha: 0.08),
                  shape: BoxShape.circle,
                ),
                child: serviceItem.icon2 != null
                    ? Icon(
                        serviceItem.icon2,
                        size: 30.h,
                        color: appTheme.gray_700,
                      )
                    : CustomImageView(
                        color: appTheme.gray_700,
                        imagePath: serviceItem.icon,
                        height: 40.h,
                        width: 40.h,
                      ),
              ),
              SizedBox(height: 14.h),
              Text(
                serviceItem.title ?? '',
                style: TextStyleHelper.instance.label16BoldManrope.copyWith(
                  color: appTheme.cyan_900,
                ),
                textAlign: TextAlign.center,
                maxLines: 2,
                overflow: TextOverflow.ellipsis,
              ),
            ],
          ),
        ),
      ),
    );
  }
}
