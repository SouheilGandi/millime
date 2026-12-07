
class ReceiptModel {
  final String title;
  final DateTime timestamp;
  final String authorizationCode;
  final String beneficiary;
  final String invoiceReference;
  final double amount;
  final double commission;
  final double tva;
  final double total;
  final double initialBalance;
  final double newBalance;
  final String description;
  final bool showReclamationButton; // If true, show reclamation button
  final String? transactionRef; // Transaction reference for reclamation
  final String? typeOpCode; // Operation code for reclamation mapping
  final int? transactionId; // Transaction ID for reclamation
  final bool isDataComplete; // Indicates if all transaction data was fetched successfully
  final bool isIncomingTransfer; // Indicates if this is an incoming transfer (money received)
  final bool isOTP; // Indicates if this is an OTP transaction
  final bool isCashOut;
  final bool isCashIn;
  final String otp; // Indicates if this is a Cash Out transaction
  final bool isPaiement; // Indicates if this is a Paiement (bill payment)
  final String senderName; // Donneur d'ordre name (used for Paiement)

  const ReceiptModel({
    required this.title,
    required this.timestamp,
    required this.authorizationCode,
    required this.beneficiary,
    required this.invoiceReference,
    required this.amount,
    required this.commission,
    required this.tva,
    required this.total,
    required this.initialBalance,
    required this.newBalance,
    required this.description,
    this.showReclamationButton = false,
    this.transactionRef,
    this.typeOpCode,
    this.transactionId,
    this.isDataComplete = true, // Default to true, set to false when data is incomplete
    this.isIncomingTransfer = false, // Default to false (outgoing transfer)
    this.isOTP = false, // Default to false (not OTP transaction)
    this.isCashOut = false,
    this.isCashIn = false,
    this.otp = '',
    this.isPaiement = false,
    this.senderName = '',
  });
}
