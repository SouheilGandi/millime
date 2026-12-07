import 'package:flutter/material.dart';
import 'package:millime/core/app_export.dart';
import 'package:millime/core/utils/transaction_utils.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';
import 'package:millime/models/reclam.dart';

class ReclamationDetailsDialog extends StatelessWidget {
  final Reclam reclamation;

  const ReclamationDetailsDialog({super.key, required this.reclamation});

  /// Show the reclamation details dialog
  static void show(BuildContext context, Reclam reclamation) {
    showModalBottomSheet(
      context: context,
      isScrollControlled: true,
      backgroundColor: Colors.transparent,
      builder: (context) => ReclamationDetailsDialog(reclamation: reclamation),
    );
  }

  @override
  Widget build(BuildContext context) {
    // Format: date "8 oct 2025" + time "18:30" to match transaction list format

    return Container(
      constraints: BoxConstraints(
        maxHeight: MediaQuery.of(context).size.height * 0.8,
      ),
      decoration: BoxDecoration(
        color: appTheme.white_A700,
        borderRadius: BorderRadius.vertical(top: Radius.circular(20)),
      ),
      child: SingleChildScrollView(
        padding: EdgeInsets.all(24.h),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            // Handle bar
            Center(
              child: Container(
                width: 40.h,
                height: 4.h,
                decoration: BoxDecoration(
                  color: appTheme.gray_300,
                  borderRadius: BorderRadius.circular(2.h),
                ),
              ),
            ),
            SizedBox(height: 20.h),

            // Title
            Row(
              mainAxisAlignment: MainAxisAlignment.spaceBetween,
              children: [
                Text(
                  'key_details_reclam'.tr,
                  style: TextStyle(
                    fontSize: 18.fSize,
                    fontWeight: FontWeight.w600,
                    color: appTheme.black_900,
                  ),
                ),
                IconButton(
                  onPressed: () => Navigator.pop(context),
                  icon: Icon(Icons.close, color: appTheme.gray_600, size: 24.h),
                ),
              ],
            ),
            SizedBox(height: 24.h),

            // Reclamation Number
            _buildDetailRow(
              label: 'key_numero_reclam'.tr,
              value: reclamation.reclamNo ?? '-',
              isHighlighted: true,
            ),
            SizedBox(height: 16.h),

            // Transaction Reference
            _buildDetailRow(
              label: 'key_ref_transaction'.tr,
              value: reclamation.transRef ?? '-',
            ),
            SizedBox(height: 16.h),

            // Declarant
            _buildDetailRow(
              label: 'key_declarant'.tr,
              value: reclamation.reclamDeclarant ?? '-',
            ),
            SizedBox(height: 16.h),

            // Emission Date
            _buildDetailRow(
              label: 'key_date_emission'.tr,
              value: reclamation.reclamEmisDate != null
                  ? '${TransactionUtils.formatDate(reclamation.reclamEmisDate!)} - ${TransactionUtils.formatTime(reclamation.reclamEmisDate!)}'
                  : '-',
            ),
            SizedBox(height: 24.h),

            // Divider
            Divider(color: appTheme.gray_200, thickness: 1.h),
            SizedBox(height: 16.h),

            // Reclamation Text
            Text(
              'key_texte_reclam'.tr,
              style: TextStyle(
                fontSize: 14.fSize,
                fontWeight: FontWeight.w500,
                color: appTheme.gray_600,
              ),
            ),
            SizedBox(height: 8.h),
            Container(
              width: double.infinity,
              padding: EdgeInsets.all(16.h),
              decoration: BoxDecoration(
                color: appTheme.gray_50_01,
                borderRadius: BorderRadius.circular(12.h),
                border: Border.all(color: appTheme.gray_200),
              ),
              child: Text(
                reclamation.reclamTexte ?? '-',
                style: TextStyle(
                  fontSize: 14.fSize,
                  fontWeight: FontWeight.w400,
                  color: appTheme.black_900,
                  height: 1.5,
                ),
              ),
            ),

            // Response section (if available)
            if (reclamation.reclamReponseTexte != null &&
                reclamation.reclamReponseTexte!.isNotEmpty) ...[
              SizedBox(height: 24.h),
              Divider(color: appTheme.gray_200, thickness: 1.h),
              SizedBox(height: 16.h),

              // Response text
              Text(
                'key_Reponse'.tr,
                style: TextStyle(
                  fontSize: 14.fSize,
                  fontWeight: FontWeight.w500,
                  color: appTheme.gray_600,
                ),
              ),
              SizedBox(height: 8.h),
              Container(
                width: double.infinity,
                padding: EdgeInsets.all(16.h),
                decoration: BoxDecoration(
                  color: appTheme.primaryColor.withValues(alpha: .05),
                  borderRadius: BorderRadius.circular(12.h),
                  border: Border.all(
                    color: appTheme.primaryColor.withValues(alpha: 0.2),
                  ),
                ),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      reclamation.reclamReponseTexte!,
                      style: TextStyle(
                        fontSize: 14.fSize,
                        fontWeight: FontWeight.w400,
                        color: appTheme.black_900,
                        height: 1.5,
                      ),
                    ),
                    if (reclamation.reclamReponseDate != null) ...[
                      SizedBox(height: 12.h),
                      Text(
                        'key_repondu ${TransactionUtils.formatDate(reclamation.reclamReponseDate!)} - ${TransactionUtils.formatTime(reclamation.reclamReponseDate!)}'
                            .tr,
                        style: TextStyle(
                          fontSize: 12.fSize,
                          fontWeight: FontWeight.w500,
                          color: appTheme.gray_600,
                        ),
                      ),
                    ],
                  ],
                ),
              ),
            ],

            SizedBox(height: 24.h),
          ],
        ),
      ),
    );
  }

  Widget _buildDetailRow({
    required String label,
    required String value,
    bool isHighlighted = false,
  }) {
    return Row(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        SizedBox(
          width: 140.h,
          child: Text(
            label,
            style: TextStyle(
              fontSize: 14.fSize,
              fontWeight: FontWeight.w500,
              color: appTheme.gray_600,
            ),
          ),
        ),
        Expanded(
          child: Text(
            value,
            style: TextStyle(
              fontSize: 14.fSize,
              fontWeight: isHighlighted ? FontWeight.w600 : FontWeight.w400,
              color: isHighlighted ? appTheme.primaryColor : appTheme.black_900,
            ),
          ),
        ),
      ],
    );
  }
}
