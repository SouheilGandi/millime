import 'package:flutter/material.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';
import 'package:millime/widgets/app_bar/custom_app_bar_v2.dart';

import '../../core/app_export.dart';
import 'models/bill_payment_selection_model.dart';
import 'provider/bill_payment_selection_provider.dart';

class BillPaymentSelectionScreen extends StatefulWidget {
  const BillPaymentSelectionScreen({super.key});

  static Widget builder(BuildContext context) {
    return ChangeNotifierProvider<BillPaymentSelectionProvider>(
      create: (context) => BillPaymentSelectionProvider(),
      builder: (context, child) => BillPaymentSelectionScreen(),
    );
  }

  @override
  State<BillPaymentSelectionScreen> createState() =>
      _BillPaymentSelectionScreenState();
}

class _BillPaymentSelectionScreenState
    extends State<BillPaymentSelectionScreen> {
  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addPostFrameCallback((_) {
      context.read<BillPaymentSelectionProvider>().initialize();
    });
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: appTheme.white_A700,
      appBar: CustomAppBarV2(title: 'key_pai_facture'.tr),
      body: Consumer<BillPaymentSelectionProvider>(
        builder: (context, provider, child) {
          return Padding(
            padding: EdgeInsets.only(top: 16.h, left: 24.h, right: 24.h),
            child: Column(
              children: [
                Expanded(
                  child: ListView.separated(
                    itemCount:
                        provider.billPaymentModel.billOptions?.length ?? 0,
                    itemBuilder: (context, index) {
                      final billOption =
                          provider.billPaymentModel.billOptions![index];

                      return _buildBillPaymentCard(
                        context,
                        billOption,
                        (type) => provider.onBillOptionTapped(type, context),
                      );
                    },
                    separatorBuilder: (context, index) =>
                        SizedBox(height: 20.h),
                  ),
                ),
              ],
            ),
          );
        },
      ),
    );
  }

  Widget _buildBillPaymentCard(
    BuildContext context,
    BillOptionModel billOption,
    Function(String) onTap,
  ) {
    return Material(
      color: appTheme.white_A700,
      elevation: 4,
      shadowColor: appTheme.cyan_900.withValues(alpha: 0.2),
      borderRadius: BorderRadius.circular(16.h),
      child: InkWell(
        onTap: () => onTap(billOption.type ?? ''),
        borderRadius: BorderRadius.circular(16.h),
        child: Container(
          width: double.infinity,
          padding: EdgeInsets.all(16.h),
          decoration: BoxDecoration(
            border: Border.all(
              color: appTheme.blue_gray_700.withValues(alpha: 0.7),
              width: 1.5,
            ),
            color: appTheme.white_A700,
            boxShadow: [
              BoxShadow(
                color: appTheme.blue_gray_700.withValues(alpha: 0.2),
                offset: const Offset(0, 4),
                blurRadius: 15.h,
              ),
            ],
          ),
          child: Row(
            crossAxisAlignment: CrossAxisAlignment.center,
            children: [
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    Text(
                      billOption.title ?? '',
                      style: TextStyleHelper.instance.title16SemiBoldPoppins
                          .copyWith(color: appTheme.black_900),
                    ),
                  ],
                ),
              ),
              SizedBox(width: 12.h),
              CustomImageView(
                imagePath: billOption.icon ?? '',
                height: 60.h,
                width: 60.h,
              ),
            ],
          ),
        ),
      ),
    );
  }
}
