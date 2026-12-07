import 'package:flutter/material.dart';

class CustomButton extends StatelessWidget {
  const CustomButton({
    super.key,
    required this.label,
    required this.icon,
    required this.redirect,
    required this.signup,
  });
  final String label;
  final IconData icon;
  final VoidCallback redirect;
  final bool signup;

  @override
  Widget build(BuildContext context) {
    return ElevatedButton.icon(
      onPressed: redirect,
      label: Text(
        label,
        style: signup
            ? TextStyle(color: Colors.white)
            : TextStyle(color: const Color(0xFF2B6F71)),
      ),
      icon: signup
          ? Icon(icon, color: Colors.white)
          : Icon(icon, color: const Color(0xFF2B6F71)),
      style: signup
          ? ButtonStyle(
              backgroundColor: WidgetStatePropertyAll<Color>(
                const Color(0xFF2B6F71),
              ),
            )
          : ButtonStyle(
              backgroundColor: WidgetStatePropertyAll<Color>(Colors.white),
            ),
    );
  }
}
