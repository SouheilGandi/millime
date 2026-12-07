import 'dart:convert';
import 'package:millime/core/repository/auth_repository.dart';
import 'package:millime/models/reclam.dart';
import 'package:millime/models/typeReclam.dart';

/// Repository for handling reclamation (complaint) operations.
/// Provides methods for fetching user reclamations, submitting new ones,
/// and loading reclamation types.
class ReclamationRepository {
  static final ReclamationRepository _instance = ReclamationRepository._internal();
  
  factory ReclamationRepository() {
    return _instance;
  }
  
  ReclamationRepository._internal();

  /// Fetch all reclamations for a given phone number.
  /// GET /reclam/byTel/{tel}
  Future<List<Reclam>> getReclamationsByTel(String tel) async {
    try {
      final httpClient = AuthRepository.instance.httpClient;
      final backendUrl = httpClient.getBackendUrl();
      final url = '$backendUrl/reclam/byTel/$tel';
      
      final response = await httpClient.getUrl(url);
      
      if (response.statusCode == 200 && response.contentLength! > 0) {
        final List<dynamic> jsonList = jsonDecode(utf8.decode(response.bodyBytes));
        final List<Reclam> reclamations = jsonList
            .map((e) => Reclam.fromJson(e))
            .toList();
        
        return reclamations;
      }
      
      return [];
    } catch (e) {
      return [];
    }
  }

  /// Submit a new reclamation.
  /// POST /reclam
  Future<bool> submitReclamation(Reclam reclamation) async {
    try {
      final httpClient = AuthRepository.instance.httpClient;
      final backendUrl = httpClient.getBackendUrl();
      final url = '$backendUrl/reclam';
      // Prepare the reclamation data
      final Map<String, dynamic> body = {
        'reclamTexte': reclamation.reclamTexte,
        'reclamDeclarant': reclamation.reclamDeclarant,
        'typeReclam': reclamation.typeReclam?.toMap(),
        'transRef': reclamation.transRef,
        'trans': reclamation.trans?.toMap(),
        'wallet': reclamation.wallet?.toMap(),
      };
      
      final response = await httpClient.postUrl(url, body: body);
      
      if (response.statusCode <= 206) {
        return true;
      }
      
      return false;
    } catch (e) {
      return false;
    }
  }

  /// Load all reclamation types from the API.
  /// GET /typeReclam/
  Future<List<TypeReclam>> getReclamationTypes() async {
    try {
      final httpClient = AuthRepository.instance.httpClient;
      final backendUrl = httpClient.getBackendUrl();
      final url = '$backendUrl/typeReclam/';
      
      final response = await httpClient.getUrl(url);
      
      if (response.statusCode == 200 && response.contentLength! > 0) {
        final List<dynamic> jsonList = jsonDecode(utf8.decode(response.bodyBytes));
        final List<TypeReclam> types = jsonList
            .map((e) => TypeReclam.fromJson(e))
            .toList();
        
        return types;
      }
      
      return [];
    } catch (e) {
      return [];
    }
  }

  /// Get reclamation type by transaction operation code.
  /// Filters the list of all typeReclam to find the one matching the given codeOp.
  /// If codeOp is empty or no match found, returns the first typeReclam with no typeOpCode.
  /// GET /typeReclam/
  Future<TypeReclam?> getTypeReclamByCodeOp(String codeOp) async {
    try {
      final types = await getReclamationTypes();
      
      if (types.isEmpty) {
        return null;
      }

      // First, try to find a typeReclam with matching operation code
      if (codeOp.isNotEmpty) {
        final matchingType = types.where((t) => 
          t.typeOpCode != null && t.typeOpCode == codeOp
        ).toList();
        
        if (matchingType.isNotEmpty) {
          return matchingType.first;
        }
      }

      // Fallback: find a typeReclam with no typeOpCode (default)
      final defaultType = types.where((t) => t.typeOpCode == null).toList();
      if (defaultType.isNotEmpty) {
        return defaultType.first;
      }

      // Last resort: return first available
      return types.first;
    } catch (e) {
      return null;
    }
  }
}
