import 'package:flutter/material.dart';
import 'package:millime/theme/theme_helper.dart';

/// Section field label
class FieldLabel extends StatelessWidget {
  const FieldLabel(this.text, {super.key});
  final String text;

  @override
  Widget build(BuildContext context) {
    return Text(
      text,
      style: TextStyle(
        fontSize: 13,
        fontWeight: FontWeight.w600,
        color: appTheme.black_900,
      ),
    );
  }
}

/// Eye icon toggle button for password fields
class EyeButton extends StatelessWidget {
  const EyeButton({super.key, required this.obscure, required this.onTap});
  final bool obscure;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return IconButton(
      icon: Icon(
        obscure ? Icons.visibility_off_outlined : Icons.visibility_outlined,
        color: appTheme.greyCustom,
        size: 20,
      ),
      onPressed: onTap,
    );
  }
}
