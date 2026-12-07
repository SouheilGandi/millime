import 'package:flutter/material.dart';
import 'package:millime/core/utils/size_utils.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';
import 'package:millime/theme/text_style_helper.dart';
import 'package:millime/theme/theme_helper.dart';

class AddFavoriteDialog extends StatefulWidget {
  final List<String> options;
  final String selectedCritere;
  final TextEditingController titleController;
  final TextEditingController referenceController;
  final String? facturier;

  const AddFavoriteDialog({
    super.key,
    required this.options,
    required this.selectedCritere,
    required this.titleController,
    required this.referenceController,
    this.facturier = '',
  });

  @override
  State<AddFavoriteDialog> createState() => _AddFavoriteDialogState();
}

class _AddFavoriteDialogState extends State<AddFavoriteDialog> {
  String? _selectedValue;

  @override
  void initState() {
    super.initState();
    _selectedValue = widget.selectedCritere;
  }

  @override
  Widget build(BuildContext context) {
    return AlertDialog(
      backgroundColor: appTheme.white_A700,
      shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(16.h)),
      icon: Icon(Icons.star_rounded, color: appTheme.primaryColor, size: 32.h),
      title: Text(
        '${'key_ajout_favoris'.tr}: ${widget.facturier}',
        style: TextStyleHelper.instance.body14SemiBoldManrope.copyWith(
          color: appTheme.black_900,
        ),
        textAlign: TextAlign.center,
      ),
      content: Column(
        mainAxisSize: MainAxisSize.min,
        children: [
          TextField(
            controller: widget.titleController,
            style: TextStyleHelper.instance.body14RegularSyne.copyWith(
              color: appTheme.black_900,
            ),
            decoration: InputDecoration(
              labelText: 'key_nom_favoris'.tr,
              labelStyle: TextStyle(color: appTheme.onSurfaceVariant),
              border: OutlineInputBorder(
                borderRadius: BorderRadius.circular(12.h),
                borderSide: BorderSide(color: appTheme.borderColor),
              ),
              focusedBorder: OutlineInputBorder(
                borderRadius: BorderRadius.circular(12.h),
                borderSide: BorderSide(
                  color: appTheme.primaryColor,
                  width: 1.5,
                ),
              ),
            ),
          ),
          SizedBox(height: 16.h),

          DropdownButtonFormField<String>(
            initialValue: _selectedValue,
            items: widget.options.map((value) {
              return DropdownMenuItem<String>(
                value: value,
                child: Text(
                  value,
                  style: TextStyleHelper.instance.body14RegularSyne.copyWith(
                    color: appTheme.black_900,
                  ),
                ),
              );
            }).toList(),
            onChanged: (value) {
              setState(() {
                _selectedValue = value;
              });
            },
            decoration: InputDecoration(
              labelText: 'key_critere_fav'.tr,
              labelStyle: TextStyle(color: appTheme.onSurfaceVariant),
              border: OutlineInputBorder(
                borderRadius: BorderRadius.circular(12.h),
                borderSide: BorderSide(color: appTheme.borderColor),
              ),
              focusedBorder: OutlineInputBorder(
                borderRadius: BorderRadius.circular(12.h),
                borderSide: BorderSide(
                  color: appTheme.primaryColor,
                  width: 1.5,
                ),
              ),
            ),
          ),

          SizedBox(height: 16.h),

          Flexible(
            child: TextField(
              style: TextStyleHelper.instance.body14RegularSyne.copyWith(
                color: appTheme.black_900,
              ),
              controller: widget.referenceController,
              decoration: InputDecoration(
                labelText: 'key_ref_favoris'.tr,
                labelStyle: TextStyle(color: appTheme.black_900),
                border: OutlineInputBorder(
                  borderRadius: BorderRadius.circular(12.h),
                  borderSide: BorderSide(color: appTheme.borderColor),
                ),
                focusedBorder: OutlineInputBorder(
                  borderRadius: BorderRadius.circular(12.h),
                  borderSide: BorderSide(
                    color: appTheme.primaryColor,
                    width: 1.5,
                  ),
                ),
              ),
            ),
          ),
        ],
      ),
      actions: [
        Row(
          children: [
            Expanded(
              child: OutlinedButton(
                style: OutlinedButton.styleFrom(
                  side: BorderSide(color: appTheme.borderColor),
                  shape: RoundedRectangleBorder(
                    borderRadius: BorderRadius.circular(28.h),
                  ),
                  padding: EdgeInsets.symmetric(vertical: 12.h),
                ),
                onPressed: () => Navigator.of(context).pop(),
                child: Text(
                  'key_annuler'.tr,
                  style: TextStyle(color: appTheme.onSurfaceVariant),
                ),
              ),
            ),
            SizedBox(width: 12.h),
            Expanded(
              child: ElevatedButton(
                style: ElevatedButton.styleFrom(
                  backgroundColor: appTheme.primaryColor,
                  shape: RoundedRectangleBorder(
                    borderRadius: BorderRadius.circular(28.h),
                  ),
                  padding: EdgeInsets.symmetric(vertical: 12.h),
                ),
                onPressed: () {
                  if (widget.titleController.text.isNotEmpty &&
                      widget.referenceController.text.isNotEmpty &&
                      _selectedValue != null) {
                    Navigator.of(context).pop([
                      widget.titleController.text,
                      widget.referenceController.text,
                      _selectedValue,
                    ]);
                  }
                },
                child: Text(
                  'click_to_add'.tr,
                  style: TextStyle(color: appTheme.onPrimary),
                ),
              ),
            ),
          ],
        ),
      ],
    );
  }
}
