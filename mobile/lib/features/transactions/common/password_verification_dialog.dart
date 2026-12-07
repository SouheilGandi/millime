import 'package:flutter/material.dart';
import 'package:millime/localizationMillime/localization/app_localization.dart';
import 'package:millime/features/transactions/common/transfer_exceptions.dart';

/// Password Verification Dialog for Transfer Confirmation
class PasswordVerificationDialog extends StatefulWidget {
  final String confirmationMessage;
  final Function(String) onPasswordVerified;
  final Function() onCancelled;
  final String? title;

  const PasswordVerificationDialog({
    super.key,
    required this.confirmationMessage,
    required this.onPasswordVerified,
    required this.onCancelled,
    this.title,
  });

  @override
  State<PasswordVerificationDialog> createState() =>
      _PasswordVerificationDialogState();
}

class _PasswordVerificationDialogState
    extends State<PasswordVerificationDialog> {
  final TextEditingController _passwordController = TextEditingController();
  bool _isObscure = true;
  bool _isLoading = false;
  String? _errorMessage;

  @override
  Widget build(BuildContext context) {
    return AlertDialog(
      title: widget.title != null
          ? Text(widget.title!)
          : const Text('Confirmation de transaction'),
      content: SingleChildScrollView(
        child: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            // Confirmation message
            Text(
              widget.confirmationMessage,
              style: const TextStyle(fontSize: 16, height: 1.5),
            ),
            const SizedBox(height: 20),

            // Password field
            TextField(
              controller: _passwordController,
              obscureText: _isObscure,
              decoration: InputDecoration(
                labelText: 'Mot de passe',
                hintText: 'Entrez votre mot de passe',
                suffixIcon: IconButton(
                  icon: Icon(
                    _isObscure ? Icons.visibility : Icons.visibility_off,
                  ),
                  onPressed: () {
                    setState(() {
                      _isObscure = !_isObscure;
                    });
                  },
                ),
                border: const OutlineInputBorder(),
                errorText: _errorMessage,
              ),
              onSubmitted: (_) => _verifyPassword(),
            ),

            if (_isLoading) ...[
              const SizedBox(height: 20),
              const Center(child: CircularProgressIndicator()),
            ],
          ],
        ),
      ),
      actions: [
        TextButton(
          onPressed: _isLoading
              ? null
              : () {
                  widget.onCancelled();
                  Navigator.pop(context);
                },
          child: Text('key_annuler'.tr),
        ),
        ElevatedButton(
          onPressed: _isLoading ? null : _verifyPassword,
          style: ElevatedButton.styleFrom(
            backgroundColor: const Color(0xFF1D6978),
            foregroundColor: Colors.white,
          ),
          child: Text('key_confirmer'.tr),
        ),
      ],
    );
  }

  Future<void> _verifyPassword() async {
    final password = _passwordController.text.trim();

    if (password.isEmpty) {
      setState(() {
        _errorMessage = 'key_entrer_mdp'.tr;
      });
      return;
    }

    setState(() {
      _isLoading = true;
      _errorMessage = null;
    });

    try {
      // Simulate password verification delay
      await Future.delayed(const Duration(milliseconds: 500));

      // Call the verification callback
      widget.onPasswordVerified(password);

      // Close the dialog
      Navigator.pop(context);
    } on PasswordVerificationException catch (e) {
      setState(() {
        _errorMessage = e.userFriendlyMessage;
        _isLoading = false;
      });
    } catch (e) {
      setState(() {
        _errorMessage = 'key_erreur_mdp'.tr;
        _isLoading = false;
      });
    }
  }

  @override
  void dispose() {
    _passwordController.dispose();
    super.dispose();
  }
}

/// Helper function to show password verification dialog
Future<bool> showPasswordVerificationDialog({
  required BuildContext context,
  required String confirmationMessage,
  required Function(String) onPasswordVerified,
  String? title,
}) async {
  return await showDialog<bool>(
        context: context,
        barrierDismissible: false,
        builder: (context) => PasswordVerificationDialog(
          confirmationMessage: confirmationMessage,
          onPasswordVerified: (password) {
            onPasswordVerified(password);
          },
          onCancelled: () {},
          title: title,
        ),
      ) ??
      false;
}
