import 'package:flutter/material.dart';

import '../../../../core/app_export.dart';
import '../../models/service_item_model.dart';

class ServiceItemWidget extends StatelessWidget {
  final ServiceItemModel serviceItem;
  final VoidCallback onTap;

  const ServiceItemWidget({
    super.key,
    required this.serviceItem,
    required this.onTap,
  });

  @override
  Widget build(BuildContext context) {
    return GestureDetector(
      onTap: onTap,
      child: Padding(
        padding: const EdgeInsets.all(5.0),
        child: Container(
          width: 70.h,
          padding: EdgeInsets.symmetric(horizontal: 1.h, vertical: 6.h),
          decoration: BoxDecoration(
            border: Border.all(color: const Color(0xFF156778), width: 1.h),
            boxShadow: [
              BoxShadow(
                color: appTheme.blue_gray_900,
                blurRadius: 4.h,
                offset: Offset(0, 2.h),
              ),
            ],
            color: appTheme.white_A700,
            borderRadius: BorderRadius.circular(12.h),
          ),
          child: Column(
            mainAxisAlignment: MainAxisAlignment.center,
            children: [
              if (serviceItem.icon2 != null)
                Icon(
                  serviceItem.icon2,
                  size: 36.h,
                  color: appTheme.blue_gray_700,
                )
              else
                //todo height should be 42
                CustomImageView(
                  imagePath: serviceItem.icon ?? '',
                  height: 36.h,
                  width: 36.h,
                  color: appTheme.blue_gray_700,
                ),
              SizedBox(height: 4.h),
              Flexible(
                child: Text(
                  serviceItem.title ?? '',
                  style: TextStyleHelper.instance.label10BoldManrope,
                  textAlign: TextAlign.center,
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}
