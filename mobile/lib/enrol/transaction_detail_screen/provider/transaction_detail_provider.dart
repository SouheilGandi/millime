import 'package:flutter/foundation.dart';
import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import 'package:millime/core/providers/reclamation_provider.dart';
import 'package:millime/enrol/transaction_detail_screen/models/transaction_detail_model.dart';
import 'package:millime/models/reclam.dart';
import 'package:millime/models/transaction.dart';
import 'package:millime/models/typeReclam.dart';

/// Provider for transaction detail screen.
/// Handles transaction details and reclamation functionality.
class TransactionDetailProvider with ChangeNotifier {
  final ReclamationProvider? _reclamationProvider;
  
  TransactionDetailModel? _transactionDetail;
  List<TypeReclam> _reclamationTypes = [];
  TypeReclam? _selectedReclamationType;
  String _reclamationDescription = '';
  bool _isLoading = false;
  bool _isSubmitting = false;
  String? _error;
  String? _successMessage;
  String _userTel = '';

  TransactionDetailProvider({ReclamationProvider? reclamationProvider}) 
      : _reclamationProvider = reclamationProvider;

  /// Set reclamation provider after creation
  void setReclamationProvider(ReclamationProvider provider) {
    // Provider is final, cannot reassign - use context lookup instead
  }

  /// Get reclamation provider from context if not set in constructor
  ReclamationProvider? _getReclamationProvider(BuildContext context) {
    if (_reclamationProvider != null) {
      return _reclamationProvider;
    }
    try {
      return Provider.of<ReclamationProvider>(context, listen: false);
    } catch (e) {
      return null;
    }
  }
  
  /// Public getter for reclamation provider (for use by UI)
  ReclamationProvider? get reclamationProvider => _reclamationProvider;

  /// Initialize transaction detail directly (called from screen)
  void initializeTransactionDetail(TransactionDetailModel detailModel) {
    _transactionDetail = detailModel;
    notifyListeners();
  }

  /// Initialize with transaction detail model
  Future<void> initialize(BuildContext context, TransactionDetailModel detailModel) async {
    _isLoading = true;
    _transactionDetail = detailModel;
    notifyListeners();
    
    try {
      // Get reclamation provider from context if not set in constructor
      final reclamationProvider = _getReclamationProvider(context);
      
      // Load reclamation types from the core provider if available
      if (reclamationProvider != null) {
        _reclamationTypes = reclamationProvider.reclamationTypes;
        
        // Check for existing reclamations
        final existingReclamations = reclamationProvider.reclamations;
        
        // Find if there's a pending reclamation for this transaction
        final pendingReclamation = existingReclamations.firstWhere(
          (r) => r.transRef == detailModel.transactionRef && r.reclamReponseDate == null,
          orElse: () => Reclam(reclamId: null),
        );
        
        // Calculate deadline
        DateTime? deadline;
        bool canReclaim = false;
        
        final typeReclam = _reclamationTypes.firstWhere(
          (type) => type.typeOpCode == detailModel.typeOpCode,
          orElse: () => TypeReclam(typeReclamDelaiReclamEnJour: 0),
        );

        if (typeReclam.typeReclamDelaiReclamEnJour != null && 
            typeReclam.typeReclamDelaiReclamEnJour! > 0 &&
            detailModel.transactionDate != null) {
          deadline = detailModel.transactionDate!.add(Duration(days: typeReclam.typeReclamDelaiReclamEnJour!));
          canReclaim = DateTime.now().isBefore(deadline);
        }
        
        _transactionDetail = _transactionDetail?.copyWith(
          canReclaim: canReclaim && pendingReclamation.reclamId == null,
          reclamationDeadline: deadline,
          hasPendingReclamation: pendingReclamation.reclamId != null,
          existingReclamationId: pendingReclamation.reclamId?.toString(),
          existingReclamationStatus: pendingReclamation.reclamReponseTexte != null 
              ? 'Répondu' 
              : 'En attente',
        );
      }
    } catch (e) {
      _error = 'Erreur lors du chargement: $e';
    } finally {
      _isLoading = false;
      notifyListeners();
    }
  }

  /// Select a reclamation type
  void selectReclamationType(TypeReclam type) {
    _selectedReclamationType = type;
    _error = null;
    notifyListeners();
  }

  /// Update reclamation description
  void updateDescription(String description) {
    _reclamationDescription = description;
    _error = null;
    notifyListeners();
  }

  /// Submit reclamation
  Future<bool> submitReclamation(BuildContext context, String userTel, String userName) async {
    if (_selectedReclamationType == null) {
      _error = 'Veuillez sélectionner un type de réclamation';
      notifyListeners();
      return false;
    }

    if (_reclamationDescription.isEmpty) {
      _error = 'Veuillez décrire votre problème';
      notifyListeners();
      return false;
    }

    _isSubmitting = true;
    _error = null;
    _successMessage = null;
    notifyListeners();

    try {
      // Get reclamation provider from context
      final reclamationProvider = _getReclamationProvider(context);
      
      // Use the core reclamation provider
      if (reclamationProvider != null) {
        reclamationProvider.selectTransaction(_createTransactionFromDetail());
        reclamationProvider.selectReclamationType(_selectedReclamationType!);
        reclamationProvider.setDescription(_reclamationDescription);

        final success = await reclamationProvider.submitReclamation(
          declarantTel: userTel,
          declarantName: userName,
        );

        if (success) {
          _successMessage = 'Votre réclamation a été soumise avec succès';
          // Reset form
          _selectedReclamationType = null;
          _reclamationDescription = '';
          // Update detail to show pending status
          _transactionDetail = _transactionDetail?.copyWith(
            hasPendingReclamation: true,
            existingReclamationStatus: 'En attente',
            canReclaim: false,
          );
        } else {
          _error = reclamationProvider.error ?? 'Échec de la soumission';
        }

        return success;
      } else {
        _error = 'Service de réclamation non disponible';
        return false;
      }
    } catch (e) {
      _error = 'Erreur: $e';
      return false;
    } finally {
      _isSubmitting = false;
      notifyListeners();
    }
  }

  Transaction _createTransactionFromDetail() {
    // Parse transactionId from String to int
    int? parsedTransId;
    if (_transactionDetail?.transactionId != null) {
      parsedTransId = int.tryParse(_transactionDetail!.transactionId);
    }
    
    return Transaction(
      transId: parsedTransId,
      transReference: _transactionDetail?.transactionRef,
      codeOp: _transactionDetail?.typeOpCode,
      codeOperation: _transactionDetail?.typeOperation,
      montant: _transactionDetail?.amount,
      paymentDatetime: _transactionDetail?.transactionDate?.toIso8601String(),
      telBeneficiaire: _transactionDetail?.beneficiaryPhone,
      nomBeneficiaire: _transactionDetail?.beneficiaryName,
      telDonneur: _transactionDetail?.senderPhone,
      canal: _transactionDetail?.canal,
    );
  }

  void clearMessages() {
    _error = null;
    _successMessage = null;
    notifyListeners();
  }

  // Getters
  TransactionDetailModel? get transactionDetail => _transactionDetail;
  List<TypeReclam> get reclamationTypes => _reclamationTypes;
  TypeReclam? get selectedReclamationType => _selectedReclamationType;
  String get reclamationDescription => _reclamationDescription;
  bool get isLoading => _isLoading;
  bool get isSubmitting => _isSubmitting;
  String? get error => _error;
  String? get successMessage => _successMessage;
}
