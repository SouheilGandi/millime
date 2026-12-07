/// Custom exceptions for transfer operations
class TransferException implements Exception {
  final String code;
  final String message;
  final dynamic details;

  TransferException(this.code, this.message, [this.details]);

  @override
  String toString() => 'TransferException($code): $message';
}

/// Insufficient balance exception
class InsufficientBalanceException extends TransferException {
  final double currentBalance;
  final double requiredAmount;

  InsufficientBalanceException(
    this.currentBalance,
    this.requiredAmount,
  ) : super(
          'INSUFFICIENT_BALANCE',
          'Solde insuffisant. Vous avez $currentBalance mais vous avez besoin de $requiredAmount',
        );
}

/// Invalid beneficiary exception
class InvalidBeneficiaryException extends TransferException {
  final String beneficiaryPhone;

  InvalidBeneficiaryException(this.beneficiaryPhone)
      : super(
          'INVALID_BENEFICIARY',
          'Numéro de bénéficiaire invalide: $beneficiaryPhone',
        );
}

/// Invalid amount exception
class InvalidAmountException extends TransferException {
  final double amount;

  InvalidAmountException(this.amount)
      : super(
          'INVALID_AMOUNT',
          'Montant invalide: $amount',
        );
}

/// Transaction validation exception
class TransactionValidationException extends TransferException {
  final Map<String, String> validationErrors;

  TransactionValidationException(this.validationErrors)
      : super(
          'VALIDATION_FAILED',
          'Échec de la validation de la transaction',
          validationErrors,
        );
}

/// Password verification exception
class PasswordVerificationException extends TransferException {
  PasswordVerificationException()
      : super(
          'PASSWORD_VERIFICATION_FAILED',
          'Échec de la vérification du mot de passe',
        );
}

/// Network exception for transfer operations
class TransferNetworkException extends TransferException {
  final int? statusCode;

  TransferNetworkException(String message, [this.statusCode])
      : super('NETWORK_ERROR', message);
}

/// Transaction processing exception
class TransactionProcessingException extends TransferException {
  final String transactionId;

  TransactionProcessingException(this.transactionId, String message)
      : super('TRANSACTION_FAILED', message);
}

/// Commission calculation exception
class CommissionCalculationException extends TransferException {
  CommissionCalculationException(String message)
      : super('COMMISSION_CALCULATION_FAILED', message);
}

/// Balance check exception
class BalanceCheckException extends TransferException {
  BalanceCheckException(String message)
      : super('BALANCE_CHECK_FAILED', message);
}

/// Institution validation exception
class InstitutionValidationException extends TransferException {
  final String institutionCode;

  InstitutionValidationException(this.institutionCode)
      : super(
          'INVALID_INSTITUTION',
          'Institution invalide: $institutionCode',
        );
}

/// Self-transfer exception
class SelfTransferException extends TransferException {
  SelfTransferException()
      : super(
          'SELF_TRANSFER_NOT_ALLOWED',
          'Les transferts à soi-même ne sont pas autorisés',
        );
}

/// Transaction limit exception
class TransactionLimitException extends TransferException {
  final double limit;
  final double attemptedAmount;

  TransactionLimitException(this.limit, this.attemptedAmount)
      : super(
          'TRANSACTION_LIMIT_EXCEEDED',
          'Limite de transaction dépassée. Limite: $limit, Tentative: $attemptedAmount',
        );
}

/// Extension to handle transfer exceptions
extension TransferExceptionExtension on TransferException {
  /// Get user-friendly error message
  String get userFriendlyMessage {
    switch (code) {
      case 'INSUFFICIENT_BALANCE':
        return 'Solde insuffisant pour effectuer cette transaction';
      case 'INVALID_BENEFICIARY':
        return 'Veuillez vérifier le numéro du bénéficiaire';
      case 'INVALID_AMOUNT':
        return 'Veuillez entrer un montant valide';
      case 'VALIDATION_FAILED':
        return 'Veuillez corriger les erreurs dans le formulaire';
      case 'PASSWORD_VERIFICATION_FAILED':
        return 'Mot de passe incorrect';
      case 'NETWORK_ERROR':
        return 'Problème de connexion réseau';
      case 'TRANSACTION_FAILED':
        return 'Échec du traitement de la transaction';
      case 'SELF_TRANSFER_NOT_ALLOWED':
        return 'Vous ne pouvez pas effectuer de transfert à vous-même';
      case 'TRANSACTION_LIMIT_EXCEEDED':
        return 'Le montant dépasse la limite de transaction';
      default:
        return 'Une erreur est survenue lors de la transaction';
    }
  }

  /// Get error title for display
  String get errorTitle {
    switch (code) {
      case 'INSUFFICIENT_BALANCE':
        return 'Solde insuffisant';
      case 'INVALID_BENEFICIARY':
        return 'Bénéficiaire invalide';
      case 'INVALID_AMOUNT':
        return 'Montant invalide';
      case 'VALIDATION_FAILED':
        return 'Validation échouée';
      case 'PASSWORD_VERIFICATION_FAILED':
        return 'Authentification requise';
      case 'NETWORK_ERROR':
        return 'Erreur réseau';
      case 'TRANSACTION_FAILED':
        return 'Transaction échouée';
      case 'SELF_TRANSFER_NOT_ALLOWED':
        return 'Opération non autorisée';
      case 'TRANSACTION_LIMIT_EXCEEDED':
        return 'Limite dépassée';
      default:
        return 'Erreur de transaction';
    }
  }
}