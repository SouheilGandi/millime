enum CashoutType { myself, autrui }

class CashoutModel {
  final double amount;
  final String? firstName;
  final String? lastName;
  final String? idType;
  final String? idNumber;
  final CashoutType type;

  CashoutModel({
    required this.amount,
    this.firstName,
    this.lastName,
    this.idType,
    this.idNumber,
    required this.type,
  });

  // Helper to convert to JSON for API calls
  Map<String, dynamic> toJson() {
    return {
      'amount': amount,
      'first_name': firstName,
      'last_name': lastName,
      'id_type': idType,
      'id_number': idNumber,
      'type': type == CashoutType.myself ? 'self' : 'third_party',
    };
  }
}