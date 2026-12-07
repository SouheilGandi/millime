import 'dart:convert';
import 'package:millime/core/repository/auth_repository.dart';
import 'package:millime/models/transaction.dart';

/// Repository for transaction-related API calls
class TransactionRepository {
  static TransactionRepository? _instance;
  static TransactionRepository get instance => _instance ??= TransactionRepository._();

  TransactionRepository._();

  late AuthRepository _authRepository;

  void initialize(String backendServer) {
    _authRepository = AuthRepository.instance;
    _authRepository.initialize(backendServer);
  }

  /// Fetch transaction by reference from the backend
  /// Endpoint: GET /transaction/byReference?reference={transReference}
  /// Returns Transaction object or null if not found
  Future<Transaction?> getByReference(String reference) async {
    try {
      final httpClient = AuthRepository.instance.httpClient;
      final backendUrl = httpClient.getBackendUrl();
      final url = '$backendUrl/transaction/byReference?reference=$reference';
      
      final response = await httpClient.getUrl(url);

      if (response.statusCode == 200) {
        if (response.body.isNotEmpty) {
          final Map<String, dynamic> json = jsonDecode(response.body);
          if (json.isNotEmpty) {
            return Transaction.fromJson(json);
          }
        }
        return null;
      } else if (response.statusCode == 404) {
        // Transaction not found
        return null;
      } else {
        throw Exception('Failed to fetch transaction: ${response.statusCode}');
      }
    } catch (e) {
      print('Error fetching transaction by reference: $e');
      rethrow;
    }
  }
}
