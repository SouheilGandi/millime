import 'package:millime/features/transactions/transfert/model/transfert_model.dart';
import 'package:millime/features/transactions/transfert/model/service_provider_model.dart';

/// Transaction Service Interface
/// Defines the contract for transaction-related operations
abstract class TransactionService {
  /// Evaluate a transfer transaction to get commissions and validation
  Future<dynamic> evaluateTransfer(TransferModel transfer);

  /// Process a transfer transaction
  Future<dynamic> processTransfer(TransferModel transfer, String password);

  /// Get account balance by phone number
  Future<double> getAccountBalance(String phoneNumber);

  /// Get service providers (institutions)
  Future<List<ServiceProvider>> getServiceProviders();

  /// Get account information by phone number
  Future<dynamic> getAccountByPhoneNumber(String phoneNumber);

  /// Calculate commission fallback (client-side calculation)
  Map<String, dynamic> calculateCommissionFallback(
    double amount,
    String? institution,
  );
}
