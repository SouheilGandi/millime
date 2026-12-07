import 'package:flutter/material.dart';
import 'package:millime/core/app_export.dart';

class CustomAppBarV2 extends StatelessWidget implements PreferredSizeWidget {
  const CustomAppBarV2({super.key, this.title});
  final String? title;

  @override
  Widget build(BuildContext context) {
    return AppBar(
      title: Text(
        title ?? "",
        style: TextStyleHelper.instance.headlineAppBarMediumDMSans.copyWith(),
      ),
      backgroundColor: appTheme.white_A700,
      centerTitle: true,
      actions: [
        Container(
          margin: EdgeInsets.only(top: 4.h),
          child: CustomImageView(
            imagePath: ImageConstant.imgLogo2,
            height: 24.h,
            width: 38.h,
            fit: BoxFit.contain,
          ),
        ),
        SizedBox(width: 10),
      ],
      leading: IconButton(
        icon: Icon(Icons.arrow_back, color: appTheme.secondaryColor),
        onPressed: () {
          Navigator.of(context).pop(true);
        },
      ),
    );
  }

  @override
  Size get preferredSize => Size.fromHeight(50.h);
}
