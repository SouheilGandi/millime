import 'dart:math';

import 'package:flutter/material.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';
import 'package:millime/theme/theme_helper.dart';

class ConfirmationProfileDialog extends StatefulWidget {
  // final Map<String, String> details;
  //final String description;
  final Function(String, Function(String?)) onConfirm;
  final VoidCallback onCancel;
  //final bool isOnus;
  final String authMethod;

  const ConfirmationProfileDialog({
    super.key,
    // required this.details,
    // this.description = '',
    required this.onConfirm,
    required this.onCancel,
    required this.authMethod,
    // this.isOnus = false,
  });

  @override
  State<ConfirmationProfileDialog> createState() =>
      _ConfirmationProfileDialogState();
}

class _ConfirmationProfileDialogState extends State<ConfirmationProfileDialog> {
  final TextEditingController _pinPassController = TextEditingController();
  String? errorMessage;

  @override
  Widget build(BuildContext context) {
    // Responsive width based on screen size
    String pinPass = widget.authMethod == 'pin' ? 'PIN' : 'Mot de passe';
    return Dialog(
      backgroundColor: appTheme.white_A700,
      shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(28)),
      insetPadding: const EdgeInsets.symmetric(horizontal: 24),
      child: SingleChildScrollView(
        child: Padding(
          padding: const EdgeInsets.all(24.0),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              // 1. Header Section
              Text(
                'msg_enter_code_confirm'.tr,
                style: TextStyle(
                  fontSize: 22,
                  fontWeight: FontWeight.bold,
                  color: appTheme.black_900,
                ),
              ),
              const SizedBox(height: 8),
              Text(
                '${'key_verif_confirm'.tr}$pinPass',
                textAlign: TextAlign.center,
                style: TextStyle(color: Colors.grey, fontSize: 13),
              ),

              const SizedBox(height: 24),

              // 3. PIN Input Section
              Align(
                alignment: Alignment.centerLeft,
                child: Text(
                  '$pinPass Millime *',
                  style: TextStyle(
                    fontSize: 13,
                    fontWeight: FontWeight.w500,
                    color: Colors.grey,
                  ),
                ),
              ),
              const SizedBox(height: 10),
              TextField(
                style: TextStyle(color: appTheme.black_900),
                controller: _pinPassController,
                obscureText: true,
                decoration: InputDecoration(
                  hintText: '${'key_enter_code'.tr} $pinPass',
                  hintStyle: TextStyle(color: appTheme.black_900, fontSize: 14),
                  suffixIcon: Icon(
                    Icons.lock_outline,
                    color: appTheme.black_900,
                  ),
                  contentPadding: const EdgeInsets.symmetric(
                    horizontal: 16,
                    vertical: 16,
                  ),
                  border: OutlineInputBorder(
                    borderRadius: BorderRadius.circular(12),
                    borderSide: BorderSide(color: appTheme.black_900),
                  ),
                  enabledBorder: OutlineInputBorder(
                    borderRadius: BorderRadius.circular(12),
                    borderSide: BorderSide(color: appTheme.black_900),
                  ),
                  errorText: errorMessage != null && errorMessage!.isNotEmpty
                      ? errorMessage
                      : null,
                  errorStyle: TextStyle(color: Colors.red[700], fontSize: 12),
                  errorBorder: OutlineInputBorder(
                    borderRadius: BorderRadius.circular(12),
                    borderSide: BorderSide(color: Colors.red[700]!),
                  ),
                  focusedErrorBorder: OutlineInputBorder(
                    borderRadius: BorderRadius.circular(12),
                    borderSide: BorderSide(color: Colors.red[700]!),
                  ),
                ),
              ),

              const SizedBox(height: 32),

              // 4. Action Buttons
              Row(
                children: [
                  Expanded(
                    child: ElevatedButton(
                      onPressed: widget.onCancel,
                      style: ElevatedButton.styleFrom(
                        backgroundColor: const Color(
                          0xFFDEE5F3,
                        ), // Light lavender
                        foregroundColor: Colors.black.withValues(alpha: 0.7),
                        elevation: 0,
                        padding: const EdgeInsets.symmetric(vertical: 18),
                        shape: RoundedRectangleBorder(
                          borderRadius: BorderRadius.circular(30),
                        ),
                      ),
                      child: Text(
                        'key_annuler'.tr,
                        style: TextStyle(
                          fontSize: 16,
                          fontWeight: FontWeight.w600,
                        ),
                      ),
                    ),
                  ),
                  const SizedBox(width: 16),
                  Expanded(
                    child: ElevatedButton(
                      onPressed: () {
                        widget.onConfirm(_pinPassController.text, (error) {
                          if (mounted) {
                            setState(() {
                              // Update the error message in the dialog
                              // This will trigger a rebuild and show the error
                              errorMessage = error;
                            });
                          }
                        });
                      },
                      style: ElevatedButton.styleFrom(
                        backgroundColor: const Color(0xFF136472), // Teal
                        foregroundColor: Colors.white,
                        elevation: 0,
                        padding: const EdgeInsets.symmetric(vertical: 18),
                        shape: RoundedRectangleBorder(
                          borderRadius: BorderRadius.circular(30),
                        ),
                      ),
                      child: Text(
                        'key_confirmer'.tr,
                        style: TextStyle(
                          fontSize: 16,
                          fontWeight: FontWeight.w600,
                        ),
                      ),
                    ),
                  ),
                ],
              ),
            ],
          ),
        ),
      ),
    );
  }

  Widget _buildDataRow(String label, String value) {
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 3),
      child: Row(
        mainAxisAlignment: MainAxisAlignment.spaceBetween,
        children: [
          Text(
            label,
            style: const TextStyle(
              fontSize: 12,
              fontWeight: FontWeight.w500,
              color: Colors.black54,
            ),
          ),
          Text(
            value,
            style: TextStyle(
              fontSize: 12,
              fontWeight: FontWeight.bold,
              color: appTheme.primaryColor,
            ),
          ),
        ],
      ),
    );
  }
}
