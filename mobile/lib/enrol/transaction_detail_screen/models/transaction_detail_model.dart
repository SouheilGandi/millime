/// Model for transaction detail screen.
/// Contains the transaction data and reclamation-related information.
class TransactionDetailModel {
  final String transactionId;
  final String transactionRef;
  final String? typeOperation;
  final String? typeOpCode;
  final double? amount;
  final String? currency;
  final DateTime? transactionDate;
  final String? beneficiaryName;
  final String? beneficiaryPhone;
  final String? senderPhone;
  final String? status;
  final String? canal;
  
  // Reclamation-related fields
  final bool canReclaim;
  final DateTime? reclamationDeadline;
  final bool hasPendingReclamation;
  final String? existingReclamationId;
  final String? existingReclamationStatus;

  TransactionDetailModel({
    required this.transactionId,
    required this.transactionRef,
    this.typeOperation,
    this.typeOpCode,
    this.amount,
    this.currency,
    this.transactionDate,
    this.beneficiaryName,
    this.beneficiaryPhone,
    this.senderPhone,
    this.status,
    this.canal,
    this.canReclaim = false,
    this.reclamationDeadline,
    this.hasPendingReclamation = false,
    this.existingReclamationId,
    this.existingReclamationStatus,
  });

  /// Create a copy with updated reclamation status
  TransactionDetailModel copyWith({
    bool? canReclaim,
    DateTime? reclamationDeadline,
    bool? hasPendingReclamation,
    String? existingReclamationId,
    String? existingReclamationStatus,
  }) {
    return TransactionDetailModel(
      transactionId: transactionId,
      transactionRef: transactionRef,
      typeOperation: typeOperation,
      typeOpCode: typeOpCode,
      amount: amount,
      currency: currency,
      transactionDate: transactionDate,
      beneficiaryName: beneficiaryName,
      beneficiaryPhone: beneficiaryPhone,
      senderPhone: senderPhone,
      status: status,
      canal: canal,
      canReclaim: canReclaim ?? this.canReclaim,
      reclamationDeadline: reclamationDeadline ?? this.reclamationDeadline,
      hasPendingReclamation: hasPendingReclamation ?? this.hasPendingReclamation,
      existingReclamationId: existingReclamationId ?? this.existingReclamationId,
      existingReclamationStatus: existingReclamationStatus ?? this.existingReclamationStatus,
    );
  }
}
