import 'package:flutter/foundation.dart';
import 'package:provider/provider.dart';
import 'package:millime/core/repositories/reclamation_repository.dart';
import 'package:millime/core/provider/auth_provider.dart';
import 'package:millime/models/reclam.dart';
import 'package:millime/models/typeReclam.dart';
import 'package:millime/models/transaction.dart';
import 'package:millime/models/wallet.dart';

/// Reclamation Provider for state management.
/// Uses Provider pattern to expose reclamation state to UI.
/// Handles fetching user reclamations, submitting new ones,
/// and loading reclamation types.
class ReclamationProvider with ChangeNotifier {
  final ReclamationRepository _repository;
  final AuthProvider? _authProvider; // Added for accessing user data
  
  List<Reclam> _reclamations = [];
  List<TypeReclam> _reclamationTypes = [];
  bool _isLoading = false;
  bool _isSubmitting = false;
  String? _error;
  
  // Selected transaction for new reclamation
  Transaction? _selectedTransaction;
  TypeReclam? _selectedReclamationType;
  String? _reclamationDescription;
  
  ReclamationProvider(this._repository, {AuthProvider? authProvider}) : _authProvider = authProvider;
  
  /// Initialize and load reclamation types.
  Future<void> initialize() async {
    await loadReclamationTypes();
  }
  
  /// Load all reclamation types from API.
  Future<void> loadReclamationTypes() async {
    _isLoading = true;
    _error = null;
    notifyListeners();
    
    try {
      _reclamationTypes = await _repository.getReclamationTypes();
    } catch (e) {
      _error = 'Failed to load reclamation types: $e';
    } finally {
      _isLoading = false;
      notifyListeners();
    }
  }
  
  /// Fetch all reclamations for a given phone number.
  Future<void> loadReclamations(String tel) async {
    _isLoading = true;
    _error = null;
    notifyListeners();
    
    try {
      _reclamations = await _repository.getReclamationsByTel(tel);
    } catch (e) {
      _error = 'Failed to load reclamations: $e';
    } finally {
      _isLoading = false;
      notifyListeners();
    }
  }
  
  /// Set the selected transaction for filing a new reclamation.
  void selectTransaction(Transaction transaction) {
    _selectedTransaction = transaction;
    _selectedReclamationType = null;
    _reclamationDescription = null;
    
    // Automatically load the typeReclam based on transaction code (like old app)
    _loadTypeReclamForTransaction(transaction);
    
    notifyListeners();
  }
  
  /// Load typeReclam automatically based on transaction code.
  /// This matches the old app behavior where typeReclam is fetched from backend
  /// based on the transaction's operation code.
  Future<void> _loadTypeReclamForTransaction(Transaction transaction) async {
    try {
      final codeOp = transaction.codeOp ?? '';
      
      final typeReclam = await _repository.getTypeReclamByCodeOp(codeOp);
      
      if (typeReclam != null) {
        _selectedReclamationType = typeReclam;
      }
    } catch (e) {
      // Silently handle error
    }
  }
  
  /// Load typeReclam by operation code (public method for manual loading if needed).
  Future<TypeReclam?> loadTypeReclamByCodeOp(String codeOp) async {
    try {
      final typeReclam = await _repository.getTypeReclamByCodeOp(codeOp);
      if (typeReclam != null) {
        _selectedReclamationType = typeReclam;
        notifyListeners();
      }
      return typeReclam;
    } catch (e) {
      return null;
    }
  }
  
  /// Set the selected reclamation type.
  void selectReclamationType(TypeReclam type) {
    _selectedReclamationType = type;
    notifyListeners();
  }
  
  /// Set the reclamation description.
  void setDescription(String description) {
    _reclamationDescription = description;
    notifyListeners();
  }
  
  /// Get user's full name from AuthProvider (nom + prenom).
  String? getUserFullName() {
    if (_authProvider?.userAccount == null) return null;
    
    // Access via personnePMand (like other parts of the app)
    final personnePMand = _authProvider!.userAccount['personnePMand'];
    if (personnePMand == null) return null;
    
    final ppNom = personnePMand['ppNom'] ?? '';
    final ppPrenom = personnePMand['ppPrenom'] ?? '';
    
    if (ppNom.isEmpty && ppPrenom.isEmpty) return null;
    return '$ppNom $ppPrenom'.trim();
  }
  
  /// Get wallet from AuthProvider user account.
  Wallet? getUserWallet() {
    if (_authProvider?.userAccount == null) return null;
    
    final walletJson = _authProvider!.userAccount["wallet"];
    if (walletJson == null) return null;
    
    return Wallet.fromJson(walletJson);
  }
  
  /// Get user's phone number from AuthProvider.
  String? getUserPhone() {
    return _authProvider?.currentPhoneNumber;
  }
  
  /// Submit a new reclamation.
  /// Returns true if successful, false otherwise.
  /// Now uses AuthProvider data to match old app format.
  Future<bool> submitReclamation({
    required String declarantTel,
    required String declarantName, // Full name: FirstName LastName
  }) async {
    if (_selectedTransaction == null) {
      _error = 'No transaction selected';
      notifyListeners();
      return false;
    }
    
    if (_selectedReclamationType == null) {
      _error = 'No reclamation type selected';
      notifyListeners();
      return false;
    }
    
    if (_reclamationDescription == null || _reclamationDescription!.isEmpty) {
      _error = 'Please provide a description';
      notifyListeners();
      return false;
    }
    
    _isSubmitting = true;
    _error = null;
    notifyListeners();
    
    try {
      // Get wallet from AuthProvider (like old app)
      final userWallet = getUserWallet();
      
      // Get transaction reference from selected transaction
      final transRef = _selectedTransaction?.transReference;
      final transId = _selectedTransaction?.transId;
      
      // Create minimal Transaction object (like old app: only transId and transReference)
      final trans = transRef != null || transId != null 
          ? Transaction(transId: transId, transReference: transRef)
          : null;
      
      // Use user's wallet or create minimal Wallet (like old app)
      final wallet = userWallet ?? Wallet();
      if (userWallet == null) {
        wallet.walletId = transId;
        wallet.walletNoTelGestion = declarantTel;
        wallet.walletEmailGestion = _selectedTransaction?.telDonneur ?? '';
      }
      
      final reclamation = Reclam(
        reclamTexte: _reclamationDescription,
        typeReclam: _selectedReclamationType,
        transRef: transRef,
        trans: trans,
        wallet: wallet,
        reclamDeclarant: declarantName, // Use full name from AuthProvider
        reclamEmisDate: DateTime.now(),
      );
      
      final success = await _repository.submitReclamation(reclamation);
      
      if (success) {
        // Reload reclamations after successful submission
        await loadReclamations(declarantTel);
        // Clear the form
        clearSelection();
      } else {
        _error = 'Failed to submit reclamation';
      }
      
      return success;
    } catch (e) {
      _error = 'Error submitting reclamation: $e';
      return false;
    } finally {
      _isSubmitting = false;
      notifyListeners();
    }
  }
  
  /// Clear the selected transaction and form data.
  void clearSelection() {
    _selectedTransaction = null;
    _selectedReclamationType = null;
    _reclamationDescription = null;
    notifyListeners();
  }
  
  /// Check if a transaction can be reclaimed (within deadline).
  /// Returns the deadline date if reclamation is allowed, null otherwise.
  DateTime? getReclamationDeadline(Transaction transaction) {
    // Find the reclamation type for this transaction's operation
    final typeReclam = _reclamationTypes.firstWhere(
      (type) => type.typeOpCode == transaction.codeOp,
      orElse: () => TypeReclam(typeReclamDelaiReclamEnJour: 0),
    );
    
    if (typeReclam.typeReclamDelaiReclamEnJour == null || 
        typeReclam.typeReclamDelaiReclamEnJour! <= 0) {
      return null; // No deadline or invalid
    }
    
    final deadline = transaction.paymentDatetime != null 
        ? DateTime.parse(transaction.paymentDatetime!).add(
          Duration(days: typeReclam.typeReclamDelaiReclamEnJour!),
        )
        : DateTime.now();
    
    // Check if deadline has passed
    if (DateTime.now().isAfter(deadline)) {
      return null;
    }
    
    return deadline;
  }
  
  /// Check if a transaction already has a pending reclamation.
  bool hasPendingReclamation(Transaction transaction) {
    return _reclamations.any((reclam) => 
      reclam.transRef == transaction.transReference && 
      reclam.reclamReponseDate == null
    );
  }
  
  /// Clear all data (logout).
  void clearAll() {
    _reclamations = [];
    _reclamationTypes = [];
    _isLoading = false;
    _isSubmitting = false;
    _error = null;
    clearSelection();
    notifyListeners();
  }
  
  // Getters
  List<Reclam> get reclamations => _reclamations;
  List<TypeReclam> get reclamationTypes => _reclamationTypes;
  bool get isLoading => _isLoading;
  bool get isSubmitting => _isSubmitting;
  String? get error => _error;
  Transaction? get selectedTransaction => _selectedTransaction;
  TypeReclam? get selectedReclamationType => _selectedReclamationType;
  String? get reclamationDescription => _reclamationDescription;
}
