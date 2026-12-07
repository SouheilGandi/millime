import 'package:flutter/foundation.dart';
import 'package:millime/core/repositories/transaction_repository.dart';
import 'package:millime/models/transaction.dart';

/// Provider for managing transaction fetching by reference
/// Used when transaction data comes from notification (limited data)
/// to fetch complete transaction details from backend
class TransactionProvider with ChangeNotifier {
  final TransactionRepository _repository;
  
  Transaction? _transaction;
  bool _isLoading = false;
  String? _error;
  
  // Cache for fetched transactions (by reference)
  final Map<String, Transaction> _cache = {};

  TransactionProvider({TransactionRepository? repository})
      : _repository = repository ?? TransactionRepository.instance;

  /// Get the fetched transaction
  Transaction? get transaction => _transaction;
  
  /// Check if currently loading
  bool get isLoading => _isLoading;
  
  /// Get error message if any
  String? get error => _error;
  
  /// Check if we have valid transaction data
  bool get hasTransaction => _transaction != null;

  /// Fetch transaction by reference
  /// Returns null if not found or on error
  Future<Transaction?> getTransactionByReference(String reference) async {
    // Check cache first
    if (_cache.containsKey(reference)) {
      _transaction = _cache[reference];
      notifyListeners();
      return _transaction;
    }

    _isLoading = true;
    _error = null;
    notifyListeners();

    try {
      final result = await _repository.getByReference(reference);
      
      if (result != null) {
        _transaction = result;
        // Add to cache
        _cache[reference] = result;
        _error = null;
      } else {
        _transaction = null;
        _error = 'Transaction non trouvée';
      }
      
      _isLoading = false;
      notifyListeners();
      return _transaction;
    } catch (e) {
      _isLoading = false;
      _error = 'Erreur lors du chargement: ${e.toString()}';
      _transaction = null;
      notifyListeners();
      return null;
    }
  }

  /// Clear current transaction data
  void clear() {
    _transaction = null;
    _error = null;
    _isLoading = false;
    notifyListeners();
  }

  /// Clear the cache
  void clearCache() {
    _cache.clear();
  }

  /// Get cached transaction if available
  Transaction? getCachedTransaction(String reference) {
    return _cache[reference];
  }

  /// Check if transaction is in cache
  bool hasCachedTransaction(String reference) {
    return _cache.containsKey(reference);
  }
}
