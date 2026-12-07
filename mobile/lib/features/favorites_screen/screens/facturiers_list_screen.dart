import 'package:flutter/material.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';
import 'package:millime/widgets/app_bar/custom_app_bar_v2.dart';

import '../../../core/app_export.dart';
import '../models/facturiers_list_model.dart';
import '../provider/facturiers_list_provider.dart';

/// Grid items per row constant - configurable
const int kFacturiersGridColumns = 2;

class FacturiersListScreen extends StatefulWidget {
  const FacturiersListScreen({super.key});

  static Widget builder(BuildContext context) {
    return ChangeNotifierProvider<FacturiersListProvider>(
      create: (context) => FacturiersListProvider(),
      builder: (context, child) => FacturiersListScreen(),
    );
  }

  @override
  State<FacturiersListScreen> createState() => _FacturiersListScreenState();
}

class _FacturiersListScreenState extends State<FacturiersListScreen> {
  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addPostFrameCallback((_) {
      context.read<FacturiersListProvider>().initialize();
    });
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: appTheme.white_A700,
      appBar: CustomAppBarV2(title: 'key_favoris'.tr),
      body: Consumer<FacturiersListProvider>(
        builder: (context, provider, child) {
          return Padding(
            padding: EdgeInsets.only(
              top: 16.h,
              left: 16.h,
              right: 16.h,
              bottom: 16.h,
            ),
            child: _buildFacturiersGrid(provider),
          );
        },
      ),
    );
  }

  Widget _buildFacturiersGrid(FacturiersListProvider provider) {
    final items = provider.facturiersListModel.facturierItems ?? [];

    return GridView.builder(
      gridDelegate: SliverGridDelegateWithFixedCrossAxisCount(
        crossAxisCount: 2,
        mainAxisSpacing: 16.h,
        crossAxisSpacing: 16.h,
        childAspectRatio: 0.9,
      ),
      itemCount: items.length,
      itemBuilder: (context, index) {
        final facturierItem = items[index];
        return _buildFacturierCard(
          context,
          facturierItem,
          (type) => provider.onFacturierTapped(type, context),
        );
      },
    );
  }

  Widget _buildFacturierCard(
    BuildContext context,
    FacturierItemModel facturierItem,
    Function(String) onTap,
  ) {
    return Material(
      color: appTheme.white_A700,
      elevation: 3,
      shadowColor: const Color(0xFF156778).withValues(alpha: 0.2),
      borderRadius: BorderRadius.circular(16.h),
      child: InkWell(
        onTap: () => onTap(facturierItem.type ?? ''),
        child: Container(
          decoration: BoxDecoration(
            borderRadius: BorderRadius.circular(16.h),
            border: Border.all(
              color: const Color(0xFF156778).withValues(alpha: 0.4),
              width: 1,
            ),
          ),
          child: Column(
            mainAxisAlignment: MainAxisAlignment.center,
            children: [
              Container(
                padding: EdgeInsets.all(20.h),
                decoration: BoxDecoration(
                  color: const Color(0xFF156778).withValues(alpha: 0.08),
                  shape: BoxShape.circle,
                ),
                child: CustomImageView(
                  imagePath: facturierItem.icon ?? '',
                  height: 40.h,
                  width: 40.h,
                ),
              ),
              SizedBox(height: 12.h),
              Padding(
                padding: EdgeInsets.symmetric(horizontal: 8.h),
                child: Text(
                  facturierItem.title ?? '',
                  style: TextStyleHelper.instance.label20BoldManrope.copyWith(
                    color: appTheme.gray_900,
                  ),
                  textAlign: TextAlign.center,
                  maxLines: 2,
                  overflow: TextOverflow.ellipsis,
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}
